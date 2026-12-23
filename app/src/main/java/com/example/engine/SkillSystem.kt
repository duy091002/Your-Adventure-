package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.ElementSystem
import com.example.data.ElementType
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.manager.SkillTreeManager
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hệ thống kỹ năng chủ động kết hợp Ngũ Hành:
 * mỗi nút S1/S2/S3/ULT mang hệ riêng do người chơi chọn,
 * gắn Ấn hệ đó lên kẻ địch và kích hoạt phản ứng 2 hệ / 3 hệ (Chiêu cuối).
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
            val elem = progress.slotElements[slot] ?: progress.primaryElement
            maxCooldowns[slot] = (node?.cooldownSec ?: 4f) * cdrMult
            activeSkillNames[slot] = ElementSystem.getSlotSkillName(elem, slot)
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
            damage: Float, life: Float, color: Color,
            pierce: Boolean, isCrescent: Boolean, stunSec: Float, element: ElementType
        ) -> Unit,
        spawnSlash: (x: Float, y: Float, angleRad: Float, radius: Float, color: Color) -> Unit,
        onAreaDamage: (
            cx: Float, cy: Float, radius: Float, damage: Float,
            knockback: Float, color: Color, healFactor: Float,
            element: ElementType, isUltimate3Trigger: Boolean
        ) -> Unit,
        onBurstParticles: (x: Float, y: Float, count: Int, color: Color, speed: Float) -> Unit,
        onScreenShake: (Float) -> Unit
    ): PlayerState? {
        if ((cooldowns[slot] ?: 0f) > 0f) return null
        val skillId = progress.equippedSkills[slot] ?: return null
        val node = GameCatalog.getSkillById(skillId) ?: return null
        if (player.energy < node.energyCost) return null

        val element = progress.slotElements[slot] ?: progress.primaryElement
        val elemColor = element.color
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

        when (slot) {
            0 -> {
                // S1: Kỹ năng Gắn Ấn nhanh (3 tia khí / kiếm khí theo hệ đã chọn)
                val angles = listOf(-0.22f, 0f, 0.22f)
                angles.forEach { offset ->
                    val a = baseAngle + offset
                    spawnProjectile(
                        player.x + cos(a) * 28f,
                        player.y + sin(a) * 28f,
                        cos(a) * 570f,
                        sin(a) * 570f,
                        18f,
                        stats.attack * power * 0.72f,
                        0.85f,
                        elemColor,
                        true,
                        true,
                        0f,
                        element
                    )
                }
                spawnSlash(player.x, player.y, baseAngle, 92f, elemColor)
                onBurstParticles(player.x, player.y, 12, elemColor, 200f)
                onScreenShake(5f)
            }

            1 -> {
                // S2: Kỹ năng Khống Chế / Hộ Thể / Kích Hoạt phản ứng
                val shieldAmt = stats.maxHp * (0.26f + 0.04f * power)
                val healAmt = stats.maxHp * 0.1f
                updatedPlayer = updatedPlayer.copy(
                    shield = shieldAmt,
                    shieldTimer = 4.2f,
                    hp = (updatedPlayer.hp + healAmt).coerceAtMost(updatedPlayer.maxHp)
                )
                onAreaDamage(player.x, player.y, 165f, stats.attack * 1.45f, 175f, elemColor, 0.08f, element, false)
                onBurstParticles(player.x, player.y, 20, elemColor, 230f)
                onScreenShake(6f)
            }

            2 -> {
                // S3: Kỹ năng Vùng / Tầm trung gây phản ứng nhanh & làm choáng nhẹ
                val speed = 640f
                spawnProjectile(
                    player.x + dir.x * 24f,
                    player.y + dir.y * 24f,
                    dir.x * speed,
                    dir.y * speed,
                    24f,
                    stats.attack * power,
                    0.9f,
                    elemColor,
                    true,
                    true,
                    0.85f,
                    element
                )
                onAreaDamage(player.x + dir.x * 70f, player.y + dir.y * 70f, 130f, stats.attack * 1.2f, 90f, elemColor, 0f, element, false)
                onBurstParticles(player.x, player.y, 16, elemColor, 240f)
                onScreenShake(7f)
            }

            3 -> {
                // ULT: Ngũ Hành Hợp Kích — Bão kiếm 360° kích hoạt phản ứng 3 hệ diện rộng!
                val dmg = stats.attack * power
                onAreaDamage(player.x, player.y, 260f, dmg * 0.85f, 140f, elemColor, 0.1f, element, true)
                val blades = 10
                for (i in 0 until blades) {
                    val a = (i.toFloat() / blades) * (Math.PI * 2f).toFloat()
                    val bladeElem = if (i % 2 == 0) element else progress.primaryElement
                    spawnProjectile(
                        player.x + cos(a) * 28f,
                        player.y + sin(a) * 28f,
                        cos(a) * 530f,
                        sin(a) * 530f,
                        18f,
                        dmg * 0.56f,
                        0.95f,
                        bladeElem.color,
                        true,
                        true,
                        0.25f,
                        bladeElem
                    )
                }
                spawnSlash(player.x, player.y, baseAngle, 195f, elemColor)
                onBurstParticles(player.x, player.y, 34, elemColor, 340f)
                onScreenShake(13f)
            }
        }
        return updatedPlayer
    }
}
