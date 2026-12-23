package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BossTheme
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.StageData
import com.example.engine.PixelSpriteArt
import com.example.ui.theme.EmberGold
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MistGray
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight

@Composable
fun StageSelectScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onSelectStage: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0C1426), VoidNight))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("stage_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = IceWhite
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = "BẢN ĐỒ PHIÊU LƯU",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceWhite
                    )
                    Text(
                        text = "Quái thường → Tiểu Boss → Đại Boss đa Phase",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistGray
                    )
                }
            }
            Text(
                text = "ĐÃ VƯỢT: ${progress.clearedStages.size}/${GameCatalog.stages.size}",
                style = MaterialTheme.typography.labelLarge,
                color = EmberGold
            )
        }

        Spacer(Modifier.height(10.dp))

        // 3 Stage Cards side by side
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GameCatalog.stages.forEach { stage ->
                StageCard(
                    stage = stage,
                    isCleared = stage.id in progress.clearedStages,
                    bestTime = progress.bestTimesSec[stage.id],
                    onPlay = { onSelectStage(stage.id) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun StageCard(
    stage: StageData,
    isCleared: Boolean,
    bestTime: Int?,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgRes = when (stage.theme) {
        BossTheme.RAIN_VILLAGE -> R.drawable.img_arena_rain_1798029112094
        BossTheme.EMBER_TEMPLE -> R.drawable.img_arena_ember_1798029113261
        BossTheme.ASTRAL_CITADEL -> R.drawable.img_arena_astral_1798029112694
    }
    val bossSprite = when (stage.theme) {
        BossTheme.RAIN_VILLAGE -> PixelSpriteArt.boss1Idle0
        BossTheme.EMBER_TEMPLE -> PixelSpriteArt.boss2Idle0
        BossTheme.ASTRAL_CITADEL -> PixelSpriteArt.boss3Idle0
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PanelSlate)
            .border(1.5.dp, stage.boss.primaryColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
    ) {
        // Arena preview + Boss sprite
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
        ) {
            Image(
                painter = painterResource(id = bgRes),
                contentDescription = stage.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, VoidNight.copy(alpha = 0.85f))
                        )
                    )
            )
            Canvas(
                modifier = Modifier
                    .size(96.dp)
                    .align(Alignment.Center)
            ) {
                drawImage(
                    image = bossSprite,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                    filterQuality = FilterQuality.None
                )
            }
            if (isCleared) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(VoidNight.copy(alpha = 0.85f))
                        .border(1.dp, JadeEnergy, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = JadeEnergy, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("ĐÃ HẠ", style = MaterialTheme.typography.labelSmall, color = JadeEnergy, fontSize = 8.sp)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(VoidNight.copy(alpha = 0.82f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "MÀN ${stage.id} • LV.${stage.recommendedLevel}+",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmberGold,
                    fontSize = 8.sp
                )
            }
        }

        // Info & Enter Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stage.name,
                style = MaterialTheme.typography.headlineMedium,
                color = IceWhite,
                fontSize = 15.sp
            )
            Text(
                text = "Boss: ${stage.boss.name} (${stage.boss.hpBars} tầng máu)",
                style = MaterialTheme.typography.bodyMedium,
                color = stage.boss.primaryColor
            )
            Text(
                text = "Thưởng: +${stage.goldReward} Vàng • +${stage.xpReward} XP" +
                    (bestTime?.let { " • Kỷ lục ${it}s" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = MistGray,
                fontSize = 8.sp
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onPlay,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StormCyan,
                    contentColor = VoidNight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("stage_play_${stage.id}")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("VÀO TRẬN", style = MaterialTheme.typography.labelLarge, fontSize = 13.sp)
            }
        }
    }
}
