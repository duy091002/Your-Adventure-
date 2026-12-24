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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ElementType
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.SkillNodeData
import com.example.engine.GamePhase
import com.example.engine.WorldRenderSnapshot
import com.example.ui.components.ActionSkillButton
import com.example.ui.components.ChargeAttackButton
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
        if (snapshot.phase == GamePhase.DEFEAT) onExitToHome() else viewModel.togglePause()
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
        GameCanvas(snapshot = snapshot, modifier = Modifier.fillMaxSize())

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
                onZoomIn = { viewModel.onZoomIn() },
                onZoomOut = { viewModel.onZoomOut() },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            AnimatedVisibility(
                visible = snapshot.alertBannerText.isNotEmpty() && !isPaused,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 74.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.86f))
                        .border(1.5.dp, EmberGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(snapshot.alertBannerText, style = MaterialTheme.typography.headlineMedium, color = EmberGold, fontSize = 13.sp)
                }
            }

            AnimatedVisibility(
                visible = snapshot.nearbySavePoint != null && snapshot.phase != GamePhase.DEFEAT && !isPaused,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
            ) {
                Button(
                    onClick = { viewModel.saveAtNearbyCheckpoint() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JadeEnergy, contentColor = VoidNight),
                    modifier = Modifier.height(48.dp).testTag("btn_save_point")
                ) {
                    Icon(Icons.Filled.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("LƯU & HỒI (${snapshot.nearbySavePoint?.name ?: ""})", style = MaterialTheme.typography.labelLarge, fontSize = 12.sp)
                }
            }

            VirtualJoystick(
                onMoveChanged = { viewModel.setMoveInput(it) },
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 20.dp),
                size = 128.dp
            )

            // Bottom-Right: ĐÁNH + NÉ + 4 Independent Skill Slots (unlocked gradually from Lv.2 to Lv.5!)
            val unlockedSlots = progress.unlockedSkillSlots
            val slotOffsets = listOf(
                (-109).dp to (-23).dp,  // Slot 0 (Lv.2)
                (-79).dp to (-87).dp,   // Slot 1 (Lv.3)
                (-19).dp to (-109).dp,  // Slot 2 (Lv.4)
                (-146).dp to (-96).dp   // Slot 3 (Lv.5)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 14.dp)
                    .size(width = 246.dp, height = 184.dp)
            ) {
                // ĐÁNH (Combo kiếm 7 đòn + nhấn giữ tụ lực đâm mạnh!)
                ChargeAttackButton(
                    icon = Icons.Filled.FlashOn,
                    swordComboStep = snapshot.player.swordComboStep,
                    isCharging = snapshot.player.isCharging,
                    chargeTime = snapshot.player.chargeTime,
                    chargeRatio = snapshot.player.chargeRatio,
                    size = 82.dp,
                    testTag = "btn_basic_attack",
                    onPressStart = { viewModel.onBasicAttackPress() },
                    onRelease = { viewModel.onBasicAttackRelease() },
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = (-2).dp)
                )

                // 4 Balanced Independent Skill Slots (NO S1/S2/S3/ULT!)
                for (slot in 0..3) {
                    val (ox, oy) = slotOffsets[slot]
                    val isSlotUnlocked = slot < unlockedSlots
                    val skillId = if (isSlotUnlocked) progress.equippedSkills[slot] else null
                    val node = skillId?.let { GameCatalog.getSkillById(it) }

                    IndependentSkillSlotButton(
                        slot = slot,
                        isSlotUnlocked = isSlotUnlocked,
                        node = node,
                        energy = snapshot.player.energy,
                        cooldownRemaining = snapshot.skillCooldowns[slot] ?: 0f,
                        cooldownMax = snapshot.skillMaxCooldowns[slot] ?: 4f,
                        isChanneling = (skillId == "elem_hoa" && snapshot.player.isBreathingFire) ||
                            (skillId == "elem_kim_sphere" && snapshot.player.isChargingWindSphere) ||
                            (skillId == "elem_thuy" && snapshot.player.isWaterCharging),
                        onCast = { viewModel.onCastSkill(slot) },
                        onRelease = if (skillId == "elem_hoa" || skillId == "elem_kim_sphere" || skillId == "elem_thuy") {
                            { viewModel.onReleaseSkill(slot) }
                        } else null,
                        onOpenSkillTree = { onOpenSubmenu(GameScreen.SKILL_TREE) },
                        onLockedClick = { viewModel.showToast("Đạt Lv.${slot + 2} để mở ô kỹ năng này!") },
                        modifier = Modifier.align(Alignment.BottomEnd).offset(x = ox, y = oy)
                    )
                }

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
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-184).dp, y = (-17).dp)
                )
            }
        }

        if (isPaused) {
            OverlayModal(title = "TẠM DỪNG", accent = StormCyan) {
                Button(
                    onClick = { viewModel.setPaused(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("TIẾP TỤC PHIÊU LƯU", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(onClick = onOpenWorldMap, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                    Text("BẢN ĐỒ & DỊCH CHUYỂN", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(onClick = { onOpenSubmenu(GameScreen.SKILL_TREE) }, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                    Text("CÂY KỸ NĂNG", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(onClick = { onOpenSubmenu(GameScreen.BLACKSMITH) }, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                    Text("LÒ RÈN THỢ RÈN", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(onClick = onExitToHome, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                    Text("VỀ TRANG CHỦ", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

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
                OutlinedButton(onClick = { onOpenSubmenu(GameScreen.SKILL_TREE) }, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                    Text("NÂNG CẤP KỸ NĂNG", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(onClick = onExitToHome, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                    Text("VỀ TRANG CHỦ", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun IndependentSkillSlotButton(
    slot: Int,
    isSlotUnlocked: Boolean,
    node: SkillNodeData?,
    energy: Float,
    cooldownRemaining: Float,
    cooldownMax: Float,
    isChanneling: Boolean,
    onCast: () -> Unit,
    onRelease: (() -> Unit)?,
    onOpenSkillTree: () -> Unit,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val size: Dp = 54.dp
    if (!isSlotUnlocked) {
        ActionSkillButton(
            icon = Icons.Filled.Lock,
            label = "LV.${slot + 2}",
            accentColor = MistGray.copy(alpha = 0.55f),
            cooldownRemaining = 0f,
            cooldownMax = 0f,
            enabled = true,
            size = size,
            testTag = "btn_skill_slot_locked_$slot",
            onCast = onLockedClick,
            modifier = modifier
        )
    } else if (node == null) {
        ActionSkillButton(
            icon = Icons.Filled.Add,
            label = "GẮN",
            accentColor = JadeEnergy,
            cooldownRemaining = 0f,
            cooldownMax = 0f,
            enabled = true,
            size = size,
            testTag = "btn_skill_slot_empty_$slot",
            onCast = onOpenSkillTree,
            modifier = modifier
        )
    } else {
        ActionSkillButton(
            icon = skillIcon(node),
            label = node.shortLabel.replace("\n", " "),
            accentColor = skillColor(node),
            cooldownRemaining = cooldownRemaining,
            cooldownMax = cooldownMax,
            enabled = energy >= node.energyCost,
            size = size,
            testTag = "btn_skill_slot_$slot",
            onCast = onCast,
            onRelease = onRelease,
            isChanneling = isChanneling,
            modifier = modifier
        )
    }
}

private fun skillIcon(node: SkillNodeData): ImageVector = when (node.id) {
    "elem_hoa" -> Icons.Filled.Whatshot
    "elem_thuy" -> Icons.Filled.WaterDrop
    "elem_kim" -> Icons.Filled.Bolt
    "elem_kim_sphere" -> Icons.Filled.AutoAwesome
    "elem_moc" -> Icons.Filled.Forest
    "elem_tho" -> Icons.Filled.Landscape
    "tech_shadow_clone" -> Icons.Filled.GroupAdd
    "tech_crimson_wave" -> Icons.Filled.FlashOn
    "tech_jade_guard" -> Icons.Filled.Shield
    "tech_thunder_step" -> Icons.Filled.DoubleArrow
    "tech_blade_storm" -> Icons.Filled.AutoAwesome
    else -> Icons.Filled.Bolt
}

private fun skillColor(node: SkillNodeData): Color = node.element?.color ?: when (node.id) {
    "tech_shadow_clone" -> StormCyan
    "tech_crimson_wave" -> CrimsonHp
    "tech_jade_guard" -> JadeEnergy
    "tech_thunder_step" -> EmberGold
    "tech_blade_storm" -> MysticViolet
    else -> StormCyan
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
