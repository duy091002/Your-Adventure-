package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.TriggerKind
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight

/**
 * Bản đồ Thế Giới Mở (3600 x 2160) & Dịch chuyển nhanh tới các Điểm Lưu Trữ (Save Points).
 */
@Composable
fun StageSelectScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onTeleportSavePoint: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C1426), VoidNight)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("stage_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = IceWhite)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("BẢN ĐỒ THẾ GIỚI MỞ (11400 × 6840)", style = MaterialTheme.typography.headlineMedium, color = IceWhite, fontSize = 16.sp)
                    Text("Rộng ×10 • 6 vùng đất • 30 bãi quái • 4 Tinh Anh • 3 Đại Boss • 8 Điểm Lưu", style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 10.sp)
                }
            }
            Text(
                text = "ĐÃ MỞ: ${progress.unlockedSavePoints.size}/${GameCatalog.savePoints.size} ĐIỂM LƯU",
                style = MaterialTheme.typography.labelLarge,
                color = JadeEnergy,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Left: Visual World Map Overview
            Box(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B1324))
                    .border(1.5.dp, StormCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sx = size.width / GameCatalog.WORLD_WIDTH
                    val sy = size.height / GameCatalog.WORLD_HEIGHT

                    // Draw regions
                    GameCatalog.worldRegions.forEach { reg ->
                        val col = when (reg.id) {
                            "reg_start" -> Color(0xFF153230)
                            "reg_bamboo" -> Color(0xFF142A27)
                            "reg_rain_outpost" -> Color(0xFF1B243D)
                            "reg_ash_marsh" -> Color(0xFF331E22)
                            "reg_ember" -> Color(0xFF3E1C16)
                            else -> Color(0xFF18224A)
                        }
                        drawRect(
                            color = col,
                            topLeft = Offset(reg.minX * sx, reg.minY * sy),
                            size = Size((reg.maxX - reg.minX) * sx, (reg.maxY - reg.minY) * sy)
                        )
                        drawRect(
                            color = Color.White.copy(alpha = 0.14f),
                            topLeft = Offset(reg.minX * sx, reg.minY * sy),
                            size = Size((reg.maxX - reg.minX) * sx, (reg.maxY - reg.minY) * sy),
                            style = Stroke(width = 1.5f)
                        )
                    }

                    // Connecting roads between Save Points
                    val spMap = GameCatalog.savePoints.associateBy { it.id }
                    GameCatalog.roadLinks.forEach { (fromId, toId) ->
                        val a = spMap[fromId] ?: return@forEach
                        val b = spMap[toId] ?: return@forEach
                        drawLine(
                            color = StormCyan.copy(alpha = 0.28f),
                            start = Offset(a.x * sx, a.y * sy),
                            end = Offset(b.x * sx, b.y * sy),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    // Monster camps
                    GameCatalog.monsterCamps.forEach { camp ->
                        drawCircle(
                            color = CrimsonHp.copy(alpha = 0.6f),
                            radius = 5.dp.toPx(),
                            center = Offset(camp.x * sx, camp.y * sy)
                        )
                    }

                    // Ambush Triggers (Elite & Boss)
                    GameCatalog.ambushTriggers.forEach { tr ->
                        val c = if (tr.kind == TriggerKind.BOSS) MysticViolet else EmberGold
                        val r = if (tr.kind == TriggerKind.BOSS) 9.dp.toPx() else 6.5.dp.toPx()
                        drawCircle(color = c.copy(alpha = 0.35f), radius = r * 1.4f, center = Offset(tr.x * sx, tr.y * sy))
                        drawCircle(color = c, radius = r, center = Offset(tr.x * sx, tr.y * sy), style = Stroke(width = 2.dp.toPx()))
                    }

                    // Save points
                    GameCatalog.savePoints.forEach { sp ->
                        val unlocked = sp.id in progress.unlockedSavePoints
                        val active = sp.id == progress.lastSavePointId
                        val c = if (active) JadeEnergy else if (unlocked) StormCyan else Color.Gray
                        drawRect(
                            color = c,
                            topLeft = Offset(sp.x * sx - 6.dp.toPx(), sp.y * sy - 6.dp.toPx()),
                            size = Size(12.dp.toPx(), 12.dp.toPx())
                        )
                    }
                }

                // Legend strip bottom
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LegendDot("Lưu trữ", JadeEnergy)
                    LegendDot("Quái", CrimsonHp)
                    LegendDot("Tinh Anh", EmberGold)
                    LegendDot("Đại Boss", MysticViolet)
                }
            }

            // Right: Save Point Fast Travel List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameCatalog.savePoints, key = { it.id }) { sp ->
                    val unlocked = sp.id in progress.unlockedSavePoints
                    val isLast = sp.id == progress.lastSavePointId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PanelSlate)
                            .border(
                                width = if (isLast) 2.dp else 1.dp,
                                color = if (isLast) JadeEnergy else if (unlocked) StormCyan.copy(alpha = 0.6f) else PanelBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = unlocked) { onTeleportSavePoint(sp.id) }
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Filled.LocationOn else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (isLast) JadeEnergy else if (unlocked) StormCyan else MistGray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(sp.name, style = MaterialTheme.typography.titleMedium, color = IceWhite, fontSize = 13.sp)
                            }
                            Text(
                                text = if (isLast) "HIỆN TẠI" else if (unlocked) "ĐÃ MỞ" else "KHÓA",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLast) JadeEnergy else if (unlocked) StormCyan else MistGray,
                                fontSize = 8.sp
                            )
                        }
                        Text(sp.regionName, style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 11.sp)
                        if (unlocked) {
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = { onTeleportSavePoint(sp.id) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("teleport_${sp.id}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("DỊCH CHUYỂN TỚI ĐÂY", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = IceWhite, fontSize = 8.sp)
    }
}
