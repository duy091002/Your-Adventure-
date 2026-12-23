package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TriggerKind
import com.example.engine.EnemyKind
import com.example.engine.WorldRenderSnapshot
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.CrimsonHpDark
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import kotlin.math.ceil

@Composable
fun CombatHud(
    snapshot: WorldRenderSnapshot,
    skillPoints: Int,
    onSkillTreeClick: () -> Unit,
    onBlacksmithClick: () -> Unit,
    onPauseClick: () -> Unit,
    onZoomIn: () -> Unit = {},
    onZoomOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val player = snapshot.player
    val boss = snapshot.focusedBoss

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // TOP-LEFT: Metallic Anime-Fighter HP / Energy / XP Frame with Kael Pixel Portrait
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 6.dp, bottomStart = 12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2538), Color(0xFF070B14))))
                    .border(
                        width = 1.6.dp,
                        brush = Brush.horizontalGradient(listOf(StormCyan, Color(0xFF6C84A8), Color(0xFF283956))),
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 6.dp, bottomStart = 12.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                // Glowing cyan avatar frame with Kael pixel portrait (echoing reference screenshots)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 10.dp, bottomEnd = 4.dp, bottomStart = 10.dp))
                        .background(Brush.radialGradient(listOf(StormCyan.copy(alpha = 0.35f), Color(0xFF060A14))))
                        .border(2.dp, StormCyan, RoundedCornerShape(topStart = 4.dp, topEnd = 10.dp, bottomEnd = 4.dp, bottomStart = 10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(36.dp)) {
                        drawImage(
                            image = com.example.engine.PixelSpriteArt.heroIdle0,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                            filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .clip(RoundedCornerShape(3.dp))
                            .background(EmberGold)
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                    ) {
                        Text("${snapshot.playerLevel}", style = MaterialTheme.typography.labelSmall, color = VoidNight, fontSize = 7.sp)
                    }
                }

                Spacer(Modifier.width(7.dp))

                Column(modifier = Modifier.width(152.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("KAEL", style = MaterialTheme.typography.labelLarge, color = Color.White, fontSize = 11.sp)
                        Text("${snapshot.playerGold}G", style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 9.sp)
                    }

                    Spacer(Modifier.height(3.dp))
                    // Glossy Crimson HP bar with white leading sheen
                    val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(11.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF05070D))
                            .border(0.8.dp, Color(0xFF6C84A8).copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpRatio)
                                .height(11.dp)
                                .background(Brush.verticalGradient(listOf(Color(0xFFFF7A94), CrimsonHp, CrimsonHpDark)))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpRatio)
                                .height(2.dp)
                                .background(Color.White.copy(alpha = 0.45f))
                        )
                        Text(
                            "${player.hp.toInt()}/${player.maxHp.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontSize = 7.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    Spacer(Modifier.height(2.5.dp))
                    // Razor Electric Cyan Energy (KHÍ / CHAKRA) bar
                    val enRatio = (player.energy / player.maxEnergy).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF05070D))
                            .border(0.6.dp, StormCyan.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(enRatio)
                                .height(6.dp)
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0091EA), StormCyan, Color.White)))
                        )
                    }

                    Spacer(Modifier.height(2.5.dp))
                    // Slim Golden XP bar
                    val xpRatio = (snapshot.playerXp.toFloat() / snapshot.playerXpToNext.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.Black.copy(alpha = 0.78f))) {
                        Box(modifier = Modifier.fillMaxWidth(xpRatio).height(4.dp).background(EmberGold))
                    }

                    if (player.shield > 0f) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = JadeEnergy, modifier = Modifier.size(10.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("+${player.shield.toInt()}", style = MaterialTheme.typography.labelSmall, color = JadeEnergy, fontSize = 8.sp)
                        }
                    }
                }
            }

            // Compact quick-menu buttons (Skill Tree & Blacksmith) — 48dp accessible hit targets
            IconButton(
                onClick = onSkillTreeClick,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2538), Color(0xFF080D17))))
                    .border(1.4.dp, if (skillPoints > 0) JadeEnergy else Color(0xFF5A7194), RoundedCornerShape(10.dp))
                    .testTag("hud_skill_tree_button")
            ) {
                Icon(Icons.Filled.AccountTree, contentDescription = "Cây kỹ năng", tint = if (skillPoints > 0) JadeEnergy else StormCyan, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onBlacksmithClick,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2538), Color(0xFF080D17))))
                    .border(1.4.dp, Color(0xFF5A7194), RoundedCornerShape(10.dp))
                    .testTag("hud_blacksmith_button")
            ) {
                Icon(Icons.Filled.Build, contentDescription = "Lò rèn", tint = EmberGold, modifier = Modifier.size(20.dp))
            }
        }

        // TOP-CENTER: Metallic Hex-Badged Boss/Elite HP OR Region Badge
        if (boss != null) {
            val totalBars = boss.hpBars.coerceAtLeast(1)
            val hpPerBar = boss.maxHp / totalBars
            val currentBarIndex = ceil((boss.hp / hpPerBar).toDouble()).toInt().coerceIn(1, totalBars)
            val currentBarFill = ((boss.hp - (currentBarIndex - 1) * hpPerBar) / hpPerBar).coerceIn(0f, 1f)
            val barColor = when {
                boss.isElite -> EmberGold
                currentBarIndex % 3 == 0 -> MysticViolet
                currentBarIndex % 3 == 2 -> EmberGold
                else -> CrimsonHp
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2538), Color(0xFF070B14))))
                    .border(1.8.dp, barColor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                // Glowing crest badge echoing the center hex emblem in reference UI
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF060A14))
                        .border(1.6.dp, barColor, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("x$currentBarIndex", style = MaterialTheme.typography.labelLarge, color = barColor, fontSize = 11.sp)
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = (if (boss.isElite) "[TINH ANH] " else "") + boss.name.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                            boss.marks.forEach { elem ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(elem.color.copy(alpha = 0.25f))
                                        .border(1.dp, elem.color, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(elem.shortName, style = MaterialTheme.typography.labelSmall, color = elem.color, fontSize = 7.sp)
                                }
                            }
                        }
                        Text("PHASE ${boss.phase}", style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 8.sp)
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF05070D))) {
                        if (currentBarIndex > 1) Box(modifier = Modifier.fillMaxSize().background(barColor.copy(alpha = 0.24f)))
                        Box(modifier = Modifier.fillMaxWidth(currentBarFill).height(10.dp).background(barColor))
                        Box(modifier = Modifier.fillMaxWidth(currentBarFill).height(2.dp).background(Color.White.copy(alpha = 0.45f)))
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A2538).copy(alpha = 0.88f), Color(0xFF080D17).copy(alpha = 0.88f))))
                    .border(1.2.dp, Color(0xFF5A7194), RoundedCornerShape(9.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(snapshot.regionName, style = MaterialTheme.typography.labelLarge, color = StormCyan, fontSize = 11.sp)
                Text(snapshot.regionSubtitle, style = MaterialTheme.typography.labelSmall, color = MistGray, fontSize = 7.sp)
            }
        }

        // TOP-RIGHT: Open-World Minimap (11400 x 6840) + Pause + Zoom +/-
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(width = 118.dp, height = 70.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.82f))
                        .border(1.2.dp, StormCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .semantics { contentDescription = "Bản đồ thế giới nhỏ" }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                        val sx = size.width / snapshot.worldWidth
                        val sy = size.height / snapshot.worldHeight

                        drawLine(Color.White.copy(alpha = 0.14f), Offset(3800f * sx, 0f), Offset(3800f * sx, size.height), strokeWidth = 1f)
                        drawLine(Color.White.copy(alpha = 0.14f), Offset(7600f * sx, 0f), Offset(7600f * sx, size.height), strokeWidth = 1f)
                        drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, 3420f * sy), Offset(size.width, 3420f * sy), strokeWidth = 1f)

                        snapshot.savePoints.forEach { sp ->
                            val c = if (sp.id == snapshot.activeSavePointId) JadeEnergy
                            else if (sp.id in snapshot.unlockedSavePoints) StormCyan else Color.White.copy(alpha = 0.45f)
                            drawRect(color = c, topLeft = Offset(sp.x * sx - 2.5f, sp.y * sy - 2.5f), size = Size(5f, 5f))
                        }

                        snapshot.triggers.forEach { tr ->
                            if (tr.respawnCooldown <= 0f || tr.isActive) {
                                val c = if (tr.def.kind == TriggerKind.BOSS) MysticViolet else EmberGold
                                drawCircle(
                                    color = c,
                                    radius = if (tr.def.kind == TriggerKind.BOSS) 4.dp.toPx() else 2.6.dp.toPx(),
                                    center = Offset(tr.def.x * sx, tr.def.y * sy),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }
                        }

                        snapshot.enemies.forEach { e ->
                            if (e.kind != EnemyKind.BOSS && !e.isElite) {
                                drawCircle(color = CrimsonHp.copy(alpha = 0.7f), radius = 1.1.dp.toPx(), center = Offset(e.x * sx, e.y * sy))
                            }
                        }

                        snapshot.clones.forEach { cl ->
                            drawCircle(color = StormCyan, radius = 1.8.dp.toPx(), center = Offset(cl.x * sx, cl.y * sy))
                        }

                        drawCircle(color = Color.White, radius = 3.2.dp.toPx(), center = Offset(player.x * sx, player.y * sy))
                        drawCircle(color = StormCyan, radius = 2.0.dp.toPx(), center = Offset(player.x * sx, player.y * sy))
                    }
                }

                IconButton(
                    onClick = onPauseClick,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(VoidNight.copy(alpha = 0.78f))
                        .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                        .testTag("pause_button")
                ) {
                    Icon(Icons.Filled.Pause, contentDescription = "Tạm dừng", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            // Zoom - / % / + Controls (48dp accessible touch targets)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onZoomOut,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.78f))
                        .border(1.dp, StormCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .testTag("btn_zoom_out")
                ) {
                    Text("-", style = MaterialTheme.typography.headlineMedium, color = StormCyan, fontSize = 22.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(VoidNight.copy(alpha = 0.78f))
                        .border(1.dp, PanelBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${(snapshot.cameraZoom * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontSize = 9.sp
                    )
                }
                IconButton(
                    onClick = onZoomIn,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.78f))
                        .border(1.dp, StormCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .testTag("btn_zoom_in")
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium, color = StormCyan, fontSize = 20.sp)
                }
            }
        }
    }
}
