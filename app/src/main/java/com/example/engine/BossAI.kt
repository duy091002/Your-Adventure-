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
import kotlin.random.Random

/**
 * AI Boss & Elite đa phase với đòn đánh báo trước rõ ràng (telegraph),
 * hoạt động gọn trong lãnh địa xung quanh vị trí spawn (homeX, homeY) trên thế giới mở.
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

        val preferredRange = if (boss.phase == 3) 190f else 245f
        val speedMult = 1f + (boss.phase - 1) * 0.2f
        if (dist > preferredRange + 24f) {
            boss.x += (dx / dist) * boss.moveSpeed * speedMult * dt
            boss.y += (dy / dist) * boss.moveSpeed * speedMult * dt
        } else if (dist < preferredRange - 55f) {
            boss.x -= (dx / dist) * boss.moveSpeed * 0.45f * dt
            boss.y -= (dy / dist) * boss.moveSpeed * 0.45f * dt
        } else {
            val strafeSign = if ((boss.patternIndex % 2) == 0) 1f else -1f
            boss.x += (-dy / dist) * boss.moveSpeed * 0.45f * strafeSign * dt
            boss.y += (dx / dist) * boss.moveSpeed * 0.45f * strafeSign * dt
        }

        // Keep boss tethered inside a wide territory around its shrine
        boss.x = boss.x.coerceIn((boss.homeX - 420f).coerceAtLeast(90f), (boss.homeX + 420f).coerceAtMost(worldWidth - 90f))
        boss.y = boss.y.coerceIn((boss.homeY - 360f).coerceAtLeast(90f), (boss.homeY + 360f).coerceAtMost(worldHeight - 90f))

        // Only attack if player is within engagement range
        if (dist > 640f) return

        boss.attackCooldown -= dt
        if (boss.attackCooldown > 0f) return

        val auraColor = themeAuraColor(boss.bossTheme)
        val baseAngle = atan2(dy, dx)
        val pattern = boss.patternIndex % 4
        boss.patternIndex++

        when (pattern) {
            0 -> {
                val count = when (boss.phase) {
                    1 -> 3
                    2 -> 5
                    else -> 7
                }
                val spread = 0.23f
                val startOffset = -((count - 1) / 2f) * spread
                for (i in 0 until count) {
                    val a = baseAngle + startOffset + i * spread
                    val projSpeed = 275f + boss.phase * 32f
                    onSpawnProjectile(
                        boss.x + cos(a) * 34f,
                        boss.y + sin(a) * 34f,
                        cos(a) * projSpeed,
                        sin(a) * projSpeed,
                        14f,
                        boss.damage * 0.78f,
                        2.8f,
                        auraColor
                    )
                }
                boss.attackCooldown = (2.1f - (boss.phase - 1) * 0.3f).coerceAtLeast(1.1f)
            }

            1 -> {
                val strikes = if (boss.phase == 3) 3 else boss.phase
                for (i in 0 until strikes) {
                    val ox = if (i == 0) 0f else (Random.nextFloat() - 0.5f) * 200f
                    val oy = if (i == 0) 0f else (Random.nextFloat() - 0.5f) * 140f
                    onSpawnTelegraph(
                        TelegraphZone(
                            id = nextTelegraphId++,
                            shape = TelegraphShape.CIRCLE,
                            x = (player.x + ox).coerceIn(90f, worldWidth - 90f),
                            y = (player.y + oy).coerceIn(90f, worldHeight - 90f),
                            radius = 78f + boss.phase * 10f,
                            duration = 1.15f - boss.phase * 0.1f,
                            damage = boss.damage * 1.15f,
                            color = CrimsonHp
                        )
                    )
                }
                boss.attackCooldown = 2.4f - boss.phase * 0.22f
            }

            2 -> {
                val endX = (boss.x + cos(baseAngle) * 420f).coerceIn(80f, worldWidth - 80f)
                val endY = (boss.y + sin(baseAngle) * 420f).coerceIn(80f, worldHeight - 80f)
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
                        3.4f,
                        if (i % 2 == 0) auraColor else EmberGold
                    )
                }
                boss.attackCooldown = 2.6f - boss.phase * 0.28f
            }
        }
    }

    private fun themeAuraColor(theme: BossTheme): Color = when (theme) {
        BossTheme.RAIN_VILLAGE -> MysticViolet
        BossTheme.EMBER_TEMPLE -> EmberOrange
        BossTheme.ASTRAL_CITADEL -> StormCyan
    }
}
