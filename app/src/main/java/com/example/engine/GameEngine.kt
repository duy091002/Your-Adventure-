package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.AmbushTriggerDef
import com.example.data.BossTheme
import com.example.data.ElementSystem
import com.example.data.ElementType
import com.example.data.ElementalReaction
import com.example.data.GameCatalog
import com.example.data.MaterialType
import com.example.data.MonsterCampDef
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.data.SavePointDef
import com.example.data.TriggerKind
import com.example.manager.SkillTreeManager
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.StormCyan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Engine Thế Giới Mở "Your Adventure" (3600 x 2160) tích hợp Hệ thống Ngũ Hành:
 * - Gắn Ấn hệ chính (đánh thường) & Ấn hệ kỹ năng (S1/S2/S3/ULT)
 * - Đủ 2 Ấn -> kích hoạt 10 phản ứng 2 hệ thực tế (trói, chậm, mù, đẩy lùi, hút máu, vùng DoT)
 * - Chiêu cuối ULT -> kích hoạt 10 phản ứng 3 hệ diện rộng bùng nổ!
 */
class GameEngine {

    val worldWidth = GameCatalog.WORLD_WIDTH
    val worldHeight = GameCatalog.WORLD_HEIGHT

    private val playerController = PlayerController()
    private val skillSystem = SkillSystem()
    private val bossAI = BossAI()

    private val projectilePool = ObjectPool(140) { ProjectileEntity() }
    private val particlePool = ObjectPool(180) { ParticleEntity() }
    private val damagePool = ObjectPool(56) { DamageNumber() }

    private val activeProjectiles = mutableListOf<ProjectileEntity>()
    private val activeParticles = mutableListOf<ParticleEntity>()
    private val activeDamageNumbers = mutableListOf<DamageNumber>()
    private val activeEnemies = mutableListOf<EnemyEntity>()
    private val activeTelegraphs = mutableListOf<TelegraphZone>()
    private val activeSlashes = mutableListOf<SlashArc>()
    private val activeAfterimages = mutableListOf<GhostAfterimage>()
    private val activeElementZones = mutableListOf<ElementZone>()

    private val campRespawnTimers = mutableMapOf<String, Float>()
    private val triggerCooldowns = mutableMapOf<String, Float>()
    private val activeTriggerIds = mutableSetOf<String>()

    private var currentProgress: PlayerProgress = PlayerProgress()
    private var currentStats: PlayerStats = SkillTreeManager.computeTotalStats(currentProgress)

    private var player = PlayerState()
    private var cameraX = 420f
    private var cameraY = 1680f
    private var activeSavePointId = "sp_start"
    private var unlockedSavePoints = mutableSetOf("sp_start")
    private var lastRegionId = ""

    private var phase: GamePhase = GamePhase.EXPLORING
    private var alertBannerText = ""
    private var bannerTimer = 0f
    private var elapsedSec = 0f
    private var shakeIntensity = 0f
    private var basicAttackCd = 0f
    private var nextEnemyId = 1
    private var nextZoneId = 1
    private var renderTick = 0L
    private var afterimageTimer = 0f
    private var saveHealTick = 0f

    @Volatile
    var moveInput: Vec2 = Vec2()

    @Volatile
    var manualAimInput: Vec2? = null

    var onKillReward: ((KillRewardEvent) -> Unit)? = null
    var onSavePointActivated: ((SavePointDef, Boolean) -> Unit)? = null

    fun enterOpenWorld(progress: PlayerProgress, spawnSavePointId: String = progress.lastSavePointId) {
        currentProgress = progress
        currentStats = SkillTreeManager.computeTotalStats(progress)
        activeSavePointId = spawnSavePointId
        unlockedSavePoints = progress.unlockedSavePoints.toMutableSet().apply { add("sp_start"); add(spawnSavePointId) }

        clearPools()
        activeEnemies.clear()
        activeTelegraphs.clear()
        activeSlashes.clear()
        activeAfterimages.clear()
        activeElementZones.clear()
        campRespawnTimers.clear()
        triggerCooldowns.clear()
        activeTriggerIds.clear()

        skillSystem.resetCooldowns()
        skillSystem.syncFromProgress(progress, currentStats)

        val sp = GameCatalog.getSavePointById(spawnSavePointId)
        player = PlayerState(
            x = sp.x, y = sp.y + 42f,
            hp = currentStats.maxHp, maxHp = currentStats.maxHp,
            energy = currentStats.maxEnergy, maxEnergy = currentStats.maxEnergy
        )
        cameraX = player.x; cameraY = player.y
        phase = GamePhase.EXPLORING
        lastRegionId = GameCatalog.getRegionAt(player.x, player.y).id
        elapsedSec = 0f; shakeIntensity = 0f; basicAttackCd = 0f

        GameCatalog.monsterCamps.forEach { spawnCamp(it) }
        showBanner("${sp.regionName.uppercase()} — HỆ CHÍNH: ${progress.primaryElement.shortName}", 2.8f)
    }

    fun syncProgress(progress: PlayerProgress) {
        val prevLevel = currentProgress.level
        currentProgress = progress
        currentStats = SkillTreeManager.computeTotalStats(progress)
        skillSystem.syncFromProgress(progress, currentStats)
        val hpRatio = if (player.maxHp > 0f) (player.hp / player.maxHp).coerceIn(0f, 1f) else 1f
        player = player.copy(
            maxHp = currentStats.maxHp,
            hp = if (progress.level > prevLevel) currentStats.maxHp else (currentStats.maxHp * hpRatio).coerceAtLeast(1f),
            maxEnergy = currentStats.maxEnergy,
            energy = if (progress.level > prevLevel) currentStats.maxEnergy else player.energy.coerceAtMost(currentStats.maxEnergy)
        )
        if (progress.level > prevLevel) {
            burstParticles(player.x, player.y, 32, EmberGold, 280f)
            spawnDamageNumber(player.x, player.y - 52f, "LEVEL UP! LV.${progress.level}", EmberGold, true)
            showBanner("THĂNG CẤP LV.${progress.level}! (+2 ĐIỂM KN)", 2.6f)
            shakeIntensity = 6f
        }
    }

    fun respawnAtSavePoint() {
        val sp = GameCatalog.getSavePointById(activeSavePointId)
        activeTelegraphs.clear()
        activeElementZones.clear()
        activeProjectiles.forEach { it.active = false; it.hitIds.clear(); projectilePool.release(it) }
        activeProjectiles.clear()
        val iter = activeEnemies.iterator()
        while (iter.hasNext()) {
            val e = iter.next()
            if (e.triggerId != null) { activeTriggerIds.remove(e.triggerId); iter.remove() }
        }
        player = player.copy(
            x = sp.x, y = sp.y + 42f,
            hp = currentStats.maxHp, maxHp = currentStats.maxHp,
            energy = currentStats.maxEnergy, maxEnergy = currentStats.maxEnergy,
            invulnTimer = 1.4f, shield = 0f, shieldTimer = 0f
        )
        cameraX = player.x; cameraY = player.y
        phase = GamePhase.EXPLORING
        showBanner("ĐÃ HỒI SINH TẠI ${sp.name.uppercase()}", 2.2f)
    }

    fun saveAtNearbyCheckpoint(): SavePointDef? {
        val sp = findNearbySavePoint() ?: return null
        val isNew = unlockedSavePoints.add(sp.id)
        activeSavePointId = sp.id
        player = player.copy(hp = player.maxHp, energy = player.maxEnergy)
        burstParticles(sp.x, sp.y, 24, JadeEnergy, 220f)
        spawnDamageNumber(player.x, player.y - 48f, "ĐÃ LƯU & HỒI FULL!", JadeEnergy, true)
        showBanner("ĐÃ LƯU TẠI ${sp.name.uppercase()}", 2.0f)
        onSavePointActivated?.invoke(sp, isNew)
        return sp
    }

    private fun findNearbySavePoint(): SavePointDef? =
        GameCatalog.savePoints.firstOrNull { hypot(player.x - it.x, player.y - it.y) <= 135f }

    private fun spawnCamp(camp: MonsterCampDef) {
        repeat(camp.count) { idx ->
            val angle = (idx.toFloat() / camp.count) * (Math.PI * 2f).toFloat() + Random.nextFloat() * 0.4f
            val dist = 55f + Random.nextFloat() * (camp.radius - 60f)
            val ex = (camp.x + cos(angle) * dist).coerceIn(90f, worldWidth - 90f)
            val ey = (camp.y + sin(angle) * dist).coerceIn(90f, worldHeight - 90f)
            val isRonin = idx % 2 == 1
            val s = camp.levelScale
            activeEnemies.add(
                EnemyEntity(
                    id = nextEnemyId++,
                    kind = if (isRonin) EnemyKind.RONIN else EnemyKind.IMP,
                    bossTheme = camp.theme,
                    name = if (isRonin) "Đao Khách Tro" else "Bóng Đêm",
                    x = ex, y = ey, homeX = camp.x, homeY = camp.y, campId = camp.id,
                    xpReward = ((if (isRonin) 34 else 24) * s).toInt(),
                    goldReward = ((if (isRonin) 22 else 15) * s).toInt(),
                    radius = if (isRonin) 26f else 21f,
                    hp = (if (isRonin) 205f else 140f) * s,
                    maxHp = (if (isRonin) 205f else 140f) * s,
                    damage = (if (isRonin) 17f else 12f) * s,
                    moveSpeed = if (isRonin) 126f else 146f,
                    attackCooldown = 0.8f + idx * 0.2f
                )
            )
        }
    }

    private fun activateAmbushTrigger(def: AmbushTriggerDef) {
        activeTriggerIds.add(def.id)
        val isBoss = def.kind == TriggerKind.BOSS
        activeEnemies.add(
            EnemyEntity(
                id = nextEnemyId++,
                kind = if (isBoss) EnemyKind.BOSS else EnemyKind.VANGUARD,
                bossTheme = def.theme, name = def.name,
                x = def.x, y = def.y, homeX = def.x, homeY = def.y,
                triggerId = def.id, isElite = !isBoss,
                xpReward = def.xpReward, goldReward = def.goldReward,
                radius = def.enemyRadius, hp = def.maxHp, maxHp = def.maxHp,
                hpBars = def.hpBars, damage = def.damage, moveSpeed = def.moveSpeed,
                attackCooldown = 1.0f, phase = 1
            )
        )
        burstParticles(def.x, def.y, if (isBoss) 38 else 22, def.primaryColor, 290f)
        shakeIntensity = maxOf(shakeIntensity, if (isBoss) 11f else 7f)
        showBanner(
            if (isBoss) "ĐẠI BOSS XUẤT HIỆN: ${def.name.uppercase()}!"
            else "PHỤC KÍCH TINH ANH: ${def.name.uppercase()}!",
            3.0f
        )
    }

    private fun clearPools() {
        activeProjectiles.forEach { it.active = false; it.hitIds.clear(); projectilePool.release(it) }
        activeProjectiles.clear()
        activeParticles.forEach { it.active = false; particlePool.release(it) }
        activeParticles.clear()
        activeDamageNumbers.forEach { it.active = false; damagePool.release(it) }
        activeDamageNumbers.clear()
    }

    private fun showBanner(text: String, duration: Float) {
        alertBannerText = text
        bannerTimer = duration
    }

    fun triggerBasicAttack() {
        if (phase == GamePhase.DEFEAT || basicAttackCd > 0f) return
        basicAttackCd = 0.27f
        val elem = currentProgress.primaryElement
        val aim = resolveAimDirection()
        val angle = atan2(aim.y, aim.x)
        player = player.copy(facingX = aim.x, facingY = aim.y, attackTimer = 0.22f)

        activeSlashes.add(SlashArc(player.x + aim.x * 26f, player.y + aim.y * 26f, angle, 94f, elem.color, 0.2f, 0.2f))
        applyAreaDamage(player.x + aim.x * 52f, player.y + aim.y * 52f, 100f, currentStats.attack, 40f, elem.color, 0f, elem, false)
        spawnProjectile(true, player.x + aim.x * 26f, player.y + aim.y * 26f, aim.x * 540f, aim.y * 540f, 12f, currentStats.attack * 0.56f, 0.44f, elem.color, false, false, 0f, elem)
        player = player.copy(energy = (player.energy + 5f).coerceAtMost(player.maxEnergy))
    }

    fun triggerDash() {
        if (phase == GamePhase.DEFEAT) return
        val dashed = playerController.startDash(player, moveInput) ?: return
        player = dashed
        burstParticles(player.x, player.y, 10, currentProgress.primaryElement.color, 160f)
    }

    fun triggerSkill(slot: Int) {
        if (phase == GamePhase.DEFEAT) return
        val aim = resolveAimDirection()
        val updated = skillSystem.tryCastSkill(
            slot = slot, progress = currentProgress, stats = currentStats, player = player, aimDir = aim,
            spawnProjectile = { x, y, vx, vy, r, dmg, life, color, pierce, crescent, stun, elem ->
                spawnProjectile(true, x, y, vx, vy, r, dmg, life, color, pierce, crescent, stun, elem)
            },
            spawnSlash = { x, y, angle, r, color ->
                activeSlashes.add(SlashArc(x, y, angle, r, color, 0.28f, 0.28f))
            },
            onAreaDamage = { cx, cy, r, dmg, kb, color, heal, elem, isUlt3 ->
                applyAreaDamage(cx, cy, r, dmg, kb, color, heal, elem, isUlt3)
            },
            onBurstParticles = { x, y, count, color, speed -> burstParticles(x, y, count, color, speed) },
            onScreenShake = { shakeIntensity = maxOf(shakeIntensity, it) }
        )
        if (updated != null) player = updated
    }

    private fun resolveAimDirection(): Vec2 {
        val manual = manualAimInput
        if (manual != null && manual.length() > 0.15f) return manual.normalized()
        val nearest = playerController.findNearestEnemy(player, activeEnemies)
        if (nearest != null) return Vec2(nearest.x - player.x, nearest.y - player.y).normalized()
        return Vec2(player.facingX, player.facingY).normalized()
    }

    fun step(dtRaw: Float): WorldRenderSnapshot {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        renderTick++

        if (phase == GamePhase.DEFEAT) {
            updateParticles(dt)
            updateDamageNumbers(dt)
            shakeIntensity = (shakeIntensity - dt * 24f).coerceAtLeast(0f)
            return snapshot()
        }

        elapsedSec += dt
        basicAttackCd = (basicAttackCd - dt).coerceAtLeast(0f)
        shakeIntensity = (shakeIntensity - dt * 28f).coerceAtLeast(0f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) alertBannerText = ""
        }

        skillSystem.tick(dt)
        player = player.copy(energy = (player.energy + currentStats.energyRegen * dt).coerceAtMost(player.maxEnergy))

        player = playerController.updateMovement(player, moveInput, currentStats.moveSpeed, dt, worldWidth, worldHeight)

        val lerp = (dt * 7.5f).coerceIn(0f, 1f)
        cameraX += (player.x - cameraX) * lerp
        cameraY += (player.y - cameraY) * lerp

        val region = GameCatalog.getRegionAt(player.x, player.y)
        if (region.id != lastRegionId) {
            lastRegionId = region.id
            showBanner("${region.name.uppercase()} • LV.${region.recommendedLevel}+", 2.2f)
        }

        if (player.dashTimer > 0f) {
            afterimageTimer -= dt
            if (afterimageTimer <= 0f) {
                afterimageTimer = 0.045f
                activeAfterimages.add(GhostAfterimage(player.x, player.y, player.facingX, 0.65f))
            }
        }
        val afterIter = activeAfterimages.iterator()
        while (afterIter.hasNext()) {
            val g = afterIter.next(); g.alpha -= dt * 2.6f
            if (g.alpha <= 0f) afterIter.remove()
        }

        val nearbySp = findNearbySavePoint()
        if (nearbySp != null) {
            if (unlockedSavePoints.add(nearbySp.id)) {
                activeSavePointId = nearbySp.id
                showBanner("ĐÃ MỞ ĐIỂM LƯU: ${nearbySp.name.uppercase()}", 2.2f)
                onSavePointActivated?.invoke(nearbySp, true)
            }
            saveHealTick += dt
            if (saveHealTick >= 0.45f) {
                saveHealTick = 0f
                if (player.hp < player.maxHp || player.energy < player.maxEnergy) {
                    player = player.copy(
                        hp = (player.hp + player.maxHp * 0.06f).coerceAtMost(player.maxHp),
                        energy = (player.energy + 12f).coerceAtMost(player.maxEnergy)
                    )
                }
            }
        }

        GameCatalog.ambushTriggers.forEach { def ->
            val cd = ((triggerCooldowns[def.id] ?: 0f) - dt).coerceAtLeast(0f)
            triggerCooldowns[def.id] = cd
            if (cd <= 0f && def.id !in activeTriggerIds && hypot(player.x - def.x, player.y - def.y) <= def.triggerRadius) {
                activateAmbushTrigger(def)
            }
        }

        GameCatalog.monsterCamps.forEach { camp ->
            if (activeEnemies.none { it.campId == camp.id && it.hp > 0f }) {
                val rem = (campRespawnTimers[camp.id] ?: 16f) - dt
                if (rem <= 0f) {
                    campRespawnTimers.remove(camp.id)
                    spawnCamp(camp)
                } else campRespawnTimers[camp.id] = rem
            } else campRespawnTimers.remove(camp.id)
        }

        updateElementZones(dt)
        updateEnemies(dt)
        updateProjectiles(dt)
        updateTelegraphs(dt)
        updateSlashes(dt)
        updateParticles(dt)
        updateDamageNumbers(dt)

        val activeBoss = activeEnemies.firstOrNull {
            (it.kind == EnemyKind.BOSS || it.isElite) && hypot(it.x - player.x, it.y - player.y) < 760f
        }
        phase = if (activeBoss != null) GamePhase.BOSS_FIGHT else GamePhase.EXPLORING
        return snapshot()
    }

    /**
     * Cơ chế Ấn & Phản ứng Ngũ Hành:
     * - 2 Ấn khác hệ (hoặc Kim+Kim) -> phản ứng 2 hệ ngay
     * - ULT kích hoạt phản ứng 3 hệ cực mạnh với 3 Ấn (hoặc bộ hệ người chơi trang bị)
     */
    private fun applyElementMark(enemy: EnemyEntity, element: ElementType, isUltimate3Trigger: Boolean) {
        if (isUltimate3Trigger) {
            val trio = linkedSetOf<ElementType>()
            trio.add(element)
            trio.addAll(enemy.marks)
            trio.add(currentProgress.primaryElement)
            currentProgress.slotElements.values.forEach { if (trio.size < 3) trio.add(it) }
            val rx3 = ElementSystem.resolveReaction3(trio)
            enemy.marks.clear()
            triggerReactionEffect(enemy, rx3)
            return
        }

        if (enemy.marks.isEmpty()) {
            enemy.marks.add(element)
            return
        }

        val existing = enemy.marks.first()
        val rx2 = ElementSystem.resolveReaction2(existing, element)
        if (rx2 != null) {
            enemy.marks.clear()
            triggerReactionEffect(enemy, rx2)
        } else {
            if (enemy.marks.size >= 2) enemy.marks.removeAt(0)
            enemy.marks.add(element)
        }
    }

    private fun triggerReactionEffect(enemy: EnemyEntity, rx: ElementalReaction) {
        val dmg = currentStats.attack * rx.damageMult
        enemy.hp = (enemy.hp - dmg).coerceAtLeast(0f)
        enemy.hitFlashTimer = 0.14f
        if (rx.rootSec > 0f) enemy.rootTimer = maxOf(enemy.rootTimer, if (enemy.kind == EnemyKind.BOSS) rx.rootSec * 0.5f else rx.rootSec)
        if (rx.slowSec > 0f) enemy.slowTimer = maxOf(enemy.slowTimer, rx.slowSec)
        if (rx.blindSec > 0f) enemy.blindTimer = maxOf(enemy.blindTimer, rx.blindSec)

        if (rx.knockback > 0f) {
            val kb = if (enemy.kind == EnemyKind.BOSS) rx.knockback * 0.18f else rx.knockback
            val dir = Vec2(enemy.x - player.x, enemy.y - player.y).normalized()
            enemy.x = (enemy.x + dir.x * kb).coerceIn(70f, worldWidth - 70f)
            enemy.y = (enemy.y + dir.y * kb).coerceIn(80f, worldHeight - 70f)
        }

        if (rx.lifeStealPct > 0f) {
            val heal = dmg * rx.lifeStealPct
            player = player.copy(hp = (player.hp + heal).coerceAtMost(player.maxHp))
            spawnDamageNumber(player.x, player.y - 42f, "+${heal.toInt()}", JadeEnergy, false)
        }
        if (rx.name == "Lốc Xoáy") {
            player = player.copy(energy = (player.energy + 18f).coerceAtMost(player.maxEnergy))
        }

        // Spawn elemental ground hazard zone
        if (rx.zoneRadius > 0f && activeElementZones.size < 10) {
            activeElementZones.add(
                ElementZone(
                    id = nextZoneId++,
                    name = rx.name,
                    x = enemy.x,
                    y = enemy.y,
                    radius = rx.zoneRadius,
                    color = rx.color,
                    life = rx.zoneDuration,
                    maxLife = rx.zoneDuration,
                    dotDamage = currentStats.attack * rx.zoneDotMult,
                    slowSec = if (rx.slowSec > 0f) 0.9f else 0f,
                    rootSec = if (rx.rootSec > 0f) 0.5f else 0f
                )
            )
        }

        burstParticles(enemy.x, enemy.y, if (rx.isUltimate3) 34 else 16, rx.color, if (rx.isUltimate3) 310f else 220f)
        shakeIntensity = maxOf(shakeIntensity, if (rx.isUltimate3) 12f else 5.5f)
        spawnDamageNumber(
            enemy.x,
            enemy.y - enemy.radius - 26f,
            if (rx.isUltimate3) "★ ${rx.name.uppercase()}!" else rx.name.uppercase(),
            rx.color,
            true
        )
        if (rx.isUltimate3) {
            showBanner("NGŨ HÀNH HỢP KÍCH: ${rx.name.uppercase()} (${rx.effectSummary})", 2.4f)
        }
    }

    private fun updateElementZones(dt: Float) {
        val iter = activeElementZones.iterator()
        while (iter.hasNext()) {
            val z = iter.next()
            z.life -= dt
            z.tickTimer -= dt
            if (z.tickTimer <= 0f) {
                z.tickTimer = 0.5f
                activeEnemies.forEach { e ->
                    if (e.hp > 0f && hypot(e.x - z.x, e.y - z.y) <= z.radius + e.radius) {
                        e.hp = (e.hp - z.dotDamage).coerceAtLeast(0f)
                        e.hitFlashTimer = 0.06f
                        if (z.slowSec > 0f) e.slowTimer = maxOf(e.slowTimer, z.slowSec)
                        if (z.rootSec > 0f && e.kind != EnemyKind.BOSS) e.rootTimer = maxOf(e.rootTimer, z.rootSec)
                        spawnDamageNumber(e.x + (Random.nextFloat() - 0.5f) * 20f, e.y - e.radius, "${z.dotDamage.toInt()}", z.color, false)
                    }
                }
            }
            if (z.life <= 0f) iter.remove()
        }
    }

    private fun updateEnemies(dt: Float) {
        val iter = activeEnemies.iterator()
        while (iter.hasNext()) {
            val e = iter.next()
            if (e.hp <= 0f) {
                handleEnemyKilled(e)
                iter.remove()
                continue
            }
            e.animTime += dt * 4.5f
            e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)
            e.rootTimer = (e.rootTimer - dt).coerceAtLeast(0f)
            e.slowTimer = (e.slowTimer - dt).coerceAtLeast(0f)
            e.blindTimer = (e.blindTimer - dt).coerceAtLeast(0f)

            val moveMult = when {
                e.rootTimer > 0f -> 0f
                e.slowTimer > 0f -> 0.45f
                else -> 1f
            }

            if (e.kind == EnemyKind.BOSS || e.isElite) {
                bossAI.updateBoss(
                    boss = e, player = player, dt = dt * moveMult.coerceAtLeast(0.2f),
                    worldWidth = worldWidth, worldHeight = worldHeight,
                    onSpawnProjectile = { x, y, vx, vy, r, dmg, life, color ->
                        if (e.blindTimer <= 0f) spawnProjectile(false, x, y, vx, vy, r, dmg, life, color, false, false, 0f, null)
                    },
                    onSpawnTelegraph = { if (e.blindTimer <= 0f) activeTelegraphs.add(it) },
                    onBurstParticles = { x, y, cnt, color, speed -> burstParticles(x, y, cnt, color, speed) },
                    onPhaseChange = { newPhase ->
                        showBanner("${e.name.uppercase()} — PHASE $newPhase!", 2.2f)
                        shakeIntensity = 10f
                    }
                )
            } else {
                if (e.stunTimer > 0f) { e.stunTimer -= dt; continue }
                val dx = player.x - e.x; val dy = player.y - e.y
                val dist = hypot(dx, dy).coerceAtLeast(1f)
                if (dist > 430f) {
                    val hdx = e.homeX - e.x; val hdy = e.homeY - e.y
                    val hDist = hypot(hdx, hdy)
                    if (hDist > 130f) {
                        e.x += (hdx / hDist) * e.moveSpeed * 0.55f * moveMult * dt
                        e.y += (hdy / hDist) * e.moveSpeed * 0.55f * moveMult * dt
                        e.facingX = if (hdx >= 0f) 1f else -1f
                    }
                    continue
                }
                e.facingX = if (dx >= 0f) 1f else -1f
                if (dist > e.radius + player.radius + 14f) {
                    e.x += (dx / dist) * e.moveSpeed * moveMult * dt
                    e.y += (dy / dist) * e.moveSpeed * moveMult * dt
                } else {
                    e.attackCooldown -= dt
                    if (e.attackCooldown <= 0f && e.blindTimer <= 0f) {
                        damagePlayer(e.damage)
                        e.attackCooldown = 1.15f
                    }
                }
                e.x = e.x.coerceIn(70f, worldWidth - 70f)
                e.y = e.y.coerceIn(80f, worldHeight - 70f)
            }
        }
    }

    private fun handleEnemyKilled(e: EnemyEntity) {
        burstParticles(e.x, e.y, if (e.kind == EnemyKind.BOSS) 42 else 14, EmberGold, 250f)
        val mats = mutableMapOf<MaterialType, Int>()
        var banner: String? = null
        val triggerId = e.triggerId
        if (triggerId != null) {
            activeTriggerIds.remove(triggerId)
            val def = GameCatalog.ambushTriggers.find { it.id == triggerId }
            if (def != null) {
                triggerCooldowns[triggerId] = if (def.kind == TriggerKind.BOSS) 55f else 38f
                mats.putAll(def.materialDrops)
                banner = if (def.kind == TriggerKind.BOSS) "ĐÃ HẠ ĐẠI BOSS ${def.name.uppercase()}! (+${def.goldReward} VÀNG)"
                else "ĐÃ HẠ TINH ANH ${def.name.uppercase()}!"
                showBanner(banner, 2.8f)
            }
        } else {
            if (Random.nextFloat() < 0.52f) mats[MaterialType.IRON_SHARD] = 1
            if (e.bossTheme == BossTheme.EMBER_TEMPLE && Random.nextFloat() < 0.25f) mats[MaterialType.EMBER_HEART] = 1
            else if (e.bossTheme == BossTheme.ASTRAL_CITADEL && Random.nextFloat() < 0.22f) mats[MaterialType.ASTRAL_DUST] = 1
            else if (Random.nextFloat() < 0.22f) mats[MaterialType.STORM_CORE] = 1
        }
        spawnDamageNumber(e.x, e.y - 22f, "+${e.xpReward} XP", StormCyan, false)
        onKillReward?.invoke(KillRewardEvent(e.xpReward, e.goldReward, mats, triggerId, banner))
    }

    private fun updateProjectiles(dt: Float) {
        val iter = activeProjectiles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt; p.y += p.vy * dt; p.life -= dt
            var remove = p.life <= 0f || p.x < 10f || p.x > worldWidth - 10f || p.y < 10f || p.y > worldHeight - 10f
            if (!remove) {
                if (p.fromPlayer) {
                    for (enemy in activeEnemies) {
                        if (enemy.hp <= 0f || enemy.id in p.hitIds) continue
                        if (hypot(enemy.x - p.x, enemy.y - p.y) <= enemy.radius + p.radius) {
                            damageEnemy(enemy, p.damage, p.color, 20f, p.stunSec, p.element, false)
                            p.hitIds.add(enemy.id)
                            if (!p.pierce) { remove = true; break }
                        }
                    }
                } else {
                    if (hypot(player.x - p.x, player.y - p.y) <= player.radius + p.radius) {
                        damagePlayer(p.damage); remove = true
                    }
                }
            }
            if (remove) { p.active = false; p.hitIds.clear(); iter.remove(); projectilePool.release(p) }
        }
    }

    private fun updateTelegraphs(dt: Float) {
        val iter = activeTelegraphs.iterator()
        while (iter.hasNext()) {
            val t = iter.next(); t.elapsed += dt
            if (!t.triggered && t.elapsed >= t.duration) {
                t.triggered = true
                shakeIntensity = maxOf(shakeIntensity, 7.5f)
                when (t.shape) {
                    TelegraphShape.CIRCLE -> {
                        burstParticles(t.x, t.y, 18, t.color, 210f)
                        if (hypot(player.x - t.x, player.y - t.y) <= t.radius + player.radius * 0.6f) damagePlayer(t.damage)
                    }
                    TelegraphShape.RING -> {
                        burstParticles(t.x, t.y, 24, t.color, 280f)
                        if (hypot(player.x - t.x, player.y - t.y) in t.innerRadius..t.radius) damagePlayer(t.damage)
                    }
                    TelegraphShape.LINE -> {
                        val d = distPointToSegment(player.x, player.y, t.x, t.y, t.endX, t.endY)
                        burstParticles((t.x + t.endX) / 2f, (t.y + t.endY) / 2f, 16, t.color, 190f)
                        if (d <= t.radius * 0.65f + player.radius * 0.5f) damagePlayer(t.damage)
                    }
                }
            }
            if (t.elapsed >= t.duration + 0.25f) iter.remove()
        }
    }

    private fun applyAreaDamage(
        cx: Float, cy: Float, radius: Float, baseDamage: Float,
        knockback: Float, color: Color, extraLifeSteal: Float,
        element: ElementType, isUltimate3Trigger: Boolean
    ) {
        var totalDealt = 0f
        for (enemy in activeEnemies) {
            if (enemy.hp <= 0f) continue
            if (hypot(enemy.x - cx, enemy.y - cy) <= radius + enemy.radius) {
                totalDealt += damageEnemy(enemy, baseDamage, color, knockback, 0f, element, isUltimate3Trigger)
            }
        }
        val stealPct = extraLifeSteal + currentStats.lifeSteal
        if (totalDealt > 0f && stealPct > 0f) {
            val heal = totalDealt * stealPct
            player = player.copy(hp = (player.hp + heal).coerceAtMost(player.maxHp))
            spawnDamageNumber(player.x, player.y - 36f, "+${heal.toInt()}", JadeEnergy, false)
        }
    }

    private fun damageEnemy(
        enemy: EnemyEntity, baseDamage: Float, color: Color,
        knockback: Float, stunSec: Float, element: ElementType?, isUltimate3Trigger: Boolean
    ): Float {
        val isCrit = Random.nextFloat() < currentStats.critChance
        val finalDmg = baseDamage * (if (isCrit) 1.75f else 1f) * (0.94f + Random.nextFloat() * 0.12f)
        enemy.hp = (enemy.hp - finalDmg).coerceAtLeast(0f)
        enemy.hitFlashTimer = 0.11f
        if (stunSec > 0f) enemy.stunTimer = maxOf(enemy.stunTimer, if (enemy.kind == EnemyKind.BOSS) stunSec * 0.45f else stunSec)

        val kbFactor = if (enemy.kind == EnemyKind.BOSS || enemy.isElite) 0.15f else 1f
        val dir = Vec2(enemy.x - player.x, enemy.y - player.y).normalized()
        enemy.x = (enemy.x + dir.x * knockback * kbFactor).coerceIn(70f, worldWidth - 70f)
        enemy.y = (enemy.y + dir.y * knockback * kbFactor).coerceIn(80f, worldHeight - 70f)

        player = player.copy(comboCount = player.comboCount + 1, comboResetTimer = 3.0f)
        burstParticles(enemy.x, enemy.y, if (isCrit) 10 else 6, if (isCrit) EmberGold else color, 175f)
        spawnDamageNumber(
            enemy.x + (Random.nextFloat() - 0.5f) * 26f,
            enemy.y - enemy.radius - 10f,
            if (isCrit) "${finalDmg.toInt()}!" else "${finalDmg.toInt()}",
            if (isCrit) EmberGold else Color.White,
            isCrit
        )

        if (element != null && enemy.hp > 0f) {
            applyElementMark(enemy, element, isUltimate3Trigger)
        }
        return finalDmg
    }

    private fun damagePlayer(rawDamage: Float) {
        if (player.invulnTimer > 0f || phase == GamePhase.DEFEAT) return
        val mitigated = (rawDamage * (100f / (100f + currentStats.defense))).coerceAtLeast(4f)
        var remaining = mitigated; var shield = player.shield
        if (shield > 0f) { val abs = minOf(shield, remaining); shield -= abs; remaining -= abs }
        val newHp = (player.hp - remaining).coerceAtLeast(0f)
        player = player.copy(hp = newHp, shield = shield, hitFlashTimer = 0.22f, invulnTimer = 0.42f)
        shakeIntensity = maxOf(shakeIntensity, 8f)
        burstParticles(player.x, player.y, 10, CrimsonHp, 190f)
        spawnDamageNumber(player.x, player.y - 36f, "-${mitigated.toInt()}", CrimsonHp, false)
        if (newHp <= 0f) { phase = GamePhase.DEFEAT; showBanner("BẠN ĐÃ NGÃ GỤC", 3f) }
    }

    private fun spawnProjectile(
        fromPlayer: Boolean, x: Float, y: Float, vx: Float, vy: Float,
        radius: Float, damage: Float, life: Float, color: Color,
        pierce: Boolean, isCrescent: Boolean, stunSec: Float, element: ElementType?
    ) {
        val p = projectilePool.obtain()
        p.active = true; p.fromPlayer = fromPlayer
        p.x = x; p.y = y; p.vx = vx; p.vy = vy
        p.radius = radius; p.damage = damage; p.life = life
        p.color = color; p.pierce = pierce; p.hitIds.clear()
        p.isCrescent = isCrescent; p.stunSec = stunSec; p.element = element
        activeProjectiles.add(p)
    }

    private fun burstParticles(x: Float, y: Float, count: Int, color: Color, speed: Float) {
        if (activeParticles.size > 160) return
        repeat(count) {
            val pt = particlePool.obtain()
            val a = Random.nextFloat() * (Math.PI * 2f).toFloat()
            val sp = (0.35f + Random.nextFloat() * 0.65f) * speed
            pt.active = true; pt.x = x; pt.y = y; pt.vx = cos(a) * sp; pt.vy = sin(a) * sp
            pt.size = 4f + Random.nextFloat() * 5f; pt.maxLife = 0.25f + Random.nextFloat() * 0.3f
            pt.life = pt.maxLife; pt.color = color; activeParticles.add(pt)
        }
    }

    private fun spawnDamageNumber(x: Float, y: Float, text: String, color: Color, isCrit: Boolean) {
        if (activeDamageNumbers.size > 44) return
        val dn = damagePool.obtain()
        dn.active = true; dn.x = x; dn.y = y; dn.vy = if (isCrit) -85f else -58f
        dn.text = text; dn.color = color; dn.isCrit = isCrit; dn.maxLife = 0.85f; dn.life = dn.maxLife
        activeDamageNumbers.add(dn)
    }

    private fun updateSlashes(dt: Float) {
        val iter = activeSlashes.iterator()
        while (iter.hasNext()) { val s = iter.next(); s.life -= dt; if (s.life <= 0f) iter.remove() }
    }

    private fun updateParticles(dt: Float) {
        val iter = activeParticles.iterator()
        while (iter.hasNext()) {
            val pt = iter.next(); pt.x += pt.vx * dt; pt.y += pt.vy * dt
            pt.vx *= 0.92f; pt.vy *= 0.92f; pt.life -= dt
            if (pt.life <= 0f) { pt.active = false; iter.remove(); particlePool.release(pt) }
        }
    }

    private fun updateDamageNumbers(dt: Float) {
        val iter = activeDamageNumbers.iterator()
        while (iter.hasNext()) {
            val dn = iter.next(); dn.y += dn.vy * dt; dn.vy *= 0.93f; dn.life -= dt
            if (dn.life <= 0f) { dn.active = false; iter.remove(); damagePool.release(dn) }
        }
    }

    private fun distPointToSegment(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1; val dy = y2 - y1; val lenSq = dx * dx + dy * dy
        if (lenSq < 0.001f) return hypot(px - x1, py - y1)
        val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
        return hypot(px - (x1 + t * dx), py - (y1 + t * dy))
    }

    fun snapshot(): WorldRenderSnapshot {
        val region = GameCatalog.getRegionAt(player.x, player.y)
        val focusedBoss = activeEnemies
            .filter { (it.kind == EnemyKind.BOSS || it.isElite) && hypot(it.x - player.x, it.y - player.y) < 760f }
            .minByOrNull { hypot(it.x - player.x, it.y - player.y) }
            ?.let { boss -> boss.copy(marks = boss.marks.toMutableList()) }

        val triggerStates = GameCatalog.ambushTriggers.map { def ->
            TriggerRuntimeState(def, def.id in activeTriggerIds, triggerCooldowns[def.id] ?: 0f)
        }
        return WorldRenderSnapshot(
            worldWidth = worldWidth, worldHeight = worldHeight,
            cameraX = cameraX, cameraY = cameraY,
            regionName = region.name, regionSubtitle = region.subtitle, theme = region.theme,
            phase = phase, alertBannerText = alertBannerText, elapsedSec = elapsedSec,
            shakeIntensity = shakeIntensity, player = player,
            playerLevel = currentProgress.level, playerXp = currentProgress.xp,
            playerXpToNext = currentProgress.xpToNextLevel, playerGold = currentProgress.gold,
            primaryElement = currentProgress.primaryElement, slotElements = currentProgress.slotElements,
            enemies = activeEnemies.map { it.copy(marks = it.marks.toMutableList()) },
            focusedBoss = focusedBoss,
            savePoints = GameCatalog.savePoints, unlockedSavePoints = unlockedSavePoints.toSet(),
            activeSavePointId = activeSavePointId, nearbySavePoint = findNearbySavePoint(),
            triggers = triggerStates,
            elementZones = activeElementZones.map { it.copy() },
            projectiles = activeProjectiles.toList(), telegraphs = activeTelegraphs.map { it.copy() },
            slashes = activeSlashes.map { it.copy() }, particles = activeParticles.toList(),
            damageNumbers = activeDamageNumbers.toList(), afterimages = activeAfterimages.map { it.copy() },
            skillCooldowns = skillSystem.cooldowns.toMap(), skillMaxCooldowns = skillSystem.maxCooldowns.toMap(),
            activeSkillNames = skillSystem.activeSkillNames.toMap(), renderTick = renderTick
        )
    }
}
