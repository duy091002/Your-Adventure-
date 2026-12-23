package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.BossTheme
import com.example.engine.DiagonalFlashLine
import com.example.engine.GroundCrack
import com.example.engine.LightningBolt
import com.example.engine.PlayerState
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Thư viện vẽ VFX Sakuga phong cách Anime Fighting RPG (60 FPS, thuần Compose Canvas):
 * - Tia sét răng cưa nhiều đoạn (viền neon + lõi trắng)
 * - Đường chém ánh sáng chéo cắt ngang màn hình
 * - Vết nứt mặt đất phát sáng nguyên tố
 * - Hào quang lửa khí (Aura Flames) & 3 viên Linh Châu xoay quanh Kael khi Combo cao
 * - Vòng tốc độ manga hội tụ quanh màn hình & Impact Frame đen-trắng 3 khung hình
 * - Cánh hoa / tàn lửa / sao băng trôi theo từng vùng đất
 */
internal fun DrawScope.drawGroundCrack(crack: GroundCrack) {
    val fade = (crack.life / crack.maxLife).coerceIn(0f, 1f)
    val arms = 7
    for (i in 0 until arms) {
        val baseAngle = (i.toFloat() / arms) * (Math.PI * 2f).toFloat() + (crack.seed % 10) * 0.14f
        val armLen = crack.radius * (0.68f + 0.34f * kotlin.math.abs(sin(crack.seed + i * 2.1f)))
        var px = crack.x
        var py = crack.y
        val segs = 4
        for (s in 1..segs) {
            val jitter = sin(crack.seed * 3.7f + i * 5.3f + s * 4.1f) * 0.32f
            val a = baseAngle + jitter
            val step = armLen / segs
            val nx = px + cos(a) * step
            val ny = py + sin(a) * step
            // Deep earth shadow line
            drawLine(
                color = Color(0xFF06070C).copy(alpha = 0.85f * fade),
                start = Offset(px, py),
                end = Offset(nx, ny),
                strokeWidth = (10f - s * 1.7f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            // Glowing elemental fissure core
            drawLine(
                color = crack.color.copy(alpha = 0.72f * fade),
                start = Offset(px, py),
                end = Offset(nx, ny),
                strokeWidth = (4.2f - s * 0.6f).coerceAtLeast(1.2f),
                cap = StrokeCap.Round
            )
            px = nx
            py = ny
        }
    }
    drawCircle(
        brush = Brush.radialGradient(
            listOf(crack.color.copy(alpha = 0.40f * fade), Color.Transparent),
            center = Offset(crack.x, crack.y),
            radius = crack.radius * 0.48f
        ),
        radius = crack.radius * 0.48f,
        center = Offset(crack.x, crack.y)
    )
}

internal fun DrawScope.drawLightningBolt(bolt: LightningBolt, elapsedSec: Float) {
    val fade = (bolt.life / bolt.maxLife).coerceIn(0f, 1f)
    val dx = bolt.x2 - bolt.x1
    val dy = bolt.y2 - bolt.y1
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val segments = 7
    val jitterScale = (len * 0.085f).coerceIn(10f, 34f)
    val flicker = (elapsedSec * 36f).toInt()

    var prev = Offset(bolt.x1, bolt.y1)
    for (i in 1..segments) {
        val t = i.toFloat() / segments
        val baseX = bolt.x1 + dx * t
        val baseY = bolt.y1 + dy * t
        val offset = if (i == segments) 0f else sin(bolt.seed * 7.3f + i * 3.9f + flicker * 2.1f) * jitterScale
        val curr = Offset(baseX + nx * offset, baseY + ny * offset)

        // Outer neon electric glow
        drawLine(
            color = bolt.color.copy(alpha = 0.55f * fade),
            start = prev,
            end = curr,
            strokeWidth = bolt.thickness * 3.1f * fade,
            cap = StrokeCap.Round
        )
        // Sharp inner colored arc
        drawLine(
            color = bolt.color.copy(alpha = 0.95f * fade),
            start = prev,
            end = curr,
            strokeWidth = bolt.thickness * 1.4f * fade,
            cap = StrokeCap.Round
        )
        // Razor white plasma core
        drawLine(
            color = Color.White.copy(alpha = fade),
            start = prev,
            end = curr,
            strokeWidth = (bolt.thickness * 0.65f * fade).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )
        prev = curr
    }
}

internal fun DrawScope.drawDiagonalFlashLine(fl: DiagonalFlashLine) {
    val fade = (fl.life / fl.maxLife).coerceIn(0f, 1f)
    val grow = 1f - fade * 0.35f
    val half = fl.length * 0.5f * grow
    val cx = fl.x; val cy = fl.y
    val sx = cx - cos(fl.angleRad) * half
    val sy = cy - sin(fl.angleRad) * half
    val ex = cx + cos(fl.angleRad) * half
    val ey = cy + sin(fl.angleRad) * half

    drawLine(
        color = fl.color.copy(alpha = 0.52f * fade),
        start = Offset(sx, sy),
        end = Offset(ex, ey),
        strokeWidth = 22f * fade,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = fade),
        start = Offset(sx, sy),
        end = Offset(ex, ey),
        strokeWidth = 5.5f * fade,
        cap = StrokeCap.Round
    )
}

internal fun DrawScope.drawHeroAuraAndOrbs(player: PlayerState, time: Float) {
    val combo = player.comboCount
    if (combo < 4 && player.attackTimer <= 0f && player.dashTimer <= 0f) return

    val isGoldMode = combo >= 16
    val auraColor = when {
        isGoldMode -> EmberGold
        combo >= 10 -> MysticViolet
        else -> StormCyan
    }
    val intensity = when {
        combo >= 16 -> 1f
        combo >= 10 -> 0.85f
        combo >= 5 -> 0.62f
        else -> 0.38f
    }

    // 1. Rotating chakra/magic seal beneath Kael's feet
    if (combo >= 5) {
        val center = Offset(player.x, player.y + 22f)
        rotate(degrees = time * 110f, pivot = center) {
            drawOval(
                color = auraColor.copy(alpha = 0.55f * intensity),
                topLeft = Offset(player.x - 42f, player.y + 6f),
                size = Size(84f, 32f),
                style = Stroke(width = 2.6f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.45f * intensity),
                topLeft = Offset(player.x - 32f, player.y + 10f),
                size = Size(64f, 24f),
                style = Stroke(width = 1.4f)
            )
        }
    }

    // 2. Rising vertical anime ki/aura flame tongues
    if (combo >= 5) {
        val tongues = 7
        for (i in 0 until tongues) {
            val offsetX = (i - (tongues - 1) / 2f) * 11f
            val h = 44f + 26f * kotlin.math.abs(sin(time * 13f + i * 1.7f)) * intensity
            val baseY = player.y + 20f
            val flamePath = Path().apply {
                moveTo(player.x + offsetX - 8f, baseY)
                lineTo(player.x + offsetX + sin(time * 15f + i) * 7f, baseY - h)
                lineTo(player.x + offsetX + 8f, baseY)
                close()
            }
            drawPath(flamePath, color = auraColor.copy(alpha = 0.28f * intensity))
            val innerPath = Path().apply {
                moveTo(player.x + offsetX - 4f, baseY)
                lineTo(player.x + offsetX + sin(time * 15f + i) * 4f, baseY - h * 0.68f)
                lineTo(player.x + offsetX + 4f, baseY)
                close()
            }
            drawPath(innerPath, color = Color.White.copy(alpha = 0.36f * intensity))
        }
    }

    // 3. Orbiting anime Spirit Orbs when combo >= 10!
    if (combo >= 10) {
        val orbCount = if (isGoldMode) 4 else 3
        for (i in 0 until orbCount) {
            val a = time * 4.2f + (i.toFloat() / orbCount) * (Math.PI * 2f).toFloat()
            val ox = player.x + cos(a) * 52f
            val oy = player.y - 12f + sin(a) * 20f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White, auraColor.copy(alpha = 0.78f), Color.Transparent),
                    center = Offset(ox, oy),
                    radius = 16f
                ),
                radius = 16f,
                center = Offset(ox, oy)
            )
            drawCircle(color = Color.White, radius = 4.5f, center = Offset(ox, oy))
        }
    }
}

internal fun DrawScope.drawEnemyPrimedSeal(x: Float, y: Float, radius: Float, color: Color, time: Float) {
    val center = Offset(x, y + radius * 0.35f)
    rotate(degrees = -time * 150f, pivot = center) {
        drawOval(
            color = color.copy(alpha = 0.72f),
            topLeft = Offset(x - radius * 1.15f, center.y - radius * 0.45f),
            size = Size(radius * 2.3f, radius * 0.9f),
            style = Stroke(width = 3f)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(x - radius * 0.85f, center.y - radius * 0.33f),
            size = Size(radius * 1.7f, radius * 0.66f),
            style = Stroke(width = 1.6f)
        )
    }
}

internal fun DrawScope.drawRadialSpeedlines(alpha: Float, color: Color, time: Float) {
    if (alpha <= 0.02f) return
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.maxDimension * 0.78f
    val inner = size.minDimension * 0.38f
    val lines = 28
    val tick = (time * 24f).toInt()
    for (i in 0 until lines) {
        val a = (i.toFloat() / lines) * (Math.PI * 2f).toFloat() + sin(tick * 1.3f + i) * 0.06f
        val startR = inner + ((i * 19 + tick * 7) % 70).toFloat()
        drawLine(
            color = (if (i % 4 == 0) color else Color.White).copy(alpha = alpha * (if (i % 2 == 0) 0.65f else 0.32f)),
            start = Offset(cx + cos(a) * startR, cy + sin(a) * startR),
            end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
            strokeWidth = if (i % 4 == 0) 4.2f else 2f
        )
    }
}

internal fun DrawScope.drawImpactFrameOverlay(timer: Float) {
    if (timer <= 0f) return
    val alpha = (timer / 0.065f).coerceIn(0f, 1f)
    // Classic high-contrast anime strike silhouette flash!
    val isDarkFrame = ((timer * 60f).toInt() % 2 == 0)
    val bg = if (isDarkFrame) Color(0xFF05050B).copy(alpha = 0.72f * alpha) else Color.White.copy(alpha = 0.58f * alpha)
    val lineCol = if (isDarkFrame) Color.White.copy(alpha = 0.9f * alpha) else Color(0xFF07070F).copy(alpha = 0.85f * alpha)
    drawRect(color = bg, size = size)

    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.maxDimension * 0.85f
    val inner = size.minDimension * 0.22f
    for (i in 0 until 24) {
        val a = (i / 24f) * (Math.PI * 2f).toFloat()
        drawLine(
            color = lineCol,
            start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
            end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
            strokeWidth = if (i % 3 == 0) 6f else 2.5f
        )
    }
}

internal fun DrawScope.drawAtmosphericPetals(theme: BossTheme, seeds: List<Offset>, time: Float) {
    when (theme) {
        BossTheme.RAIN_VILLAGE -> {
            // Slanted anime rain + glowing drifting sakura-cyan spirit petals
            seeds.forEachIndexed { idx, seed ->
                val rx = (seed.x - time * 190f).mod(size.width)
                val ry = (seed.y + time * 540f).mod(size.height)
                drawLine(color = Color(0xFFB3E5FC).copy(alpha = 0.22f), start = Offset(rx, ry), end = Offset(rx - 9f, ry + 26f), strokeWidth = 1.6f)
                if (idx % 3 == 0) {
                    val px = (seed.x - time * 72f + sin(time * 2.4f + idx) * 24f).mod(size.width)
                    val py = (seed.y + time * 58f).mod(size.height)
                    rotate(degrees = (time * 90f + idx * 35f), pivot = Offset(px, py)) {
                        drawOval(color = StormCyan.copy(alpha = 0.55f), topLeft = Offset(px - 4.5f, py - 2.2f), size = Size(9f, 4.4f))
                    }
                }
            }
        }
        BossTheme.EMBER_TEMPLE -> {
            // Rising swirling golden ember sparks & fiery ash ribbons
            seeds.take(30).forEachIndexed { idx, seed ->
                val ex = (seed.x + sin(time * 2.8f + seed.y) * 28f).mod(size.width)
                val ey = (seed.y - time * (92f + (idx % 3) * 24f)).mod(size.height)
                val c = if (idx % 2 == 0) EmberGold else EmberOrange
                drawCircle(color = c.copy(alpha = 0.28f), radius = 8f, center = Offset(ex, ey))
                drawRect(color = c.copy(alpha = 0.85f), topLeft = Offset(ex - 2.2f, ey - 2.2f), size = Size(4.4f, 4.4f))
            }
        }
        BossTheme.ASTRAL_CITADEL -> {
            // Falling diagonal astral shooting-star streaks
            seeds.take(28).forEachIndexed { idx, seed ->
                val sx = (seed.x + time * 42f).mod(size.width)
                val sy = (seed.y + sin(time * 1.4f + seed.x) * 16f).mod(size.height)
                drawRect(color = StormCyan.copy(alpha = 0.55f), topLeft = Offset(sx, sy), size = Size(4f, 4f))
                if (idx % 5 == 0) {
                    val mx = (seed.x - time * 260f).mod(size.width)
                    val my = (seed.y + time * 170f).mod(size.height)
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(mx, my),
                        end = Offset(mx + 26f, my - 17f),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
