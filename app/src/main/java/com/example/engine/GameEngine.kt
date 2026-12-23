package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.data.StageData
import com.example.manager.SkillTreeManager
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Engine cốt lõi của Your Adventure:
 * quản lý vòng lặp frame, wave (quái thường -> mini-boss -> boss lớn), va chạm,
 * Object Pooling cho đạn/particle/damage number và xuất WorldRenderSnapshot.
 */
class GameEngine {

    private val worldWidth = 1280f
    private val worldHeight = 720f

    private val playerController = PlayerController()
    private val skillSystem = SkillSystem()
    private val bossAI = BossAI()

    private val projectilePool = ObjectPool(120) { ProjectileEntity() }
    private val particlePool = ObjectPool(160) { ParticleEntity() }
    private val damagePool = ObjectPool(40) { DamageNumber() }

    private val activeProjectiles = mutableListOf<ProjectileEntity>()
    private val activeParticles = mutableListOf<ParticleEntity>()
    private val activeDamageNumbers = mutableListOf<DamageNumber>()
    private val activeEnemies = mutableListOf<EnemyEntity>()
    private val activeTelegraphs = mutableListOf<TelegraphZone>()
    private val activeSlashes = mutableListOf<SlashArc>()
    private val activeAfterimages = mutableListOf<GhostAfterimage>()

    private var currentStage: StageData = GameCatalog.stages.first()
    private var currentProgress: PlayerProgress = PlayerProgress()
    private var currentStats: PlayerStats = SkillTreeManager.computeTotalStats(currentProgress)

    private var player = PlayerState()
    private var phase: GamePhase = GamePhase.WAVE_MINIONS
    private var waveBannerText: String = ""
    private var bannerTimer: Float = 0f
    private var waveNumber: Int = 1
    private var elapsedSec: Float = 0f
    private var bossIntroTimer: Float = 0f
    private var shakeIntensity: Float = 0f
    private var basicAttackCd: Float = 0f
    private var nextEnemyId: Int = 1
    private var renderTick: Long = 0L
    private var afterimageTimer: Float = 0f
    private var rewardSummary: BattleRewardSummary? = null

    @Volatile
    var moveInput: Vec2 = Vec2()

    @Volatile
    var manualAimInput: Vec2? = null

    var onBattleVictory: ((BattleRewardSummary) -> Unit)? = null

    fun startStage(stage: StageData, progress: PlayerProgress) {
        currentStage = stage
        currentProgress = progress
        currentStats = SkillTreeManager.computeTotalStats(progress)

        clearPools()
        activeEnemies.clear()
        activeTelegraphs.clear()
        activeSlashes.clear()
        activeAfterimages.clear()

        skillSystem.resetCooldowns()
        skillSystem.syncFromProgress(progress, currentStats)

        player = PlayerState(
            x = 260f,
            y = worldHeight * 0.54f,
            hp = currentStats.maxHp,
            maxHp = currentStats.maxHp,
            energy = currentStats.maxEnergy,
            maxEnergy = currentStats.maxEnergy
        )

        phase = GamePhase.WAVE_MINIONS
        waveNumber = 1
        elapsedSec = 0f
        bossIntroTimer = 0f
        shakeIntensity = 0f
        basicAttackCd = 0f
        rewardSummary = null
        showBanner("ĐỢT 1 — QUÁI BÓNG ĐÊM", 2.2f)
        spawnMinionWave()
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
        waveBannerText = text
        bannerTimer = duration
    }

    private fun spawnMinionWave() {
        val scale = 1f + (currentStage.id - 1) * 0.45f
        val positions = listOf(
            Vec2(920f, 240f),
            Vec2(980f, 380f),
            Vec2(900f, 520f),
            Vec2(1040f, 290f)
        )
        positions.forEachIndexed { idx, pos ->
            val isRonin = idx % 2 == 1
            activeEnemies.add(
                EnemyEntity(
                    id = nextEnemyId++,
                    kind = if (isRonin) EnemyKind.RONIN else EnemyKind.IMP,
                    name = if (isRonin) "Đao Khách Tro" else "Bóng Đêm",
                    x = pos.x,
                    y = pos.y,
                    radius = if (isRonin) 26f else 21f,
                    hp = (if (isRonin) 210f else 145f) * scale,
                    maxHp = (if (isRonin) 210f else 145f) * scale,
                    damage = (if (isRonin) 18f else 13f) * scale,
                    moveSpeed = if (isRonin) 128f else 148f,
                    attackCooldown = 0.8f + idx * 0.25f
                )
            )
        }
    }

    private fun spawnMiniBossWave() {
        val scale = 1f + (currentStage.id - 1) * 0.45f
        activeEnemies.add(
            EnemyEntity(
                id = nextEnemyId++,
                kind = EnemyKind.VANGUARD,
                name = "Thiết Giáp Tiên Phong",
                x = 960f,
                y = worldHeight * 0.52f,
                radius = 35f,
                hp = 720f * scale,
                maxHp = 720f * scale,
                hpBars = 2,
                damage = 25f * scale,
                moveSpeed = 112f,
                attackCooldown = 1.1f
            )
        )
        activeEnemies.add(
            EnemyEntity(
                id = nextEnemyId++,
                kind = EnemyKind.IMP,
                name = "Bóng Đêm",
                x = 1040f,
                y = 250f,
                radius = 21f,
                hp = 160f * scale,
                maxHp = 160f * scale,
                damage = 14f * scale,
                moveSpeed = 148f
            )
        )
        activeEnemies.add(
            EnemyEntity(
                id = nextEnemyId++,
                kind = EnemyKind.IMP,
                name = "Bóng Đêm",
                x = 1040f,
                y = 510f,
                radius = 21f,
                hp = 160f * scale,
                maxHp = 160f * scale,
                damage = 14f * scale,
                moveSpeed = 148f
            )
        )
    }

    private fun spawnBoss() {
        val b = currentStage.boss
        activeEnemies.add(
            EnemyEntity(
                id = nextEnemyId++,
                kind = EnemyKind.BOSS,
                bossTheme = currentStage.theme,
                name = b.name,
                x = 960f,
                y = worldHeight * 0.52f,
                radius = b.radius,
                hp = b.maxHp,
                maxHp = b.maxHp,
                hpBars = b.hpBars,
                damage = b.damage,
                moveSpeed = b.moveSpeed,
                attackCooldown = 1.0f,
                phase = 1
            )
        )
        burstParticles(960f, worldHeight * 0.52f, 28, b.auraColor, 260f)
        shakeIntensity = 9f
    }

    fun triggerBasicAttack() {
        if (phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT || basicAttackCd > 0f) return
        basicAttackCd = 0.28f
        val aim = resolveAimDirection()
        val angle = atan2(aim.y, aim.x)
        player = player.copy(facingX = aim.x, facingY = aim.y, attackTimer = 0.22f)

        // Vết chém pixel trước mặt
        activeSlashes.add(
            SlashArc(
                x = player.x + aim.x * 26f,
                y = player.y + aim.y * 26f,
                angleRad = angle,
                radius = 92f,
                color = StormCyan,
                life = 0.20f,
                maxLife = 0.20f
            )
        )

        // Đánh cận chiến hình quạt + bắn 1 kiếm khí tầm ngắn
        applyAreaDamage(
            cx = player.x + aim.x * 50f,
            cy = player.y + aim.y * 50f,
            radius = 98f,
            baseDamage = currentStats.attack,
            knockback = 42f,
            color = StormCyan,
            extraLifeSteal = 0f
        )
        spawnProjectile(
            fromPlayer = true,
            x = player.x + aim.x * 26f,
            y = player.y + aim.y * 26f,
            vx = aim.x * 520f,
            vy = aim.y * 520f,
            radius = 12f,
            damage = currentStats.attack * 0.55f,
            life = 0.42f,
            color = StormCyan,
            pierce = false,
            isCrescent = false,
            stunSec = 0f
        )
        // Hồi nhẹ năng lượng mỗi đòn đánh thường
        player = player.copy(energy = (player.energy + 5f).coerceAtMost(player.maxEnergy))
    }

    fun triggerDash() {
        if (phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT) return
        val dashed = playerController.startDash(player, moveInput) ?: return
        player = dashed
        burstParticles(player.x, player.y, 10, StormCyan, 160f)
    }

    fun triggerSkill(slot: Int) {
        if (phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT) return
        val aim = resolveAimDirection()
        val updated = skillSystem.tryCastSkill(
            slot = slot,
            progress = currentProgress,
            stats = currentStats,
            player = player,
            aimDir = aim,
            spawnProjectile = { x, y, vx, vy, r, dmg, life, color, pierce, crescent, stun ->
                spawnProjectile(true, x, y, vx, vy, r, dmg, life, color, pierce, crescent, stun)
            },
            spawnSlash = { x, y, angle, r, color ->
                activeSlashes.add(SlashArc(x, y, angle, r, color, 0.28f, 0.28f))
            },
            onAreaDamage = { cx, cy, r, dmg, kb, color, heal ->
                applyAreaDamage(cx, cy, r, dmg, kb, color, heal)
            },
            onBurstParticles = { x, y, count, color, speed ->
                burstParticles(x, y, count, color, speed)
            },
            onScreenShake = { shakeIntensity = maxOf(shakeIntensity, it) }
        )
        if (updated != null) {
            player = updated
        }
    }

    private fun resolveAimDirection(): Vec2 {
        val manual = manualAimInput
        if (manual != null && manual.length() > 0.15f) {
            return manual.normalized()
        }
        val nearest = playerController.findNearestEnemy(player, activeEnemies)
        if (nearest != null) {
            return Vec2(nearest.x - player.x, nearest.y - player.y).normalized()
        }
        return Vec2(player.facingX, player.facingY).normalized()
    }

    fun step(dtRaw: Float): WorldRenderSnapshot {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        renderTick++

        if (phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT) {
            updateParticles(dt)
            updateDamageNumbers(dt)
            shakeIntensity = (shakeIntensity - dt * 25f).coerceAtLeast(0f)
            return snapshot()
        }

        elapsedSec += dt
        basicAttackCd = (basicAttackCd - dt).coerceAtLeast(0f)
        shakeIntensity = (shakeIntensity - dt * 28f).coerceAtLeast(0f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) waveBannerText = ""
        }

        skillSystem.tick(dt)

        // Energy regen
        player = player.copy(
            energy = (player.energy + currentStats.energyRegen * dt).coerceAtMost(player.maxEnergy)
        )

        // Move player
        player = playerController.updateMovement(
            player = player,
            moveInput = moveInput,
            moveSpeed = currentStats.moveSpeed,
            dt = dt,
            worldWidth = worldWidth,
            worldHeight = worldHeight
        )

        // Ghost afterimages when dashing
        if (player.dashTimer > 0f) {
            afterimageTimer -= dt
            if (afterimageTimer <= 0f) {
                afterimageTimer = 0.045f
                activeAfterimages.add(GhostAfterimage(player.x, player.y, player.facingX, 0.65f))
            }
        }
        val afterIter = activeAfterimages.iterator()
        while (afterIter.hasNext()) {
            val g = afterIter.next()
            g.alpha -= dt * 2.6f
            if (g.alpha <= 0f) afterIter.remove()
        }

        // Boss intro sequence
        if (phase == GamePhase.BOSS_INTRO) {
            bossIntroTimer -= dt
            if (bossIntroTimer <= 0f) {
                phase = GamePhase.BOSS_FIGHT
                spawnBoss()
                showBanner("BOSS: ${currentStage.boss.name.uppercase()}", 2.5f)
            }
        }

        // Update enemies & Boss AI
        updateEnemies(dt)
        updateProjectiles(dt)
        updateTelegraphs(dt)
        updateSlashes(dt)
        updateParticles(dt)
        updateDamageNumbers(dt)

        // Wave progression check
        if (activeEnemies.isEmpty()) {
            when (phase) {
                GamePhase.WAVE_MINIONS -> {
                    phase = GamePhase.WAVE_MINIBOSS
                    waveNumber = 2
                    showBanner("ĐỢT 2 — TIỂU BOSS XUẤT HIỆN!", 2.4f)
                    spawnMiniBossWave()
                }
                GamePhase.WAVE_MINIBOSS -> {
                    phase = GamePhase.BOSS_INTRO
                    waveNumber = 3
                    bossIntroTimer = 1.6f
                    showBanner("CẢNH BÁO! BOSS SẮP ĐẾN!", 1.8f)
                    shakeIntensity = 6f
                }
                GamePhase.BOSS_FIGHT -> {
                    completeVictory()
                }
                else -> {}
            }
        }

        return snapshot()
    }

    private fun updateEnemies(dt: Float) {
        val iter = activeEnemies.iterator()
        while (iter.hasNext()) {
            val e = iter.next()
            if (e.hp <= 0f) {
                burstParticles(e.x, e.y, if (e.kind == EnemyKind.BOSS) 42 else 14, EmberGold, 250f)
                iter.remove()
                continue
            }
            e.animTime += dt * 4.5f
            e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)

            if (e.kind == EnemyKind.BOSS) {
                bossAI.updateBoss(
                    boss = e,
                    player = player,
                    dt = dt,
                    worldWidth = worldWidth,
                    worldHeight = worldHeight,
                    onSpawnProjectile = { x, y, vx, vy, r, dmg, life, color ->
                        spawnProjectile(false, x, y, vx, vy, r, dmg, life, color, false, false, 0f)
                    },
                    onSpawnTelegraph = { activeTelegraphs.add(it) },
                    onBurstParticles = { x, y, cnt, color, speed -> burstParticles(x, y, cnt, color, speed) },
                    onPhaseChange = { newPhase ->
                        showBanner("${e.name.uppercase()} — PHASE $newPhase!", 2.2f)
                        shakeIntensity = 11f
                    }
                )
            } else {
                if (e.stunTimer > 0f) {
                    e.stunTimer -= dt
                    continue
                }
                val dx = player.x - e.x
                val dy = player.y - e.y
                val dist = hypot(dx, dy).coerceAtLeast(1f)
                e.facingX = if (dx >= 0f) 1f else -1f

                if (dist > e.radius + player.radius + 14f) {
                    e.x += (dx / dist) * e.moveSpeed * dt
                    e.y += (dy / dist) * e.moveSpeed * dt
                } else {
                    e.attackCooldown -= dt
                    if (e.attackCooldown <= 0f) {
                        damagePlayer(e.damage)
                        e.attackCooldown = if (e.kind == EnemyKind.VANGUARD) 1.35f else 1.15f
                    }
                }

                // Mini-boss shoots radial bolts occasionally
                if (e.kind == EnemyKind.VANGUARD) {
                    e.attackCooldown -= dt * 0.45f
                    if (dist > 140f && e.attackCooldown <= 0f) {
                        val a = atan2(dy, dx)
                        for (off in listOf(-0.2f, 0f, 0.2f)) {
                            spawnProjectile(
                                false, e.x, e.y,
                                cos(a + off) * 280f, sin(a + off) * 280f,
                                12f, e.damage * 0.72f, 2.5f, EmberGold, false, false, 0f
                            )
                        }
                        e.attackCooldown = 2.6f
                    }
                }
                e.x = e.x.coerceIn(100f, worldWidth - 100f)
                e.y = e.y.coerceIn(115f, worldHeight - 95f)
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val iter = activeProjectiles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt

            var remove = p.life <= 0f || p.x < 20f || p.x > worldWidth - 20f || p.y < 20f || p.y > worldHeight - 20f
            if (!remove) {
                if (p.fromPlayer) {
                    for (enemy in activeEnemies) {
                        if (enemy.hp <= 0f || enemy.id in p.hitIds) continue
                        if (hypot(enemy.x - p.x, enemy.y - p.y) <= enemy.radius + p.radius) {
                            damageEnemy(enemy, p.damage, p.color, knockback = 20f, stunSec = p.stunSec)
                            p.hitIds.add(enemy.id)
                            if (!p.pierce) {
                                remove = true
                                break
                            }
                        }
                    }
                } else {
                    if (hypot(player.x - p.x, player.y - p.y) <= player.radius + p.radius) {
                        damagePlayer(p.damage)
                        remove = true
                    }
                }
            }

            if (remove) {
                p.active = false
                p.hitIds.clear()
                iter.remove()
                projectilePool.release(p)
            }
        }
    }

    private fun updateTelegraphs(dt: Float) {
        val iter = activeTelegraphs.iterator()
        while (iter.hasNext()) {
            val t = iter.next()
            t.elapsed += dt
            if (!t.triggered && t.elapsed >= t.duration) {
                t.triggered = true
                shakeIntensity = maxOf(shakeIntensity, 7.5f)
                when (t.shape) {
                    TelegraphShape.CIRCLE -> {
                        burstParticles(t.x, t.y, 18, t.color, 210f)
                        if (hypot(player.x - t.x, player.y - t.y) <= t.radius + player.radius * 0.6f) {
                            damagePlayer(t.damage)
                        }
                    }
                    TelegraphShape.RING -> {
                        burstParticles(t.x, t.y, 24, t.color, 280f)
                        val d = hypot(player.x - t.x, player.y - t.y)
                        if (d in t.innerRadius..t.radius) {
                            damagePlayer(t.damage)
                        }
                    }
                    TelegraphShape.LINE -> {
                        val d = distPointToSegment(player.x, player.y, t.x, t.y, t.endX, t.endY)
                        val midX = (t.x + t.endX) / 2f
                        val midY = (t.y + t.endY) / 2f
                        burstParticles(midX, midY, 16, t.color, 190f)
                        if (d <= t.radius * 0.65f + player.radius * 0.5f) {
                            damagePlayer(t.damage)
                        }
                    }
                }
            }
            if (t.elapsed >= t.duration + 0.25f) {
                iter.remove()
            }
        }
    }

    private fun applyAreaDamage(
        cx: Float,
        cy: Float,
        radius: Float,
        baseDamage: Float,
        knockback: Float,
        color: Color,
        extraLifeSteal: Float
    ) {
        var totalDealt = 0f
        for (enemy in activeEnemies) {
            if (enemy.hp <= 0f) continue
            val d = hypot(enemy.x - cx, enemy.y - cy)
            if (d <= radius + enemy.radius) {
                val dealt = damageEnemy(enemy, baseDamage, color, knockback, 0f)
                totalDealt += dealt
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
        enemy: EnemyEntity,
        baseDamage: Float,
        color: Color,
        knockback: Float,
        stunSec: Float
    ): Float {
        val isCrit = Random.nextFloat() < currentStats.critChance
        val finalDmg = (baseDamage * (if (isCrit) 1.75f else 1f) * (0.94f + Random.nextFloat() * 0.12f))
        enemy.hp = (enemy.hp - finalDmg).coerceAtLeast(0f)
        enemy.hitFlashTimer = 0.11f
        if (stunSec > 0f) {
            enemy.stunTimer = maxOf(enemy.stunTimer, if (enemy.kind == EnemyKind.BOSS) stunSec * 0.5f else stunSec)
        }
        // Push back (less on bosses)
        val kbFactor = if (enemy.kind == EnemyKind.BOSS) 0.15f else 1f
        val dir = Vec2(enemy.x - player.x, enemy.y - player.y).normalized()
        enemy.x = (enemy.x + dir.x * knockback * kbFactor).coerceIn(100f, worldWidth - 100f)
        enemy.y = (enemy.y + dir.y * knockback * kbFactor).coerceIn(115f, worldHeight - 95f)

        player = player.copy(comboCount = player.comboCount + 1, comboResetTimer = 3.0f)
        burstParticles(enemy.x, enemy.y, if (isCrit) 10 else 6, if (isCrit) EmberGold else color, 175f)
        spawnDamageNumber(
            enemy.x + (Random.nextFloat() - 0.5f) * 28f,
            enemy.y - enemy.radius - 10f,
            if (isCrit) "${finalDmg.toInt()}!" else "${finalDmg.toInt()}",
            if (isCrit) EmberGold else Color.White,
            isCrit
        )
        return finalDmg
    }

    private fun damagePlayer(rawDamage: Float) {
        if (player.invulnTimer > 0f || phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT) return
        val mitigated = (rawDamage * (100f / (100f + currentStats.defense))).coerceAtLeast(4f)
        var remaining = mitigated
        var shield = player.shield
        if (shield > 0f) {
            val absorbed = minOf(shield, remaining)
            shield -= absorbed
            remaining -= absorbed
        }
        val newHp = (player.hp - remaining).coerceAtLeast(0f)
        player = player.copy(
            hp = newHp,
            shield = shield,
            hitFlashTimer = 0.22f,
            invulnTimer = 0.42f
        )
        shakeIntensity = maxOf(shakeIntensity, 8f)
        burstParticles(player.x, player.y, 10, CrimsonHp, 190f)
        spawnDamageNumber(player.x, player.y - 36f, "-${mitigated.toInt()}", CrimsonHp, false)

        if (newHp <= 0f) {
            phase = GamePhase.DEFEAT
            showBanner("THẤT BẠI", 3f)
        }
    }

    private fun completeVictory() {
        phase = GamePhase.VICTORY
        val stage = currentStage
        val totalXp = currentProgress.xp + stage.xpReward
        var newLevel = currentProgress.level
        var remainingXp = totalXp
        var leveledUp = false
        while (remainingXp >= (100 + (newLevel - 1) * 75)) {
            remainingXp -= (100 + (newLevel - 1) * 75)
            newLevel++
            leveledUp = true
        }
        val summary = BattleRewardSummary(
            stageId = stage.id,
            elapsedSec = elapsedSec.toInt().coerceAtLeast(1),
            goldEarned = stage.goldReward,
            xpEarned = stage.xpReward,
            leveledUp = leveledUp,
            newLevel = newLevel,
            materialsEarned = stage.materialDrops
        )
        rewardSummary = summary
        showBanner("CHIẾN THẮNG!", 3.5f)
        burstParticles(player.x, player.y, 40, EmberGold, 300f)
        onBattleVictory?.invoke(summary)
    }

    private fun spawnProjectile(
        fromPlayer: Boolean,
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        radius: Float,
        damage: Float,
        life: Float,
        color: Color,
        pierce: Boolean,
        isCrescent: Boolean,
        stunSec: Float
    ) {
        val p = projectilePool.obtain()
        p.active = true
        p.fromPlayer = fromPlayer
        p.x = x
        p.y = y
        p.vx = vx
        p.vy = vy
        p.radius = radius
        p.damage = damage
        p.life = life
        p.color = color
        p.pierce = pierce
        p.hitIds.clear()
        p.isCrescent = isCrescent
        p.stunSec = stunSec
        activeProjectiles.add(p)
    }

    private fun burstParticles(x: Float, y: Float, count: Int, color: Color, speed: Float) {
        if (activeParticles.size > 140) return
        repeat(count) {
            val pt = particlePool.obtain()
            val a = Random.nextFloat() * (Math.PI * 2f).toFloat()
            val sp = (0.35f + Random.nextFloat() * 0.65f) * speed
            pt.active = true
            pt.x = x
            pt.y = y
            pt.vx = cos(a) * sp
            pt.vy = sin(a) * sp
            pt.size = 4f + Random.nextFloat() * 5f
            pt.maxLife = 0.25f + Random.nextFloat() * 0.3f
            pt.life = pt.maxLife
            pt.color = color
            activeParticles.add(pt)
        }
    }

    private fun spawnDamageNumber(x: Float, y: Float, text: String, color: Color, isCrit: Boolean) {
        if (activeDamageNumbers.size > 32) return
        val dn = damagePool.obtain()
        dn.active = true
        dn.x = x
        dn.y = y
        dn.vy = if (isCrit) -85f else -58f
        dn.text = text
        dn.color = color
        dn.isCrit = isCrit
        dn.maxLife = 0.72f
        dn.life = dn.maxLife
        activeDamageNumbers.add(dn)
    }

    private fun updateSlashes(dt: Float) {
        val iter = activeSlashes.iterator()
        while (iter.hasNext()) {
            val s = iter.next()
            s.life -= dt
            if (s.life <= 0f) iter.remove()
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = activeParticles.iterator()
        while (iter.hasNext()) {
            val pt = iter.next()
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.vx *= 0.92f
            pt.vy *= 0.92f
            pt.life -= dt
            if (pt.life <= 0f) {
                pt.active = false
                iter.remove()
                particlePool.release(pt)
            }
        }
    }

    private fun updateDamageNumbers(dt: Float) {
        val iter = activeDamageNumbers.iterator()
        while (iter.hasNext()) {
            val dn = iter.next()
            dn.y += dn.vy * dt
            dn.vy *= 0.93f
            dn.life -= dt
            if (dn.life <= 0f) {
                dn.active = false
                iter.remove()
                damagePool.release(dn)
            }
        }
    }

    private fun distPointToSegment(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val lenSq = dx * dx + dy * dy
        if (lenSq < 0.001f) return hypot(px - x1, py - y1)
        val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
        val projX = x1 + t * dx
        val projY = y1 + t * dy
        return hypot(px - projX, py - projY)
    }

    fun snapshot(): WorldRenderSnapshot = WorldRenderSnapshot(
        worldWidth = worldWidth,
        worldHeight = worldHeight,
        stageId = currentStage.id,
        theme = currentStage.theme,
        phase = phase,
        waveBannerText = waveBannerText,
        waveNumber = waveNumber,
        elapsedSec = elapsedSec,
        shakeIntensity = shakeIntensity,
        player = player,
        enemies = activeEnemies.map { it.copy() },
        projectiles = activeProjectiles.toList(),
        telegraphs = activeTelegraphs.map { it.copy() },
        slashes = activeSlashes.map { it.copy() },
        particles = activeParticles.toList(),
        damageNumbers = activeDamageNumbers.toList(),
        afterimages = activeAfterimages.map { it.copy() },
        skillCooldowns = skillSystem.cooldowns.toMap(),
        skillMaxCooldowns = skillSystem.maxCooldowns.toMap(),
        activeSkillNames = skillSystem.activeSkillNames.toMap(),
        reward = rewardSummary,
        renderTick = renderTick
    )
}
