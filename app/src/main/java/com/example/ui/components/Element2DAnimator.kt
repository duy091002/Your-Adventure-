package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.data.ElementType
import com.example.engine.ElementBurstKind
import com.example.engine.ElementSpellBurst
import com.example.engine.ElementZone
import com.example.engine.EnemyEntity
import com.example.engine.ProjectileEntity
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

    // Layer D: HỎA cel-shaded flame jets dancing around ring & center
    if (hasHoa) {
        val count = if (elems.size >= 3) 8 else 6
        for (i in 0 until count) {
            val a = (i.toFloat() / count) * (PI * 2f).toFloat() + phase * 0.55f
            val fx = cx + cos(a) * r * 0.64f
            val fy = cy + sin(a) * r * 0.64f
            val fh = (26f + 16f * abs(sin(phase * 11f + i * 1.8f))) * fade
            drawUprightCelFlame(fx, fy, width = 18f * fade, height = fh, time = phase + i)
        }
        // Extra central blazing ember crest for magma/fire combos
        drawUprightCelFlame(cx, cy + 8f, width = 28f * fade, height = (46f + 14f * sin(phase * 14f)) * fade, time = phase * 1.3f)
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

private fun DrawScope.drawUprightCelFlame(cx: Float, baseY: Float, width: Float, height: Float, time: Float) {
    val sway = sin(time * 16f) * (width * 0.28f)
    val outer = Path().apply {
        moveTo(cx - width * 0.55f, baseY)
        cubicTo(cx - width * 0.72f, baseY - height * 0.48f, cx - width * 0.2f, baseY - height * 0.78f, cx + sway, baseY - height)
        cubicTo(cx + width * 0.28f, baseY - height * 0.72f, cx + width * 0.72f, baseY - height * 0.45f, cx + width * 0.55f, baseY)
        quadraticTo(cx, baseY + width * 0.22f, cx - width * 0.55f, baseY)
        close()
    }
    drawPath(outer, color = FireOuter)
    val mid = Path().apply {
        moveTo(cx - width * 0.34f, baseY - 2f)
        cubicTo(cx - width * 0.40f, baseY - height * 0.38f, cx + sway * 0.5f, baseY - height * 0.62f, cx + sway * 0.7f, baseY - height * 0.74f)
        cubicTo(cx + width * 0.38f, baseY - height * 0.44f, cx + width * 0.34f, baseY - height * 0.2f, cx + width * 0.34f, baseY - 2f)
        close()
    }
    drawPath(mid, color = FireGold)
    drawCircle(color = FireCore, radius = width * 0.18f, center = Offset(cx, baseY - height * 0.22f))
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
