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
        // TOP-LEFT: HP / Energy / XP bar + quick Skill Tree / Blacksmith buttons
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(
                modifier = Modifier
                    .width(178.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidNight.copy(alpha = 0.78f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmberGold)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("LV.${snapshot.playerLevel}", style = MaterialTheme.typography.labelSmall, color = VoidNight, fontSize = 8.sp)
                        }
                        Spacer(Modifier.width(5.dp))
                        Text("KAEL", style = MaterialTheme.typography.labelLarge, color = Color.White, fontSize = 11.sp)
                    }
                    Text("${snapshot.playerGold}G", style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 9.sp)
                }

                Spacer(Modifier.height(4.dp))
                // HP bar
                val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(3.dp)).background(Color.Black.copy(alpha = 0.7f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth(hpRatio).height(10.dp).background(Brush.horizontalGradient(listOf(CrimsonHpDark, CrimsonHp))))
                    Text("${player.hp.toInt()}/${player.maxHp.toInt()}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 7.sp, modifier = Modifier.align(Alignment.Center))
                }

                Spacer(Modifier.height(3.dp))
                // Energy bar
                val enRatio = (player.energy / player.maxEnergy).coerceIn(0f, 1f)
                Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.Black.copy(alpha = 0.7f))) {
                    Box(modifier = Modifier.fillMaxWidth(enRatio).height(6.dp).background(Brush.horizontalGradient(listOf(StormCyan, JadeEnergy))))
                }

                Spacer(Modifier.height(3.dp))
                // XP bar
                val xpRatio = (snapshot.playerXp.toFloat() / snapshot.playerXpToNext.coerceAtLeast(1)).coerceIn(0f, 1f)
                Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.dp)).background(Color.Black.copy(alpha = 0.7f))) {
                    Box(modifier = Modifier.fillMaxWidth(xpRatio).height(5.dp).background(EmberGold))
                }

                if (player.shield > 0f || player.comboCount >= 3) {
                    Spacer(Modifier.height(3.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (player.shield > 0f) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = JadeEnergy, modifier = Modifier.size(11.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("+${player.shield.toInt()}", style = MaterialTheme.typography.labelSmall, color = JadeEnergy, fontSize = 8.sp)
                            }
                        } else Spacer(Modifier.width(1.dp))
                        if (player.comboCount >= 3) {
                            Text("${player.comboCount} COMBO", style = MaterialTheme.typography.labelLarge, color = EmberGold, fontSize = 9.sp)
                        }
                    }
                }
            }

            // Compact quick-menu buttons (Skill Tree & Blacksmith) — 48dp accessible hit targets
            IconButton(
                onClick = onSkillTreeClick,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidNight.copy(alpha = 0.76f))
                    .border(1.dp, if (skillPoints > 0) JadeEnergy else PanelBorder, RoundedCornerShape(10.dp))
                    .testTag("hud_skill_tree_button")
            ) {
                Icon(Icons.Filled.AccountTree, contentDescription = "Cây kỹ năng", tint = if (skillPoints > 0) JadeEnergy else StormCyan, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onBlacksmithClick,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidNight.copy(alpha = 0.76f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                    .testTag("hud_blacksmith_button")
            ) {
                Icon(Icons.Filled.Build, contentDescription = "Lò rèn", tint = EmberGold, modifier = Modifier.size(20.dp))
            }
        }

        // TOP-CENTER: Multi-bar Boss/Elite HP OR current Region badge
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

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidNight.copy(alpha = 0.82f))
                    .border(1.5.dp, barColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                    Text("P${boss.phase} • x$currentBarIndex", style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 8.sp)
                }
                Spacer(Modifier.height(3.dp))
                Box(modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(3.dp)).background(Color.Black.copy(alpha = 0.78f))) {
                    if (currentBarIndex > 1) Box(modifier = Modifier.fillMaxSize().background(barColor.copy(alpha = 0.25f)))
                    Box(modifier = Modifier.fillMaxWidth(currentBarFill).height(9.dp).background(barColor))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(VoidNight.copy(alpha = 0.72f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(9.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(snapshot.regionName, style = MaterialTheme.typography.labelLarge, color = StormCyan, fontSize = 11.sp)
                Text(snapshot.regionSubtitle, style = MaterialTheme.typography.labelSmall, color = MistGray, fontSize = 7.sp)
            }
        }

        // TOP-RIGHT: Open-World Minimap (3600 x 2160) + Pause
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(width = 116.dp, height = 70.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(VoidNight.copy(alpha = 0.82f))
                    .border(1.2.dp, StormCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .semantics { contentDescription = "Bản đồ thế giới nhỏ" }
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                    val sx = size.width / snapshot.worldWidth
                    val sy = size.height / snapshot.worldHeight

                    // Subtle region grid lines
                    drawLine(Color.White.copy(alpha = 0.12f), Offset(1200f * sx, 0f), Offset(1200f * sx, size.height), strokeWidth = 1f)
                    drawLine(Color.White.copy(alpha = 0.12f), Offset(2400f * sx, 0f), Offset(2400f * sx, size.height), strokeWidth = 1f)
                    drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, 1080f * sy), Offset(size.width, 1080f * sy), strokeWidth = 1f)

                    // Save points (cyan/jade squares)
                    snapshot.savePoints.forEach { sp ->
                        val c = if (sp.id == snapshot.activeSavePointId) JadeEnergy
                        else if (sp.id in snapshot.unlockedSavePoints) StormCyan else Color.White.copy(alpha = 0.45f)
                        drawRect(color = c, topLeft = Offset(sp.x * sx - 3f, sp.y * sy - 3f), size = Size(6f, 6f))
                    }

                    // Elite / Boss ambush zones
                    snapshot.triggers.forEach { tr ->
                        if (tr.respawnCooldown <= 0f || tr.isActive) {
                            val c = if (tr.def.kind == TriggerKind.BOSS) MysticViolet else EmberGold
                            drawCircle(
                                color = c,
                                radius = if (tr.def.kind == TriggerKind.BOSS) 4.2.dp.toPx() else 2.8.dp.toPx(),
                                center = Offset(tr.def.x * sx, tr.def.y * sy),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }

                    // Nearby monsters
                    snapshot.enemies.forEach { e ->
                        if (e.kind != EnemyKind.BOSS && !e.isElite) {
                            drawCircle(color = CrimsonHp.copy(alpha = 0.75f), radius = 1.4.dp.toPx(), center = Offset(e.x * sx, e.y * sy))
                        }
                    }

                    // Player dot
                    drawCircle(color = Color.White, radius = 3.2.dp.toPx(), center = Offset(player.x * sx, player.y * sy))
                    drawCircle(color = StormCyan, radius = 2.1.dp.toPx(), center = Offset(player.x * sx, player.y * sy))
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
    }
}
