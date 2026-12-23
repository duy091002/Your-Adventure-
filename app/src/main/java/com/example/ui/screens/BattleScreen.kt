package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.engine.GamePhase
import com.example.engine.WorldRenderSnapshot
import com.example.ui.components.ActionSkillButton
import com.example.ui.components.CombatHud
import com.example.ui.components.GameCanvas
import com.example.ui.components.VirtualJoystick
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
import com.example.viewmodel.GameViewModel

@Composable
fun BattleScreen(
    viewModel: GameViewModel,
    snapshot: WorldRenderSnapshot,
    progress: PlayerProgress,
    isPaused: Boolean,
    onExitToHome: () -> Unit,
    onRetryStage: () -> Unit,
    onNextStage: (Int) -> Unit
) {
    BackHandler {
        if (snapshot.phase == GamePhase.VICTORY || snapshot.phase == GamePhase.DEFEAT) {
            onExitToHome()
        } else {
            viewModel.togglePause()
        }
    }

    // Real-time game loop driven by Compose frame clock
    LaunchedEffect(isPaused) {
        if (isPaused) return@LaunchedEffect
        var lastTime = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastTime = now
            viewModel.stepGame(dt)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidNight)) {
        // 1. Live Arena & Crisp Pixel-Art Canvas
        GameCanvas(snapshot = snapshot, modifier = Modifier.fillMaxSize())

        // 2. HUD + Multi-Touch Controls inside safe drawing bounds
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            CombatHud(
                snapshot = snapshot,
                playerLevel = progress.level,
                onPauseClick = { viewModel.togglePause() },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Wave / Boss Phase Alert Banner
            AnimatedVisibility(
                visible = snapshot.waveBannerText.isNotEmpty() && !isPaused,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.85f))
                        .border(1.5.dp, EmberGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = snapshot.waveBannerText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmberGold,
                        fontSize = 15.sp
                    )
                }
            }

            // Bottom-Left: Virtual Joystick (like Wild Rift)
            VirtualJoystick(
                onMoveChanged = { viewModel.setMoveInput(it) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 18.dp),
                size = 132.dp
            )

            // Bottom-Right: Wild Rift–style Skill Arc Cluster
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 22.dp, bottom = 16.dp)
                    .width(236.dp)
                    .height(176.dp)
            ) {
                // Big Basic Attack button (bottom-right anchor)
                ActionSkillButton(
                    icon = Icons.Filled.Whatshot,
                    label = "ĐÁNH",
                    accentColor = StormCyan,
                    cooldownRemaining = 0f,
                    cooldownMax = 0f,
                    enabled = true,
                    size = 78.dp,
                    testTag = "btn_basic_attack",
                    onCast = { viewModel.onBasicAttack() },
                    modifier = Modifier.align(Alignment.BottomEnd)
                )

                // Dash / Dodge button
                ActionSkillButton(
                    icon = Icons.Filled.DoubleArrow,
                    label = "NÉ",
                    accentColor = IceWhite,
                    cooldownRemaining = snapshot.player.dashCooldown,
                    cooldownMax = 1.65f,
                    enabled = true,
                    size = 54.dp,
                    testTag = "btn_dash",
                    onCast = { viewModel.onDash() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-92).dp, y = (-6).dp)
                )

                // Skill 1 (Offense)
                ActionSkillButton(
                    icon = Icons.Filled.FlashOn,
                    label = "S1",
                    accentColor = StormCyan,
                    cooldownRemaining = snapshot.skillCooldowns[0] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[0] ?: 3.2f,
                    enabled = snapshot.player.energy >= 18f,
                    size = 58.dp,
                    testTag = "btn_skill_1",
                    onCast = { viewModel.onCastSkill(0) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-90).dp, y = (-70).dp)
                )

                // Skill 2 (Shield / Defense)
                ActionSkillButton(
                    icon = Icons.Filled.Shield,
                    label = "S2",
                    accentColor = JadeEnergy,
                    cooldownRemaining = snapshot.skillCooldowns[1] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[1] ?: 6.5f,
                    enabled = snapshot.player.energy >= 20f,
                    size = 56.dp,
                    testTag = "btn_skill_2",
                    onCast = { viewModel.onCastSkill(1) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-44).dp, y = (-114).dp)
                )

                // Skill 3 (Thunder Step / Support)
                ActionSkillButton(
                    icon = Icons.Filled.Bolt,
                    label = "S3",
                    accentColor = EmberGold,
                    cooldownRemaining = snapshot.skillCooldowns[2] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[2] ?: 4.6f,
                    enabled = snapshot.player.energy >= 18f,
                    size = 54.dp,
                    testTag = "btn_skill_3",
                    onCast = { viewModel.onCastSkill(2) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-160).dp, y = (-26).dp)
                )

                // Ultimate Skill
                ActionSkillButton(
                    icon = Icons.Filled.AutoAwesome,
                    label = "ULT",
                    accentColor = MysticViolet,
                    cooldownRemaining = snapshot.skillCooldowns[3] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[3] ?: 10.5f,
                    enabled = snapshot.player.energy >= 40f,
                    size = 64.dp,
                    testTag = "btn_skill_ult",
                    isUltimate = true,
                    onCast = { viewModel.onCastSkill(3) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = (-2).dp)
                )
            }
        }

        // 3. Pause Overlay
        if (isPaused) {
            OverlayModal(title = "TẠM DỪNG", accent = StormCyan) {
                Button(
                    onClick = { viewModel.setPaused(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("TIẾP TỤC CHIẾN ĐẤU", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onRetryStage,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("CHƠI LẠI MÀN NÀY", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onExitToHome,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("VỀ TRANG CHỦ", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 4. Victory Overlay
        if (snapshot.phase == GamePhase.VICTORY) {
            val reward = snapshot.reward
            val hasNext = snapshot.stageId < GameCatalog.stages.size
            OverlayModal(title = "CHIẾN THẮNG!", accent = EmberGold) {
                if (reward != null) {
                    Text(
                        text = "Thời gian hạ Boss: ${reward.elapsedSec}s",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistGray
                    )
                    Text(
                        text = "+${reward.goldEarned} Vàng  •  +${reward.xpEarned} XP  •  +1 Điểm KN",
                        style = MaterialTheme.typography.labelLarge,
                        color = JadeEnergy
                    )
                    if (reward.leveledUp) {
                        Text(
                            text = "THĂNG CẤP LV.${reward.newLevel}!",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmberGold
                        )
                    }
                    val matLine = reward.materialsEarned.entries.joinToString(" • ") {
                        "+${it.value} ${it.key.shortName}"
                    }
                    Text(text = matLine, style = MaterialTheme.typography.labelSmall, color = StormCyan, fontSize = 9.sp)
                }
                Spacer(Modifier.height(6.dp))
                if (hasNext) {
                    Button(
                        onClick = { onNextStage(snapshot.stageId + 1) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberGold, contentColor = VoidNight),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("MÀN TIẾP THEO", style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick = onExitToHome,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("TRANG CHỦ / NÂNG CẤP", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 5. Defeat Overlay
        if (snapshot.phase == GamePhase.DEFEAT) {
            OverlayModal(title = "THẤT BẠI", accent = CrimsonHp) {
                Text(
                    text = "Hãy ghé Cây Kỹ Năng hoặc Lò Rèn để cường hóa trước khi thử lại!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistGray
                )
                Button(
                    onClick = onRetryStage,
                    colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("CHƠI LẠI", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onExitToHome,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("VỀ TRANG CHỦ", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun OverlayModal(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PanelSlate)
                .border(2.dp, accent, RoundedCornerShape(16.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
