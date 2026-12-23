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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.EnemyKind
import com.example.engine.WorldRenderSnapshot
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.CrimsonHpDark
import com.example.ui.theme.EmberGold
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import kotlin.math.ceil

@Composable
fun CombatHud(
    snapshot: WorldRenderSnapshot,
    playerLevel: Int,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val player = snapshot.player
    val boss = snapshot.enemies.firstOrNull { it.kind == EnemyKind.BOSS }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // TOP-LEFT: Player HP / Energy / Shield / Level / Combo
        Column(
            modifier = Modifier
                .width(196.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(VoidNight.copy(alpha = 0.72f))
                .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                .padding(8.dp)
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
                        Text(
                            text = "LV.$playerLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = VoidNight,
                            fontSize = 9.sp
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "KAEL",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "ĐỢT ${snapshot.waveNumber}/3",
                    style = MaterialTheme.typography.labelSmall,
                    color = StormCyan,
                    fontSize = 9.sp
                )
            }

            Spacer(Modifier.height(5.dp))
            // HP bar
            val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(11.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(hpRatio)
                        .height(11.dp)
                        .background(Brush.horizontalGradient(listOf(CrimsonHpDark, CrimsonHp)))
                )
                Text(
                    text = "${player.hp.toInt()}/${player.maxHp.toInt()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = 7.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(Modifier.height(4.dp))
            // Energy bar
            val enRatio = (player.energy / player.maxEnergy).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(enRatio)
                        .height(7.dp)
                        .background(Brush.horizontalGradient(listOf(StormCyan, JadeEnergy)))
                )
            }

            if (player.shield > 0f || player.comboCount >= 3) {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (player.shield > 0f) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = JadeEnergy,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "+${player.shield.toInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = JadeEnergy,
                                fontSize = 9.sp
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (player.comboCount >= 3) {
                        Text(
                            text = "${player.comboCount} COMBO",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmberGold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // TOP-CENTER: Multi-bar Boss HP bar when boss is present
        if (boss != null) {
            val totalBars = boss.hpBars.coerceAtLeast(1)
            val hpPerBar = boss.maxHp / totalBars
            val currentBarIndex = ceil((boss.hp / hpPerBar).toDouble()).toInt().coerceIn(1, totalBars)
            val currentBarFill = ((boss.hp - (currentBarIndex - 1) * hpPerBar) / hpPerBar).coerceIn(0f, 1f)
            val barColor = when (currentBarIndex % 3) {
                0 -> MysticViolet
                2 -> EmberGold
                else -> CrimsonHp
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidNight.copy(alpha = 0.78f))
                    .border(1.5.dp, barColor.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = boss.name.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "PHASE ${boss.phase}  •  x$currentBarIndex",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmberGold,
                        fontSize = 9.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                ) {
                    if (currentBarIndex > 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(barColor.copy(alpha = 0.25f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(currentBarFill)
                            .height(10.dp)
                            .background(barColor)
                    )
                }
            }
        } else {
            // Wave status badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(VoidNight.copy(alpha = 0.65f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "KẺ ĐỊCH: ${snapshot.enemies.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmberGold,
                    fontSize = 12.sp
                )
            }
        }

        // TOP-RIGHT: Minimap + Pause button
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(VoidNight.copy(alpha = 0.75f))
                    .border(1.dp, StormCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .semantics { contentDescription = "Bản đồ nhỏ" }
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    val scaleX = size.width / snapshot.worldWidth
                    val scaleY = size.height / snapshot.worldHeight
                    // Player dot
                    drawCircle(
                        color = StormCyan,
                        radius = 3.5.dp.toPx(),
                        center = Offset(player.x * scaleX, player.y * scaleY)
                    )
                    // Enemy dots
                    snapshot.enemies.forEach { e ->
                        val c = if (e.kind == EnemyKind.BOSS) EmberGold else CrimsonHp
                        val r = if (e.kind == EnemyKind.BOSS) 4.8.dp.toPx() else 2.5.dp.toPx()
                        drawCircle(color = c, radius = r, center = Offset(e.x * scaleX, e.y * scaleY))
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = onPauseClick,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidNight.copy(alpha = 0.78f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                    .testTag("pause_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = "Tạm dừng",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
