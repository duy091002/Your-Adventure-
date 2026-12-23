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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel

@Composable
fun BattleScreen(
    viewModel: GameViewModel,
    snapshot: WorldRenderSnapshot,
    progress: PlayerProgress,
    isPaused: Boolean,
    onExitToHome: () -> Unit,
    onOpenWorldMap: () -> Unit,
    onOpenSubmenu: (GameScreen) -> Unit
) {
    BackHandler {
        if (snapshot.phase == GamePhase.DEFEAT) {
            onExitToHome()
        } else {
            viewModel.togglePause()
        }
    }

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
        // 1. Live Scrollable Open World Canvas (3600 x 2160)
        GameCanvas(snapshot = snapshot, modifier = Modifier.fillMaxSize())

        // 2. HUD + Ergonomic Controls inside Safe Drawing Area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            CombatHud(
                snapshot = snapshot,
                skillPoints = progress.skillPoints,
                onSkillTreeClick = { onOpenSubmenu(GameScreen.SKILL_TREE) },
                onBlacksmithClick = { onOpenSubmenu(GameScreen.BLACKSMITH) },
                onPauseClick = { viewModel.togglePause() },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Region / Ambush / Level-up Banner
            AnimatedVisibility(
                visible = snapshot.alertBannerText.isNotEmpty() && !isPaused,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.86f))
                        .border(1.5.dp, EmberGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = snapshot.alertBannerText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmberGold,
                        fontSize = 14.sp
                    )
                }
            }

            // Contextual Save Point button (appears cleanly above bottom-center when standing near a shrine)
            AnimatedVisibility(
                visible = snapshot.nearbySavePoint != null && snapshot.phase != GamePhase.DEFEAT && !isPaused,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp)
            ) {
                Button(
                    onClick = { viewModel.saveAtNearbyCheckpoint() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JadeEnergy, contentColor = VoidNight),
                    modifier = Modifier.height(48.dp).testTag("btn_save_point")
                ) {
                    Icon(Icons.Filled.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "LƯU & HỒI (${snapshot.nearbySavePoint?.name ?: ""})",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp
                    )
                }
            }

            // Bottom-Left: Ergonomic Virtual Joystick
            VirtualJoystick(
                onMoveChanged = { viewModel.setMoveInput(it) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 20.dp),
                size = 128.dp
            )

            // Bottom-Right: Mathematically spaced Wild Rift–style Radial Skill Arc tinted by Ngũ Hành
            val primaryElem = snapshot.primaryElement
            val e0 = snapshot.slotElements[0] ?: primaryElem
            val e1 = snapshot.slotElements[1] ?: com.example.data.ElementType.MOC
            val e2 = snapshot.slotElements[2] ?: com.example.data.ElementType.HOA
            val e3 = snapshot.slotElements[3] ?: com.example.data.ElementType.THUY

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 14.dp)
                    .size(width = 244.dp, height = 180.dp)
            ) {
                // ĐÁNH (Basic Attack) — gắn Ấn hệ chính
                ActionSkillButton(
                    icon = Icons.Filled.Whatshot,
                    label = primaryElem.shortName,
                    accentColor = primaryElem.color,
                    cooldownRemaining = 0f,
                    cooldownMax = 0f,
                    enabled = true,
                    size = 78.dp,
                    testTag = "btn_basic_attack",
                    onCast = { viewModel.onBasicAttack() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-3).dp, y = (-3).dp)
                )

                // S1 — Gắn Ấn nhanh
                ActionSkillButton(
                    icon = Icons.Filled.FlashOn,
                    label = "S1·${e0.shortName}",
                    accentColor = e0.color,
                    cooldownRemaining = snapshot.skillCooldowns[0] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[0] ?: 3.2f,
                    enabled = snapshot.player.energy >= 18f,
                    size = 54.dp,
                    testTag = "btn_skill_1",
                    onCast = { viewModel.onCastSkill(0) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-109).dp, y = (-23).dp)
                )

                // S2 — Khống chế / Hộ thể / Phản ứng
                ActionSkillButton(
                    icon = Icons.Filled.Shield,
                    label = "S2·${e1.shortName}",
                    accentColor = e1.color,
                    cooldownRemaining = snapshot.skillCooldowns[1] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[1] ?: 6.5f,
                    enabled = snapshot.player.energy >= 20f,
                    size = 54.dp,
                    testTag = "btn_skill_2",
                    onCast = { viewModel.onCastSkill(1) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-79).dp, y = (-87).dp)
                )

                // S3 — Tầm trung / Vùng phản ứng
                ActionSkillButton(
                    icon = Icons.Filled.Bolt,
                    label = "S3·${e2.shortName}",
                    accentColor = e2.color,
                    cooldownRemaining = snapshot.skillCooldowns[2] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[2] ?: 4.6f,
                    enabled = snapshot.player.energy >= 18f,
                    size = 54.dp,
                    testTag = "btn_skill_3",
                    onCast = { viewModel.onCastSkill(2) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-19).dp, y = (-109).dp)
                )

                // ULT — Hợp Kích 3 Hệ
                ActionSkillButton(
                    icon = Icons.Filled.AutoAwesome,
                    label = "U·${e3.shortName}",
                    accentColor = e3.color,
                    cooldownRemaining = snapshot.skillCooldowns[3] ?: 0f,
                    cooldownMax = snapshot.skillMaxCooldowns[3] ?: 10.5f,
                    enabled = snapshot.player.energy >= 40f,
                    size = 60.dp,
                    testTag = "btn_skill_ult",
                    isUltimate = true,
                    onCast = { viewModel.onCastSkill(3) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-144).dp, y = (-94).dp)
                )

                // NÉ (Dash)
                ActionSkillButton(
                    icon = Icons.Filled.DoubleArrow,
                    label = "NÉ",
                    accentColor = IceWhite,
                    cooldownRemaining = snapshot.player.dashCooldown,
                    cooldownMax = 1.45f,
                    enabled = true,
                    size = 50.dp,
                    testTag = "btn_dash",
                    onCast = { viewModel.onDash() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-183).dp, y = (-17).dp)
                )
            }
        }

        // 3. Pause Menu Overlay
        if (isPaused) {
            OverlayModal(title = "TẠM DỪNG", accent = StormCyan) {
                Button(
                    onClick = { viewModel.setPaused(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("TIẾP TỤC PHIÊU LƯU", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = onOpenWorldMap,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) { Text("BẢN ĐỒ & DỊCH CHUYỂN", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = { onOpenSubmenu(GameScreen.SKILL_TREE) },
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) { Text("CÂY KỸ NĂNG", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = { onOpenSubmenu(GameScreen.BLACKSMITH) },
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) { Text("LÒ RÈN THỢ RÈN", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = onExitToHome,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) { Text("VỀ TRANG CHỦ", style = MaterialTheme.typography.labelLarge) }
            }
        }

        // 4. Defeat Overlay (Respawn right at last Save Point!)
        if (snapshot.phase == GamePhase.DEFEAT) {
            OverlayModal(title = "ĐÃ NGÃ GỤC", accent = CrimsonHp) {
                Text(
                    text = "Bạn sẽ hồi sinh đầy máu tại điểm lưu gần nhất (${snapshot.savePoints.find { it.id == snapshot.activeSavePointId }?.name ?: "Trại Khởi Đầu"}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistGray
                )
                Button(
                    onClick = { viewModel.respawnAtSavePoint() },
                    colors = ButtonDefaults.buttonColors(containerColor = JadeEnergy, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_respawn_save")
                ) { Text("HỒI SINH TẠI ĐIỂM LƯU", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = { onOpenSubmenu(GameScreen.SKILL_TREE) },
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) { Text("NÂNG CẤP KỸ NĂNG", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = onExitToHome,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) { Text("VỀ TRANG CHỦ", style = MaterialTheme.typography.labelLarge) }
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
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PanelSlate)
                .border(2.dp, accent, RoundedCornerShape(16.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineLarge, color = accent, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
