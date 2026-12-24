package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.ElementType
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.manager.SkillTreeManager
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hệ thống kỹ năng chủ động độc lập (bỏ S1/S2/S3/ULT):
 * Mỗi kỹ năng có hiệu ứng hình ảnh & cơ chế riêng biệt (Phun Lửa, Phun Nước, Phong Nhận,
 * Đằng Trói, Thạch Bộc, Phân Thân Ảnh, Huyết Nguyệt, Khiên Ngọc, Lôi Ảnh, Vạn Kiếm).
 */
class SkillSystem {

    val cooldowns = mutableMapOf(0 to 0f, 1 to 0f, 2 to 0f, 3 to 0f)
    val maxCooldowns = mutableMapOf(0 to 4f, 1 to 4f, 2 to 4f, 3 to 4f)
    val activeSkillNames = mutableMapOf<Int, String>()

    fun syncFromProgress(progress: PlayerProgress, stats: PlayerStats) {
        val cdrMult = (1f - stats.cooldownReduction).coerceIn(0.5f, 1f)
        for (slot in 0..3) {
            val skillId = progress.equippedSkills[slot]
            val node = skillId?.let { GameCatalog.getSkillById(it) }
            maxCooldowns[slot] = (node?.cooldownSec ?: 4f) * cdrMult
            activeSkillNames[slot] = node?.shortLabel?.ifBlank { node.name } ?: ""
            cooldowns.putIfAbsent(slot, 0f)
        }
    }

    fun resetCooldowns() {
        for (slot in 0..3) cooldowns[slot] = 0f
    }

    fun setCooldown(slot: Int, seconds: Float) {
        if (slot in 0..3) {
            val s = seconds.coerceAtLeast(0.4f)
            cooldowns[slot] = s
            maxCooldowns[slot] = s
        }
    }

    fun tick(dt: Float) {
        for (slot in 0..3) {
            cooldowns[slot] = ((cooldowns[slot] ?: 0f) - dt).coerceAtLeast(0f)
        }
    }

    fun tryCastSkill(
        slot: Int,
        progress: PlayerProgress,
        stats: PlayerStats,
        player: PlayerState,
        aimDir: Vec2,
        spawnProjectile: (
            x: Float, y: Float, vx: Float, vy: Float, radius: Float,
            damage: Float, life: Float, color: Color,
            pierce: Boolean, isCrescent: Boolean, stunSec: Float,
            knockback: Float, slowSec: Float, blindSec: Float,
            element: ElementType?
        ) -> Unit,
        spawnSlash: (x: Float, y: Float, angleRad: Float, radius: Float, color: Color) -> Unit,
        onAreaDamage: (
            cx: Float, cy: Float, radius: Float, damage: Float,
            knockback: Float, color: Color, healFactor: Float,
            element: ElementType?, rootSec: Float, slowSec: Float, blindSec: Float
        ) -> Unit,
        onSpawnZone: (
            name: String, x: Float, y: Float, radius: Float, color: Color,
            life: Float, dotDamage: Float, slowSec: Float, rootSec: Float,
            elements: Set<ElementType>
        ) -> Unit,
        onSpawnTornado: (
            x: Float, y: Float, vx: Float, vy: Float,
            radius: Float, pullRadius: Float, tickDamage: Float, duration: Float
        ) -> Unit,
        onSpawnClones: (count: Int, durationSec: Float, damagePerHit: Float) -> Unit,
        onBurstParticles: (x: Float, y: Float, count: Int, color: Color, speed: Float) -> Unit,
        onScreenShake: (Float) -> Unit
    ): PlayerState? {
        if (slot < 0 || slot >= progress.unlockedSkillSlots) return null
        if ((cooldowns[slot] ?: 0f) > 0f) return null
        val skillId = progress.equippedSkills[slot] ?: return null
        val node = GameCatalog.getSkillById(skillId) ?: return null
        if (player.energy < node.energyCost) return null

        val skillLvl = (progress.skillLevels[skillId] ?: 1).coerceAtLeast(1)
        val cdrMult = (1f - stats.cooldownReduction).coerceIn(0.5f, 1f)
        val power = SkillTreeManager.getSkillPower(progress, skillId)
        val dir = aimDir.normalized()
        val baseAngle = atan2(dir.y, dir.x)

        cooldowns[slot] = node.cooldownSec * cdrMult
        maxCooldowns[slot] = node.cooldownSec * cdrMult

        var updatedPlayer = player.copy(
            energy = (player.energy - node.energyCost).coerceAtLeast(0f),
            facingX = dir.x,
            facingY = dir.y,
            attackTimer = 0.28f
        )

        when (skillId) {
            "elem_hoa" -> {
                // PHUN LỬA — stream of 6 fiery flame jets in a cone + ground fire patch
                val c = ElementType.HOA.color
                val offsets = listOf(-0.28f, -0.17f, -0.06f, 0.06f, 0.17f, 0.28f)
                offsets.forEachIndexed { idx, off ->
                    val a = baseAngle + off
                    val spd = 340f + (idx % 2) * 85f
                    spawnProjectile(
                        player.x + cos(a) * 26f, player.y + sin(a) * 26f,
                        cos(a) * spd, sin(a) * spd,
                        18f + (idx % 3) * 4f,
                        stats.attack * power * 0.42f, 0.58f,
                        if (idx % 2 == 0) c else EmberGold,
                        true, false, 0f, 18f, 0f, 0f, ElementType.HOA
                    )
                }
                onSpawnZone(
                    "Lửa Cháy",
                    player.x + dir.x * 130f, player.y + dir.y * 130f,
                    92f, c, 2.8f, stats.attack * 0.24f, 0f, 0f,
                    setOf(ElementType.HOA)
                )
                onBurstParticles(player.x + dir.x * 48f, player.y + dir.y * 48f, 18, c, 240f)
                onScreenShake(5f)
            }

            "elem_thuy" -> {
                // PHUN NƯỚC — surging high-pressure water jet pushing & slowing enemies
                val c = ElementType.THUY.color
                val offsets = listOf(-0.18f, -0.10f, -0.03f, 0.03f, 0.10f, 0.18f)
                offsets.forEachIndexed { idx, off ->
                    val a = baseAngle + off
                    val spd = 460f + (idx % 2) * 90f
                    spawnProjectile(
                        player.x + cos(a) * 28f, player.y + sin(a) * 28f,
                        cos(a) * spd, sin(a) * spd,
                        16f, stats.attack * power * 0.38f, 0.66f,
                        if (idx % 2 == 0) c else Color(0xFFB3E5FC),
                        true, false, 0f, 75f, 2.5f, 0f, ElementType.THUY
                    )
                }
                onBurstParticles(player.x + dir.x * 52f, player.y + dir.y * 52f, 18, c, 260f)
                onScreenShake(4.5f)
            }

            "elem_kim" -> {
                // PHONG LONG QUYỂN — 1 towering straight-line spinning tornado that sucks enemies inside!
                val c = ElementType.KIM.color
                val startX = player.x + dir.x * 58f
                val startY = player.y + dir.y * 58f
                val speed = 235f
                val duration = 3.2f + (skillLvl - 1) * 0.25f
                onSpawnTornado(
                    startX, startY,
                    dir.x * speed, dir.y * speed,
                    92f, 238f,
                    stats.attack * power * 0.34f,
                    duration
                )
                spawnSlash(player.x, player.y, baseAngle, 108f, c)
                onBurstParticles(startX, startY, 20, c, 240f)
                onScreenShake(6.5f)
            }

            "elem_moc" -> {
                // ĐẰNG TRÓI — erupting vine thorns rooting enemies in target zone
                val c = ElementType.MOC.color
                val tx = player.x + dir.x * 135f
                val ty = player.y + dir.y * 135f
                onAreaDamage(tx, ty, 130f, stats.attack * power * 0.95f, 10f, c, 0.08f, ElementType.MOC, 1.8f, 1.2f, 0f)
                onSpawnZone(
                    "Rừng Gai", tx, ty, 110f, c, 3.2f, stats.attack * 0.22f, 0.8f, 0.55f,
                    setOf(ElementType.MOC)
                )
                listOf(-0.25f, 0f, 0.25f).forEach { off ->
                    val a = baseAngle + off
                    spawnProjectile(
                        player.x + cos(a) * 24f, player.y + sin(a) * 24f,
                        cos(a) * 440f, sin(a) * 440f,
                        13f, stats.attack * power * 0.45f, 0.55f,
                        c, true, false, 0f, 0f, 1.0f, 0f, ElementType.MOC
                    )
                }
                onBurstParticles(tx, ty, 22, c, 210f)
                onScreenShake(5f)
            }

            "elem_tho" -> {
                // THẠCH BỘC — ground stonequake shattering rocks & blinding enemies
                val c = ElementType.THO.color
                val tx = player.x + dir.x * 105f
                val ty = player.y + dir.y * 105f
                onAreaDamage(tx, ty, 148f, stats.attack * power * 1.05f, 95f, c, 0f, ElementType.THO, 0f, 2.6f, 1.4f)
                for (i in 0 until 6) {
                    val a = (i / 6f) * (Math.PI * 2f).toFloat()
                    spawnProjectile(
                        tx, ty, cos(a) * 320f, sin(a) * 320f,
                        14f, stats.attack * power * 0.36f, 0.45f,
                        c, false, false, 0.3f, 45f, 1.4f, 0.6f, ElementType.THO
                    )
                }
                onBurstParticles(tx, ty, 24, c, 250f)
                onScreenShake(8f)
            }

            "tech_shadow_clone" -> {
                // PHÂN THÂN ẢNH — summon 1 clone (rank 1-2) or 2 clones (rank 3-5)
                val cloneCount = if (skillLvl >= 3) 2 else 1
                val duration = 8f + (skillLvl - 1) * 1.25f
                val cloneDmg = stats.attack * power
                onSpawnClones(cloneCount, duration, cloneDmg)
                onBurstParticles(player.x, player.y, 26, StormCyan, 240f)
                onScreenShake(5.5f)
            }

            "tech_crimson_wave" -> {
                val tx = player.x + dir.x * 58f
                val ty = player.y + dir.y * 58f
                spawnSlash(player.x, player.y, baseAngle, 132f, CrimsonHp)
                onAreaDamage(tx, ty, 138f, stats.attack * power, 80f, CrimsonHp, 0.16f, null, 0f, 0f, 0f)
                onBurstParticles(tx, ty, 16, CrimsonHp, 220f)
                onScreenShake(6f)
            }

            "tech_jade_guard" -> {
                val shieldAmt = stats.maxHp * (0.24f + 0.04f * power)
                val healAmt = stats.maxHp * 0.11f
                updatedPlayer = updatedPlayer.copy(
                    shield = shieldAmt,
                    shieldTimer = 4.2f,
                    hp = (updatedPlayer.hp + healAmt).coerceAtMost(updatedPlayer.maxHp)
                )
                onAreaDamage(player.x, player.y, 160f, stats.attack * 1.2f, 170f, JadeEnergy, 0.05f, null, 0f, 0f, 0f)
                onBurstParticles(player.x, player.y, 20, JadeEnergy, 230f)
                onScreenShake(5.5f)
            }

            "tech_thunder_step" -> {
                // Quick forward dash + lightning bolt stun
                val jumpX = (player.x + dir.x * 135f).coerceIn(70f, GameCatalog.WORLD_WIDTH - 70f)
                val jumpY = (player.y + dir.y * 135f).coerceIn(80f, GameCatalog.WORLD_HEIGHT - 70f)
                onBurstParticles(player.x, player.y, 12, EmberGold, 200f)
                updatedPlayer = updatedPlayer.copy(x = jumpX, y = jumpY, invulnTimer = maxOf(player.invulnTimer, 0.25f))
                spawnProjectile(
                    jumpX + dir.x * 16f, jumpY + dir.y * 16f,
                    dir.x * 680f, dir.y * 680f,
                    22f, stats.attack * power, 0.72f,
                    EmberGold, true, true, 0.85f, 40f, 0f, 0f, ElementType.KIM
                )
                onBurstParticles(jumpX, jumpY, 16, EmberGold, 240f)
                onScreenShake(6f)
            }

            "tech_blade_storm" -> {
                val dmg = stats.attack * power
                onAreaDamage(player.x, player.y, 195f, dmg * 0.7f, 110f, MysticViolet, 0.06f, null, 0f, 0f, 0f)
                val blades = 8
                for (i in 0 until blades) {
                    val a = (i.toFloat() / blades) * (Math.PI * 2f).toFloat()
                    spawnProjectile(
                        player.x + cos(a) * 26f, player.y + sin(a) * 26f,
                        cos(a) * 510f, sin(a) * 510f,
                        17f, dmg * 0.48f, 0.82f,
                        MysticViolet, true, true, 0.2f, 35f, 0f, 0f, null
                    )
                }
                spawnSlash(player.x, player.y, baseAngle, 155f, MysticViolet)
                onBurstParticles(player.x, player.y, 26, MysticViolet, 290f)
                onScreenShake(8f)
            }
        }
        return updatedPlayer
    }
}
