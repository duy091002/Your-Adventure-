package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.BossTheme
import com.example.data.GameCatalog
import com.example.data.TriggerKind
import com.example.engine.CutInEvent
import com.example.engine.EnemyEntity
import com.example.engine.EnemyKind
import com.example.engine.ImpactRing
import com.example.engine.PixelSpriteArt
import com.example.engine.ShadowCloneEntity
import com.example.engine.TelegraphShape
import com.example.engine.WorldRenderSnapshot
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.MysticVioletDark
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Canvas Thế Giới Mở 11400 x 6840 với đồ họa VFX phong cách Anime Fighting Pixel-Art:
 * - Quả cầu năng lượng xoáy đa lớp (16 tia phát sáng, 3 vòng quỹ đạo trắng-neon, lõi trắng chói)
 * - Vòng sóng chấn động hoàng kim + tia chớp chéo + gai lửa đen (dark flame) tương phản cao
 * - Phi tiêu năng lượng 3 cánh xoay sáng rực & hào quang viền sáng cho Kael / Phân Thân / Boss
 * - Dải Cut-In tốc độ nghiêng (nền đen + sọc tím neon + viền trắng dày + chân dung Kael rực sáng)
 * - Bộ đếm Combo vàng cam nổi bật bên trái màn hình
 */
@Composable
fun GameCanvas(
    snapshot: WorldRenderSnapshot,
    modifier: Modifier = Modifier
) {
    val rainTex = ImageBitmap.imageResource(id = R.drawable.img_arena_rain_1798029112094)
    val emberTex = ImageBitmap.imageResource(id = R.drawable.img_arena_ember_1798029113261)
    val astralTex = ImageBitmap.imageResource(id = R.drawable.img_arena_astral_1798029112694)

    val damagePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setShadowLayer(5f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 16f
            setShadowLayer(4f, 1.5f, 1.5f, android.graphics.Color.BLACK)
        }
    }
    val comboPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            setShadowLayer(8f, 3f, 3f, android.graphics.Color.rgb(120, 20, 0))
        }
    }
    val cutInTitlePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            setShadowLayer(12f, 4f, 4f, android.graphics.Color.BLACK)
        }
    }
    val weatherSeeds = remember {
        List(38) { i -> Offset(((i * 97) % 1280).toFloat(), ((i * 173) % 720).toFloat()) }
    }

    Box(modifier = modifier.fillMaxSize().background(VoidNight)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val zoom = snapshot.cameraZoom.coerceIn(0.40f, 1.45f)
            val targetViewWidth = 1180f / zoom
            val scale = size.width / targetViewWidth
            val viewW = size.width / scale
            val viewH = size.height / scale

            val camX = snapshot.cameraX.coerceIn(
                (viewW / 2f).coerceAtMost(snapshot.worldWidth / 2f),
                (snapshot.worldWidth - viewW / 2f).coerceAtLeast(snapshot.worldWidth / 2f)
            )
            val camY = snapshot.cameraY.coerceIn(
                (viewH / 2f).coerceAtMost(snapshot.worldHeight / 2f),
                (snapshot.worldHeight - viewH / 2f).coerceAtLeast(snapshot.worldHeight / 2f)
            )

            val shakeX = if (snapshot.shakeIntensity > 0.2f) sin(snapshot.renderTick * 1.7f) * snapshot.shakeIntensity else 0f
            val shakeY = if (snapshot.shakeIntensity > 0.2f) cos(snapshot.renderTick * 2.1f) * snapshot.shakeIntensity else 0f

            val left = camX - viewW / 2f
            val top = camY - viewH / 2f

            withTransform({
                scale(scale, scale, pivot = Offset.Zero)
                translate(-left + shakeX, -top + shakeY)
            }) {
                // 1. 6x4 tiled open-world biome map (11400 x 6840) with strict culling
                val tileW = 1900
                val tileH = 1710
                val startCol = ((left - 80f) / tileW).toInt().coerceIn(0, 5)
                val endCol = ((left + viewW + 80f) / tileW).toInt().coerceIn(0, 5)
                val startRow = ((top - 80f) / tileH).toInt().coerceIn(0, 3)
                val endRow = ((top + viewH + 80f) / tileH).toInt().coerceIn(0, 3)

                for (row in startRow..endRow) {
                    for (col in startCol..endCol) {
                        val tx = col * tileW
                        val ty = row * tileH
                        val tex = when {
                            col >= 4 && row < 2 -> astralTex
                            col >= 4 && row >= 2 -> emberTex
                            col in 2..3 && row < 2 -> emberTex
                            else -> rainTex
                        }
                        drawImage(image = tex, dstOffset = IntOffset(tx, ty), dstSize = IntSize(tileW, tileH), filterQuality = FilterQuality.Low)
                    }
                }

                // Connecting stone travel roads between the 8 Save Points
                val spMap = GameCatalog.savePoints.associateBy { it.id }
                GameCatalog.roadLinks.forEach { (fromId, toId) ->
                    val a = spMap[fromId] ?: return@forEach
                    val b = spMap[toId] ?: return@forEach
                    val minX = minOf(a.x, b.x) - 100f; val maxX = maxOf(a.x, b.x) + 100f
                    val minY = minOf(a.y, b.y) - 100f; val maxY = maxOf(a.y, b.y) + 100f
                    if (maxX < left || minX > left + viewW || maxY < top || minY > top + viewH) return@forEach
                    drawTravelRoad(a.x, a.y, b.x, b.y)
                }

                drawLine(Color.White.copy(alpha = 0.08f), Offset(3800f, 0f), Offset(3800f, snapshot.worldHeight), strokeWidth = 10f)
                drawLine(Color.White.copy(alpha = 0.08f), Offset(7600f, 0f), Offset(7600f, snapshot.worldHeight), strokeWidth = 10f)
                drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, 3420f), Offset(snapshot.worldWidth, 3420f), strokeWidth = 10f)

                drawRect(
                    color = StormCyan.copy(alpha = 0.55f),
                    topLeft = Offset(32f, 32f),
                    size = Size(snapshot.worldWidth - 64f, snapshot.worldHeight - 64f),
                    style = Stroke(width = 14f)
                )

                // 1b. Glowing elemental ground cracks under feet
                snapshot.groundCracks.forEach { crack ->
                    if (crack.x < left - crack.radius - 60f || crack.x > left + viewW + crack.radius + 60f ||
                        crack.y < top - crack.radius - 60f || crack.y > top + viewH + crack.radius + 60f
                    ) return@forEach
                    drawGroundCrack(crack)
                }

                // 2. Save Point Shrines
                snapshot.savePoints.forEach { sp ->
                    if (sp.x < left - 200f || sp.x > left + viewW + 200f ||
                        sp.y < top - 200f || sp.y > top + viewH + 200f
                    ) return@forEach

                    val isUnlocked = sp.id in snapshot.unlockedSavePoints
                    val isActive = sp.id == snapshot.activeSavePointId
                    val pulse = 0.5f + 0.5f * sin(snapshot.elapsedSec * 3.5f)
                    val color = if (isActive) JadeEnergy else if (isUnlocked) StormCyan else EmberGold

                    drawCircle(
                        brush = Brush.radialGradient(listOf(color.copy(alpha = 0.34f + pulse * 0.14f), Color.Transparent), center = Offset(sp.x, sp.y), radius = 145f),
                        radius = 145f, center = Offset(sp.x, sp.y)
                    )
                    drawCircle(
                        color = color.copy(alpha = 0.78f), radius = 112f, center = Offset(sp.x, sp.y),
                        style = Stroke(width = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)))
                    )
                    drawRect(color = Color(0xFF1F2A3E), topLeft = Offset(sp.x - 16f, sp.y - 18f), size = Size(32f, 34f))
                    drawRect(color = Color(0xFF3E4F6E), topLeft = Offset(sp.x - 20f, sp.y - 24f), size = Size(40f, 8f))
                    drawCircle(color = color, radius = 11f + pulse * 3f, center = Offset(sp.x, sp.y - 2f))
                    drawCircle(color = Color.White, radius = 5.5f, center = Offset(sp.x, sp.y - 2f))

                    labelPaint.color = color.toArgb()
                    drawContext.canvas.nativeCanvas.drawText(if (isActive) "★ ${sp.name}" else sp.name, sp.x, sp.y - 38f, labelPaint)
                }

                // 3. Mystery Ambush Trigger Circles (Elite / Boss)
                snapshot.triggers.forEach { tr ->
                    val def = tr.def
                    if (def.x < left - def.triggerRadius - 60f || def.x > left + viewW + def.triggerRadius + 60f ||
                        def.y < top - def.triggerRadius - 60f || def.y > top + viewH + def.triggerRadius + 60f
                    ) return@forEach

                    val pulse = 0.5f + 0.5f * sin(snapshot.elapsedSec * 4.2f)
                    if (!tr.isActive && tr.respawnCooldown <= 0f) {
                        val isBoss = def.kind == TriggerKind.BOSS
                        drawCircle(
                            brush = Brush.radialGradient(listOf(def.primaryColor.copy(alpha = 0.25f + pulse * 0.1f), Color.Transparent), center = Offset(def.x, def.y), radius = def.triggerRadius),
                            radius = def.triggerRadius, center = Offset(def.x, def.y)
                        )
                        drawCircle(
                            color = def.primaryColor.copy(alpha = 0.72f + pulse * 0.24f), radius = def.triggerRadius, center = Offset(def.x, def.y),
                            style = Stroke(width = if (isBoss) 6.5f else 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 14f)))
                        )
                        drawCircle(color = Color.White.copy(alpha = 0.45f), radius = 38f + pulse * 10f, center = Offset(def.x, def.y), style = Stroke(width = 3f))
                        labelPaint.color = def.primaryColor.toArgb()
                        drawContext.canvas.nativeCanvas.drawText(if (isBoss) "BOSS: ${def.name}" else "TINH ANH: ${def.name}", def.x, def.y + 6f, labelPaint)
                    } else if (tr.respawnCooldown > 0f && !tr.isActive) {
                        labelPaint.color = Color.LightGray.toArgb()
                        drawContext.canvas.nativeCanvas.drawText("Hồi sinh ${tr.respawnCooldown.toInt()}s", def.x, def.y, labelPaint)
                    }
                }

                // 4. Hand-crafted 2D Multi-Element Animated Zones (all 5 elements + 20 combinations!)
                snapshot.elementZones.forEach { z ->
                    if (z.x < left - z.radius - 80f || z.x > left + viewW + z.radius + 80f ||
                        z.y < top - z.radius - 80f || z.y > top + viewH + z.radius + 80f
                    ) return@forEach
                    drawElementZone2D(z, snapshot.elapsedSec)
                }
                snapshot.rainZones.forEach { rz ->
                    if (rz.x < left - rz.radius - 100f || rz.x > left + viewW + rz.radius + 100f ||
                        rz.y < top - rz.radius - 280f || rz.y > top + viewH + rz.radius + 100f
                    ) return@forEach
                    drawRainZone2D(rz, snapshot.elapsedSec)
                }

                // 5. Boss Telegraphs
                snapshot.telegraphs.forEach { t ->
                    val ratio = (t.elapsed / t.duration).coerceIn(0f, 1f)
                    when (t.shape) {
                        TelegraphShape.CIRCLE -> {
                            drawCircle(color = t.color.copy(alpha = 0.18f + ratio * 0.28f), radius = t.radius, center = Offset(t.x, t.y))
                            drawCircle(color = t.color.copy(alpha = 0.9f), radius = t.radius * ratio, center = Offset(t.x, t.y), style = Stroke(width = 3.5f))
                            drawCircle(color = Color.White.copy(alpha = 0.65f), radius = t.radius, center = Offset(t.x, t.y), style = Stroke(width = 2.5f))
                        }
                        TelegraphShape.RING -> {
                            val midR = (t.innerRadius + t.radius) / 2f
                            drawCircle(color = t.color.copy(alpha = 0.16f + ratio * 0.26f), radius = midR, center = Offset(t.x, t.y), style = Stroke(width = t.radius - t.innerRadius))
                            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = t.innerRadius + (t.radius - t.innerRadius) * ratio, center = Offset(t.x, t.y), style = Stroke(width = 3.5f))
                        }
                        TelegraphShape.LINE -> {
                            drawLine(color = t.color.copy(alpha = 0.26f + ratio * 0.35f), start = Offset(t.x, t.y), end = Offset(t.endX, t.endY), strokeWidth = t.radius, cap = StrokeCap.Round)
                            drawLine(color = Color.White.copy(alpha = 0.85f * ratio), start = Offset(t.x, t.y), end = Offset(t.endX, t.endY), strokeWidth = 4f + 9f * ratio, cap = StrokeCap.Round)
                        }
                    }
                }

                // 6. Dash Afterimages
                snapshot.afterimages.forEach { ghost ->
                    withTransform({ if (ghost.facingX < 0f) scale(-1f, 1f, pivot = Offset(ghost.x, ghost.y)) }) {
                        drawImage(
                            image = PixelSpriteArt.heroDash,
                            dstOffset = IntOffset((ghost.x - 42f).toInt(), (ghost.y - 60f).toInt()),
                            dstSize = IntSize(84, 94),
                            alpha = ghost.alpha * 0.72f,
                            colorFilter = ColorFilter.tint(StormCyan),
                            filterQuality = FilterQuality.None
                        )
                    }
                }

                // 7. Shadow Clones (Phân Thân Ảnh) with luminous rim glow
                snapshot.clones.forEach { clone ->
                    drawShadowClone(clone, snapshot.elapsedSec)
                }

                // 8. Visible Enemies + Kael sorted by Y
                val visibleEnemies = snapshot.enemies
                    .filter { it.x in (left - 180f)..(left + viewW + 180f) && it.y in (top - 180f)..(top + viewH + 180f) }
                    .sortedBy { it.y }

                var playerDrawn = false
                for (e in visibleEnemies) {
                    if (!playerDrawn && snapshot.player.y < e.y) {
                        drawPlayerSprite(snapshot)
                        playerDrawn = true
                    }
                    if (e.marks.isNotEmpty() || e.chainTimer > 0f) {
                        val sealColor = e.marks.lastOrNull()?.color ?: e.chainElements.lastOrNull()?.color ?: EmberGold
                        drawEnemyPrimedSeal(e.x, e.y, e.radius, sealColor, snapshot.elapsedSec)
                    }
                    drawSlowWaterRippleOnEnemy(e, snapshot.elapsedSec)
                    drawEnemySprite(e, snapshot.elapsedSec)
                    drawFrozenIceOnEnemy(e, snapshot.elapsedSec)
                    drawRootedVinesOnEnemy(e, snapshot.elapsedSec)
                }
                if (!playerDrawn) drawPlayerSprite(snapshot)

                // 8a. Channeled Flame Breath Cone, Wind Sphere Dome & Water Tier-2 Charge VFX
                if (snapshot.player.isBreathingFire) {
                    drawFlameBreathCone2D(snapshot.player, snapshot.elapsedSec)
                }
                if (snapshot.player.isChargingWindSphere) {
                    drawWindSphereCharge2D(snapshot.player, snapshot.elapsedSec)
                }
                if (snapshot.player.isWaterCharging) {
                    drawWaterCharge2D(snapshot.player, snapshot.elapsedSec)
                }

                // 8a2. Giant sweeping Tsunami Waves (Đại Hồng Thủy)
                snapshot.tsunamiWaves.forEach { w ->
                    val pad = w.width + 140f
                    if (w.x < left - pad || w.x > left + viewW + pad ||
                        w.y < top - pad || w.y > top + viewH + pad
                    ) return@forEach
                    drawTsunamiWave2D(w, snapshot.elapsedSec)
                }

                // 8b. Towering Traveling Suction Tornadoes (Phong Long Quyển / Lốc Xoáy Lửa) engulfing pulled enemies
                snapshot.tornadoes.forEach { t ->
                    val pad = t.pullRadius + 180f
                    if (t.x < left - pad || t.x > left + viewW + pad ||
                        t.y < top - pad - 240f || t.y > top + viewH + pad
                    ) return@forEach
                    drawTornadoVortex2D(t, snapshot.elapsedSec)
                }

                // 9. Slash arcs (7-hit sword combo with unique sweep angle & thickness!)
                snapshot.slashes.forEach { s ->
                    val alpha = (s.life / s.maxLife).coerceIn(0f, 1f)
                    val deg = Math.toDegrees(s.angleRad.toDouble()).toFloat()
                    val half = s.sweepDeg / 2f
                    val thick = s.thicknessScale
                    drawArc(
                        color = s.color.copy(alpha = alpha * 0.42f), startAngle = deg - half - 6f, sweepAngle = (s.sweepDeg + 12f).coerceAtMost(360f), useCenter = false,
                        topLeft = Offset(s.x - s.radius * 1.06f, s.y - s.radius * 1.06f), size = Size(s.radius * 2.12f, s.radius * 2.12f),
                        style = Stroke(width = 24f * thick * alpha, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = s.color.copy(alpha = alpha * 0.92f), startAngle = deg - half, sweepAngle = s.sweepDeg.coerceAtMost(360f), useCenter = false,
                        topLeft = Offset(s.x - s.radius, s.y - s.radius), size = Size(s.radius * 2f, s.radius * 2f),
                        style = Stroke(width = 13f * thick * alpha, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = alpha), startAngle = deg - half * 0.80f, sweepAngle = (s.sweepDeg * 0.80f).coerceAtMost(360f), useCenter = false,
                        topLeft = Offset(s.x - s.radius * 0.92f, s.y - s.radius * 0.92f), size = Size(s.radius * 1.84f, s.radius * 1.84f),
                        style = Stroke(width = 5.5f * thick * alpha, cap = StrokeCap.Round)
                    )
                }

                // 9b. Charged Piercing Thrust Lances
                snapshot.thrustBeams.forEach { beam ->
                    drawThrustBeam(beam)
                }

                // 10. 2D Animated Elemental Projectiles (fireball, pixel wave, wind swirl, braided vine, boulder)
                snapshot.projectiles.forEach { p ->
                    if (drawElementProjectile2D(p, snapshot.elapsedSec)) return@forEach
                    if (p.isCrescent) {
                        val spinDeg = (snapshot.elapsedSec * 720f + p.x * 0.8f) % 360f
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), p.color.copy(alpha = 0.55f), Color.Transparent), center = Offset(p.x, p.y), radius = p.radius * 2.2f),
                            radius = p.radius * 2.2f, center = Offset(p.x, p.y)
                        )
                        rotate(spinDeg, pivot = Offset(p.x, p.y)) {
                            for (b in 0..2) {
                                val a = b * 120f
                                drawArc(
                                    color = p.color, startAngle = a - 28f, sweepAngle = 56f, useCenter = false,
                                    topLeft = Offset(p.x - p.radius * 1.45f, p.y - p.radius * 1.45f), size = Size(p.radius * 2.9f, p.radius * 2.9f),
                                    style = Stroke(width = 9f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Color.White, startAngle = a - 20f, sweepAngle = 40f, useCenter = false,
                                    topLeft = Offset(p.x - p.radius * 1.2f, p.y - p.radius * 1.2f), size = Size(p.radius * 2.4f, p.radius * 2.4f),
                                    style = Stroke(width = 3.8f, cap = StrokeCap.Round)
                                )
                            }
                        }
                        drawCircle(color = Color.White, radius = p.radius * 0.42f, center = Offset(p.x, p.y))
                    } else {
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color.White, p.color.copy(alpha = 0.85f), p.color.copy(alpha = 0.25f), Color.Transparent), center = Offset(p.x, p.y), radius = p.radius * 2.1f),
                            radius = p.radius * 2.1f, center = Offset(p.x, p.y)
                        )
                        drawCircle(color = Color.White, radius = p.radius * 0.52f, center = Offset(p.x, p.y))
                    }
                }

                // 10a. Hand-crafted 2D One-Shot Elemental Spell Bursts (wave crests, magma pillars, rock spikes, vine snares, wind vortices)
                snapshot.spellBursts.forEach { b ->
                    drawElementBurst2D(b, snapshot.elapsedSec)
                }

                // 10b. Sakuga diagonal slash flash beams
                snapshot.flashLines.forEach { fl ->
                    drawDiagonalFlashLine(fl)
                }

                // 11. Impact Shockwave Rings + Diagonal Flare Spikes + Dark Flame Ink Bursts
                snapshot.impactRings.forEach { ring ->
                    drawImpactRing(ring)
                }

                // 11b. Jagged neon lightning bolts
                snapshot.lightningBolts.forEach { bolt ->
                    drawLightningBolt(bolt, snapshot.elapsedSec)
                }

                // 12. Particles & Floating Damage Numbers
                snapshot.particles.forEach { pt ->
                    val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                    drawRect(color = pt.color.copy(alpha = alpha), topLeft = Offset(pt.x - pt.size / 2f, pt.y - pt.size / 2f), size = Size(pt.size, pt.size))
                }
                snapshot.damageNumbers.forEach { dn ->
                    val alpha = (dn.life / dn.maxLife).coerceIn(0f, 1f)
                    damagePaint.color = dn.color.copy(alpha = alpha).toArgb()
                    damagePaint.textSize = if (dn.isCrit) 27f else 20f
                    drawContext.canvas.nativeCanvas.drawText(dn.text, dn.x, dn.y, damagePaint)
                }
            }

            // Screen-space subtle dark vignette for crisp anime glow contrast
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.34f)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.72f
                ),
                size = size
            )

            // Screen-space ambient atmospheric petals / ember sparks / shooting stars
            drawAtmosphericPetals(snapshot.theme, weatherSeeds, snapshot.elapsedSec)

            // Screen-space converging manga radial speedlines
            val speedlineAlpha = snapshot.screenSpeedlineAlpha.coerceAtLeast(if (snapshot.player.comboCount >= 8) 0.28f else 0f)
            if (speedlineAlpha > 0.02f) {
                drawRadialSpeedlines(
                    alpha = speedlineAlpha,
                    color = if (snapshot.player.comboCount >= 16) EmberGold else StormCyan,
                    time = snapshot.elapsedSec
                )
            }

            // Screen-space elemental impact flash
            if (snapshot.screenFlashAlpha > 0.01f) {
                drawRect(
                    color = snapshot.screenFlashColor.copy(alpha = snapshot.screenFlashAlpha),
                    size = size
                )
            }

            // Screen-space classic B&W anime impact frame flash
            if (snapshot.impactFrameTimer > 0f) {
                drawImpactFrameOverlay(snapshot.impactFrameTimer)
            }

            // Screen-space Anime Golden Combo Counter (echoing Image 2)
            if (snapshot.player.comboCount >= 2) {
                val c = snapshot.player.comboCount
                val pop = 1f + 0.14f * (snapshot.player.comboResetTimer % 0.25f)
                val x = size.width * 0.045f
                val y = size.height * 0.42f
                comboPaint.textSize = 46f * pop
                comboPaint.color = EmberGold.toArgb()
                drawContext.canvas.nativeCanvas.drawText("$c", x, y, comboPaint)
                comboPaint.textSize = 18f
                comboPaint.color = EmberOrange.toArgb()
                drawContext.canvas.nativeCanvas.drawText("COMBO!", x + 4f, y + 22f, comboPaint)
            }

            // Screen-space Slanted Anime Cut-In Speedline Overlay (echoing Images 1 & 3!)
            snapshot.activeCutIn?.let { cutIn ->
                drawAnimeCutInOverlay(cutIn, snapshot.elapsedSec, cutInTitlePaint)
            }
        }
    }
}

private fun DrawScope.drawSwirlingEnergySphere(
    cx: Float, cy: Float, radius: Float, color: Color, fade: Float, time: Float
) {
    val center = Offset(cx, cy)

    // 1. Radiating anime starburst speed-rays shooting outward
    val rayCount = 16
    for (i in 0 until rayCount) {
        val a = (i.toFloat() / rayCount) * (Math.PI * 2f).toFloat() + time * 1.6f
        val innerR = radius * 0.52f
        val outerR = radius * (1.15f + 0.22f * sin(time * 9f + i * 1.9f))
        drawLine(
            color = (if (i % 2 == 0) color else Color.White).copy(alpha = 0.48f * fade),
            start = Offset(cx + cos(a) * innerR, cy + sin(a) * innerR),
            end = Offset(cx + cos(a) * outerR, cy + sin(a) * outerR),
            strokeWidth = if (i % 2 == 0) 4.5f else 2.5f,
            cap = StrokeCap.Round
        )
    }

    // 2. Radiant outer bloom sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.86f * fade), color.copy(alpha = 0.52f * fade), color.copy(alpha = 0.12f * fade), Color.Transparent),
            center = center,
            radius = radius * 1.18f
        ),
        radius = radius * 1.18f,
        center = center
    )

    // 3. Three tilted rotating orbital energy rings (bright white arcs + colored neon halo)
    for (ring in 0..2) {
        rotate(degrees = (ring * 60f) + time * (160f + ring * 45f), pivot = center) {
            val rx = radius * 0.96f
            val ry = radius * (0.42f + ring * 0.1f)
            drawOval(
                color = color.copy(alpha = 0.82f * fade),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 7f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.92f * fade),
                topLeft = Offset(cx - rx * 0.97f, cy - ry * 0.97f),
                size = Size(rx * 1.94f, ry * 1.94f),
                style = Stroke(width = 2.8f)
            )
        }
    }

    // 4. Dazzling white core
    drawCircle(color = Color.White.copy(alpha = 0.90f * fade), radius = radius * 0.36f, center = center)
}

private fun DrawScope.drawImpactRing(ring: ImpactRing) {
    val progress = (1f - ring.life / ring.maxLife).coerceIn(0f, 1f)
    val fade = (ring.life / ring.maxLife).coerceIn(0f, 1f)
    val r = ring.maxRadius * (0.28f + 0.72f * progress)
    val center = Offset(ring.x, ring.y)

    if (ring.isDarkFlame) {
        // Spiky black-flame / dark-ink contrast burst (echoing Image 3)
        val spikes = 12
        for (i in 0 until spikes) {
            val a = (i.toFloat() / spikes) * (Math.PI * 2f).toFloat() + progress * 0.9f
            val len = r * (0.9f + 0.32f * sin(i * 2.7f))
            drawLine(
                color = Color(0xFF06070C).copy(alpha = 0.88f * fade),
                start = Offset(ring.x + cos(a) * r * 0.35f, ring.y + sin(a) * r * 0.35f),
                end = Offset(ring.x + cos(a) * len, ring.y + sin(a) * len),
                strokeWidth = 10f * fade,
                cap = StrokeCap.Round
            )
        }
    }

    // Outer radiant halo + crisp golden/elemental double ring (echoing Image 1)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, ring.color.copy(alpha = 0.55f * fade), Color.Transparent),
            center = center,
            radius = r * 1.18f
        ),
        radius = r * 1.18f,
        center = center
    )
    drawCircle(color = ring.color.copy(alpha = 0.9f * fade), radius = r, center = center, style = Stroke(width = 14f * fade))
    drawCircle(color = Color.White.copy(alpha = 0.95f * fade), radius = r * 0.94f, center = center, style = Stroke(width = 3.5f * fade))

    if (ring.withSpikes) {
        // 4 diagonal impact flare spikes
        val spikeAngles = listOf(0.72f, 2.42f, 3.86f, 5.56f)
        spikeAngles.forEach { a ->
            drawLine(
                color = ring.color.copy(alpha = 0.88f * fade),
                start = Offset(ring.x + cos(a) * r * 0.45f, ring.y + sin(a) * r * 0.45f),
                end = Offset(ring.x + cos(a) * r * 1.38f, ring.y + sin(a) * r * 1.38f),
                strokeWidth = 5f * fade,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawAnimeCutInOverlay(cutIn: CutInEvent, time: Float, paint: Paint) {
    val progress = (1f - cutIn.life / cutIn.maxLife).coerceIn(0f, 1f)
    // Snappy slide-in / hold / slide-out curve
    val env = when {
        progress < 0.16f -> progress / 0.16f
        progress > 0.78f -> ((1f - progress) / 0.22f).coerceIn(0f, 1f)
        else -> 1f
    }
    val bandHalfH = size.height * 0.135f * env
    if (bandHalfH < 4f) return

    val cy = size.height * 0.47f
    val tilt = size.height * 0.035f

    // Slanted dark anime speedline strip path
    val stripPath = Path().apply {
        moveTo(0f, cy - bandHalfH + tilt)
        lineTo(size.width, cy - bandHalfH - tilt)
        lineTo(size.width, cy + bandHalfH - tilt)
        lineTo(0f, cy + bandHalfH + tilt)
        close()
    }
    drawPath(stripPath, color = Color(0xFF06040D).copy(alpha = 0.90f * env))

    // Streaming neon horizontal speedlines (violet + accent color echoing Images 1 & 3!)
    val lineCount = 14
    for (i in 0 until lineCount) {
        val lyFrac = (i.toFloat() / (lineCount - 1)) * 2f - 1f
        val ly = cy + lyFrac * (bandHalfH * 0.88f)
        val scroll = ((time * 2200f + i * 270f) % (size.width + 420f)) - 220f
        val segLen = 200f + (i % 4) * 140f
        val lineCol = when {
            i % 3 == 0 -> cutIn.accentColor
            i % 2 == 0 -> MysticViolet
            else -> MysticVioletDark
        }
        drawLine(
            color = lineCol.copy(alpha = 0.78f * env),
            start = Offset(scroll - segLen, ly + tilt * (1f - 2f * (scroll / size.width))),
            end = Offset(scroll, ly + tilt * (1f - 2f * (scroll / size.width))),
            strokeWidth = if (i % 3 == 0) 4.5f else 2.2f
        )
    }

    // Thick razor-sharp white slanted top & bottom border bars
    drawLine(Color.White.copy(alpha = env), Offset(0f, cy - bandHalfH + tilt), Offset(size.width, cy - bandHalfH - tilt), strokeWidth = 6.5f)
    drawLine(Color.White.copy(alpha = env), Offset(0f, cy + bandHalfH + tilt), Offset(size.width, cy + bandHalfH - tilt), strokeWidth = 6.5f)

    // Glowing enlarged Kael pixel-art bust on right edge of cut-in strip
    val portraitSize = (bandHalfH * 2.5f).toInt().coerceAtLeast(16)
    val px = (size.width * 0.80f - (1f - env) * 110f).toInt()
    val py = (cy - bandHalfH * 1.45f).toInt()
    drawCircle(
        brush = Brush.radialGradient(listOf(cutIn.accentColor.copy(alpha = 0.65f * env), Color.Transparent), center = Offset(px + portraitSize * 0.5f, py + portraitSize * 0.5f), radius = portraitSize * 0.85f),
        radius = portraitSize * 0.85f, center = Offset(px + portraitSize * 0.5f, py + portraitSize * 0.5f)
    )
    drawImage(
        image = PixelSpriteArt.heroAttack,
        dstOffset = IntOffset(px, py),
        dstSize = IntSize(portraitSize, portraitSize),
        alpha = env,
        filterQuality = FilterQuality.None
    )

    // Sweeping bold skill / reaction title
    val tx = size.width * 0.08f + (1f - env) * -60f
    paint.textSize = (size.height * 0.068f).coerceIn(28f, 52f)
    paint.color = Color.White.copy(alpha = env).toArgb()
    drawContext.canvas.nativeCanvas.drawText(cutIn.title, tx, cy + tilt * 0.2f - 2f, paint)
    paint.textSize = (size.height * 0.028f).coerceIn(13f, 22f)
    paint.color = cutIn.accentColor.copy(alpha = env).toArgb()
    drawContext.canvas.nativeCanvas.drawText(cutIn.subtitle, tx + 6f, cy + bandHalfH * 0.56f, paint)
}

private fun DrawScope.drawTravelRoad(x1: Float, y1: Float, x2: Float, y2: Float) {
    drawLine(color = Color(0xFF1F2B38).copy(alpha = 0.50f), start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = 74f, cap = StrokeCap.Round)
    drawLine(
        color = Color(0xFF8FA3BA).copy(alpha = 0.28f), start = Offset(x1, y1), end = Offset(x2, y2),
        strokeWidth = 4.5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 26f))
    )
}

private fun DrawScope.drawShadowClone(clone: ShadowCloneEntity, time: Float) {
    val ratio = (clone.life / clone.maxLife).coerceIn(0f, 1f)
    val pulse = 0.5f + 0.5f * sin(time * 9f + clone.id)
    drawCircle(
        brush = Brush.radialGradient(listOf(StormCyan.copy(alpha = 0.42f + pulse * 0.14f), Color.Transparent), center = Offset(clone.x, clone.y - 6f), radius = 48f),
        radius = 48f, center = Offset(clone.x, clone.y - 6f)
    )
    drawOval(color = StormCyan.copy(alpha = 0.34f), topLeft = Offset(clone.x - 24f, clone.y + 18f), size = Size(48f, 14f))
    val sprite = when {
        clone.attackAnimTimer > 0f -> PixelSpriteArt.heroAttack
        (clone.animTime.toInt() % 2) == 0 -> PixelSpriteArt.heroRun0
        else -> PixelSpriteArt.heroRun1
    }
    withTransform({ if (clone.facingX < 0f) scale(-1f, 1f, pivot = Offset(clone.x, clone.y)) }) {
        drawImage(
            image = sprite,
            dstOffset = IntOffset((clone.x - 38f).toInt(), (clone.y - 54f).toInt()),
            dstSize = IntSize(76, 86),
            alpha = 0.84f,
            colorFilter = ColorFilter.tint(StormCyan.copy(alpha = 0.62f)),
            filterQuality = FilterQuality.None
        )
    }
    drawRect(color = Color.Black.copy(alpha = 0.65f), topLeft = Offset(clone.x - 18f, clone.y - 60f), size = Size(36f, 4f))
    drawRect(color = StormCyan, topLeft = Offset(clone.x - 18f, clone.y - 60f), size = Size(36f * ratio, 4f))
}

private fun DrawScope.drawPlayerSprite(snapshot: WorldRenderSnapshot) {
    val p = snapshot.player
    drawOval(color = Color.Black.copy(alpha = 0.5f), topLeft = Offset(p.x - 28f, p.y + 20f), size = Size(56f, 16f))

    // Rotating chakra seal, rising ki aura flames & orbiting Spirit Orbs at high combo
    drawHeroAuraAndOrbs(p, snapshot.elapsedSec)
    // Live charging stance aura & piercing thrust corridor when holding attack
    drawHeroChargeStance(p, snapshot.elapsedSec)

    // Luminous rim energy aura when attacking, dashing, or on high combo
    if (p.attackTimer > 0f || p.dashTimer > 0f || p.comboCount >= 5) {
        val auraCol = if (p.comboCount >= 8) EmberGold else StormCyan
        drawCircle(
            brush = Brush.radialGradient(listOf(auraCol.copy(alpha = 0.42f), Color.Transparent), center = Offset(p.x, p.y - 10f), radius = 58f),
            radius = 58f, center = Offset(p.x, p.y - 10f)
        )
    }
    if (p.shield > 0f) {
        drawCircle(color = JadeEnergy.copy(alpha = 0.22f), radius = 48f, center = Offset(p.x, p.y - 6f))
        drawCircle(color = JadeEnergy.copy(alpha = 0.90f), radius = 48f, center = Offset(p.x, p.y - 6f), style = Stroke(width = 3.5f))
        drawCircle(color = Color.White.copy(alpha = 0.65f), radius = 45f, center = Offset(p.x, p.y - 6f), style = Stroke(width = 1.5f))
    }

    val sprite = when {
        p.dashTimer > 0f -> PixelSpriteArt.heroDash
        p.attackTimer > 0f -> PixelSpriteArt.heroAttack
        p.isMoving -> if ((p.animTime.toInt() % 2) == 0) PixelSpriteArt.heroRun0 else PixelSpriteArt.heroRun1
        else -> if ((p.animTime.toInt() % 2) == 0) PixelSpriteArt.heroIdle0 else PixelSpriteArt.heroIdle1
    }
    val filter = if (p.hitFlashTimer > 0f) ColorFilter.tint(CrimsonHp.copy(alpha = 0.85f)) else null
    withTransform({ if (p.facingX < 0f) scale(-1f, 1f, pivot = Offset(p.x, p.y)) }) {
        drawImage(
            image = sprite,
            dstOffset = IntOffset((p.x - 42f).toInt(), (p.y - 60f).toInt()),
            dstSize = IntSize(84, 94),
            colorFilter = filter,
            filterQuality = FilterQuality.None
        )
    }
}

private fun DrawScope.drawEnemySprite(e: EnemyEntity, time: Float) {
    val isBoss = e.kind == EnemyKind.BOSS
    val isMini = e.isElite || e.kind == EnemyKind.VANGUARD

    val w = when { isBoss -> 138; isMini -> 104; e.kind == EnemyKind.RONIN -> 72; else -> 60 }
    val h = when { isBoss -> 160; isMini -> 118; e.kind == EnemyKind.RONIN -> 84; else -> 66 }

    val airY = e.airHeight.coerceAtLeast(0f)
    val shadowScale = (1f - airY / 240f).coerceIn(0.42f, 1f)
    val drawY = e.y - airY

    drawOval(
        color = Color.Black.copy(alpha = 0.52f * shadowScale),
        topLeft = Offset(e.x - w * 0.36f * shadowScale, e.y + h * 0.24f),
        size = Size(w * 0.72f * shadowScale, (if (isBoss) 26f else 14f) * shadowScale)
    )

    if (isBoss && e.phase >= 2) {
        val auraColor = when (e.bossTheme) {
            BossTheme.RAIN_VILLAGE -> MysticViolet
            BossTheme.EMBER_TEMPLE -> EmberGold
            BossTheme.ASTRAL_CITADEL -> StormCyan
        }
        val r = 82f + sin(time * 7f) * 10f
        drawCircle(
            brush = Brush.radialGradient(listOf(auraColor.copy(alpha = if (e.phase == 3) 0.55f else 0.34f), Color.Transparent), center = Offset(e.x, drawY - 10f), radius = r),
            radius = r, center = Offset(e.x, drawY - 10f)
        )
    } else if (isMini) {
        drawCircle(
            brush = Brush.radialGradient(listOf(EmberGold.copy(alpha = 0.32f), Color.Transparent), center = Offset(e.x, drawY - 6f), radius = 58f),
            radius = 58f, center = Offset(e.x, drawY - 6f)
        )
    }

    val frame = e.animTime.toInt() % 2
    val sprite = when (e.kind) {
        EnemyKind.IMP -> if (frame == 0) PixelSpriteArt.imp0 else PixelSpriteArt.imp1
        EnemyKind.RONIN -> if (frame == 0) PixelSpriteArt.ronin0 else PixelSpriteArt.ronin1
        EnemyKind.VANGUARD -> if (frame == 0) PixelSpriteArt.vanguard0 else PixelSpriteArt.vanguard1
        EnemyKind.BOSS -> when (e.bossTheme) {
            BossTheme.RAIN_VILLAGE -> when { e.phase == 3 -> PixelSpriteArt.boss1Enrage; frame == 0 -> PixelSpriteArt.boss1Idle0; else -> PixelSpriteArt.boss1Idle1 }
            BossTheme.EMBER_TEMPLE -> when { e.phase == 3 -> PixelSpriteArt.boss2Enrage; frame == 0 -> PixelSpriteArt.boss2Idle0; else -> PixelSpriteArt.boss2Idle1 }
            BossTheme.ASTRAL_CITADEL -> when { e.phase == 3 -> PixelSpriteArt.boss3Enrage; frame == 0 -> PixelSpriteArt.boss3Idle0; else -> PixelSpriteArt.boss3Idle1 }
        }
    }

    val flash = if (e.hitFlashTimer > 0f) ColorFilter.tint(Color.White.copy(alpha = 0.90f)) else null
    withTransform({
        if (airY > 6f) rotate(sin(time * 16f + e.id) * 14f, pivot = Offset(e.x, drawY))
        if (e.facingX < 0f) scale(-1f, 1f, pivot = Offset(e.x, drawY))
    }) {
        drawImage(image = sprite, dstOffset = IntOffset((e.x - w / 2f).toInt(), (drawY - h * 0.68f).toInt()), dstSize = IntSize(w, h), colorFilter = flash, filterQuality = FilterQuality.None)
    }

    if (!isBoss && e.hp < e.maxHp) {
        val barW = if (isMini) 72f else 44f
        val barX = e.x - barW / 2f; val barY = drawY - h * 0.72f
        drawRect(color = Color.Black.copy(alpha = 0.80f), topLeft = Offset(barX - 1f, barY - 1f), size = Size(barW + 2f, 8f))
        drawRect(color = if (isMini) EmberGold else CrimsonHp, topLeft = Offset(barX, barY), size = Size(barW * (e.hp / e.maxHp).coerceIn(0f, 1f), 6f))
    }

    if (e.marks.isNotEmpty()) {
        val markY = drawY - h * 0.80f - (if (!isBoss && e.hp < e.maxHp) 8f else 0f)
        val spacing = 16f
        val startX = e.x - ((e.marks.size - 1) * spacing) / 2f
        e.marks.forEachIndexed { idx, elem ->
            val mx = startX + idx * spacing
            drawCircle(color = Color.Black.copy(alpha = 0.88f), radius = 8f, center = Offset(mx, markY))
            drawCircle(color = elem.color, radius = 5.8f, center = Offset(mx, markY))
            drawCircle(color = Color.White, radius = 2.2f, center = Offset(mx, markY))
        }
    }
}
