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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.engine.EnemyEntity
import com.example.engine.EnemyKind
import com.example.engine.PixelSpriteArt
import com.example.engine.TelegraphShape
import com.example.engine.WorldRenderSnapshot
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Canvas thế giới mở rộng 3600 x 2160 với camera trượt mượt theo Kael:
 * - Ghép 3 biome nền pixel-art (Làng Đêm Mưa, Thánh Địa Hỏa Ngục, Đỉnh Hư Không)
 * - Đường đá nối liền các vùng & Điểm Lưu Trữ (Save Point Shrine)
 * - Vòng ấn ký phục kích ẩn cho Tinh Anh / Đại Boss
 * - Sprite pixel sắc nét (FilterQuality.None), hiệu ứng mưa/lửa/tinh tú và số sát thương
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
            setShadowLayer(4f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 15f
            setShadowLayer(3f, 1f, 1f, android.graphics.Color.BLACK)
        }
    }
    val weatherSeeds = remember {
        List(38) { i -> Offset(((i * 97) % 1280).toFloat(), ((i * 173) % 720).toFloat()) }
    }

    Box(modifier = modifier.fillMaxSize().background(VoidNight)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Keep comfortable zoomed-in view of ~1180x660 world units around Kael
            val targetViewWidth = 1180f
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
                // 1. Seamless 3x2 tiled open-world biome map (3600 x 2160)
                val tileW = 1200
                val tileH = 1080
                for (row in 0..1) {
                    for (col in 0..2) {
                        val tx = col * tileW
                        val ty = row * tileH
                        // Cull off-screen tiles for silky 60 FPS
                        if (tx + tileW < left - 60f || tx > left + viewW + 60f ||
                            ty + tileH < top - 60f || ty > top + viewH + 60f
                        ) continue

                        val tex = when {
                            col == 2 && row == 0 -> astralTex
                            col == 2 && row == 1 -> emberTex
                            col == 1 && row == 0 -> emberTex
                            else -> rainTex
                        }
                        drawImage(
                            image = tex,
                            dstOffset = IntOffset(tx, ty),
                            dstSize = IntSize(tileW, tileH),
                            filterQuality = FilterQuality.Low
                        )
                    }
                }

                // Connecting stone travel paths between Save Points & Regions
                drawTravelRoad(420f, 1680f, 1480f, 1480f)
                drawTravelRoad(420f, 1680f, 920f, 400f)
                drawTravelRoad(1480f, 1480f, 2660f, 1640f)
                drawTravelRoad(1480f, 1480f, 1800f, 480f)
                drawTravelRoad(2660f, 1640f, 2620f, 540f)
                drawTravelRoad(1800f, 480f, 2620f, 540f)
                drawTravelRoad(1480f, 1480f, 1980f, 1600f)
                drawTravelRoad(2660f, 1640f, 3240f, 1620f)
                drawTravelRoad(2620f, 540f, 3260f, 580f)

                // World outer glowing boundary fence
                drawRect(
                    color = StormCyan.copy(alpha = 0.45f),
                    topLeft = Offset(32f, 32f),
                    size = Size(snapshot.worldWidth - 64f, snapshot.worldHeight - 64f),
                    style = Stroke(width = 8f)
                )

                // 2. Save Point Shrines
                snapshot.savePoints.forEach { sp ->
                    if (sp.x < left - 180f || sp.x > left + viewW + 180f ||
                        sp.y < top - 180f || sp.y > top + viewH + 180f
                    ) return@forEach

                    val isUnlocked = sp.id in snapshot.unlockedSavePoints
                    val isActive = sp.id == snapshot.activeSavePointId
                    val pulse = 0.5f + 0.5f * sin(snapshot.elapsedSec * 3.5f)
                    val color = if (isActive) JadeEnergy else if (isUnlocked) StormCyan else EmberGold

                    drawCircle(
                        color = color.copy(alpha = 0.14f + pulse * 0.1f),
                        radius = 112f + pulse * 8f,
                        center = Offset(sp.x, sp.y)
                    )
                    drawCircle(
                        color = color.copy(alpha = 0.72f),
                        radius = 104f,
                        center = Offset(sp.x, sp.y),
                        style = Stroke(
                            width = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))
                        )
                    )
                    // Stone lantern pedestal
                    drawRect(color = Color(0xFF1F2A3E), topLeft = Offset(sp.x - 16f, sp.y - 18f), size = Size(32f, 34f))
                    drawRect(color = Color(0xFF3E4F6E), topLeft = Offset(sp.x - 20f, sp.y - 24f), size = Size(40f, 8f))
                    drawCircle(color = color, radius = 10f + pulse * 3f, center = Offset(sp.x, sp.y - 2f))
                    drawCircle(color = Color.White, radius = 5f, center = Offset(sp.x, sp.y - 2f))

                    labelPaint.color = color.toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        if (isActive) "★ ${sp.name}" else sp.name,
                        sp.x,
                        sp.y - 36f,
                        labelPaint
                    )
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
                            color = def.primaryColor.copy(alpha = 0.09f + pulse * 0.09f),
                            radius = def.triggerRadius,
                            center = Offset(def.x, def.y)
                        )
                        drawCircle(
                            color = def.primaryColor.copy(alpha = 0.65f + pulse * 0.25f),
                            radius = def.triggerRadius,
                            center = Offset(def.x, def.y),
                            style = Stroke(
                                width = if (isBoss) 5f else 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f))
                            )
                        )
                        drawCircle(
                            color = def.primaryColor.copy(alpha = 0.55f),
                            radius = 34f + pulse * 8f,
                            center = Offset(def.x, def.y),
                            style = Stroke(width = 3f)
                        )
                        labelPaint.color = def.primaryColor.toArgb()
                        drawContext.canvas.nativeCanvas.drawText(
                            if (isBoss) "BOSS: ${def.name}" else "TINH ANH: ${def.name}",
                            def.x,
                            def.y + 6f,
                            labelPaint
                        )
                    } else if (tr.respawnCooldown > 0f && !tr.isActive) {
                        labelPaint.color = Color.LightGray.toArgb()
                        drawContext.canvas.nativeCanvas.drawText(
                            "Hồi sinh ${tr.respawnCooldown.toInt()}s",
                            def.x,
                            def.y,
                            labelPaint
                        )
                    }
                }

                // 4. Boss Telegraphs + Ground Elemental Reaction Zones
                snapshot.elementZones.forEach { z ->
                    if (z.x < left - z.radius - 40f || z.x > left + viewW + z.radius + 40f ||
                        z.y < top - z.radius - 40f || z.y > top + viewH + z.radius + 40f
                    ) return@forEach
                    val fade = (z.life / z.maxLife).coerceIn(0f, 1f)
                    val pulse = 0.5f + 0.5f * sin(snapshot.elapsedSec * 7f + z.id)
                    drawCircle(
                        color = z.color.copy(alpha = (0.18f + pulse * 0.1f) * fade),
                        radius = z.radius,
                        center = Offset(z.x, z.y)
                    )
                    drawCircle(
                        color = z.color.copy(alpha = 0.72f * fade),
                        radius = z.radius,
                        center = Offset(z.x, z.y),
                        style = Stroke(width = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f)))
                    )
                }

                snapshot.telegraphs.forEach { t ->
                    val ratio = (t.elapsed / t.duration).coerceIn(0f, 1f)
                    when (t.shape) {
                        TelegraphShape.CIRCLE -> {
                            drawCircle(color = t.color.copy(alpha = 0.16f + ratio * 0.28f), radius = t.radius, center = Offset(t.x, t.y))
                            drawCircle(color = t.color.copy(alpha = 0.85f), radius = t.radius * ratio, center = Offset(t.x, t.y), style = Stroke(width = 3f))
                            drawCircle(color = t.color, radius = t.radius, center = Offset(t.x, t.y), style = Stroke(width = 2.5f))
                        }
                        TelegraphShape.RING -> {
                            val midR = (t.innerRadius + t.radius) / 2f
                            drawCircle(color = t.color.copy(alpha = 0.15f + ratio * 0.26f), radius = midR, center = Offset(t.x, t.y), style = Stroke(width = t.radius - t.innerRadius))
                            drawCircle(color = Color.White.copy(alpha = 0.7f), radius = t.innerRadius + (t.radius - t.innerRadius) * ratio, center = Offset(t.x, t.y), style = Stroke(width = 3f))
                        }
                        TelegraphShape.LINE -> {
                            drawLine(color = t.color.copy(alpha = 0.24f + ratio * 0.35f), start = Offset(t.x, t.y), end = Offset(t.endX, t.endY), strokeWidth = t.radius, cap = StrokeCap.Round)
                            drawLine(color = Color.White.copy(alpha = 0.8f * ratio), start = Offset(t.x, t.y), end = Offset(t.endX, t.endY), strokeWidth = 4f + 8f * ratio, cap = StrokeCap.Round)
                        }
                    }
                }

                // 5. Afterimages
                snapshot.afterimages.forEach { ghost ->
                    withTransform({
                        if (ghost.facingX < 0f) scale(-1f, 1f, pivot = Offset(ghost.x, ghost.y))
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

                // 6. Visible Enemies + Kael sorted by Y
                val visibleEnemies = snapshot.enemies
                    .filter { it.x in (left - 160f)..(left + viewW + 160f) && it.y in (top - 160f)..(top + viewH + 160f) }
                    .sortedBy { it.y }

                var playerDrawn = false
                for (e in visibleEnemies) {
                    if (!playerDrawn && snapshot.player.y < e.y) {
                        drawPlayerSprite(snapshot)
                        playerDrawn = true
                    }
                    drawEnemySprite(e)
                }
                if (!playerDrawn) drawPlayerSprite(snapshot)

                // 7. Slash arcs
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

                // 8. Projectiles
                snapshot.projectiles.forEach { p ->
                    if (p.isCrescent) {
                        val a = Math.toDegrees(atan2(p.vy.toDouble(), p.vx.toDouble())).toFloat()
                        drawArc(color = p.color, startAngle = a - 60f, sweepAngle = 120f, useCenter = false, topLeft = Offset(p.x - p.radius * 1.35f, p.y - p.radius * 1.35f), size = Size(p.radius * 2.7f, p.radius * 2.7f), style = Stroke(width = 7f, cap = StrokeCap.Round))
                        drawArc(color = Color.White, startAngle = a - 42f, sweepAngle = 84f, useCenter = false, topLeft = Offset(p.x - p.radius * 1.1f, p.y - p.radius * 1.1f), size = Size(p.radius * 2.2f, p.radius * 2.2f), style = Stroke(width = 3f, cap = StrokeCap.Round))
                    } else {
                        drawCircle(color = p.color.copy(alpha = 0.35f), radius = p.radius * 1.5f, center = Offset(p.x, p.y))
                        drawCircle(color = p.color, radius = p.radius, center = Offset(p.x, p.y))
                        drawCircle(color = Color.White, radius = p.radius * 0.48f, center = Offset(p.x, p.y))
                    }
                }

                // 9. Particles
                snapshot.particles.forEach { pt ->
                    val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                    drawRect(color = pt.color.copy(alpha = alpha), topLeft = Offset(pt.x - pt.size / 2f, pt.y - pt.size / 2f), size = Size(pt.size, pt.size))
                }

                // 10. Floating damage & XP numbers
                snapshot.damageNumbers.forEach { dn ->
                    val alpha = (dn.life / dn.maxLife).coerceIn(0f, 1f)
                    damagePaint.color = dn.color.copy(alpha = alpha).toArgb()
                    damagePaint.textSize = if (dn.isCrit) 25f else 18f
                    drawContext.canvas.nativeCanvas.drawText(dn.text, dn.x, dn.y, damagePaint)
                }
            }

            // Screen-space ambient weather matching current region
            val t = snapshot.elapsedSec
            when (snapshot.theme) {
                BossTheme.RAIN_VILLAGE -> {
                    weatherSeeds.forEach { seed ->
                        val rx = (seed.x - t * 180f).mod(size.width)
                        val ry = (seed.y + t * 520f).mod(size.height)
                        drawLine(color = Color(0xFFB3E5FC).copy(alpha = 0.22f), start = Offset(rx, ry), end = Offset(rx - 9f, ry + 24f), strokeWidth = 1.5f)
                    }
                }
                BossTheme.EMBER_TEMPLE -> {
                    weatherSeeds.take(26).forEach { seed ->
                        val ex = (seed.x + sin(t * 2f + seed.y) * 20f).mod(size.width)
                        val ey = (seed.y - t * 85f).mod(size.height)
                        drawRect(color = EmberGold.copy(alpha = 0.52f), topLeft = Offset(ex, ey), size = Size(4f, 4f))
                    }
                }
                BossTheme.ASTRAL_CITADEL -> {
                    weatherSeeds.take(26).forEach { seed ->
                        val sx = (seed.x + t * 24f).mod(size.width)
                        val sy = (seed.y + sin(t * 1.4f + seed.x) * 14f).mod(size.height)
                        drawRect(color = StormCyan.copy(alpha = 0.45f), topLeft = Offset(sx, sy), size = Size(3.5f, 3.5f))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawTravelRoad(x1: Float, y1: Float, x2: Float, y2: Float) {
    drawLine(
        color = Color(0xFF1F2B38).copy(alpha = 0.52f),
        start = Offset(x1, y1),
        end = Offset(x2, y2),
        strokeWidth = 66f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF8FA3BA).copy(alpha = 0.28f),
        start = Offset(x1, y1),
        end = Offset(x2, y2),
        strokeWidth = 4f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 22f))
    )
}

private fun DrawScope.drawPlayerSprite(snapshot: WorldRenderSnapshot) {
    val p = snapshot.player
    drawOval(color = Color.Black.copy(alpha = 0.46f), topLeft = Offset(p.x - 28f, p.y + 20f), size = Size(56f, 16f))
    if (p.shield > 0f) {
        drawCircle(color = JadeEnergy.copy(alpha = 0.2f), radius = 46f, center = Offset(p.x, p.y - 6f))
        drawCircle(color = JadeEnergy.copy(alpha = 0.85f), radius = 46f, center = Offset(p.x, p.y - 6f), style = Stroke(width = 3f))
    }
    val sprite = when {
        p.dashTimer > 0f -> PixelSpriteArt.heroDash
        p.attackTimer > 0f -> PixelSpriteArt.heroAttack
        p.isMoving -> if ((p.animTime.toInt() % 2) == 0) PixelSpriteArt.heroRun0 else PixelSpriteArt.heroRun1
        else -> if ((p.animTime.toInt() % 2) == 0) PixelSpriteArt.heroIdle0 else PixelSpriteArt.heroIdle1
    }
    val filter = if (p.hitFlashTimer > 0f) ColorFilter.tint(CrimsonHp.copy(alpha = 0.8f)) else null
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

private fun DrawScope.drawEnemySprite(e: EnemyEntity) {
    val isBoss = e.kind == EnemyKind.BOSS
    val isMini = e.isElite || e.kind == EnemyKind.VANGUARD

    val w = when {
        isBoss -> 136
        isMini -> 102
        e.kind == EnemyKind.RONIN -> 72
        else -> 60
    }
    val h = when {
        isBoss -> 158
        isMini -> 116
        e.kind == EnemyKind.RONIN -> 84
        else -> 66
    }

    drawOval(color = Color.Black.copy(alpha = 0.5f), topLeft = Offset(e.x - w * 0.36f, e.y + h * 0.24f), size = Size(w * 0.72f, if (isBoss) 26f else 14f))

    if (isBoss && e.phase >= 2) {
        val auraColor = when (e.bossTheme) {
            BossTheme.RAIN_VILLAGE -> MysticViolet
            BossTheme.EMBER_TEMPLE -> EmberGold
            BossTheme.ASTRAL_CITADEL -> StormCyan
        }
        drawCircle(color = auraColor.copy(alpha = if (e.phase == 3) 0.32f else 0.18f), radius = 74f + sin(e.animTime * 2f) * 8f, center = Offset(e.x, e.y - 8f))
    } else if (isMini) {
        drawCircle(color = EmberGold.copy(alpha = 0.18f), radius = 50f, center = Offset(e.x, e.y - 6f))
    }

    val frame = e.animTime.toInt() % 2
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
    withTransform({ if (e.facingX < 0f) scale(-1f, 1f, pivot = Offset(e.x, e.y)) }) {
        drawImage(
            image = sprite,
            dstOffset = IntOffset((e.x - w / 2f).toInt(), (e.y - h * 0.68f).toInt()),
            dstSize = IntSize(w, h),
            colorFilter = flash,
            filterQuality = FilterQuality.None
        )
    }

    if (!isBoss && e.hp < e.maxHp) {
        val barW = if (isMini) 70f else 42f
        val barX = e.x - barW / 2f
        val barY = e.y - h * 0.72f
        drawRect(color = Color.Black.copy(alpha = 0.75f), topLeft = Offset(barX, barY), size = Size(barW, 6f))
        drawRect(
            color = if (isMini) EmberGold else CrimsonHp,
            topLeft = Offset(barX, barY),
            size = Size(barW * (e.hp / e.maxHp).coerceIn(0f, 1f), 6f)
        )
    }

    // Active Ngũ Hành elemental marks orbiting overhead
    if (e.marks.isNotEmpty()) {
        val markY = e.y - h * 0.80f - (if (!isBoss && e.hp < e.maxHp) 8f else 0f)
        val spacing = 16f
        val startX = e.x - ((e.marks.size - 1) * spacing) / 2f
        e.marks.forEachIndexed { idx, elem ->
            val mx = startX + idx * spacing
            drawCircle(color = Color.Black.copy(alpha = 0.85f), radius = 7.5f, center = Offset(mx, markY))
            drawCircle(color = elem.color, radius = 5.5f, center = Offset(mx, markY))
            drawCircle(color = Color.White, radius = 2f, center = Offset(mx, markY))
        }
    }
}
