package com.example.engine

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
 * Hệ thống kỹ năng chủ động (tương đương SkillSystem):
 * quản lý cooldown, năng lượng, hướng thi triển (aim thủ công hoặc auto-aim).
 */
class SkillSystem {

    val cooldowns = mutableMapOf(0 to 0f, 1 to 0f, 2 to 0f, 3 to 0f)
    val maxCooldowns = mutableMapOf(0 to 3.2f, 1 to 6.5f, 2 to 4.6f, 3 to 10.5f)
    val activeSkillNames = mutableMapOf<Int, String>()

    fun syncFromProgress(progress: PlayerProgress, stats: PlayerStats) {
        val cdrMult = (1f - stats.cooldownReduction).coerceIn(0.5f, 1f)
        for (slot in 0..3) {
            val skillId = progress.equippedSkills[slot]
            val node = skillId?.let { GameCatalog.getSkillById(it) }
            maxCooldowns[slot] = (node?.cooldownSec ?: 4f) * cdrMult
            activeSkillNames[slot] = node?.name ?: "Kỹ năng"
            cooldowns.putIfAbsent(slot, 0f)
        }
    }

    fun resetCooldowns() {
        for (slot in 0..3) cooldowns[slot] = 0f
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
            damage: Float, life: Float, color: androidx.compose.ui.graphics.Color,
            pierce: Boolean, isCrescent: Boolean, stunSec: Float
        ) -> Unit,
        spawnSlash: (x: Float, y: Float, angleRad: Float, radius: Float, color: androidx.compose.ui.graphics.Color) -> Unit,
        onAreaDamage: (cx: Float, cy: Float, radius: Float, damage: Float, knockback: Float, color: androidx.compose.ui.graphics.Color, healFactor: Float) -> Unit,
        onBurstParticles: (x: Float, y: Float, count: Int, color: androidx.compose.ui.graphics.Color, speed: Float) -> Unit,
        onScreenShake: (Float) -> Unit
    ): PlayerState? {
        if ((cooldowns[slot] ?: 0f) > 0f) return null
        val skillId = progress.equippedSkills[slot] ?: return null
        val node = GameCatalog.getSkillById(skillId) ?: return null
        if (player.energy < node.energyCost) return null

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
            "off_storm_slash" -> {
                // Phóng 3 kiếm khí sấm sét hình quạt
                val angles = listOf(-0.22f, 0f, 0.22f)
                angles.forEach { offset ->
                    val a = baseAngle + offset
                    spawnProjectile(
                        player.x + cos(a) * 28f,
                        player.y + sin(a) * 28f,
                        cos(a) * 560f,
                        sin(a) * 560f,
                        18f,
                        stats.attack * power * 0.72f,
                        0.85f,
                        StormCyan,
                        true,
                        true,
                        0f
                    )
                }
                spawnSlash(player.x, player.y, baseAngle, 86f, StormCyan)
                onBurstParticles(player.x, player.y, 12, StormCyan, 200f)
                onScreenShake(5f)
            }

            "off_crimson_wave" -> {
                // Huyết Nguyệt Trảm: quét cung rộng hút máu
                val dmg = stats.attack * power
                onAreaDamage(
                    player.x + dir.x * 58f,
                    player.y + dir.y * 58f,
                    148f,
                    dmg,
                    90f,
                    CrimsonHp,
                    0.18f
                )
                spawnSlash(player.x + dir.x * 24f, player.y + dir.y * 24f, baseAngle, 138f, CrimsonHp)
                spawnProjectile(
                    player.x + dir.x * 32f,
                    player.y + dir.y * 32f,
                    dir.x * 460f,
                    dir.y * 460f,
                    26f,
                    dmg * 0.85f,
                    0.65f,
                    CrimsonHp,
                    true,
                    true,
                    0f
                )
                onBurstParticles(player.x, player.y, 16, CrimsonHp, 240f)
                onScreenShake(8f)
            }

            "def_jade_guard" -> {
                // Khiên Thanh Ngọc + đẩy lùi + hồi nhẹ máu
                val shieldAmt = stats.maxHp * (0.28f + 0.05f * power)
                val healAmt = stats.maxHp * 0.12f
                updatedPlayer = updatedPlayer.copy(
                    shield = shieldAmt,
                    shieldTimer = 4.2f,
                    hp = (updatedPlayer.hp + healAmt).coerceAtMost(updatedPlayer.maxHp)
                )
                onAreaDamage(player.x, player.y, 145f, stats.attack * 1.15f, 190f, JadeEnergy, 0f)
                onBurstParticles(player.x, player.y, 18, JadeEnergy, 220f)
                onScreenShake(4f)
            }

            "sup_thunder_step" -> {
                // Lôi Ảnh Bộ: lướt nhẹ + phóng tia sét làm choáng boss/quái
                val speed = 640f
                spawnProjectile(
                    player.x + dir.x * 24f,
                    player.y + dir.y * 24f,
                    dir.x * speed,
                    dir.y * speed,
                    20f,
                    stats.attack * power,
                    0.85f,
                    EmberGold,
                    false,
                    false,
                    0.95f
                )
                onBurstParticles(player.x, player.y, 14, EmberGold, 250f)
                onScreenShake(6f)
            }

            "off_astral_tempest" -> {
                // CHIÊU CUỐI: Vạn Kiếm Quy Tông — bão kiếm 360° cực mạnh
                val dmg = stats.attack * power
                onAreaDamage(player.x, player.y, 240f, dmg * 0.85f, 140f, StormCyan, 0.08f)
                val blades = 10
                for (i in 0 until blades) {
                    val a = (i.toFloat() / blades) * (Math.PI * 2f).toFloat()
                    spawnProjectile(
                        player.x + cos(a) * 28f,
                        player.y + sin(a) * 28f,
                        cos(a) * 520f,
                        sin(a) * 520f,
                        18f,
                        dmg * 0.58f,
                        0.95f,
                        if (i % 2 == 0) StormCyan else EmberGold,
                        true,
                        true,
                        0.2f
                    )
                }
                spawnSlash(player.x, player.y, baseAngle, 180f, EmberGold)
                onBurstParticles(player.x, player.y, 32, MysticViolet, 340f)
                onScreenShake(13f)
            }
        }
        return updatedPlayer
    }
}
