package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.BossTheme
import com.example.engine.EnemyKind
import com.example.engine.PixelSpriteArt
import com.example.engine.TelegraphShape
import com.example.engine.WorldRenderSnapshot
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan
import kotlin.math.cos
import kotlin.math.sin

/**
 * Canvas render chính cho đấu trường Your Adventure:
 * - Ảnh nền pixel-art theo màn chơi
 * - Vùng báo trước đòn boss (Telegraph)
 * - Sprite pixel sắc nét (FilterQuality.None) + bóng đổ + chớp trắng trúng đòn
 * - Hiệu ứng mưa / tàn lửa / tinh tú môi trường + hạt particle + số sát thương
 */
@Composable
fun GameCanvas(
    snapshot: WorldRenderSnapshot,
    modifier: Modifier = Modifier
) {
    val bgRes = when (snapshot.theme) {
        BossTheme.RAIN_VILLAGE -> R.drawable.img_arena_rain_1798029112094
        BossTheme.EMBER_TEMPLE -> R.drawable.img_arena_ember_1798029113261
        BossTheme.ASTRAL_CITADEL -> R.drawable.img_arena_astral_1798029112694
    }

    val damagePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setShadowLayer(4f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }

    val rainSeeds = remember {
        List(36) { i -> Offset(((i * 97) % 1280).toFloat(), ((i * 173) % 720).toFloat()) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / snapshot.worldWidth
            val scaleY = size.height / snapshot.worldHeight
            val scale = maxOf(scaleX, scaleY)
            val offsetX = (size.width - snapshot.worldWidth * scale) / 2f
            val offsetY = (size.height - snapshot.worldHeight * scale) / 2f

            val shakeX = if (snapshot.shakeIntensity > 0.2f) {
                (sin(snapshot.renderTick * 1.7f) * snapshot.shakeIntensity)
            } else 0f
            val shakeY = if (snapshot.shakeIntensity > 0.2f) {
                (cos(snapshot.renderTick * 2.1f) * snapshot.shakeIntensity)
            } else 0f

            // Subtle dark vignette for high sprite readability
            drawRect(color = Color.Black.copy(alpha = 0.16f))

            withTransform({
                translate(offsetX + shakeX, offsetY + shakeY)
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                // 1. Boss Telegraph zones (drawn on floor)
                snapshot.telegraphs.forEach { t ->
                    val ratio = (t.elapsed / t.duration).coerceIn(0f, 1f)
                    when (t.shape) {
                        TelegraphShape.CIRCLE -> {
                            drawCircle(
                                color = t.color.copy(alpha = 0.16f + ratio * 0.28f),
                                radius = t.radius,
                                center = Offset(t.x, t.y)
                            )
                            drawCircle(
                                color = t.color.copy(alpha = 0.85f),
                                radius = t.radius * ratio,
                                center = Offset(t.x, t.y),
                                style = Stroke(width = 3f)
                            )
                            drawCircle(
                                color = t.color,
                                radius = t.radius,
                                center = Offset(t.x, t.y),
                                style = Stroke(width = 2.5f)
                            )
                        }
                        TelegraphShape.RING -> {
                            val midR = (t.innerRadius + t.radius) / 2f
                            val ringW = (t.radius - t.innerRadius)
                            drawCircle(
                                color = t.color.copy(alpha = 0.15f + ratio * 0.26f),
                                radius = midR,
                                center = Offset(t.x, t.y),
                                style = Stroke(width = ringW)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.7f),
                                radius = t.innerRadius + (t.radius - t.innerRadius) * ratio,
                                center = Offset(t.x, t.y),
                                style = Stroke(width = 3f)
                            )
                        }
                        TelegraphShape.LINE -> {
                            drawLine(
                                color = t.color.copy(alpha = 0.24f + ratio * 0.35f),
                                start = Offset(t.x, t.y),
                                end = Offset(t.endX, t.endY),
                                strokeWidth = t.radius,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.8f * ratio),
                                start = Offset(t.x, t.y),
                                end = Offset(t.endX, t.endY),
                                strokeWidth = 4f + 8f * ratio,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // 2. Player dash afterimages
                snapshot.afterimages.forEach { ghost ->
                    withTransform({
                        if (ghost.facingX < 0f) {
                            scale(-1f, 1f, pivot = Offset(ghost.x, ghost.y))
                        }
                    }) {
                        drawImage(
                            image = PixelSpriteArt.heroDash,
                            dstOffset = IntOffset((ghost.x - 42f).toInt(), (ghost.y - 60f).toInt()),
                            dstSize = IntSize(84, 94),
                            alpha = ghost.alpha * 0.65f,
                            colorFilter = ColorFilter.tint(StormCyan),
                            filterQuality = FilterQuality.None
                        )
                    }
                }

                // 3. Draw Enemies + Bosses sorted by Y for crisp 2.5D depth
                val sortedEnemies = snapshot.enemies.sortedBy { it.y }
                var playerDrawn = false
                for (e in sortedEnemies) {
                    if (!playerDrawn && snapshot.player.y < e.y) {
                        drawPlayerSprite(snapshot)
                        playerDrawn = true
                    }
                    drawEnemySprite(e)
                }
                if (!playerDrawn) {
                    drawPlayerSprite(snapshot)
                }

                // 4. Sweeping slash arcs
                snapshot.slashes.forEach { s ->
                    val alpha = (s.life / s.maxLife).coerceIn(0f, 1f)
                    val deg = Math.toDegrees(s.angleRad.toDouble()).toFloat()
                    drawArc(
                        color = s.color.copy(alpha = alpha * 0.85f),
                        startAngle = deg - 55f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(s.x - s.radius, s.y - s.radius),
                        size = Size(s.radius * 2f, s.radius * 2f),
                        style = Stroke(width = 14f * alpha, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = alpha),
                        startAngle = deg - 42f,
                        sweepAngle = 84f,
                        useCenter = false,
                        topLeft = Offset(s.x - s.radius * 0.9f, s.y - s.radius * 0.9f),
                        size = Size(s.radius * 1.8f, s.radius * 1.8f),
                        style = Stroke(width = 5f * alpha, cap = StrokeCap.Round)
                    )
                }

                // 5. Projectiles
                snapshot.projectiles.forEach { p ->
                    if (p.isCrescent) {
                        val a = Math.toDegrees(kotlin.math.atan2(p.vy.toDouble(), p.vx.toDouble())).toFloat()
                        drawArc(
                            color = p.color,
                            startAngle = a - 60f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(p.x - p.radius * 1.35f, p.y - p.radius * 1.35f),
                            size = Size(p.radius * 2.7f, p.radius * 2.7f),
                            style = Stroke(width = 7f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color.White,
                            startAngle = a - 42f,
                            sweepAngle = 84f,
                            useCenter = false,
                            topLeft = Offset(p.x - p.radius * 1.1f, p.y - p.radius * 1.1f),
                            size = Size(p.radius * 2.2f, p.radius * 2.2f),
                            style = Stroke(width = 3f, cap = StrokeCap.Round)
                        )
                    } else {
                        drawCircle(
                            color = p.color.copy(alpha = 0.35f),
                            radius = p.radius * 1.55f,
                            center = Offset(p.x, p.y)
                        )
                        drawCircle(
                            color = p.color,
                            radius = p.radius,
                            center = Offset(p.x, p.y)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = p.radius * 0.48f,
                            center = Offset(p.x, p.y)
                        )
                    }
                }

                // 6. Particles (crisp pixel squares!)
                snapshot.particles.forEach { pt ->
                    val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                    drawRect(
                        color = pt.color.copy(alpha = alpha),
                        topLeft = Offset(pt.x - pt.size / 2f, pt.y - pt.size / 2f),
                        size = Size(pt.size, pt.size)
                    )
                }

                // 7. Ambient Weather Layer
                val t = snapshot.elapsedSec
                when (snapshot.theme) {
                    BossTheme.RAIN_VILLAGE -> {
                        rainSeeds.forEach { seed ->
                            val rx = (seed.x - t * 180f).mod(snapshot.worldWidth)
                            val ry = (seed.y + t * 520f).mod(snapshot.worldHeight)
                            drawLine(
                                color = Color(0xFFB3E5FC).copy(alpha = 0.25f),
                                start = Offset(rx, ry),
                                end = Offset(rx - 10f, ry + 26f),
                                strokeWidth = 1.6f
                            )
                        }
                    }
                    BossTheme.EMBER_TEMPLE -> {
                        rainSeeds.take(24).forEach { seed ->
                            val ex = (seed.x + sin(t * 2f + seed.y) * 20f).mod(snapshot.worldWidth)
                            val ey = (seed.y - t * 85f).mod(snapshot.worldHeight)
                            drawRect(
                                color = EmberGold.copy(alpha = 0.55f),
                                topLeft = Offset(ex, ey),
                                size = Size(4f, 4f)
                            )
                        }
                    }
                    BossTheme.ASTRAL_CITADEL -> {
                        rainSeeds.take(26).forEach { seed ->
                            val sx = (seed.x + t * 24f).mod(snapshot.worldWidth)
                            val sy = (seed.y + sin(t * 1.4f + seed.x) * 14f).mod(snapshot.worldHeight)
                            drawRect(
                                color = StormCyan.copy(alpha = 0.45f),
                                topLeft = Offset(sx, sy),
                                size = Size(3.5f, 3.5f)
                            )
                        }
                    }
                }

                // 8. Floating damage numbers
                snapshot.damageNumbers.forEach { dn ->
                    val alpha = (dn.life / dn.maxLife).coerceIn(0f, 1f)
                    damagePaint.color = dn.color.copy(alpha = alpha).toArgb()
                    damagePaint.textSize = if (dn.isCrit) 26f else 19f
                    drawContext.canvas.nativeCanvas.drawText(dn.text, dn.x, dn.y, damagePaint)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPlayerSprite(snapshot: WorldRenderSnapshot) {
    val p = snapshot.player
    // Ground contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.46f),
        topLeft = Offset(p.x - 28f, p.y + 20f),
        size = Size(56f, 16f)
    )
    // Shield ring aura if active
    if (p.shield > 0f) {
        drawCircle(
            color = JadeEnergy.copy(alpha = 0.2f),
            radius = 46f,
            center = Offset(p.x, p.y - 6f)
        )
        drawCircle(
            color = JadeEnergy.copy(alpha = 0.85f),
            radius = 46f,
            center = Offset(p.x, p.y - 6f),
            style = Stroke(width = 3f)
        )
    }

    val sprite = when {
        p.dashTimer > 0f -> PixelSpriteArt.heroDash
        p.attackTimer > 0f -> PixelSpriteArt.heroAttack
        p.isMoving -> if ((p.animTime.toInt() % 2) == 0) PixelSpriteArt.heroRun0 else PixelSpriteArt.heroRun1
        else -> if ((p.animTime.toInt() % 2) == 0) PixelSpriteArt.heroIdle0 else PixelSpriteArt.heroIdle1
    }

    val filter = if (p.hitFlashTimer > 0f) ColorFilter.tint(CrimsonHp.copy(alpha = 0.8f)) else null
    withTransform({
        if (p.facingX < 0f) {
            scale(-1f, 1f, pivot = Offset(p.x, p.y))
        }
    }) {
        drawImage(
            image = sprite,
            dstOffset = IntOffset((p.x - 42f).toInt(), (p.y - 60f).toInt()),
            dstSize = IntSize(84, 94),
            colorFilter = filter,
            filterQuality = FilterQuality.None
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEnemySprite(e: com.example.engine.EnemyEntity) {
    val isBoss = e.kind == EnemyKind.BOSS
    val isMini = e.kind == EnemyKind.VANGUARD

    val w = when (e.kind) {
        EnemyKind.BOSS -> 136
        EnemyKind.VANGUARD -> 98
        EnemyKind.RONIN -> 72
        EnemyKind.IMP -> 60
    }
    val h = when (e.kind) {
        EnemyKind.BOSS -> 158
        EnemyKind.VANGUARD -> 112
        EnemyKind.RONIN -> 84
        EnemyKind.IMP -> 66
    }

    // Contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.5f),
        topLeft = Offset(e.x - w * 0.36f, e.y + h * 0.24f),
        size = Size(w * 0.72f, if (isBoss) 26f else 14f)
    )

    // Boss Phase 2/3 glowing aura beneath feet
    if (isBoss && e.phase >= 2) {
        val auraColor = when (e.bossTheme) {
            BossTheme.RAIN_VILLAGE -> MysticViolet
            BossTheme.EMBER_TEMPLE -> EmberGold
            BossTheme.ASTRAL_CITADEL -> StormCyan
        }
        drawCircle(
            color = auraColor.copy(alpha = if (e.phase == 3) 0.32f else 0.18f),
            radius = 74f + (sin(e.animTime * 2f) * 8f),
            center = Offset(e.x, e.y - 8f)
        )
    }

    val frame = (e.animTime.toInt() % 2)
    val sprite = when (e.kind) {
        EnemyKind.IMP -> if (frame == 0) PixelSpriteArt.imp0 else PixelSpriteArt.imp1
        EnemyKind.RONIN -> if (frame == 0) PixelSpriteArt.ronin0 else PixelSpriteArt.ronin1
        EnemyKind.VANGUARD -> if (frame == 0) PixelSpriteArt.vanguard0 else PixelSpriteArt.vanguard1
        EnemyKind.BOSS -> when (e.bossTheme) {
            BossTheme.RAIN_VILLAGE -> when {
                e.phase == 3 -> PixelSpriteArt.boss1Enrage
                frame == 0 -> PixelSpriteArt.boss1Idle0
                else -> PixelSpriteArt.boss1Idle1
            }
            BossTheme.EMBER_TEMPLE -> when {
                e.phase == 3 -> PixelSpriteArt.boss2Enrage
                frame == 0 -> PixelSpriteArt.boss2Idle0
                else -> PixelSpriteArt.boss2Idle1
            }
            BossTheme.ASTRAL_CITADEL -> when {
                e.phase == 3 -> PixelSpriteArt.boss3Enrage
                frame == 0 -> PixelSpriteArt.boss3Idle0
                else -> PixelSpriteArt.boss3Idle1
            }
        }
    }

    val flash = if (e.hitFlashTimer > 0f) ColorFilter.tint(Color.White.copy(alpha = 0.85f)) else null
    withTransform({
        if (e.facingX < 0f) {
            scale(-1f, 1f, pivot = Offset(e.x, e.y))
        }
    }) {
        drawImage(
            image = sprite,
            dstOffset = IntOffset((e.x - w / 2f).toInt(), (e.y - h * 0.68f).toInt()),
            dstSize = IntSize(w, h),
            colorFilter = flash,
            filterQuality = FilterQuality.None
        )
    }

    // Small overhead HP bar for non-boss enemies
    if (!isBoss && e.hp < e.maxHp) {
        val barW = if (isMini) 68f else 42f
        val barX = e.x - barW / 2f
        val barY = e.y - h * 0.72f
        drawRect(color = Color.Black.copy(alpha = 0.75f), topLeft = Offset(barX, barY), size = Size(barW, 6f))
        drawRect(
            color = if (isMini) EmberGold else CrimsonHp,
            topLeft = Offset(barX, barY),
            size = Size(barW * (e.hp / e.maxHp).coerceIn(0f, 1f), 6f)
        )
    }
}
