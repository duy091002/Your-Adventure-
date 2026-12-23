package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.BossTheme
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * AI Boss đa phase với các đòn đánh báo trước rõ ràng (telegraph):
 * - Phase 1: Bắn cầu năng lượng + Vòng nổ mặt đất.
 * - Phase 2 (<65% HP): Tốc độ nhanh hơn, đòn hình quạt + Vòng sóng nhẫn (Ring).
 * - Phase 3 (<32% HP): Cuồng nộ, Mưa thiên thạch / Tia năng lượng liên hoàn.
 */
class BossAI {

    private var nextTelegraphId = 1

    fun updateBoss(
        boss: EnemyEntity,
        player: PlayerState,
        dt: Float,
        worldWidth: Float,
        worldHeight: Float,
        onSpawnProjectile: (x: Float, y: Float, vx: Float, vy: Float, radius: Float, damage: Float, life: Float, color: Color) -> Unit,
        onSpawnTelegraph: (TelegraphZone) -> Unit,
        onBurstParticles: (x: Float, y: Float, count: Int, color: Color, speed: Float) -> Unit,
        onPhaseChange: (Int) -> Unit
    ) {
        val hpRatio = (boss.hp / boss.maxHp).coerceIn(0f, 1f)
        val newPhase = when {
            hpRatio <= 0.32f -> 3
            hpRatio <= 0.65f -> 2
            else -> 1
        }
        if (newPhase > boss.phase) {
            boss.phase = newPhase
            onPhaseChange(newPhase)
            onBurstParticles(boss.x, boss.y, 26, themeAuraColor(boss.bossTheme), 280f)
        }

        if (boss.stunTimer > 0f) {
            boss.stunTimer -= dt
            return
        }

        val dx = player.x - boss.x
        val dy = player.y - boss.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        boss.facingX = if (dx >= 0f) 1f else -1f

        // Di chuyển giữ khoảng cách chiến thuật
        val preferredRange = if (boss.phase == 3) 200f else 255f
        val speedMult = 1f + (boss.phase - 1) * 0.22f
        if (dist > preferredRange + 24f) {
            boss.x += (dx / dist) * boss.moveSpeed * speedMult * dt
            boss.y += (dy / dist) * boss.moveSpeed * speedMult * dt
        } else if (dist < preferredRange - 60f) {
            boss.x -= (dx / dist) * boss.moveSpeed * 0.5f * dt
            boss.y -= (dy / dist) * boss.moveSpeed * 0.5f * dt
        } else {
            // Di chuyển vòng quanh nhẹ
            val strafeSign = if ((boss.patternIndex % 2) == 0) 1f else -1f
            boss.x += (-dy / dist) * boss.moveSpeed * 0.45f * strafeSign * dt
            boss.y += (dx / dist) * boss.moveSpeed * 0.45f * strafeSign * dt
        }

        boss.x = boss.x.coerceIn(130f, worldWidth - 130f)
        boss.y = boss.y.coerceIn(140f, worldHeight - 115f)

        boss.attackCooldown -= dt
        if (boss.attackCooldown > 0f) return

        val auraColor = themeAuraColor(boss.bossTheme)
        val baseAngle = atan2(dy, dx)
        val pattern = boss.patternIndex % 4
        boss.patternIndex++

        when (pattern) {
            0 -> {
                // Quạt cầu năng lượng
                val count = when (boss.phase) {
                    1 -> 3
                    2 -> 5
                    else -> 7
                }
                val spread = 0.24f
                val startOffset = -((count - 1) / 2f) * spread
                for (i in 0 until count) {
                    val a = baseAngle + startOffset + i * spread
                    val projSpeed = 275f + boss.phase * 35f
                    onSpawnProjectile(
                        boss.x + cos(a) * 34f,
                        boss.y + sin(a) * 34f,
                        cos(a) * projSpeed,
                        sin(a) * projSpeed,
                        14f,
                        boss.damage * 0.78f,
                        3.2f,
                        auraColor
                    )
                }
                boss.attackCooldown = (2.1f - (boss.phase - 1) * 0.35f).coerceAtLeast(1.1f)
            }

            1 -> {
                // Vòng nổ báo trước dưới chân người chơi (Circle telegraph)
                val strikes = if (boss.phase == 3) 3 else boss.phase
                for (i in 0 until strikes) {
                    val ox = if (i == 0) 0f else (kotlin.random.Random.nextFloat() - 0.5f) * 200f
                    val oy = if (i == 0) 0f else (kotlin.random.Random.nextFloat() - 0.5f) * 140f
                    onSpawnTelegraph(
                        TelegraphZone(
                            id = nextTelegraphId++,
                            shape = TelegraphShape.CIRCLE,
                            x = (player.x + ox).coerceIn(130f, worldWidth - 130f),
                            y = (player.y + oy).coerceIn(140f, worldHeight - 120f),
                            radius = 78f + boss.phase * 10f,
                            duration = 1.15f - boss.phase * 0.12f,
                            damage = boss.damage * 1.15f,
                            color = CrimsonHp
                        )
                    )
                }
                boss.attackCooldown = 2.4f - boss.phase * 0.25f
            }

            2 -> {
                // Tia chém thẳng báo trước (Line telegraph)
                val endX = (boss.x + cos(baseAngle) * 440f).coerceIn(90f, worldWidth - 90f)
                val endY = (boss.y + sin(baseAngle) * 440f).coerceIn(100f, worldHeight - 90f)
                onSpawnTelegraph(
                    TelegraphZone(
                        id = nextTelegraphId++,
                        shape = TelegraphShape.LINE,
                        x = boss.x,
                        y = boss.y,
                        endX = endX,
                        endY = endY,
                        radius = 40f,
                        duration = 0.95f,
                        damage = boss.damage * 1.25f,
                        color = EmberGold
                    )
                )
                boss.attackCooldown = 2.2f - boss.phase * 0.2f
            }

            else -> {
                // Vòng sóng năng lượng mở rộng hoặc xoắn ốc (Ring + Orbs)
                if (boss.phase >= 2) {
                    onSpawnTelegraph(
                        TelegraphZone(
                            id = nextTelegraphId++,
                            shape = TelegraphShape.RING,
                            x = boss.x,
                            y = boss.y,
                            innerRadius = 88f,
                            radius = 230f,
                            duration = 1.3f,
                            damage = boss.damage * 1.1f,
                            color = auraColor
                        )
                    )
                }
                val ringCount = 6 + boss.phase * 2
                for (i in 0 until ringCount) {
                    val a = (i.toFloat() / ringCount) * (Math.PI * 2f).toFloat()
                    onSpawnProjectile(
                        boss.x,
                        boss.y,
                        cos(a) * (215f + boss.phase * 25f),
                        sin(a) * (215f + boss.phase * 25f),
                        12f,
                        boss.damage * 0.65f,
                        3.8f,
                        if (i % 2 == 0) auraColor else EmberGold
                    )
                }
                boss.attackCooldown = 2.6f - boss.phase * 0.3f
            }
        }
    }

    private fun themeAuraColor(theme: BossTheme): Color = when (theme) {
        BossTheme.RAIN_VILLAGE -> MysticViolet
        BossTheme.EMBER_TEMPLE -> EmberOrange
        BossTheme.ASTRAL_CITADEL -> StormCyan
    }
}
