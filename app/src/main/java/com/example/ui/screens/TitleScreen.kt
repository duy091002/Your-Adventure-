package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.engine.PixelSpriteArt
import com.example.ui.theme.EmberGold
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MistGray
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight

@Composable
fun TitleScreen(
    progress: PlayerProgress,
    stats: PlayerStats,
    onPlayClick: () -> Unit,
    onStagesClick: () -> Unit,
    onSkillTreeClick: () -> Unit,
    onBlacksmithClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(VoidNight)) {
        // Dramatic pixel-art hero key visual background
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner_1798029112791),
            contentDescription = "Your Adventure Key Visual",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Moody left-to-right readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            VoidNight.copy(alpha = 0.88f),
                            VoidNight.copy(alpha = 0.56f),
                            VoidNight.copy(alpha = 0.25f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top stat strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(VoidNight.copy(alpha = 0.78f))
                        .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
                        drawImage(
                            image = PixelSpriteArt.heroIdle0,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                            filterQuality = FilterQuality.None
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "KAEL  •  LV.${progress.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = IceWhite,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "ATK ${stats.attack.toInt()}  •  HP ${stats.maxHp.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StormCyan,
                            fontSize = 9.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResourcePill(label = "VÀNG", value = "${progress.gold}", accent = EmberGold)
                    ResourcePill(
                        label = "ĐIỂM KN",
                        value = "${progress.skillPoints}",
                        accent = JadeEnergy,
                        highlight = progress.skillPoints > 0
                    )
                }
            }

            // Center-Left Title & Menu Actions
            Column(
                modifier = Modifier.fillMaxWidth(0.56f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = EmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "PIXEL ACTION RPG  •  BOSS RUSH",
                        style = MaterialTheme.typography.labelSmall,
                        color = StormCyan,
                        fontSize = 10.sp
                    )
                }

                Text(
                    text = "YOUR\nADVENTURE",
                    style = MaterialTheme.typography.displayLarge,
                    color = IceWhite,
                    fontSize = 38.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Khám phá thế giới mở rộng lớn, đánh quái cày cấp, kích hoạt Tinh Anh & 3 Đại Boss ẩn, mở Điểm Lưu và rèn thần binh.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistGray
                )

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onPlayClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StormCyan,
                        contentColor = VoidNight
                    ),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "VÀO THẾ GIỚI MỞ",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 15.sp
                    )
                }
            }

            // Bottom quick navigation buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MenuShortcutButton(
                    label = "BẢN ĐỒ",
                    icon = Icons.Filled.Map,
                    accent = EmberGold,
                    testTag = "nav_stages_button",
                    onClick = onStagesClick
                )
                MenuShortcutButton(
                    label = if (progress.skillPoints > 0) "KỸ NĂNG (${progress.skillPoints})" else "KỸ NĂNG",
                    icon = Icons.Filled.AccountTree,
                    accent = JadeEnergy,
                    testTag = "nav_skill_tree_button",
                    onClick = onSkillTreeClick
                )
                MenuShortcutButton(
                    label = "THỢ RÈN",
                    icon = Icons.Filled.Build,
                    accent = StormCyan,
                    testTag = "nav_blacksmith_button",
                    onClick = onBlacksmithClick
                )
            }
        }
    }
}

@Composable
private fun ResourcePill(label: String, value: String, accent: Color, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(VoidNight.copy(alpha = 0.82f))
            .border(
                width = if (highlight) 1.5.dp else 1.dp,
                color = if (highlight) accent else PanelBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelSmall,
            color = MistGray,
            fontSize = 9.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun MenuShortcutButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = VoidNight.copy(alpha = 0.78f),
            contentColor = IceWhite
        ),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, fontSize = 12.sp)
    }
}
