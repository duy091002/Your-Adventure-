package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.example.data.ElementType
import com.example.engine.ElementBurstKind
import com.example.engine.ElementSpellBurst
import com.example.engine.ElementZone
import com.example.engine.EnemyEntity
import com.example.engine.PlayerState
import com.example.engine.ProjectileEntity
import com.example.engine.RainZoneEntity
import com.example.engine.TornadoEntity
import com.example.engine.TsunamiWaveEntity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bộ vẽ hoạt họa 2D Ngũ Hành thủ công (60 FPS, thuần Compose Canvas):
 * Học và tái tạo trực tiếp từ 5 phong cách mỹ thuật người dùng gửi:
 * - HỎA: Quả cầu lửa cel-shaded nhiều lớp (đuôi lửa cam uốn lượn, lõi vàng, đốm sáng trắng nhấp nháy).
 * - THỦY: Sóng thần pixel viền xanh đen đậm, dải ngọc lam-lam đậm-trắng bọt sóng, giọt nước & cá nhỏ.
 * - KIM (Gió/Khí): Dải lụa gió xoáy kép mềm mại, khói mảnh uốn lượn, vòng lốc đồng tâm phát sáng.
 * - MỘC: Dây leo đậu thần bện nhiều sợi viền xanh đậm, lá tim có gân, tua xoắn ốc trói mục tiêu.
 * - THỔ: Gai đá nhọn 4 tông nâu vút lên từ đất nứt, cột nham thạch / cột đá tia trắng, cầu đá bọc vòng sét xanh.
 * Hỗ trợ ghép lớp tự động cho TOÀN BỘ 10 phản ứng 2 hệ và 10 phản ứng 3 hệ!
 */

// ── Color Palettes derived directly from the 5 reference artworks ─────────────
private val FireOuter = Color(0xFFFF4D00)
private val FireMid = Color(0xFFFF8C00)
private val FireGold = Color(0xFFFFD426)
private val FireCore = Color(0xFFFFFBE6)
private val FireDark = Color(0xFF7A1208)

private val WaterOutline = Color(0xFF071A4A)
private val WaterDeep = Color(0xFF0E49B5)
private val WaterMid = Color(0xFF0A84C6)
private val WaterTeal = Color(0xFF2CC5C9)
private val WaterFoam = Color(0xFFC9F6FF)

private val WindWisp = Color(0xFFD6F7FF)
private val WindMid = Color(0xFF8BE9FD)
private val WindMist = Color(0xFF42A5B5)

private val VineOutline = Color(0xFF172A0B)
private val VineShadow = Color(0xFF3E6B1A)
private val VineMid = Color(0xFF6DA528)
private val VineLight = Color(0xFFA9DC45)
private val LeafDark = Color(0xFF2E5914)
private val LeafMid = Color(0xFF568B22)

private val RockOutline = Color(0xFF241512)
private val RockDark = Color(0xFF4A2E26)
private val RockMid = Color(0xFF7D5441)
private val RockLight = Color(0xFFB88768)
private val RockRim = Color(0xFFE0B490)
private val LavaRed = Color(0xFFC62417)
private val LavaOrange = Color(0xFFFF7A14)
private val LavaYellow = Color(0xFFFFEC5C)
private val EarthArcCyan = Color(0xFF2EF2FF)

// ── 1. Projectiles: Hand-crafted 2D Animated Elemental Projectiles ────────────

internal fun DrawScope.drawElementProjectile2D(p: ProjectileEntity, time: Float): Boolean {
    val elem = p.element ?: return false
    val angleDeg = Math.toDegrees(atan2(p.vy.toDouble(), p.vx.toDouble())).toFloat()
    val r = p.radius
    when (elem) {
        ElementType.HOA -> drawCelShadedFireball(p.x, p.y, angleDeg, r * 1.45f, time + p.x * 0.01f)
        ElementType.THUY -> drawStylizedWaveProjectile(p.x, p.y, angleDeg, r * 1.65f, time + p.y * 0.01f)
        ElementType.KIM -> drawWindSwirlCrescent(p.x, p.y, angleDeg, r * 1.85f, time + p.x * 0.015f)
        ElementType.MOC -> drawBraidedVineLance(p.x, p.y, angleDeg, r * 1.75f, time + p.x * 0.02f)
        ElementType.THO -> drawFacetedBoulder(p.x, p.y, r * 1.35f, time * 7f + p.x * 0.05f, magma = false)
    }
    return true
}

private fun DrawScope.drawCelShadedFireball(cx: Float, cy: Float, angleDeg: Float, r: Float, time: Float) {
    val flicker = sin(time * 28f)
    val flicker2 = cos(time * 22f + 1.3f)

    // Subtle warm outer glow so cel-shaded flame pops against dark map
    drawCircle(
        brush = Brush.radialGradient(
            listOf(FireGold.copy(alpha = 0.42f), FireOuter.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.85f
        ),
        radius = r * 1.85f,
        center = Offset(cx, cy)
    )

    rotate(angleDeg, pivot = Offset(cx, cy)) {
        // Outer dynamic teardrop flame body with jagged licking tail tongues (Fireball ref)
        val tailLen = r * (2.6f + 0.45f * flicker)
        val outerPath = Path().apply {
            moveTo(cx + r * 1.05f, cy)
            cubicTo(cx + r * 1.05f, cy - r * 0.96f, cx + r * 0.05f, cy - r * 1.12f, cx - r * 0.55f, cy - r * 0.85f)
            // Upper curling flame crest
            lineTo(cx - r * 0.95f, cy - r * (1.18f + 0.16f * flicker2))
            lineTo(cx - r * 0.82f, cy - r * 0.56f)
            lineTo(cx - r * (1.58f + 0.22f * flicker), cy - r * 0.72f)
            lineTo(cx - r * 1.25f, cy - r * 0.26f)
            // Main sweeping flame tail tip
            lineTo(cx - tailLen, cy + r * 0.14f * flicker2)
            lineTo(cx - r * 1.55f, cy + r * 0.40f)
            lineTo(cx - r * (1.95f + 0.25f * flicker2), cy + r * 0.68f)
            lineTo(cx - r * 1.0f, cy + r * 0.58f)
            lineTo(cx - r * 0.95f, cy + r * 0.92f)
            cubicTo(cx - r * 0.25f, cy + r * 1.08f, cx + r * 1.05f, cy + r * 0.96f, cx + r * 1.05f, cy)
            close()
        }
        drawPath(outerPath, color = FireDark, style = Stroke(width = 4.2f, join = StrokeJoin.Round))
        drawPath(outerPath, color = FireOuter)

        // Detached floating flame wisp behind upper ridge
        val wispX = cx - r * (1.18f + 0.18f * abs(flicker2))
        val wispY = cy - r * 0.92f
        drawPath(
            Path().apply {
                moveTo(wispX + r * 0.3f, wispY + r * 0.12f)
                quadraticTo(wispX - r * 0.1f, wispY - r * 0.28f, wispX - r * 0.42f, wispY - r * 0.05f)
                quadraticTo(wispX - r * 0.05f, wispY + r * 0.05f, wispX + r * 0.3f, wispY + r * 0.12f)
                close()
            },
            color = FireMid
        )

        // Mid cel-shaded golden swirl tongue
        val midPath = Path().apply {
            moveTo(cx + r * 0.82f, cy)
            cubicTo(cx + r * 0.80f, cy - r * 0.68f, cx - r * 0.05f, cy - r * 0.72f, cx - r * 0.42f, cy - r * 0.38f)
            lineTo(cx - r * (1.35f + 0.24f * flicker2), cy - r * 0.06f)
            lineTo(cx - r * 0.76f, cy + r * 0.22f)
            lineTo(cx - r * 1.05f, cy + r * 0.42f)
            cubicTo(cx - r * 0.20f, cy + r * 0.78f, cx + r * 0.82f, cy + r * 0.68f, cx + r * 0.82f, cy)
            close()
        }
        drawPath(midPath, color = FireGold)

        // Stepped bright pixel-block white-hot core (signature motif from the GIF ref!)
        val step = (r * 0.28f).coerceAtLeast(3.5f)
        val bx = cx + r * 0.18f
        val by = cy - r * 0.06f + flicker * 1.8f
        drawRect(color = FireGold, topLeft = Offset(bx - step * 1.6f, by - step * 1.2f), size = Size(step * 1.4f, step * 1.4f))
        drawRect(color = FireCore, topLeft = Offset(bx - step * 0.4f, by - step * 0.9f), size = Size(step * 1.6f, step * 1.4f))
        drawRect(color = Color.White, topLeft = Offset(bx + step * 0.2f, by + step * 0.1f), size = Size(step * 1.15f, step * 1.15f))
        drawRect(color = FireCore.copy(alpha = 0.85f), topLeft = Offset(bx - step * 1.2f, by + step * 0.3f), size = Size(step * 0.95f, step * 0.95f))
        // Flickering hot ember pixel behind core
        drawRect(
            color = FireGold,
            topLeft = Offset(cx - r * (0.95f + 0.15f * abs(flicker)), cy - step * 0.4f + flicker2 * 4f),
            size = Size(step * 0.85f, step * 0.85f)
        )
    }
}

private fun DrawScope.drawStylizedWaveProjectile(cx: Float, cy: Float, angleDeg: Float, r: Float, time: Float) {
    val bob = sin(time * 16f) * 2.5f
    rotate(angleDeg, pivot = Offset(cx, cy)) {
        // Dark-outlined curling wave crest (vibrant-pixelated-graphic ref!)
        val waveBody = Path().apply {
            moveTo(cx - r * 1.35f, cy + r * 0.55f)
            quadraticTo(cx - r * 0.35f, cy + r * 0.25f, cx + r * 0.05f, cy - r * 0.35f)
            cubicTo(cx + r * 0.35f, cy - r * 0.95f, cx + r * 1.05f, cy - r * 0.82f, cx + r * 0.92f, cy - r * 0.18f)
            cubicTo(cx + r * 0.82f, cy + r * 0.25f, cx + r * 0.45f, cy - r * 0.05f, cx + r * 0.42f, cy + r * 0.20f)
            cubicTo(cx + r * 0.38f, cy + r * 0.58f, cx - r * 0.15f, cy + r * 0.72f, cx - r * 1.35f, cy + r * 0.55f)
            close()
        }
        drawPath(waveBody, color = WaterDeep)
        drawPath(waveBody, color = WaterOutline, style = Stroke(width = 4.5f, join = StrokeJoin.Round))

        // Mid teal ribbon band
        val tealBand = Path().apply {
            moveTo(cx - r * 1.05f, cy + r * 0.48f)
            quadraticTo(cx - r * 0.20f, cy + r * 0.12f, cx + r * 0.18f, cy - r * 0.42f)
            cubicTo(cx + r * 0.42f, cy - r * 0.75f, cx + r * 0.82f, cy - r * 0.65f, cx + r * 0.70f, cy - r * 0.24f)
            quadraticTo(cx + r * 0.20f, cy + r * 0.02f, cx - r * 1.05f, cy + r * 0.48f)
            close()
        }
        drawPath(tealBand, color = WaterTeal)

        // Bright foamy curling crest cap
        val foam = Path().apply {
            moveTo(cx + r * 0.08f, cy - r * 0.42f)
            cubicTo(cx + r * 0.35f, cy - r * 0.98f, cx + r * 1.05f, cy - r * 0.86f, cx + r * 0.98f, cy - r * 0.20f)
            quadraticTo(cx + r * 0.82f, cy + r * 0.02f, cx + r * 0.62f, cy - r * 0.26f)
            quadraticTo(cx + r * 0.42f, cy - r * 0.58f, cx + r * 0.08f, cy - r * 0.42f)
            close()
        }
        drawPath(foam, color = WaterFoam)
        drawPath(foam, color = WaterOutline, style = Stroke(width = 2.6f, join = StrokeJoin.Round))

        // Outlined splash droplets popping off crest
        val drops = listOf(
            Offset(cx + r * 1.18f, cy - r * 0.48f + bob) to r * 0.16f,
            Offset(cx + r * 1.08f, cy + r * 0.10f - bob) to r * 0.13f,
            Offset(cx + r * 0.65f, cy - r * 0.98f + bob * 0.6f) to r * 0.12f,
            Offset(cx - r * 0.10f, cy - r * 0.68f - bob * 0.7f) to r * 0.11f
        )
        drops.forEach { (pt, dr) ->
            drawCircle(color = WaterFoam, radius = dr, center = pt)
            drawCircle(color = WaterOutline, radius = dr, center = pt, style = Stroke(width = 2.0f))
        }
    }
}

private fun DrawScope.drawWindSwirlCrescent(cx: Float, cy: Float, angleDeg: Float, r: Float, time: Float) {
    val sway = sin(time * 18f) * 3f
    rotate(angleDeg, pivot = Offset(cx, cy)) {
        // Outer translucent smoky wind trail ribbon (monochrome swirls ref!)
        val outerRibbon = Path().apply {
            moveTo(cx - r * 1.45f, cy + sway * 0.4f)
            cubicTo(cx - r * 0.55f, cy - r * 0.85f, cx + r * 0.55f, cy - r * 0.65f, cx + r * 0.95f, cy)
            cubicTo(cx + r * 0.55f, cy + r * 0.65f, cx - r * 0.55f, cy + r * 0.85f, cx - r * 1.45f, cy + sway * 0.4f)
        }
        drawPath(outerRibbon, color = WindMist.copy(alpha = 0.42f), style = Stroke(width = 11f, cap = StrokeCap.Round))
        drawPath(outerRibbon, color = WindMid.copy(alpha = 0.72f), style = Stroke(width = 5.5f, cap = StrokeCap.Round))

        // Crisp curved silky blade S-wisp
        val blade = Path().apply {
            moveTo(cx - r * 0.85f, cy - r * 0.52f)
            cubicTo(cx + r * 0.15f, cy - r * 0.95f, cx + r * 0.95f, cy - r * 0.25f, cx + r * 0.85f, cy + r * 0.05f)
            cubicTo(cx + r * 0.95f, cy + r * 0.30f, cx + r * 0.15f, cy + r * 0.95f, cx - r * 0.85f, cy + r * 0.52f)
            cubicTo(cx + r * 0.05f, cy + r * 0.48f, cx + r * 0.48f, cy + r * 0.14f, cx + r * 0.48f, cy)
            cubicTo(cx + r * 0.48f, cy - r * 0.14f, cx + r * 0.05f, cy - r * 0.48f, cx - r * 0.85f, cy - r * 0.52f)
            close()
        }
        drawPath(blade, color = WindWisp.copy(alpha = 0.92f))
        drawPath(
            Path().apply {
                moveTo(cx - r * 0.65f, cy - r * 0.50f)
                quadraticTo(cx + r * 0.42f, cy - r * 0.35f, cx + r * 0.68f, cy)
                quadraticTo(cx + r * 0.42f, cy + r * 0.35f, cx - r * 0.65f, cy + r * 0.50f)
            },
            color = Color.White,
            style = Stroke(width = 3.0f, cap = StrokeCap.Round)
        )

        // Small curling eddy loop trailing behind
        val swirlC = Offset(cx - r * 0.72f, cy + sway * 0.5f)
        drawArc(
            color = Color.White.copy(alpha = 0.75f),
            startAngle = (time * 360f) % 360f,
            sweepAngle = 220f,
            useCenter = false,
            topLeft = Offset(swirlC.x - r * 0.30f, swirlC.y - r * 0.30f),
            size = Size(r * 0.60f, r * 0.60f),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawBraidedVineLance(cx: Float, cy: Float, angleDeg: Float, r: Float, time: Float) {
    val wriggle = sin(time * 16f) * r * 0.22f
    rotate(angleDeg, pivot = Offset(cx, cy)) {
        val backStrand = Path().apply {
            moveTo(cx - r * 1.45f, cy - wriggle)
            cubicTo(cx - r * 0.6f, cy + r * 0.45f, cx + r * 0.1f, cy - r * 0.45f, cx + r * 1.05f, cy)
        }
        val frontStrand = Path().apply {
            moveTo(cx - r * 1.45f, cy + wriggle)
            cubicTo(cx - r * 0.6f, cy - r * 0.45f, cx + r * 0.1f, cy + r * 0.45f, cx + r * 1.15f, cy)
        }
        // Dark cartoon outline + layered green fill (Beanstalk ref!)
        drawPath(backStrand, color = VineOutline, style = Stroke(width = 11f, cap = StrokeCap.Round))
        drawPath(backStrand, color = VineShadow, style = Stroke(width = 7f, cap = StrokeCap.Round))
        drawPath(frontStrand, color = VineOutline, style = Stroke(width = 11.5f, cap = StrokeCap.Round))
        drawPath(frontStrand, color = VineMid, style = Stroke(width = 7.2f, cap = StrokeCap.Round))
        drawPath(frontStrand, color = VineLight, style = Stroke(width = 2.6f, cap = StrokeCap.Round))

        // Sprouting veined heart leaves
        drawVeinedLeaf(cx - r * 0.35f, cy - r * 0.34f, -0.8f, r * 0.56f)
        drawVeinedLeaf(cx + r * 0.18f, cy + r * 0.30f, 0.9f, r * 0.52f)
        // Sharp thorn/tendril spear tip
        drawCircle(color = VineOutline, radius = r * 0.22f, center = Offset(cx + r * 1.12f, cy))
        drawCircle(color = VineLight, radius = r * 0.14f, center = Offset(cx + r * 1.12f, cy))
    }
}

private fun DrawScope.drawFacetedBoulder(cx: Float, cy: Float, r: Float, spinRad: Float, magma: Boolean) {
    rotate(Math.toDegrees(spinRad.toDouble()).toFloat(), pivot = Offset(cx, cy)) {
        val rock = Path().apply {
            moveTo(cx + r * 0.95f, cy - r * 0.18f)
            lineTo(cx + r * 0.42f, cy - r * 0.92f)
            lineTo(cx - r * 0.48f, cy - r * 0.80f)
            lineTo(cx - r * 0.98f, cy + r * 0.05f)
            lineTo(cx - r * 0.58f, cy + r * 0.88f)
            lineTo(cx + r * 0.50f, cy + r * 0.78f)
            close()
        }
        drawPath(rock, color = RockDark)
        // Upper lit facet
        val topFacet = Path().apply {
            moveTo(cx + r * 0.95f, cy - r * 0.18f)
            lineTo(cx + r * 0.42f, cy - r * 0.92f)
            lineTo(cx - r * 0.48f, cy - r * 0.80f)
            lineTo(cx - r * 0.12f, cy - r * 0.05f)
            close()
        }
        drawPath(topFacet, color = RockLight)
        // Bright rim highlight
        drawLine(RockRim, Offset(cx + r * 0.42f, cy - r * 0.92f), Offset(cx - r * 0.48f, cy - r * 0.80f), strokeWidth = 3.2f)
        // Glowing fissure cracks
        val crackCol = if (magma) LavaOrange else RockRim.copy(alpha = 0.7f)
        drawLine(crackCol, Offset(cx - r * 0.35f, cy - r * 0.1f), Offset(cx + r * 0.15f, cy + r * 0.18f), strokeWidth = 2.8f)
        drawLine(if (magma) LavaYellow else Color.White.copy(alpha = 0.45f), Offset(cx + r * 0.15f, cy + r * 0.18f), Offset(cx + r * 0.52f, cy + r * 0.55f), strokeWidth = 2.0f)
        drawPath(rock, color = RockOutline, style = Stroke(width = 3.8f, join = StrokeJoin.Round))
    }
}

// ── 2. Persistent Multi-Element Animated Zones (All 10+10 Combos!) ───────────

internal fun DrawScope.drawElementZone2D(z: ElementZone, time: Float) {
    val fade = (z.life / z.maxLife).coerceIn(0f, 1f)
    val elems = z.elements.ifEmpty { inferElementsFromName(z.name) }
    val hasKim = ElementType.KIM in elems
    val hasMoc = ElementType.MOC in elems
    val hasThuy = ElementType.THUY in elems
    val hasHoa = ElementType.HOA in elems
    val hasTho = ElementType.THO in elems
    val isSteam = (hasThuy && hasHoa) || z.name.contains("Hơi") || z.name.contains("Tro")
    val isMud = (hasThuy && hasTho) || z.name.contains("Bùn") || z.name.contains("Đầm Lầy")
    val isLava = (hasHoa && hasTho) || z.name.contains("Nham") || z.name.contains("Than") || z.name.contains("Suối Lửa")
    val isStorm = z.name.contains("Lôi Bão") || z.name.contains("Bão Tố") || elems.size >= 3

    val cx = z.x
    val cy = z.y
    val r = z.radius
    val phase = time + z.id * 0.9f

    // Base glowing aura pool
    drawCircle(
        brush = Brush.radialGradient(
            listOf(z.color.copy(alpha = 0.36f * fade), z.color.copy(alpha = 0.14f * fade), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.15f
        ),
        radius = r * 1.15f,
        center = Offset(cx, cy)
    )

    // Layer A: THỔ / MUD / LAVA base ring
    if (hasTho || isMud || isLava) {
        val poolCol = when {
            isLava -> LavaRed
            isMud -> Color(0xFF4E342E)
            else -> RockDark
        }
        val rimCol = when {
            isLava -> LavaOrange
            isMud -> Color(0xFF8D6E63)
            else -> RockMid
        }
        drawCircle(color = poolCol.copy(alpha = 0.56f * fade), radius = r * 0.90f, center = Offset(cx, cy))
        drawCircle(color = rimCol.copy(alpha = 0.85f * fade), radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(width = 6f))
        if (isLava) {
            // Bubbling glowing lava veins
            for (i in 0 until 6) {
                val a = i * 1.05f + phase * 0.2f
                val bx = cx + cos(a) * r * (0.28f + (i % 3) * 0.19f)
                val by = cy + sin(a) * r * (0.24f + (i % 2) * 0.24f)
                val br = (8f + 5f * abs(sin(phase * 4f + i * 2f))) * fade
                drawCircle(color = LavaOrange.copy(alpha = 0.82f * fade), radius = br, center = Offset(bx, by))
                drawCircle(color = LavaYellow.copy(alpha = 0.90f * fade), radius = br * 0.45f, center = Offset(bx, by))
            }
        }
        // Erupting perimeter rock spikes (Earth ref!)
        drawEarthSpikesArc(cx, cy, r * 0.72f, 6, phase, fade, magma = isLava)
    }

    // Layer B: THỦY stylized dark-outlined curling wave arcs & droplets
    if (hasThuy) {
        rotate(degrees = phase * 48f, pivot = Offset(cx, cy)) {
            for (i in 0 until 3) {
                val start = i * 120f
                val rectSize = Size(r * 1.82f, r * 1.82f)
                val topLeft = Offset(cx - r * 0.91f, cy - r * 0.91f)
                drawArc(WaterOutline.copy(alpha = 0.85f * fade), start, 78f, false, topLeft, rectSize, style = Stroke(width = 18f, cap = StrokeCap.Round))
                drawArc(WaterDeep.copy(alpha = 0.9f * fade), start, 74f, false, topLeft, rectSize, style = Stroke(width = 12f, cap = StrokeCap.Round))
                drawArc(WaterTeal.copy(alpha = 0.95f * fade), start + 6f, 56f, false, topLeft, rectSize, style = Stroke(width = 7f, cap = StrokeCap.Round))
                drawArc(WaterFoam.copy(alpha = fade), start + 18f, 30f, false, topLeft, rectSize, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }
        }
        // Bobbing outlined water droplets
        for (i in 0 until 6) {
            val a = phase * 1.5f + i * 1.05f
            val dx = cx + cos(a) * r * 0.62f
            val dy = cy + sin(a) * r * 0.62f + sin(phase * 7f + i) * 5f
            drawCircle(color = WaterFoam.copy(alpha = 0.9f * fade), radius = 6f, center = Offset(dx, dy))
            drawCircle(color = WaterOutline.copy(alpha = 0.85f * fade), radius = 6f, center = Offset(dx, dy), style = Stroke(width = 2f))
        }
    }

    // Layer C: MỘC braided beanstalk vine wreath + veined leaves + spiral tendrils
    if (hasMoc) {
        drawBraidedVineRing(cx, cy, r * 0.88f, phase, fade, leafCount = if (elems.size >= 3) 8 else 6)
    }

    // Layer D: HỎA stylized glowing cel-shaded flame sheets + charred grass blades (matching reference screenshots!)
    if (hasHoa) {
        drawFireGrassPatch2D(cx, cy, r, phase, fade, dense = elems.size >= 3)
    }

    // Layer E: KIM silky layered monochrome/cyan swirling wind ribbons
    if (hasKim) {
        drawWindVortexRings(cx, cy, r * 0.92f, phase, fade, accent = if (hasHoa) FireGold else WindMid)
    }

    // Layer F: Billowing white anime steam clouds (Hơi Nước / Chưng Hơi Lâm / Tro Lửa)
    if (isSteam) {
        for (i in 0 until 5) {
            val a = phase * 0.9f + i * 1.25f
            val sx = cx + cos(a) * r * 0.42f
            val sy = cy + sin(a) * r * 0.34f - (abs(sin(phase * 2.5f + i)) * 18f)
            val sr = (20f + 10f * sin(phase * 3f + i)) * fade
            drawCircle(color = Color.White.copy(alpha = 0.42f * fade), radius = sr, center = Offset(sx, sy))
            drawCircle(color = Color(0xFFCFD8DC).copy(alpha = 0.32f * fade), radius = sr, center = Offset(sx, sy), style = Stroke(width = 2f))
        }
    }

    // Layer G: Central crackling earth/energy orb (center motif from Earth ref!) for 3-element & storm zones
    if (isStorm) {
        drawCracklingOrb(cx, cy, r * 0.30f, z.color, phase, fade)
    }
}

// ── 3. One-Shot Dramatic 2D Spell Bursts (All 5 Base + 20 Reactions!) ────────

internal fun DrawScope.drawElementBurst2D(b: ElementSpellBurst, time: Float) {
    val progress = (1f - b.life / b.maxLife).coerceIn(0f, 1f)
    val fade = (b.life / b.maxLife).coerceIn(0f, 1f)
    val r = b.radius * (0.35f + 0.72f * progress)

    when (b.kind) {
        ElementBurstKind.FIRE_JET -> {
            // Sweeping fan of 3 cel-shaded fireballs shooting forward!
            rotate(Math.toDegrees(b.angleRad.toDouble()).toFloat(), pivot = Offset(b.x, b.y)) {
                val dist = b.radius * (0.2f + 0.85f * progress)
                drawCelShadedFireball(b.x + dist, b.y, 0f, (24f + 10f * fade), time * 1.4f + b.seed)
                drawCelShadedFireball(b.x + dist * 0.82f, b.y - 34f * progress, -14f, 18f * fade, time * 1.6f + b.seed + 1f)
                drawCelShadedFireball(b.x + dist * 0.82f, b.y + 34f * progress, 14f, 18f * fade, time * 1.6f + b.seed + 2f)
            }
        }
        ElementBurstKind.WATER_WAVE -> {
            // Giant curling stylized pixel tsunami wave arc + bouncing droplets + tiny leaping fish silhouette!
            drawGiantWaterWaveBurst(b.x, b.y, b.angleRad, r, progress, fade)
        }
        ElementBurstKind.WIND_SWIRL -> {
            drawWindVortexRings(b.x, b.y, r * 1.15f, time * 1.4f + b.seed, fade, accent = b.primaryColor)
        }
        ElementBurstKind.VINE_SNARE -> {
            // Expanding braided beanstalk ring + erupting veined leaves & curly tendrils
            drawBraidedVineRing(b.x, b.y, r, time + b.seed, fade, leafCount = 10)
            for (i in 0 until 6) {
                val a = (i / 6f) * (PI * 2f).toFloat() + b.seed * 0.5f
                drawVeinedLeaf(b.x + cos(a) * r * 0.72f, b.y + sin(a) * r * 0.72f, a, 24f * fade)
            }
        }
        ElementBurstKind.EARTH_SPIKES -> {
            // Diagonal row of shaded jagged rock spikes bursting out + stone impact pillar!
            drawEarthSpikesBurst(b.x, b.y, r, progress, fade, magma = false)
        }
        ElementBurstKind.LAVA_PILLAR -> {
            // Fiery magma pillar shooting upward from dark cracked rubble (Earth ref right motif!)
            drawEarthSpikesBurst(b.x, b.y, r * 0.9f, progress, fade, magma = true)
            drawVerticalPillar(b.x, b.y, width = r * 0.34f, height = r * 1.75f * (0.4f + 0.6f * sin(progress * PI.toFloat())), isLava = true, fade = fade, time = time)
        }
        ElementBurstKind.STONE_PILLAR -> {
            // Tan stone beam pillar + blazing white ground impact rays (Earth ref left motif!)
            drawVerticalPillar(b.x, b.y, width = r * 0.28f, height = r * 1.85f * (0.45f + 0.55f * sin(progress * PI.toFloat())), isLava = false, fade = fade, time = time)
        }
        ElementBurstKind.CRACKLING_ORB -> {
            // Floating earth/storm core wrapped in perpendicular white orbital rings & cyan electric arcs (Earth ref center!)
            drawCracklingOrb(b.x, b.y - 16f, r * 0.58f, b.primaryColor, time * 1.6f + b.seed, fade)
        }
        ElementBurstKind.STEAM_BILLOW -> {
            for (i in 0 until 8) {
                val a = (i / 8f) * (PI * 2f).toFloat() + b.seed * 0.3f
                val d = r * (0.28f + 0.55f * progress)
                val sx = b.x + cos(a) * d
                val sy = b.y + sin(a) * d - progress * 28f
                val sr = (22f + 22f * progress) * fade
                drawCircle(color = Color.White.copy(alpha = 0.65f * fade), radius = sr, center = Offset(sx, sy))
                drawCircle(color = Color(0xFFB0BEC5).copy(alpha = 0.55f * fade), radius = sr, center = Offset(sx, sy), style = Stroke(width = 2.6f))
            }
        }
        ElementBurstKind.MUD_ERUPTION -> {
            for (i in 0 until 9) {
                val a = (i / 9f) * (PI * 2f).toFloat() + b.seed * 0.4f
                val d = r * (0.22f + 0.72f * progress)
                val mx = b.x + cos(a) * d
                val my = b.y + sin(a) * d - sin(progress * PI.toFloat()) * 24f
                drawCircle(color = Color(0xFF5D4037).copy(alpha = 0.88f * fade), radius = (11f + (i % 3) * 4f) * fade, center = Offset(mx, my))
                drawCircle(color = RockOutline.copy(alpha = 0.82f * fade), radius = (11f + (i % 3) * 4f) * fade, center = Offset(mx, my), style = Stroke(width = 2.4f))
            }
            drawEarthSpikesBurst(b.x, b.y, r * 0.82f, progress, fade, magma = false)
        }
        ElementBurstKind.TORNADO_CYCLONE -> {
            // Tall stacked swirling wind cyclone rings rising from ground
            val rings = 5
            for (i in 0 until rings) {
                val yOff = -i * 22f * (0.5f + 0.5f * progress)
                val rx = r * (0.34f + i * 0.14f)
                val ry = rx * 0.36f
                rotate(degrees = (if (i % 2 == 0) 1f else -1f) * time * 260f + i * 35f, pivot = Offset(b.x, b.y + yOff)) {
                    drawOval(
                        color = b.primaryColor.copy(alpha = 0.48f * fade),
                        topLeft = Offset(b.x - rx, b.y + yOff - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 9f * fade)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.85f * fade),
                        topLeft = Offset(b.x - rx * 0.94f, b.y + yOff - ry * 0.94f),
                        size = Size(rx * 1.88f, ry * 1.88f),
                        style = Stroke(width = 3.2f * fade)
                    )
                }
            }
        }
        ElementBurstKind.STORM_TEMPEST -> {
            // Ultimate composite: Giant wave crest + cyclone ribbons + crackling energy orb!
            drawGiantWaterWaveBurst(b.x, b.y, b.angleRad, r * 0.95f, progress, fade)
            drawWindVortexRings(b.x, b.y, r * 1.15f, time * 1.8f + b.seed, fade, accent = b.secondaryColor)
            drawCracklingOrb(b.x, b.y - 12f, r * 0.38f, b.primaryColor, time * 2f, fade)
        }
        ElementBurstKind.WIND_SPHERE_BLAST -> {
            drawWindSphereBlast2D(b.x, b.y, b.angleRad, b.radius, progress, fade, time + b.seed)
        }
        ElementBurstKind.WATER_CONE_BLAST -> {
            drawWaterConeBlast2D(b.x, b.y, b.angleRad, b.radius, progress, fade, time + b.seed)
        }
        ElementBurstKind.WATER_CRYSTAL_LAUNCH -> {
            drawWaterCrystalLaunch2D(b.x, b.y, b.radius, progress, fade, time + b.seed)
        }
        ElementBurstKind.TSUNAMI_CRASH -> {
            drawTsunamiCrashBurst2D(b.x, b.y, b.angleRad, b.radius, progress, fade, time + b.seed)
        }
    }
}

// ── 4. Status Effects Drawn Directly on Enemies ──────────────────────────────

internal fun DrawScope.drawRootedVinesOnEnemy(e: EnemyEntity, time: Float) {
    if (e.rootTimer <= 0f) return
    val pulse = 0.5f + 0.5f * sin(time * 8f)
    val rx = e.radius * 1.25f
    val ry = e.radius * 0.65f
    // Two criss-crossing braided green beanstalk vines wrapping the enemy!
    for (s in -1..1 step 2) {
        val vine = Path().apply {
            moveTo(e.x - rx, e.y + ry * 0.8f * s)
            cubicTo(e.x - rx * 0.2f, e.y - ry * 0.9f * s, e.x + rx * 0.3f, e.y + ry * 0.9f * s, e.x + rx, e.y - ry * 0.5f * s)
        }
        drawPath(vine, color = VineOutline, style = Stroke(width = 10f, cap = StrokeCap.Round))
        drawPath(vine, color = if (s > 0) VineMid else VineShadow, style = Stroke(width = 6f, cap = StrokeCap.Round))
        drawPath(vine, color = VineLight, style = Stroke(width = 2.0f, cap = StrokeCap.Round))
    }
    drawVeinedLeaf(e.x - rx * 0.82f, e.y - ry * 0.15f, -2.2f + pulse * 0.2f, 15f)
    drawVeinedLeaf(e.x + rx * 0.82f, e.y + ry * 0.10f, 0.5f - pulse * 0.2f, 15f)
}

internal fun DrawScope.drawSlowWaterRippleOnEnemy(e: EnemyEntity, time: Float) {
    if (e.slowTimer <= 0f) return
    val ry = e.radius * 0.42f
    val rx = e.radius * (1.15f + 0.14f * sin(time * 6f))
    drawOval(
        color = WaterOutline.copy(alpha = 0.72f),
        topLeft = Offset(e.x - rx, e.y + e.radius * 0.25f - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 5f)
    )
    drawOval(
        color = WaterFoam.copy(alpha = 0.82f),
        topLeft = Offset(e.x - rx * 0.96f, e.y + e.radius * 0.25f - ry * 0.96f),
        size = Size(rx * 1.92f, ry * 1.92f),
        style = Stroke(width = 2.2f)
    )
}

// ── 5. Shared Hand-Crafted 2D Drawing Primitives ─────────────────────────────

private fun DrawScope.drawUprightCelFlame(cx: Float, baseY: Float, width: Float, height: Float, time: Float, alpha: Float = 1f) {
    val sway = sin(time * 16f) * (width * 0.30f)
    val sway2 = cos(time * 13f + 0.9f) * (width * 0.22f)

    // Soft radiant crimson-orange outer halo
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFF4D00).copy(alpha = 0.44f * alpha), Color(0xFFFF2200).copy(alpha = 0.14f * alpha), Color.Transparent),
            center = Offset(cx, baseY - height * 0.36f),
            radius = maxOf(width * 1.25f, height * 0.72f)
        ),
        topLeft = Offset(cx - width * 1.1f, baseY - height * 1.05f),
        size = Size(width * 2.2f, height * 1.25f)
    )

    // Outer jagged crimson-orange flame sheet with dual flickering tongues
    val outer = Path().apply {
        moveTo(cx - width * 0.58f, baseY + 3f)
        cubicTo(cx - width * 0.85f, baseY - height * 0.45f, cx - width * 0.46f, baseY - height * 0.74f, cx - width * 0.28f + sway2 * 0.7f, baseY - height * 0.78f)
        lineTo(cx - width * 0.12f + sway * 0.4f, baseY - height * 0.54f)
        cubicTo(cx - width * 0.16f, baseY - height * 0.78f, cx + width * 0.04f, baseY - height * 0.92f, cx + sway, baseY - height * 1.08f)
        cubicTo(cx + width * 0.24f, baseY - height * 0.80f, cx + width * 0.38f, baseY - height * 0.68f, cx + width * 0.32f + sway2, baseY - height * 0.72f)
        cubicTo(cx + width * 0.58f, baseY - height * 0.52f, cx + width * 0.82f, baseY - height * 0.36f, cx + width * 0.58f, baseY + 3f)
        quadraticTo(cx, baseY + width * 0.20f, cx - width * 0.58f, baseY + 3f)
        close()
    }
    drawPath(outer, color = Color(0xFFFF3600).copy(alpha = 0.92f * alpha))

    // Bright mid orange-amber sheet
    val mid = Path().apply {
        moveTo(cx - width * 0.40f, baseY + 1f)
        cubicTo(cx - width * 0.58f, baseY - height * 0.36f, cx - width * 0.20f, baseY - height * 0.68f, cx + sway * 0.72f, baseY - height * 0.88f)
        cubicTo(cx + width * 0.30f, baseY - height * 0.62f, cx + width * 0.55f, baseY - height * 0.32f, cx + width * 0.40f, baseY + 1f)
        close()
    }
    drawPath(mid, color = Color(0xFFFF9800).copy(alpha = 0.95f * alpha))

    // Luminous yellow-gold inner tongue
    val gold = Path().apply {
        moveTo(cx - width * 0.25f, baseY)
        cubicTo(cx - width * 0.34f, baseY - height * 0.28f, cx + sway * 0.35f, baseY - height * 0.54f, cx + sway * 0.45f, baseY - height * 0.68f)
        cubicTo(cx + width * 0.28f, baseY - height * 0.42f, cx + width * 0.26f, baseY - height * 0.20f, cx + width * 0.24f, baseY)
        close()
    }
    drawPath(gold, color = Color(0xFFFFE042).copy(alpha = 0.96f * alpha))

    // Incandescent pale yellow-white core
    drawOval(
        color = Color(0xFFFFFBE0).copy(alpha = 0.95f * alpha),
        topLeft = Offset(cx - width * 0.17f, baseY - height * 0.34f),
        size = Size(width * 0.34f, height * 0.32f)
    )
}

private fun DrawScope.drawFireGrassPatch2D(cx: Float, cy: Float, r: Float, time: Float, fade: Float, dense: Boolean) {
    // Warm orange illumination pool across the ground under burning grass
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFB300).copy(alpha = 0.36f * fade), Color(0xFFFF3D00).copy(alpha = 0.24f * fade), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.25f
        ),
        radius = r * 1.25f,
        center = Offset(cx, cy)
    )

    // Back row of tall licking stylized flames
    val count = if (dense) 10 else 8
    for (i in 0 until count) {
        val a = (i.toFloat() / count) * (PI * 2f).toFloat() + sin(time * 0.8f + i) * 0.08f
        val dist = r * (0.42f + (i % 3) * 0.22f)
        val fx = cx + cos(a) * dist
        val fy = cy + sin(a) * dist * 0.72f
        val fh = (36f + 24f * abs(sin(time * 9.5f + i * 1.7f))) * fade
        val fw = (22f + (i % 3) * 7f) * fade
        drawUprightCelFlame(fx, fy, width = fw, height = fh, time = time + i * 0.7f, alpha = fade)
    }

    // Center blazing wall flame crest
    drawUprightCelFlame(cx - 12f, cy + 4f, width = 34f * fade, height = (60f + 16f * sin(time * 13f)) * fade, time = time * 1.2f, alpha = fade)
    drawUprightCelFlame(cx + 16f, cy + 10f, width = 28f * fade, height = (52f + 14f * cos(time * 11f)) * fade, time = time * 1.1f + 1f, alpha = fade)

    // Iconic dark charred grass blade silhouettes overlapping the flame base (signature depth from attached screenshots!)
    val grassDark = Color(0xFF281908).copy(alpha = 0.82f * fade)
    val grassEdge = Color(0xFF5A3109).copy(alpha = 0.65f * fade)
    val blades = if (dense) 16 else 12
    for (i in 0 until blades) {
        val bx = cx + sin(i * 2.3f) * r * 0.76f
        val by = cy + cos(i * 1.9f) * r * 0.42f + 8f
        val bh = (18f + (i % 4) * 7f) * fade
        val lean = sin(time * 5.2f + i * 1.3f) * 6f + (i % 2 * 2 - 1) * 5f
        val blade = Path().apply {
            moveTo(bx - 3.6f, by)
            quadraticTo(bx + lean * 0.4f, by - bh * 0.55f, bx + lean, by - bh)
            quadraticTo(bx + lean * 0.4f + 2f, by - bh * 0.5f, bx + 3.6f, by)
            close()
        }
        drawPath(blade, color = grassDark)
        drawLine(grassEdge, Offset(bx + 1f, by - 2f), Offset(bx + lean, by - bh), strokeWidth = 1.1f)
    }

    // Rising bright glowing ember sparks popping out of the fire
    for (s in 0 until 7) {
        val rise = ((time * 1.35f + s * 0.27f) % 1f)
        val sx = cx + sin(s * 3.1f + time * 2.6f) * r * 0.68f
        val sy = cy + 6f - rise * 78f * fade
        val sr = (3.4f + (s % 2) * 1.8f) * (1f - rise * 0.45f) * fade
        drawCircle(color = Color(0xFFFF6D00).copy(alpha = 0.65f * (1f - rise) * fade), radius = sr * 1.8f, center = Offset(sx, sy))
        drawCircle(color = Color(0xFFFFF6B0).copy(alpha = 0.96f * (1f - rise * 0.6f) * fade), radius = sr, center = Offset(sx, sy))
    }
}

internal fun DrawScope.drawFlameBreathCone2D(player: PlayerState, time: Float) {
    if (!player.isBreathingFire) return
    val angleDeg = Math.toDegrees(player.fireBreathAngle.toDouble()).toFloat()
    val ox = player.x
    val oy = player.y - 6f
    val grow = (player.fireBreathHoldSec / 2.6f).coerceIn(0f, 1f)
    val thickness = 1f + grow * 0.72f
    val range = player.fireBreathRange
    val halfSpread = kotlin.math.tan(player.fireBreathHalfAngleRad.toDouble()).toFloat() * range

    rotate(angleDeg, pivot = Offset(ox, oy)) {
        // 1. Wide warm ambient ground glow illuminating the widening cone area
        val glowCone = Path().apply {
            moveTo(ox + 10f, oy)
            lineTo(ox + range * 1.06f, oy - halfSpread * 1.18f)
            quadraticTo(ox + range * 1.18f, oy, ox + range * 1.06f, oy + halfSpread * 1.18f)
            close()
        }
        drawPath(
            glowCone,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFFF9800).copy(alpha = 0.45f + grow * 0.14f), Color(0xFFFF3D00).copy(alpha = 0.28f + grow * 0.14f), Color.Transparent),
                startX = ox,
                endX = ox + range * 1.18f
            )
        )

        // 2. Outer roaring jagged crimson-orange flame jet cone
        val f1 = sin(time * 32f) * (14f * thickness)
        val f2 = cos(time * 28f + 1.2f) * (16f * thickness)
        val f3 = sin(time * 24f + 2.4f) * (18f * thickness)
        val outerCone = Path().apply {
            moveTo(ox + 18f, oy - 8f * thickness)
            lineTo(ox + range * 0.36f, oy - halfSpread * 0.46f + f1 * 0.4f)
            lineTo(ox + range * 0.62f, oy - halfSpread * 0.68f - f2 * 0.5f)
            lineTo(ox + range * 0.88f, oy - halfSpread * 0.92f + f3 * 0.5f)
            lineTo(ox + range * 1.04f + f1, oy - halfSpread * 0.35f)
            lineTo(ox + range * 0.94f - f2, oy)
            lineTo(ox + range * 1.06f + f3, oy + halfSpread * 0.36f)
            lineTo(ox + range * 0.86f, oy + halfSpread * 0.90f - f1 * 0.5f)
            lineTo(ox + range * 0.58f, oy + halfSpread * 0.64f + f2 * 0.5f)
            lineTo(ox + range * 0.34f, oy + halfSpread * 0.44f - f3 * 0.4f)
            lineTo(ox + 18f, oy + 8f * thickness)
            close()
        }
        drawPath(
            outerCone,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFFFD633), Color(0xFFFF6D00), Color(0xFFE62B00).copy(alpha = 0.88f), Color(0xFFBF1600).copy(alpha = 0.15f)),
                startX = ox + 18f,
                endX = ox + range * 1.08f
            )
        )

        // 3. Mid blazing amber-gold flame tongues streaming outward
        val midCone = Path().apply {
            moveTo(ox + 20f, oy - 5f * thickness)
            lineTo(ox + range * 0.42f, oy - halfSpread * 0.34f - f2 * 0.35f)
            lineTo(ox + range * 0.78f + f1 * 0.7f, oy - halfSpread * 0.52f)
            lineTo(ox + range * 0.88f + f3 * 0.6f, oy)
            lineTo(ox + range * 0.76f - f2 * 0.7f, oy + halfSpread * 0.50f)
            lineTo(ox + range * 0.40f, oy + halfSpread * 0.34f + f1 * 0.35f)
            lineTo(ox + 20f, oy + 5f * thickness)
            close()
        }
        drawPath(
            midCone,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFFFFBE0), Color(0xFFFFDD3A), Color(0xFFFF8C00).copy(alpha = 0.88f), Color.Transparent),
                startX = ox + 20f,
                endX = ox + range * 0.92f
            )
        )

        // 4. White-hot roaring core nozzle jet growing thicker over hold time
        val nozzleH = 44f * thickness
        drawOval(
            brush = Brush.horizontalGradient(
                listOf(Color.White, Color(0xFFFFF6A8), Color(0xFFFFB300).copy(alpha = 0f)),
                startX = ox + 16f,
                endX = ox + range * (0.50f + grow * 0.10f)
            ),
            topLeft = Offset(ox + 16f, oy - nozzleH * 0.5f),
            size = Size(range * 0.44f, nozzleH)
        )

        // 5. Flying stylized licking flame tongues & hot glowing spark streaks growing denser & larger
        val puffCount = 8 + (grow * 6f).toInt()
        for (i in 0 until puffCount) {
            val flow = ((time * 3.8f + i * (1f / puffCount)) % 1f)
            val px = ox + 28f + flow * (range * 0.92f)
            val lane = ((i % 5) - 2) * 0.24f
            val py = oy + lane * flow * halfSpread * 1.65f + sin(time * 24f + i * 1.9f) * (9f * thickness)
            val pr = (13f + flow * (18f + grow * 14f)) * thickness * (1f - flow * 0.45f)
            drawCircle(color = Color(0xFFFF5E00).copy(alpha = 0.78f * (1f - flow * 0.65f)), radius = pr, center = Offset(px, py))
            drawCircle(color = Color(0xFFFFE566).copy(alpha = 0.88f * (1f - flow * 0.72f)), radius = pr * 0.56f, center = Offset(px, py))
            drawCircle(color = Color(0xFFFFFDE6).copy(alpha = 0.90f * (1f - flow * 0.82f)), radius = pr * 0.26f, center = Offset(px, py))
        }
        val streakCount = 10 + (grow * 6f).toInt()
        for (s in 0 until streakCount) {
            val flow = ((time * 4.5f + s * 0.19f) % 1f)
            val sx = ox + 24f + flow * range
            val sy = oy + sin(s * 2.7f) * flow * halfSpread * 0.96f
            drawLine(
                color = Color(0xFFFFF4A8).copy(alpha = 0.92f * (1f - flow)),
                start = Offset(sx - (12f + grow * 8f), sy),
                end = Offset(sx + 6f, sy),
                strokeWidth = (3.2f + grow * 1.4f) * (1f - flow * 0.4f),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawVeinedLeaf(x: Float, y: Float, angleRad: Float, size: Float) {
    withTransform({ rotate(Math.toDegrees(angleRad.toDouble()).toFloat(), pivot = Offset(x, y)) }) {
        val leaf = Path().apply {
            moveTo(x, y)
            cubicTo(x + size * 0.3f, y - size * 0.58f, x + size * 0.95f, y - size * 0.42f, x + size, y)
            cubicTo(x + size * 0.95f, y + size * 0.42f, x + size * 0.3f, y + size * 0.58f, x, y)
            close()
        }
        drawPath(leaf, color = LeafMid)
        drawLine(LeafDark, Offset(x + 2f, y), Offset(x + size * 0.88f, y), strokeWidth = 1.8f)
        drawLine(VineLight.copy(alpha = 0.75f), Offset(x + size * 0.35f, y - 1f), Offset(x + size * 0.58f, y - size * 0.22f), strokeWidth = 1.3f)
        drawPath(leaf, color = VineOutline, style = Stroke(width = 2.2f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawBraidedVineRing(cx: Float, cy: Float, r: Float, time: Float, fade: Float, leafCount: Int) {
    // 2 braided sinusoidal green rings with dark cartoon outlines (Beanstalk ref!)
    val steps = 28
    val p1 = Path()
    val p2 = Path()
    for (i in 0..steps) {
        val a = (i.toFloat() / steps) * (PI * 2f).toFloat()
        val wave = sin(a * 5f + time * 2.8f) * 7f
        val r1 = r + wave
        val r2 = r - wave
        val x1 = cx + cos(a) * r1; val y1 = cy + sin(a) * r1
        val x2 = cx + cos(a) * r2; val y2 = cy + sin(a) * r2
        if (i == 0) { p1.moveTo(x1, y1); p2.moveTo(x2, y2) } else { p1.lineTo(x1, y1); p2.lineTo(x2, y2) }
    }
    p1.close(); p2.close()

    drawPath(p2, color = VineOutline.copy(alpha = 0.9f * fade), style = Stroke(width = 12f))
    drawPath(p2, color = VineShadow.copy(alpha = 0.95f * fade), style = Stroke(width = 7.5f))
    drawPath(p1, color = VineOutline.copy(alpha = 0.9f * fade), style = Stroke(width = 13f))
    drawPath(p1, color = VineMid.copy(alpha = 0.95f * fade), style = Stroke(width = 8f))
    drawPath(p1, color = VineLight.copy(alpha = 0.9f * fade), style = Stroke(width = 2.8f))

    // Veined heart-shaped leaves & curly spiral tendrils
    for (i in 0 until leafCount) {
        val a = (i.toFloat() / leafCount) * (PI * 2f).toFloat() + sin(time * 2f + i) * 0.08f
        val lx = cx + cos(a) * (r + 3f)
        val ly = cy + sin(a) * (r + 3f)
        drawVeinedLeaf(lx, ly, a + (if (i % 2 == 0) 0.55f else -0.55f), 20f * fade)
        if (i % 2 == 0) {
            // Curly green tendril spiral
            val tx = cx + cos(a + 0.3f) * (r - 12f)
            val ty = cy + sin(a + 0.3f) * (r - 12f)
            drawArc(
                color = VineLight.copy(alpha = 0.9f * fade),
                startAngle = Math.toDegrees(a.toDouble()).toFloat(),
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(tx - 9f, ty - 9f),
                size = Size(18f, 18f),
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawWindVortexRings(cx: Float, cy: Float, r: Float, time: Float, fade: Float, accent: Color) {
    // Layered wispy concentric wind swirls with silky white specular arcs (Wind swirls ref!)
    for (layer in 0..2) {
        val lr = r * (0.42f + layer * 0.27f)
        val rotDeg = (if (layer % 2 == 0) 1f else -1f) * time * (160f + layer * 45f)
        rotate(degrees = rotDeg, pivot = Offset(cx, cy)) {
            val rect = Size(lr * 2f, lr * 1.48f)
            val tl = Offset(cx - lr, cy - lr * 0.74f)
            drawArc(WindMist.copy(alpha = 0.36f * fade), 0f, 240f, false, tl, rect, style = Stroke(width = 14f * fade, cap = StrokeCap.Round))
            drawArc(accent.copy(alpha = 0.65f * fade), 20f, 200f, false, tl, rect, style = Stroke(width = 6.5f * fade, cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = 0.92f * fade), 40f, 145f, false, tl, rect, style = Stroke(width = 3.0f * fade, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawGiantWaterWaveBurst(cx: Float, cy: Float, angleRad: Float, r: Float, progress: Float, fade: Float) {
    rotate(Math.toDegrees(angleRad.toDouble()).toFloat(), pivot = Offset(cx, cy)) {
        val shift = r * 0.3f * progress
        val w = r * 1.15f
        val h = r * 0.92f
        val bx = cx - w * 0.35f + shift
        val by = cy + h * 0.35f

        val wave = Path().apply {
            moveTo(bx - w * 0.6f, by)
            quadraticTo(bx - w * 0.05f, by - h * 0.2f, bx + w * 0.1f, by - h * 0.78f)
            cubicTo(bx + w * 0.3f, by - h * 1.25f, bx + w * 0.98f, by - h * 1.12f, bx + w * 0.88f, by - h * 0.42f)
            cubicTo(bx + w * 0.8f, by - h * 0.05f, bx + w * 0.35f, by - h * 0.32f, bx + w * 0.38f, by)
            close()
        }
        drawPath(wave, color = WaterDeep.copy(alpha = 0.92f * fade))
        drawPath(wave, color = WaterOutline.copy(alpha = 0.95f * fade), style = Stroke(width = 5.5f, join = StrokeJoin.Round))

        // Mid turquoise band
        val teal = Path().apply {
            moveTo(bx - w * 0.35f, by - 4f)
            quadraticTo(bx + w * 0.1f, by - h * 0.32f, bx + w * 0.24f, by - h * 0.72f)
            cubicTo(bx + w * 0.4f, by - h * 1.0f, bx + w * 0.8f, by - h * 0.92f, bx + w * 0.72f, by - h * 0.48f)
            quadraticTo(bx + w * 0.26f, by - h * 0.18f, bx - w * 0.35f, by - 4f)
            close()
        }
        drawPath(teal, color = WaterTeal.copy(alpha = 0.92f * fade))

        // White foamy crest cap
        val foam = Path().apply {
            moveTo(bx + w * 0.14f, by - h * 0.76f)
            cubicTo(bx + w * 0.34f, by - h * 1.22f, bx + w * 0.98f, by - h * 1.10f, bx + w * 0.92f, by - h * 0.46f)
            quadraticTo(bx + w * 0.72f, by - h * 0.28f, bx + w * 0.56f, by - h * 0.58f)
            quadraticTo(bx + w * 0.36f, by - h * 0.90f, bx + w * 0.14f, by - h * 0.76f)
            close()
        }
        drawPath(foam, color = WaterFoam.copy(alpha = fade))
        drawPath(foam, color = WaterOutline.copy(alpha = 0.9f * fade), style = Stroke(width = 3.0f, join = StrokeJoin.Round))

        // Charming tiny pixel fish leaping inside the wave curl (direct tribute to user's wave ref!)
        val fx = bx + w * 0.26f
        val fy = by - h * 0.38f - sin(progress * PI.toFloat()) * 14f
        val fish = Path().apply {
            moveTo(fx + 9f, fy)
            quadraticTo(fx + 1f, fy - 6f, fx - 6f, fy)
            lineTo(fx - 12f, fy - 5f)
            lineTo(fx - 12f, fy + 5f)
            lineTo(fx - 6f, fy)
            quadraticTo(fx + 1f, fy + 6f, fx + 9f, fy)
            close()
        }
        drawPath(fish, color = WaterTeal.copy(alpha = fade))
        drawPath(fish, color = WaterOutline.copy(alpha = 0.9f * fade), style = Stroke(width = 1.8f))

        // Outlined splash droplets
        for (i in 0 until 5) {
            val dx = bx + w * (0.78f + i * 0.08f) + progress * 16f
            val dy = by - h * (0.3f + (i % 3) * 0.26f)
            drawCircle(color = WaterFoam.copy(alpha = fade), radius = (6f - i * 0.6f) * fade, center = Offset(dx, dy))
            drawCircle(color = WaterOutline.copy(alpha = 0.9f * fade), radius = (6f - i * 0.6f) * fade, center = Offset(dx, dy), style = Stroke(width = 2f))
        }
    }
}

private fun DrawScope.drawEarthSpikesBurst(cx: Float, cy: Float, r: Float, progress: Float, fade: Float, magma: Boolean) {
    val rise = sin((progress * 1.1f).coerceAtMost(1f) * PI.toFloat() * 0.85f).coerceIn(0.2f, 1f)
    // Cracked rubble base ellipse
    drawOval(
        color = RockOutline.copy(alpha = 0.78f * fade),
        topLeft = Offset(cx - r * 0.92f, cy - r * 0.14f),
        size = Size(r * 1.84f, r * 0.34f)
    )
    val spikes = listOf(-0.68f to 0.62f, -0.42f to 0.92f, -0.14f to 1.18f, 0.16f to 1.05f, 0.44f to 0.86f, 0.68f to 0.58f)
    spikes.forEachIndexed { idx, (xFrac, hMult) ->
        val sx = cx + r * xFrac
        val baseW = r * 0.18f
        val h = r * 0.78f * hMult * rise
        val tilt = (idx - 2.5f) * 8f
        val spike = Path().apply {
            moveTo(sx - baseW, cy + 8f)
            lineTo(sx + tilt, cy - h)
            lineTo(sx + baseW, cy + 8f)
            close()
        }
        val litSide = Path().apply {
            moveTo(sx, cy + 8f)
            lineTo(sx + tilt, cy - h)
            lineTo(sx + baseW, cy + 8f)
            close()
        }
        drawPath(spike, color = RockDark.copy(alpha = fade))
        drawPath(litSide, color = (if (magma) Color(0xFF9E3A24) else RockLight).copy(alpha = fade))
        drawPath(spike, color = RockOutline.copy(alpha = fade), style = Stroke(width = 3.2f, join = StrokeJoin.Round))
        if (magma) {
            drawLine(LavaOrange.copy(alpha = fade), Offset(sx + tilt * 0.5f, cy - h * 0.55f), Offset(sx, cy), strokeWidth = 2.6f)
            drawLine(LavaYellow.copy(alpha = fade), Offset(sx + tilt * 0.7f, cy - h * 0.72f), Offset(sx + tilt * 0.2f, cy - h * 0.2f), strokeWidth = 1.6f)
        }
    }
}

private fun DrawScope.drawEarthSpikesArc(cx: Float, cy: Float, r: Float, count: Int, time: Float, fade: Float, magma: Boolean) {
    for (i in 0 until count) {
        val a = (i.toFloat() / count) * (PI * 2f).toFloat()
        val sx = cx + cos(a) * r
        val sy = cy + sin(a) * r
        val h = (26f + 8f * abs(sin(time * 2f + i))) * fade
        val spike = Path().apply {
            moveTo(sx - 9f, sy + 4f)
            lineTo(sx + cos(a) * 4f, sy - h)
            lineTo(sx + 9f, sy + 4f)
            close()
        }
        drawPath(spike, color = RockDark.copy(alpha = 0.85f * fade))
        drawPath(
            Path().apply {
                moveTo(sx, sy + 4f); lineTo(sx + cos(a) * 4f, sy - h); lineTo(sx + 9f, sy + 4f); close()
            },
            color = (if (magma) LavaRed else RockLight).copy(alpha = 0.88f * fade)
        )
        drawPath(spike, color = RockOutline.copy(alpha = 0.9f * fade), style = Stroke(width = 2.2f))
    }
}

private fun DrawScope.drawVerticalPillar(cx: Float, baseY: Float, width: Float, height: Float, isLava: Boolean, fade: Float, time: Float) {
    // Ground rubble / blazing radial impact flare spikes at base (Earth ref!)
    val flareCount = 8
    for (i in 0 until flareCount) {
        val a = -PI.toFloat() + (i.toFloat() / (flareCount - 1)) * PI.toFloat()
        val len = width * (1.25f + 0.35f * sin(time * 16f + i * 2f))
        drawLine(
            color = (if (isLava) LavaOrange else Color.White).copy(alpha = 0.88f * fade),
            start = Offset(cx, baseY),
            end = Offset(cx + cos(a) * len, baseY + sin(a) * len * 0.55f),
            strokeWidth = 6f * fade,
            cap = StrokeCap.Round
        )
    }
    val outerCol = if (isLava) LavaRed else RockMid
    val midCol = if (isLava) LavaOrange else RockLight
    val coreCol = if (isLava) LavaYellow else Color.White

    val outer = Path().apply {
        moveTo(cx - width * 0.62f, baseY)
        lineTo(cx - width * 0.24f, baseY - height)
        lineTo(cx + width * 0.24f, baseY - height)
        lineTo(cx + width * 0.62f, baseY)
        close()
    }
    drawPath(outer, color = outerCol.copy(alpha = 0.88f * fade))
    drawPath(
        Path().apply {
            moveTo(cx - width * 0.38f, baseY)
            lineTo(cx - width * 0.14f, baseY - height * 0.94f)
            lineTo(cx + width * 0.14f, baseY - height * 0.94f)
            lineTo(cx + width * 0.38f, baseY)
            close()
        },
        color = midCol.copy(alpha = 0.92f * fade)
    )
    drawRect(
        color = coreCol.copy(alpha = 0.92f * fade),
        topLeft = Offset(cx - width * 0.15f, baseY - height * 0.85f),
        size = Size(width * 0.30f, height * 0.85f)
    )
    drawOval(color = coreCol.copy(alpha = fade), topLeft = Offset(cx - width * 0.55f, baseY - 12f), size = Size(width * 1.1f, 22f))
}

private fun DrawScope.drawCracklingOrb(cx: Float, cy: Float, r: Float, accent: Color, time: Float, fade: Float) {
    // Cracked dark rock core + two perpendicular white orbital rings + cyan electric arcs (Earth ref center!)
    drawCircle(
        brush = Brush.radialGradient(listOf(EarthArcCyan.copy(alpha = 0.45f * fade), accent.copy(alpha = 0.25f * fade), Color.Transparent), center = Offset(cx, cy), radius = r * 2.1f),
        radius = r * 2.1f, center = Offset(cx, cy)
    )
    drawFacetedBoulder(cx, cy, r * 0.72f, time * 1.2f, magma = false)
    // Two tilted crisp white orbital rings
    for (ring in 0..1) {
        rotate(degrees = (ring * 90f) + time * 85f, pivot = Offset(cx, cy)) {
            drawOval(
                color = Color.White.copy(alpha = 0.92f * fade),
                topLeft = Offset(cx - r * 1.45f, cy - r * 0.46f),
                size = Size(r * 2.9f, r * 0.92f),
                style = Stroke(width = 3.2f)
            )
        }
    }
    // Crackling cyan plasma sparks around the orb
    for (i in 0 until 4) {
        val a1 = time * 5f + i * 1.57f
        val a2 = a1 + 0.9f
        val x1 = cx + cos(a1) * r * 0.9f; val y1 = cy + sin(a1) * r * 0.9f
        val xm = cx + cos((a1 + a2) * 0.5f) * r * 1.45f; val ym = cy + sin((a1 + a2) * 0.5f) * r * 1.45f
        val x2 = cx + cos(a2) * r * 0.9f; val y2 = cy + sin(a2) * r * 0.9f
        drawLine(EarthArcCyan.copy(alpha = fade), Offset(x1, y1), Offset(xm, ym), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = fade), Offset(xm, ym), Offset(x2, y2), strokeWidth = 2.0f, cap = StrokeCap.Round)
    }
}

private fun inferElementsFromName(name: String): Set<ElementType> = buildSet {
    if (name.contains("Lửa") || name.contains("Hỏa") || name.contains("Nham") || name.contains("Than") || name.contains("Tro") || name.contains("Suối Lửa") || name.contains("Hơi Nước")) add(ElementType.HOA)
    if (name.contains("Nước") || name.contains("Thủy") || name.contains("Lụt") || name.contains("Bão") || name.contains("Bùn") || name.contains("Đầm Lầy") || name.contains("Hơi Nước") || name.contains("Chưng") || name.contains("Suối Lửa")) add(ElementType.THUY)
    if (name.contains("Phong") || name.contains("Bão") || name.contains("Sa") || name.contains("Lốc") || name.contains("Tro") || name.contains("Lôi")) add(ElementType.KIM)
    if (name.contains("Gai") || name.contains("Lâm") || name.contains("Diệp") || name.contains("Rễ") || name.contains("Đầm Lầy")) add(ElementType.MOC)
    if (name.contains("Sa") || name.contains("Bùn") || name.contains("Nham") || name.contains("Tro") || name.contains("Đầm Lầy") || name.contains("Than") || name.contains("Suối Lửa")) add(ElementType.THO)
}

// ── 6. Traveling Suction Tornado (Phong Long Quyển) ──────────────────────────

internal fun DrawScope.drawTornadoVortex2D(t: TornadoEntity, time: Float) {
    val age = t.maxLife - t.life
    val spawnScale = (age / 0.22f).coerceIn(0f, 1f)
    val endFade = (t.life / 0.35f).coerceIn(0f, 1f)
    val fade = minOf(spawnScale, endFade)
    val cx = t.x
    val cy = t.y
    val sz = t.visualScale
    val isFire = t.isFireSwirl
    val spin = time * (if (isFire) 13.8f else 11.5f) + t.id * 1.7f
    val leanSign = if (t.vx >= 0f) 1f else -1f
    val baseTiltX = (t.vx * 0.14f).coerceIn(-38f, 38f) + sin(time * 9f + t.id) * 9f * sz

    val absCol = t.absorbedElement?.color
    val coreAqua = when {
        isFire -> Color(0xFFFF5900)
        absCol != null -> lerp(Color(0xFF00E5FF), absCol, 0.45f)
        else -> Color(0xFF00E5FF)
    }
    val mintTop = when {
        isFire -> Color(0xFFFFCE26)
        absCol != null -> lerp(Color(0xFF4EFFC6), absCol, 0.38f)
        else -> Color(0xFF4EFFC6)
    }
    val deepCyan = when {
        isFire -> Color(0xFFC41804)
        absCol != null -> lerp(Color(0xFF0088CC), absCol, 0.50f)
        else -> Color(0xFF0088CC)
    }
    val whiteGlow = if (isFire) Color(0xFFFFFCE0) else Color(0xFFEFFFFF)

    // 1. Ground suction pull-radius indicator & inward curved wind/fire streamlines
    val pullR = t.pullRadius * (0.85f + 0.15f * spawnScale)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(coreAqua.copy(alpha = (if (isFire) 0.36f else 0.26f) * fade), coreAqua.copy(alpha = 0.08f * fade), Color.Transparent),
            center = Offset(cx, cy),
            radius = pullR
        ),
        radius = pullR,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = mintTop.copy(alpha = (if (isFire) 0.58f else 0.36f) * fade),
        radius = pullR,
        center = Offset(cx, cy),
        style = Stroke(width = if (isFire) 3.4f else 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 18f), phase = -time * 140f))
    )
    for (i in 0 until 4) {
        val a = spin * 0.7f + i * (PI.toFloat() * 0.5f)
        val rStart = pullR * 0.90f
        val rMid = pullR * 0.56f
        val rEnd = t.radius * 0.42f
        val pullPath = Path().apply {
            moveTo(cx + cos(a) * rStart, cy + sin(a) * rStart)
            quadraticTo(
                cx + cos(a + 0.58f) * rMid,
                cy + sin(a + 0.58f) * rMid,
                cx + cos(a + 1.05f) * rEnd,
                cy + sin(a + 1.05f) * rEnd
            )
        }
        drawPath(pullPath, color = whiteGlow.copy(alpha = 0.48f * fade), style = Stroke(width = if (isFire) 4.0f else 3.0f, cap = StrokeCap.Round))
    }

    // 2. Towering ambient glow rising behind the funnel
    val funnelH = 268f * sz * (0.55f + 0.45f * spawnScale)
    drawOval(
        brush = Brush.radialGradient(
            listOf(coreAqua.copy(alpha = (if (isFire) 0.46f else 0.34f) * fade), deepCyan.copy(alpha = 0.20f * fade), Color.Transparent),
            center = Offset(cx + baseTiltX * 0.45f, cy - funnelH * 0.44f),
            radius = funnelH * 0.68f
        ),
        topLeft = Offset(cx + baseTiltX * 0.45f - 118f * sz, cy - funnelH * 0.98f),
        size = Size(236f * sz, funnelH * 1.08f)
    )

    // 3. Swirling dust clouds (warm tan for Wind, charred ash/ember glow + roaring ground flame sheets for Fire!)
    val dustLight = if (isFire) Color(0xFFFF7A26) else Color(0xFFB3947C)
    val dustMid = if (isFire) Color(0xFF7A2D1B) else Color(0xFF8C6C54)
    val dustDark = if (isFire) Color(0xFF3E180F) else Color(0xFF5D4636)
    for (i in 0 until 7) {
        val ang = spin * 0.55f + i * (PI.toFloat() * 2f / 7f)
        val dist = (34f + (i % 3) * 28f) * sz
        val puffX = cx + cos(ang) * dist * 1.25f
        val puffY = cy + sin(ang) * dist * 0.34f + 4f
        val puffR = (20f + (i % 3) * 8f) * sz * fade
        drawCircle(color = dustDark.copy(alpha = 0.42f * fade), radius = puffR * 1.08f, center = Offset(puffX, puffY + 3f))
        drawCircle(color = (if (i % 2 == 0) dustLight else dustMid).copy(alpha = (if (isFire) 0.56f else 0.64f) * fade), radius = puffR, center = Offset(puffX, puffY))
    }
    if (isFire) {
        // Blazing grass-fire flame ring licking up around the Fire Tornado base!
        for (f in 0 until 8) {
            val fa = spin * 0.42f + f * (PI.toFloat() * 2f / 8f)
            val fx = cx + cos(fa) * 58f * sz
            val fy = cy + sin(fa) * 20f * sz + 4f
            drawUprightCelFlame(fx, fy, width = 28f * sz * fade, height = (48f + 22f * abs(sin(time * 12f + f * 1.4f))) * sz * fade, time = time + f, alpha = fade)
        }
    }

    // 4. Towering tapered glowing funnel core body (narrow base -> giant flared top)
    val funnelPath = Path().apply {
        val baseHalfW = 28f * sz * fade
        val topHalfW = 104f * sz * fade
        moveTo(cx - baseHalfW, cy + 6f)
        cubicTo(
            cx - 46f * sz + baseTiltX * 0.3f, cy - funnelH * 0.36f,
            cx - 98f * sz + baseTiltX * 0.72f, cy - funnelH * 0.72f,
            cx - topHalfW + baseTiltX, cy - funnelH
        )
        quadraticTo(
            cx + baseTiltX, cy - funnelH - 22f * sz,
            cx + topHalfW + baseTiltX, cy - funnelH
        )
        cubicTo(
            cx + 88f * sz + baseTiltX * 0.72f, cy - funnelH * 0.72f,
            cx + 50f * sz + baseTiltX * 0.3f, cy - funnelH * 0.36f,
            cx + baseHalfW, cy + 6f
        )
        close()
    }
    drawPath(
        path = funnelPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                mintTop.copy(alpha = (if (isFire) 0.70f else 0.56f) * fade),
                coreAqua.copy(alpha = (if (isFire) 0.78f else 0.68f) * fade),
                deepCyan.copy(alpha = (if (isFire) 0.66f else 0.50f) * fade)
            ),
            startY = cy - funnelH,
            endY = cy + 6f
        )
    )

    // Bright twisting inner vortex column
    val corePath = Path().apply {
        val baseW = 12f * sz * fade
        val topW = 48f * sz * fade
        moveTo(cx - baseW, cy + 2f)
        cubicTo(
            cx - 26f * sz + baseTiltX * 0.35f, cy - funnelH * 0.35f,
            cx - 52f * sz + baseTiltX * 0.72f, cy - funnelH * 0.72f,
            cx - topW + baseTiltX, cy - funnelH * 0.96f
        )
        lineTo(cx + topW + baseTiltX, cy - funnelH * 0.96f)
        cubicTo(
            cx + 42f * sz + baseTiltX * 0.72f, cy - funnelH * 0.72f,
            cx + 22f * sz + baseTiltX * 0.35f, cy - funnelH * 0.35f,
            cx + baseW, cy + 2f
        )
        close()
    }
    drawPath(
        path = corePath,
        brush = Brush.verticalGradient(
            listOf(whiteGlow.copy(alpha = (if (isFire) 0.78f else 0.65f) * fade), coreAqua.copy(alpha = 0.50f * fade), whiteGlow.copy(alpha = 0.32f * fade)),
            startY = cy - funnelH,
            endY = cy
        )
    )

    // 5. Stacked spiraling glowing ribbon bands ascending the funnel
    val layers = if (isFire) 9 else 8
    for (i in 0 until layers) {
        val frac = i.toFloat() / (layers - 1)
        val layerY = cy - 10f - frac * (funnelH - 12f)
        val layerX = cx + baseTiltX * frac + sin(spin * 0.85f + i * 1.15f) * (6f + frac * 10f) * sz
        val rx = (28f + frac * 78f) * sz * (0.65f + 0.35f * spawnScale)
        val ry = rx * (0.28f + frac * 0.06f)
        val ribbonCol = lerp(coreAqua, mintTop, frac)
        val rotDeg = ((time * ((if (isFire) 500f else 420f) - frac * 140f)) * leanSign + i * 68f) % 360f
        val strokeW = (11f + frac * 10f) * sz * fade

        drawArc(
            color = ribbonCol.copy(alpha = (if (isFire) 0.62f else 0.48f) * fade),
            startAngle = rotDeg,
            sweepAngle = 215f,
            useCenter = false,
            topLeft = Offset(layerX - rx, layerY - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = strokeW * 1.45f, cap = StrokeCap.Round)
        )
        drawArc(
            color = lerp(ribbonCol, whiteGlow, 0.35f).copy(alpha = 0.90f * fade),
            startAngle = rotDeg + 20f,
            sweepAngle = 165f,
            useCenter = false,
            topLeft = Offset(layerX - rx * 0.96f, layerY - ry * 0.96f),
            size = Size(rx * 1.92f, ry * 1.92f),
            style = Stroke(width = strokeW * 0.72f, cap = StrokeCap.Round)
        )
        drawArc(
            color = whiteGlow.copy(alpha = 0.94f * fade),
            startAngle = rotDeg + 50f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = Offset(layerX - rx * 0.94f, layerY - ry * 0.94f),
            size = Size(rx * 1.88f, ry * 1.88f),
            style = Stroke(width = (3.4f + frac * 2f) * sz * fade, cap = StrokeCap.Round)
        )
    }

    // 6. Sweeping horizontal crescent blades (fiery orange-gold crescents when Fire Tornado!)
    val bladeSpecs = listOf(
        Triple(0.32f, 118f * sz, 1.0f),
        Triple(0.54f, 134f * sz, -1.0f),
        Triple(0.74f, 112f * sz, 1.0f)
    )
    bladeSpecs.forEachIndexed { idx, (hFrac, span, dir) ->
        val by = cy - funnelH * hFrac + sin(time * 12f + idx * 2.1f) * 8f * sz
        val bx = cx + baseTiltX * hFrac
        val pulseAngle = sin(time * 9f + idx * 2.0f) * 14f * dir
        withTransform({ rotate(pulseAngle, pivot = Offset(bx, by)) }) {
            val slashPath = Path().apply {
                moveTo(bx - span * dir, by + 12f * sz)
                quadraticTo(bx, by - (36f + idx * 4f) * sz, bx + span * 1.08f * dir, by + 8f * sz)
                quadraticTo(bx + span * 0.1f * dir, by - (14f + idx * 3f) * sz, bx - span * dir, by + 12f * sz)
                close()
            }
            drawPath(slashPath, color = coreAqua.copy(alpha = (if (isFire) 0.80f else 0.68f) * fade))
            val innerBlade = Path().apply {
                moveTo(bx - span * 0.85f * dir, by + 6f * sz)
                quadraticTo(bx, by - (28f + idx * 3f) * sz, bx + span * 0.92f * dir, by + 4f * sz)
                quadraticTo(bx, by - (18f + idx * 2f) * sz, bx - span * 0.85f * dir, by + 6f * sz)
                close()
            }
            drawPath(innerBlade, color = whiteGlow.copy(alpha = 0.92f * fade))
        }
    }

    // 7. Tumbling dark-outlined rock pebbles (glowing volcanic magma rocks in Fire Tornado!)
    for (p in 0 until 5) {
        val pa = spin * 0.95f + p * 1.25f
        val px = cx + cos(pa) * (42f + (p % 2) * 32f) * sz
        val py = cy + sin(pa) * 20f * sz - (abs(sin(time * 8f + p * 1.7f)) * 22f * sz)
        drawFacetedBoulder(px, py, (7.5f + (p % 3) * 2.5f) * sz, time * 8f + p, magma = isFire)
    }

    // 8. Sparkling floating turquoise wind motes OR blazing rising golden ember sparks!
    val moteCount = if (isFire) 12 else 8
    for (m in 0 until moteCount) {
        val ma = spin * 0.45f + m * (PI.toFloat() * 2f / moteCount)
        val rise = ((time * (if (isFire) 1.5f else 1.1f) + m * 0.27f) % 1f)
        val mx = cx + baseTiltX * (0.4f + rise * 0.6f) + cos(ma) * (62f + rise * 82f) * sz
        val my = cy - funnelH * (0.20f + rise * 0.84f)
        val mr = (4.0f + (m % 2) * 2.6f) * sz * (1f - rise * 0.4f) * fade
        drawCircle(color = (if (isFire) coreAqua else mintTop).copy(alpha = 0.60f * fade), radius = mr * 2.1f, center = Offset(mx, my))
        drawCircle(color = whiteGlow.copy(alpha = 0.96f * fade), radius = mr, center = Offset(mx, my))
    }
}

// ── 7. Spherical Wind Dome Charge & Release Blast (Phong Cầu Bạo Kích) ───────
// Styled directly after user's attached artwork: luminous jade-teal/white 3D wind arcs,
// misty dark-teal inner depth, glowing intersection flares, and crimson maple leaves!

internal fun DrawScope.drawWindSphereCharge2D(player: PlayerState, time: Float) {
    if (!player.isChargingWindSphere) return
    val cx = player.x
    val cy = player.y - 14f
    val ratio = player.windSphereChargeRatio.coerceIn(0f, 1f)
    val pullR = player.windSpherePullRadius
    val domeR = 74f + ratio * 46f + sin(time * 14f) * 3.5f
    val spin = time * (8.5f + ratio * 7.5f)

    val tealGlow = Color(0xFF28FFD6)
    val aquaEdge = Color(0xFF00DFC2)
    val darkMist = Color(0xFF082228)
    val whiteHot = Color(0xFFF2FFFF)
    val leafRed = Color(0xFFE83A1E)
    val leafOrange = Color(0xFFFF7A2E)

    // 1. Wide ground suction range indicator + inward-pulling curved wind lines
    drawCircle(
        brush = Brush.radialGradient(
            listOf(tealGlow.copy(alpha = 0.24f + ratio * 0.14f), darkMist.copy(alpha = 0.26f), Color.Transparent),
            center = Offset(cx, player.y),
            radius = pullR
        ),
        radius = pullR,
        center = Offset(cx, player.y)
    )
    drawCircle(
        color = tealGlow.copy(alpha = 0.42f + ratio * 0.28f),
        radius = pullR,
        center = Offset(cx, player.y),
        style = Stroke(width = 2.6f + ratio * 1.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 16f), phase = -time * (140f + ratio * 120f)))
    )
    val pullLines = 6
    for (i in 0 until pullLines) {
        val a = spin * 0.48f + i * (PI.toFloat() * 2f / pullLines)
        val rStart = pullR * 0.94f
        val rMid = pullR * 0.54f
        val rEnd = domeR * 0.72f
        val path = Path().apply {
            moveTo(cx + cos(a) * rStart, player.y + sin(a) * rStart)
            quadraticTo(
                cx + cos(a + 0.52f) * rMid,
                player.y + sin(a + 0.52f) * rMid,
                cx + cos(a + 0.96f) * rEnd,
                player.y + sin(a + 0.96f) * rEnd
            )
        }
        drawPath(path, color = aquaEdge.copy(alpha = 0.45f + ratio * 0.22f), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
        drawPath(path, color = whiteHot.copy(alpha = 0.65f + ratio * 0.25f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
    }

    // 2. Dark misty slate-teal inner backdrop behind spherical wind cage (high anime contrast!)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(tealGlow.copy(alpha = 0.20f + ratio * 0.16f), darkMist.copy(alpha = 0.52f), Color.Transparent),
            center = Offset(cx, cy),
            radius = domeR * 1.24f
        ),
        radius = domeR * 1.24f,
        center = Offset(cx, cy)
    )

    // 3. Delicate outer spherical shell ring
    drawCircle(
        color = tealGlow.copy(alpha = 0.55f + ratio * 0.32f),
        radius = domeR,
        center = Offset(cx, cy),
        style = Stroke(width = 4.5f + ratio * 2.5f)
    )
    drawCircle(
        color = whiteHot.copy(alpha = 0.72f + ratio * 0.22f),
        radius = domeR * 0.98f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.6f)
    )

    // 4. Multi-axis 3D tilted sweeping glowing turquoise-white crescent wind ribbons enveloping hero
    val ringAngles = listOf(18f, -34f, 68f, -72f)
    ringAngles.forEachIndexed { idx, tilt ->
        val rx = domeR * (0.94f + (idx % 2) * 0.10f)
        val ry = domeR * (0.34f + (idx % 3) * 0.14f)
        val sweep = 195f + ratio * 45f
        val start = (spin * (52f + idx * 14f) * (if (idx % 2 == 0) 1f else -1f) + idx * 90f) % 360f
        rotate(degrees = tilt, pivot = Offset(cx, cy)) {
            val tl = Offset(cx - rx, cy - ry)
            val sz = Size(rx * 2f, ry * 2f)
            drawArc(aquaEdge.copy(alpha = 0.52f + ratio * 0.24f), start, sweep, false, tl, sz, style = Stroke(width = 13f + ratio * 5f, cap = StrokeCap.Round))
            drawArc(tealGlow.copy(alpha = 0.85f), start + 18f, sweep * 0.76f, false, tl, sz, style = Stroke(width = 6.5f + ratio * 2.5f, cap = StrokeCap.Round))
            drawArc(whiteHot.copy(alpha = 0.96f), start + 42f, sweep * 0.44f, false, tl, sz, style = Stroke(width = 2.8f + ratio * 1.4f, cap = StrokeCap.Round))
        }
    }

    // 5. Drifting crimson-orange autumn maple leaves spiraling around the glowing turquoise sphere!
    val leafCount = 6 + (ratio * 5f).toInt()
    for (i in 0 until leafCount) {
        val la = spin * 0.72f + i * (PI.toFloat() * 2f / leafCount)
        val lr = domeR * (0.72f + (i % 3) * 0.20f)
        val lx = cx + cos(la) * lr
        val ly = cy + sin(la * 1.25f + i) * lr * 0.58f
        drawMapleLeaf2D(lx, ly, la + time * 4f, 10f + ratio * 5f, if (i % 2 == 0) leafRed else leafOrange, alpha = 0.94f)
    }

    // 6. Bright crackling white-mint intersection glow motes
    for (m in 0 until 6) {
        val ma = -spin * 0.6f + m * 1.05f
        val mx = cx + cos(ma) * (domeR * 0.96f)
        val my = cy + sin(ma) * (domeR * 0.65f)
        drawCircle(color = tealGlow.copy(alpha = 0.65f), radius = 7f + ratio * 4f, center = Offset(mx, my))
        drawCircle(color = whiteHot, radius = 3.2f + ratio * 2f, center = Offset(mx, my))
    }
}

private fun DrawScope.drawWindSphereBlast2D(
    cx: Float, cy: Float, angleRad: Float, maxRadius: Float,
    progress: Float, fade: Float, time: Float
) {
    val ease = 1f - (1f - progress) * (1f - progress)
    val r = maxRadius * (0.28f + 0.78f * ease)
    val tealGlow = Color(0xFF28FFD6)
    val aquaEdge = Color(0xFF00DFC2)
    val darkMist = Color(0xFF072229)
    val whiteHot = Color(0xFFF4FFFF)

    // 1. Dark misty spherical explosion backdrop so turquoise-white blades shine vividly
    drawCircle(
        brush = Brush.radialGradient(
            listOf(tealGlow.copy(alpha = 0.48f * fade), darkMist.copy(alpha = 0.65f * fade), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.15f
        ),
        radius = r * 1.15f,
        center = Offset(cx, cy)
    )

    // 2. Massive expanding glowing wind sphere shockwave ring
    drawCircle(color = aquaEdge.copy(alpha = 0.72f * fade), radius = r, center = Offset(cx, cy), style = Stroke(width = 18f * fade))
    drawCircle(color = whiteHot.copy(alpha = 0.95f * fade), radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = 5f * fade))

    // 3. Sweeping 3D spherical crescent wind-blade slashes crossing the blast sphere
    val aimDeg = Math.toDegrees(angleRad.toDouble()).toFloat()
    listOf(0f, 38f, -42f, 92f).forEachIndexed { idx, offsetDeg ->
        val rx = r * (0.94f + (idx % 2) * 0.14f)
        val ry = r * (0.36f + (idx % 3) * 0.16f)
        rotate(degrees = aimDeg + offsetDeg + progress * (if (idx % 2 == 0) 95f else -85f), pivot = Offset(cx, cy)) {
            val tl = Offset(cx - rx, cy - ry)
            val sz = Size(rx * 2f, ry * 2f)
            drawArc(aquaEdge.copy(alpha = 0.78f * fade), -85f, 185f, false, tl, sz, style = Stroke(width = 22f * fade, cap = StrokeCap.Round))
            drawArc(tealGlow.copy(alpha = 0.92f * fade), -65f, 150f, false, tl, sz, style = Stroke(width = 10f * fade, cap = StrokeCap.Round))
            drawArc(whiteHot.copy(alpha = fade), -42f, 102f, false, tl, sz, style = Stroke(width = 4.2f * fade, cap = StrokeCap.Round))
        }
    }

    // 4. Giant central white-teal crescent sword-wind flash
    rotate(degrees = aimDeg, pivot = Offset(cx, cy)) {
        val slash = Path().apply {
            moveTo(cx - r * 0.55f, cy - r * 0.88f)
            quadraticTo(cx + r * 0.82f, cy, cx - r * 0.55f, cy + r * 0.88f)
            quadraticTo(cx + r * 0.36f, cy, cx - r * 0.55f, cy - r * 0.88f)
            close()
        }
        drawPath(slash, color = tealGlow.copy(alpha = 0.84f * fade))
        drawPath(slash, color = whiteHot.copy(alpha = 0.94f * fade), style = Stroke(width = 4f * fade))
    }

    // 5. Burst of crimson & orange autumn maple leaves blown outward by the wind blast!
    for (i in 0 until 12) {
        val a = (i.toFloat() / 12f) * (PI * 2f).toFloat() + time * 0.3f
        val d = r * (0.45f + 0.65f * ease)
        val lx = cx + cos(a) * d
        val ly = cy + sin(a) * d
        drawMapleLeaf2D(lx, ly, a + progress * 5f, 13f * (0.7f + 0.4f * fade), if (i % 2 == 0) Color(0xFFE83A1E) else Color(0xFFFF7A2E), alpha = fade)
    }
}

private fun DrawScope.drawMapleLeaf2D(x: Float, y: Float, angleRad: Float, size: Float, color: Color, alpha: Float) {
    withTransform({ rotate(Math.toDegrees(angleRad.toDouble()).toFloat(), pivot = Offset(x, y)) }) {
        val leaf = Path().apply {
            moveTo(x, y - size)
            lineTo(x + size * 0.32f, y - size * 0.25f)
            lineTo(x + size * 0.88f, y - size * 0.36f)
            lineTo(x + size * 0.42f, y + size * 0.22f)
            lineTo(x + size * 0.55f, y + size * 0.72f)
            lineTo(x, y + size * 0.35f)
            lineTo(x - size * 0.55f, y + size * 0.72f)
            lineTo(x - size * 0.42f, y + size * 0.22f)
            lineTo(x - size * 0.88f, y - size * 0.36f)
            lineTo(x - size * 0.32f, y - size * 0.25f)
            close()
        }
        drawPath(leaf, color = color.copy(alpha = alpha))
        drawPath(leaf, color = Color(0xFFFFD0B0).copy(alpha = alpha * 0.65f), style = Stroke(width = 1.2f))
    }
}

// ── 8. Luminous Underwater Water VFX (Phun Nước / Đại Hồng Thủy / Thủy Tinh Vũ) ──
// Inspired directly by the user's attached translucent nested water orb & shimmering cyan bubbles artwork!

private val AquaDeep = Color(0xFF06328A)
private val AquaCobalt = Color(0xFF1474F5)
private val AquaGlow = Color(0xFF33CAFF)
private val AquaCaustic = Color(0xFF7AF6FF)
private val AquaSpec = Color(0xFFF2FFFF)
private val FrostIce = Color(0xFFBDF9FF)

private fun DrawScope.drawGlassBubble2D(cx: Float, cy: Float, r: Float, alpha: Float = 0.9f) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(AquaSpec.copy(alpha = 0.16f * alpha), AquaGlow.copy(alpha = 0.28f * alpha), AquaCobalt.copy(alpha = 0.56f * alpha)),
            center = Offset(cx - r * 0.2f, cy - r * 0.2f),
            radius = r
        ),
        radius = r, center = Offset(cx, cy)
    )
    drawCircle(color = AquaCaustic.copy(alpha = 0.78f * alpha), radius = r, center = Offset(cx, cy), style = Stroke(width = (r * 0.16f).coerceIn(1.2f, 3.0f)))
    // Crisp specular crescent highlight in upper-left
    drawArc(
        color = AquaSpec.copy(alpha = 0.95f * alpha),
        startAngle = 200f, sweepAngle = 82f, useCenter = false,
        topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f),
        size = Size(r * 1.44f, r * 1.44f),
        style = Stroke(width = (r * 0.20f).coerceIn(1.4f, 3.2f), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawWaterCrystal2D(cx: Float, cy: Float, size: Float, angleRad: Float, alpha: Float, frost: Boolean = false) {
    withTransform({ rotate(Math.toDegrees(angleRad.toDouble()).toFloat(), pivot = Offset(cx, cy)) }) {
        val bodyCol = if (frost) Color(0xFF9DF2FF) else AquaCobalt
        val lightCol = if (frost) Color(0xFFE8FDFF) else AquaCaustic
        val gem = Path().apply {
            moveTo(cx, cy - size)
            lineTo(cx + size * 0.44f, cy - size * 0.12f)
            lineTo(cx + size * 0.26f, cy + size * 0.72f)
            lineTo(cx, cy + size)
            lineTo(cx - size * 0.26f, cy + size * 0.72f)
            lineTo(cx - size * 0.44f, cy - size * 0.12f)
            close()
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(lightCol.copy(alpha = 0.42f * alpha), Color.Transparent), center = Offset(cx, cy), radius = size * 1.35f),
            radius = size * 1.35f, center = Offset(cx, cy)
        )
        drawPath(gem, color = bodyCol.copy(alpha = 0.86f * alpha))
        // Lit facet
        drawPath(
            Path().apply {
                moveTo(cx, cy - size)
                lineTo(cx + size * 0.44f, cy - size * 0.12f)
                lineTo(cx, cy + size * 0.18f)
                lineTo(cx - size * 0.16f, cy - size * 0.18f)
                close()
            },
            color = lightCol.copy(alpha = 0.82f * alpha)
        )
        drawPath(gem, color = AquaSpec.copy(alpha = 0.92f * alpha), style = Stroke(width = 1.8f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawWaterConeBlast2D(cx: Float, cy: Float, angleRad: Float, range: Float, progress: Float, fade: Float, time: Float) {
    val ease = 1f - (1f - progress) * (1f - progress)
    val reach = range * (0.35f + 0.72f * ease)
    val halfSpread = kotlin.math.tan(0.46).toFloat() * reach
    val angleDeg = Math.toDegrees(angleRad.toDouble()).toFloat()

    rotate(angleDeg, pivot = Offset(cx, cy)) {
        // Outer luminous sapphire-cyan cone stream
        val conePath = Path().apply {
            moveTo(cx + 8f, cy - 8f)
            lineTo(cx + reach * 0.96f, cy - halfSpread * 0.92f)
            quadraticTo(cx + reach * 1.12f, cy, cx + reach * 0.96f, cy + halfSpread * 0.92f)
            lineTo(cx + 8f, cy + 8f)
            close()
        }
        drawPath(
            conePath,
            brush = Brush.horizontalGradient(
                listOf(AquaSpec.copy(alpha = 0.82f * fade), AquaGlow.copy(alpha = 0.72f * fade), AquaCobalt.copy(alpha = 0.56f * fade), Color.Transparent),
                startX = cx, endX = cx + reach * 1.1f
            )
        )
        // Curved inner caustic pressure ribbons rushing outward
        for (lane in -2..2) {
            val spreadY = lane * halfSpread * 0.32f
            val wave = sin(time * 24f + lane * 1.5f) * 8f
            val stream = Path().apply {
                moveTo(cx + 16f, cy + lane * 3f)
                quadraticTo(cx + reach * 0.45f, cy + spreadY * 0.48f + wave, cx + reach * 0.98f, cy + spreadY - wave * 0.4f)
            }
            drawPath(stream, color = AquaCaustic.copy(alpha = 0.78f * fade), style = Stroke(width = (10f - kotlin.math.abs(lane) * 1.6f) * fade, cap = StrokeCap.Round))
            drawPath(stream, color = AquaSpec.copy(alpha = 0.92f * fade), style = Stroke(width = (3.4f - kotlin.math.abs(lane) * 0.4f) * fade, cap = StrokeCap.Round))
        }
        // Glossy floating bubbles blown forward inside the cone
        for (i in 0 until 9) {
            val frac = (0.20f + (i / 9f) * 0.78f + progress * 0.25f).coerceAtMost(1.05f)
            val lane = sin(i * 2.4f) * 0.82f
            val bx = cx + reach * frac
            val by = cy + lane * frac * halfSpread * 0.88f
            drawGlassBubble2D(bx, by, (6f + (i % 3) * 4.5f) * (0.6f + 0.5f * fade), alpha = fade)
        }
    }
}

internal fun DrawScope.drawWaterCharge2D(player: PlayerState, time: Float) {
    if (!player.isWaterCharging) return
    val ratio = player.waterChargeRatio.coerceIn(0f, 1f)
    val cx = player.x
    val cy = player.y - 14f

    if (player.waterChargeMode == 1) {
        // Mode 1: ĐẠI HỒNG THỦY — Giant glowing translucent nested water orb (inspired directly by attached underwater orb artwork!)
        val aim = Offset(cos(player.waterAimAngle), sin(player.waterAimAngle))
        val orbX = cx + aim.x * (36f + ratio * 22f)
        val orbY = cy + aim.y * (26f + ratio * 16f)
        val orbR = 46f + ratio * 56f + sin(time * 11f) * 3.5f

        // Deep cerulean underwater aura + ground wave ring
        drawCircle(
            brush = Brush.radialGradient(
                listOf(AquaCaustic.copy(alpha = 0.34f + ratio * 0.22f), AquaCobalt.copy(alpha = 0.28f), AquaDeep.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(cx, player.y),
                radius = 128f + ratio * 95f
            ),
            radius = 128f + ratio * 95f, center = Offset(cx, player.y)
        )
        drawCircle(
            color = AquaGlow.copy(alpha = 0.52f + ratio * 0.30f),
            radius = 104f + ratio * 68f, center = Offset(cx, player.y),
            style = Stroke(width = 3.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), phase = -time * 150f))
        )

        // Outer translucent bubble membrane
        drawCircle(
            brush = Brush.radialGradient(
                listOf(AquaDeep.copy(alpha = 0.34f), AquaCobalt.copy(alpha = 0.48f), AquaGlow.copy(alpha = 0.62f)),
                center = Offset(orbX, orbY),
                radius = orbR
            ),
            radius = orbR, center = Offset(orbX, orbY)
        )
        drawCircle(color = AquaCaustic.copy(alpha = 0.85f), radius = orbR, center = Offset(orbX, orbY), style = Stroke(width = 4.2f + ratio * 2f))
        drawCircle(color = AquaSpec.copy(alpha = 0.92f), radius = orbR * 0.96f, center = Offset(orbX, orbY), style = Stroke(width = 1.6f))

        // Inner nested swirling membrane + caustic arcs (signature motif from attached image!)
        val innerR = orbR * 0.62f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(AquaSpec.copy(alpha = 0.65f), AquaGlow.copy(alpha = 0.45f), AquaCobalt.copy(alpha = 0.36f)),
                center = Offset(orbX - orbR * 0.1f, orbY - orbR * 0.1f),
                radius = innerR
            ),
            radius = innerR, center = Offset(orbX, orbY)
        )
        drawCircle(color = AquaSpec.copy(alpha = 0.88f), radius = innerR, center = Offset(orbX, orbY), style = Stroke(width = 2.6f))
        for (i in 0..2) {
            rotate(degrees = time * (110f + i * 38f) * (if (i % 2 == 0) 1f else -1f) + i * 60f, pivot = Offset(orbX, orbY)) {
                val rx = orbR * (0.86f - i * 0.14f)
                val ry = rx * 0.46f
                drawArc(
                    AquaSpec.copy(alpha = 0.78f), 10f, 145f, false,
                    Offset(orbX - rx, orbY - ry), Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }
        }
        // Specular crescent glare on upper-left of outer bubble
        drawArc(
            AquaSpec.copy(alpha = 0.94f), 196f, 76f, false,
            Offset(orbX - orbR * 0.82f, orbY - orbR * 0.82f), Size(orbR * 1.64f, orbR * 1.64f),
            style = Stroke(width = 5.5f + ratio * 2f, cap = StrokeCap.Round)
        )
        // Floating glassy bubbles orbiting the swelling flood sphere
        val bCount = 6 + (ratio * 6f).toInt()
        for (i in 0 until bCount) {
            val a = time * (1.8f + ratio * 1.2f) + i * (PI.toFloat() * 2f / bCount)
            val dist = orbR * (1.08f + (i % 3) * 0.22f)
            drawGlassBubble2D(
                orbX + cos(a) * dist,
                orbY + sin(a) * dist * 0.76f - abs(sin(time * 3f + i)) * 10f,
                5.5f + (i % 3) * 3.5f + ratio * 2.5f
            )
        }
    } else {
        // Mode 2: THỦY TINH VŨ — Orbiting faceted water crystals + rising light beams & bubbles!
        val ringR = 72f + ratio * 34f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(AquaGlow.copy(alpha = 0.30f + ratio * 0.16f), AquaCobalt.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(cx, player.y),
                radius = ringR * 1.8f
            ),
            radius = ringR * 1.8f, center = Offset(cx, player.y)
        )
        drawCircle(
            color = AquaCaustic.copy(alpha = 0.56f + ratio * 0.28f),
            radius = ringR * 1.45f, center = Offset(cx, player.y),
            style = Stroke(width = 2.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), phase = time * 120f))
        )
        val count = 6 + (ratio * 4f).toInt()
        for (i in 0 until count) {
            val a = time * (2.6f + ratio * 1.5f) + i * (PI.toFloat() * 2f / count)
            val kx = cx + cos(a) * ringR
            val ky = cy + sin(a) * ringR * 0.56f - abs(sin(time * 4f + i)) * 16f
            // Faint upward light ray showing crystals preparing to shoot skyward
            drawLine(
                brush = Brush.verticalGradient(listOf(Color.Transparent, AquaCaustic.copy(alpha = 0.48f)), startY = ky - 75f, endY = ky),
                start = Offset(kx, ky - 75f), end = Offset(kx, ky), strokeWidth = 3f
            )
            drawWaterCrystal2D(kx, ky, 16f + ratio * 9f, sin(time * 3f + i) * 0.18f, alpha = 0.96f)
        }
        for (b in 0 until 6) {
            val ba = -time * 2.1f + b * 1.05f
            drawGlassBubble2D(cx + cos(ba) * (ringR * 1.18f), cy - ((time * 45f + b * 24f) % 90f), 5f + (b % 3) * 2.5f)
        }
    }
}

internal fun DrawScope.drawTsunamiWave2D(w: TsunamiWaveEntity, time: Float) {
    val age = w.maxLife - w.life
    val spawn = (age / 0.18f).coerceIn(0f, 1f)
    val endFade = (w.life / 0.32f).coerceIn(0f, 1f)
    val fade = minOf(spawn, endFade)
    val angleDeg = Math.toDegrees(atan2(w.dirY.toDouble(), w.dirX.toDouble())).toFloat()
    val halfW = w.width * 0.5f * (0.68f + 0.32f * spawn)
    val d = w.depth * (0.72f + 0.28f * spawn)

    rotate(angleDeg, pivot = Offset(w.x, w.y)) {
        // 1. Wide rushing submerged shadow & churning wake behind wave wall
        drawOval(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, AquaCobalt.copy(alpha = 0.34f * fade), AquaGlow.copy(alpha = 0.42f * fade)),
                startX = w.x - d * 2.1f, endX = w.x + d * 0.6f
            ),
            topLeft = Offset(w.x - d * 2.1f, w.y - halfW * 1.04f),
            size = Size(d * 2.8f, halfW * 2.08f)
        )

        // 2. Massive towering curved translucent tidal wave body (front crest oriented toward +X)
        val waveWall = Path().apply {
            moveTo(w.x - d * 0.95f, w.y - halfW * 0.92f)
            quadraticTo(w.x + d * 0.85f, w.y - halfW * 1.02f, w.x + d * 0.92f, w.y)
            quadraticTo(w.x + d * 0.85f, w.y + halfW * 1.02f, w.x - d * 0.95f, w.y + halfW * 0.92f)
            quadraticTo(w.x - d * 0.32f, w.y, w.x - d * 0.95f, w.y - halfW * 0.92f)
            close()
        }
        drawPath(
            waveWall,
            brush = Brush.horizontalGradient(
                listOf(AquaDeep.copy(alpha = 0.72f * fade), AquaCobalt.copy(alpha = 0.88f * fade), AquaGlow.copy(alpha = 0.94f * fade), AquaSpec.copy(alpha = 0.92f * fade)),
                startX = w.x - d * 0.95f, endX = w.x + d * 0.95f
            )
        )
        drawPath(waveWall, color = WaterOutline.copy(alpha = 0.78f * fade), style = Stroke(width = 4.2f, join = StrokeJoin.Round))

        // 3. Sweeping inner caustic cyan ribbons rippling along the wave face
        for (k in 0..2) {
            val offsetX = -d * (0.18f + k * 0.24f) + sin(time * 14f + k) * 6f
            val arcPath = Path().apply {
                moveTo(w.x + offsetX - 18f, w.y - halfW * (0.86f - k * 0.12f))
                quadraticTo(w.x + offsetX + d * 0.62f, w.y, w.x + offsetX - 18f, w.y + halfW * (0.86f - k * 0.12f))
            }
            drawPath(arcPath, color = AquaCaustic.copy(alpha = (0.82f - k * 0.16f) * fade), style = Stroke(width = (10f - k * 2f) * fade, cap = StrokeCap.Round))
        }

        // 4. Rolling frothy white-cyan tsunami crest cap across the entire leading edge
        val crest = Path().apply {
            moveTo(w.x + d * 0.20f, w.y - halfW * 0.96f)
            val segs = 10
            for (i in 0..segs) {
                val frac = -1f + (i.toFloat() / segs) * 2f
                val cyWave = w.y + frac * halfW * 0.94f
                val cxBump = w.x + d * (0.88f - frac * frac * 0.28f) + sin(time * 18f + i * 1.4f) * 10f
                lineTo(cxBump, cyWave)
            }
            quadraticTo(w.x + d * 0.36f, w.y, w.x + d * 0.20f, w.y - halfW * 0.96f)
            close()
        }
        drawPath(crest, color = AquaSpec.copy(alpha = 0.94f * fade))
        drawPath(crest, color = AquaCaustic.copy(alpha = 0.72f * fade), style = Stroke(width = 3.5f))

        // 5. Flying glassy bubbles & white spray bursts trailing off the crest
        for (i in 0 until 8) {
            val frac = -0.88f + (i / 7f) * 1.76f
            val bx = w.x + d * (0.45f - abs(frac) * 0.25f) + sin(time * 12f + i * 2f) * 14f
            val by = w.y + frac * halfW
            drawGlassBubble2D(bx, by, (6f + (i % 3) * 4.5f) * fade, alpha = fade)
        }
    }
}

private fun DrawScope.drawTsunamiCrashBurst2D(cx: Float, cy: Float, angleRad: Float, radius: Float, progress: Float, fade: Float, time: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(AquaSpec.copy(alpha = 0.58f * fade), AquaGlow.copy(alpha = 0.42f * fade), Color.Transparent), center = Offset(cx, cy), radius = radius * 1.35f),
        radius = radius * 1.35f, center = Offset(cx, cy)
    )
    rotate(Math.toDegrees(angleRad.toDouble()).toFloat(), pivot = Offset(cx, cy)) {
        val r = radius * (0.45f + 0.65f * progress)
        drawArc(AquaGlow.copy(alpha = 0.85f * fade), -72f, 144f, false, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(width = 18f * fade, cap = StrokeCap.Round))
        drawArc(AquaSpec.copy(alpha = 0.95f * fade), -54f, 108f, false, Offset(cx - r * 0.95f, cy - r * 0.95f), Size(r * 1.9f, r * 1.9f), style = Stroke(width = 6f * fade, cap = StrokeCap.Round))
    }
    for (i in 0 until 8) {
        val a = (i / 8f) * (PI * 2f).toFloat() + time * 0.4f
        drawGlassBubble2D(cx + cos(a) * radius * (0.4f + 0.65f * progress), cy + sin(a) * radius * (0.4f + 0.65f * progress), 7f + (i % 3) * 3f, alpha = fade)
    }
}

private fun DrawScope.drawWaterCrystalLaunch2D(cx: Float, cy: Float, radius: Float, progress: Float, fade: Float, time: Float) {
    val rise = progress * 260f
    for (i in 0 until 8) {
        val a = (i / 8f) * (PI * 2f).toFloat() + time * 0.25f
        val d = radius * (0.28f + (i % 3) * 0.24f)
        val kx = cx + cos(a) * d
        val ky = cy + sin(a) * d * 0.62f - rise * (0.85f + (i % 3) * 0.14f)
        drawLine(
            brush = Brush.verticalGradient(listOf(Color.Transparent, AquaCaustic.copy(alpha = 0.72f * fade)), startY = ky, endY = ky + 110f),
            start = Offset(kx, ky), end = Offset(kx, ky + 110f), strokeWidth = 4.5f * fade, cap = StrokeCap.Round
        )
        drawWaterCrystal2D(kx, ky, 18f + (i % 2) * 6f, 0f, alpha = fade)
    }
}

internal fun DrawScope.drawRainZone2D(rz: RainZoneEntity, time: Float) {
    val cx = rz.x
    val cy = rz.y
    val r = rz.radius
    val frost = rz.isFrozenRain

    // Phase 1: Crystals shooting straight skyward before downpour starts
    if (rz.launchPhase > 0f) {
        val prog = (1f - rz.launchPhase / 0.54f).coerceIn(0f, 1f)
        drawCircle(color = AquaGlow.copy(alpha = 0.42f * (1f - prog * 0.3f)), radius = r * (0.65f + 0.35f * prog), center = Offset(cx, cy), style = Stroke(width = 3.5f))
        drawWaterCrystalLaunch2D(cx, cy, r * 0.85f, prog, 1f - prog * 0.35f, time)
        return
    }

    val endFade = (rz.life / 0.8f).coerceIn(0f, 1f)
    val poolBase = if (frost) Color(0xFFBDF9FF) else AquaCobalt
    val poolRim = if (frost) Color(0xFFEFFFFF) else AquaCaustic
    val streakCol = if (frost) Color(0xFFDFFBFF) else Color(0xFF7CEEFF)

    // 1. Fixed shimmering water / frost pool at activation site
    drawCircle(
        brush = Brush.radialGradient(
            listOf(poolRim.copy(alpha = (if (frost) 0.36f else 0.24f) * endFade), poolBase.copy(alpha = 0.22f * endFade), Color.Transparent),
            center = Offset(cx, cy),
            radius = r
        ),
        radius = r, center = Offset(cx, cy)
    )
    drawCircle(
        color = poolRim.copy(alpha = 0.72f * endFade),
        radius = r, center = Offset(cx, cy),
        style = Stroke(width = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), phase = -time * (if (frost) 60f else 110f)))
    )

    // 2. Expanding concentric ground rain ripples
    for (i in 0 until 4) {
        val rp = ((time * 0.95f + i * 0.25f) % 1f)
        val rx = cx + sin(i * 3.1f) * r * 0.42f
        val ry = cy + cos(i * 2.3f) * r * 0.35f
        val rr = 14f + rp * (r * 0.38f)
        drawOval(
            color = poolRim.copy(alpha = (1f - rp) * 0.65f * endFade),
            topLeft = Offset(rx - rr, ry - rr * 0.56f),
            size = Size(rr * 2f, rr * 1.12f),
            style = Stroke(width = 2.4f)
        )
    }

    // 3. Soft shimmering sky-to-ground mist column
    drawOval(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, streakCol.copy(alpha = 0.14f * endFade), streakCol.copy(alpha = 0.22f * endFade)),
            startY = cy - 260f, endY = cy + r * 0.4f
        ),
        topLeft = Offset(cx - r * 0.95f, cy - 260f),
        size = Size(r * 1.9f, 260f + r * 0.45f)
    )

    // 4. Falling continuous rain streaks OR glistening diagonal ice shards (Mưa Băng!)
    val dropCount = if (frost) 26 else 32
    for (i in 0 until dropCount) {
        val fall = ((time * (if (frost) 1.85f else 2.45f) + i * 0.31f) % 1f)
        val lane = sin(i * 4.7f) * r * 0.88f
        val depthOff = cos(i * 2.9f) * r * 0.58f
        val xStart = cx + lane + (1f - fall) * 34f
        val yStart = cy + depthOff - 240f + fall * 245f
        if (frost) {
            drawWaterCrystal2D(xStart, yStart, 8f + (i % 3) * 3.5f, 0.22f, alpha = (0.4f + 0.55f * fall) * endFade, frost = true)
        } else {
            drawLine(
                color = streakCol.copy(alpha = (0.35f + 0.55f * fall) * endFade),
                start = Offset(xStart, yStart),
                end = Offset(xStart - 6f, yStart + 24f + (i % 3) * 8f),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
            if (fall > 0.90f) {
                drawCircle(color = AquaSpec.copy(alpha = 0.72f * endFade), radius = 4.5f, center = Offset(xStart - 6f, yStart + 26f))
            }
        }
    }

    // 5. Floating luminous bubbles (normal rain) or snowflake-ice glints (frozen rain)
    for (b in 0 until 6) {
        val ba = time * 1.3f + b * 1.05f
        val bx = cx + cos(ba) * r * (0.42f + (b % 2) * 0.32f)
        val by = cy + sin(ba) * r * 0.38f - ((time * 32f + b * 25f) % 72f)
        if (frost) {
            drawCircle(color = AquaSpec.copy(alpha = 0.85f * endFade), radius = 4.2f, center = Offset(bx, by))
        } else {
            drawGlassBubble2D(bx, by, 5.2f + (b % 2) * 2.8f, alpha = 0.78f * endFade)
        }
    }
}

internal fun DrawScope.drawFrozenIceOnEnemy(e: EnemyEntity, time: Float) {
    if (e.freezeTimer <= 0f) return
    val drawY = e.y - e.airHeight.coerceAtLeast(0f)
    val r = e.radius * 1.25f
    val iceBlock = Path().apply {
        moveTo(e.x, drawY - r * 1.28f)
        lineTo(e.x + r * 0.95f, drawY - r * 0.42f)
        lineTo(e.x + r * 0.82f, drawY + r * 0.65f)
        lineTo(e.x, drawY + r * 0.92f)
        lineTo(e.x - r * 0.82f, drawY + r * 0.65f)
        lineTo(e.x - r * 0.95f, drawY - r * 0.42f)
        close()
    }
    drawPath(iceBlock, color = FrostIce.copy(alpha = 0.46f + 0.08f * sin(time * 9f)))
    drawPath(
        Path().apply {
            moveTo(e.x, drawY - r * 1.28f)
            lineTo(e.x + r * 0.95f, drawY - r * 0.42f)
            lineTo(e.x, drawY - r * 0.1f)
            lineTo(e.x - r * 0.5f, drawY - r * 0.55f)
            close()
        },
        color = AquaSpec.copy(alpha = 0.55f)
    )
    drawPath(iceBlock, color = AquaSpec.copy(alpha = 0.92f), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
}


