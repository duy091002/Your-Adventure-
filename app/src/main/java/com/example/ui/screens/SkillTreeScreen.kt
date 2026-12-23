package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.SkillBranch
import com.example.data.SkillNodeData
import com.example.data.SkillType
import com.example.manager.SkillTreeManager
import com.example.ui.theme.BranchDefense
import com.example.ui.theme.BranchOffense
import com.example.ui.theme.BranchSupport
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EmberGold
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MistGray
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import kotlin.math.roundToInt

/**
 * Cây kỹ năng dạng nhánh kiểu Blacksmith:
 * hỗ trợ kéo (pan) & thu phóng (pinch zoom) trực quan trên 3 nhánh Tấn Công / Phòng Thủ / Hỗ Trợ.
 */
@Composable
fun SkillTreeScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onUpgrade: (String) -> Unit,
    onEquip: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedNodeId by remember { mutableStateOf(GameCatalog.skillNodes.first().id) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }

    val selectedNode = GameCatalog.getSkillById(selectedNodeId) ?: GameCatalog.skillNodes.first()
    val density = LocalDensity.current

    // Node canvas coordinates (world space dp)
    val nodePositionsDp = remember {
        val map = mutableMapOf<String, Pair<Float, Float>>()
        GameCatalog.skillNodes.forEach { node ->
            val branchCenterX = when (node.branch) {
                SkillBranch.OFFENSE -> 125f
                SkillBranch.DEFENSE -> 355f
                SkillBranch.SUPPORT -> 585f
            }
            val x = branchCenterX + node.column * 74f
            val y = 66f + node.tier * 82f
            map[node.id] = x to y
        }
        map
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidNight)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSlate)
                .border(1.dp, PanelBorder)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("skill_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = IceWhite)
                }
                Text(
                    text = "CÂY KỸ NĂNG",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IceWhite
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ĐIỂM KN: ${progress.skillPoints}",
                    style = MaterialTheme.typography.labelLarge,
                    color = JadeEnergy
                )
                IconButton(onClick = { panX = 0f; panY = 0f; zoom = 1f }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Đặt lại góc nhìn", tint = MistGray)
                }
            }
        }

        // Main split: Pan/Zoom Tree Canvas | Right Node Details Panel
        Row(modifier = Modifier.fillMaxSize()) {
            // Left: Interactive Tree Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF0B1222))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            zoom = (zoom * gestureZoom).coerceIn(0.65f, 1.65f)
                            panX = (panX + pan.x).coerceIn(-360f, 360f)
                            panY = (panY + pan.y).coerceIn(-220f, 220f)
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = zoom,
                            scaleY = zoom,
                            translationX = panX,
                            translationY = panY
                        )
                ) {
                    // Branch header labels
                    listOf(
                        SkillBranch.OFFENSE to 125f,
                        SkillBranch.DEFENSE to 355f,
                        SkillBranch.SUPPORT to 585f
                    ).forEach { (branch, cx) ->
                        val color = branchColor(branch)
                        Text(
                            text = branch.displayName.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = color,
                            fontSize = 11.sp,
                            modifier = Modifier.offset(x = (cx - 46f).dp, y = 12.dp)
                        )
                    }

                    // Connection lines
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        GameCatalog.skillNodes.forEach { node ->
                            val prereqId = node.prerequisiteId ?: return@forEach
                            val startDp = nodePositionsDp[prereqId] ?: return@forEach
                            val endDp = nodePositionsDp[node.id] ?: return@forEach
                            val unlocked = SkillTreeManager.isUnlocked(progress, node)
                            val bColor = branchColor(node.branch)
                            with(density) {
                                drawLine(
                                    color = if (unlocked) bColor else PanelBorder,
                                    start = Offset(startDp.first.dp.toPx(), startDp.second.dp.toPx()),
                                    end = Offset(endDp.first.dp.toPx(), endDp.second.dp.toPx()),
                                    strokeWidth = if (unlocked) 4.dp.toPx() else 2.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Clickable Skill Nodes
                    GameCatalog.skillNodes.forEach { node ->
                        val posDp = nodePositionsDp[node.id] ?: (0f to 0f)
                        val lvl = progress.skillLevels[node.id] ?: 0
                        val unlocked = lvl > 0
                        val canUp = SkillTreeManager.canUpgrade(progress, node)
                        val isSelected = selectedNodeId == node.id
                        val bColor = branchColor(node.branch)

                        val pxX = with(density) { (posDp.first - 26f).dp.roundToPx() }
                        val pxY = with(density) { (posDp.second - 26f).dp.roundToPx() }

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(pxX, pxY) }
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        unlocked -> bColor.copy(alpha = 0.25f)
                                        canUp -> EmberGold.copy(alpha = 0.16f)
                                        else -> DeepSlate
                                    }
                                )
                                .border(
                                    width = if (isSelected) 3.dp else 2.dp,
                                    color = when {
                                        isSelected -> Color.White
                                        unlocked -> bColor
                                        canUp -> EmberGold
                                        else -> PanelBorder
                                    },
                                    shape = CircleShape
                                )
                                .clickable { selectedNodeId = node.id }
                                .testTag("skill_node_${node.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    !unlocked && !canUp -> Icons.Filled.Lock
                                    node.branch == SkillBranch.OFFENSE -> Icons.Filled.FlashOn
                                    node.branch == SkillBranch.DEFENSE -> Icons.Filled.Shield
                                    else -> Icons.Filled.Bolt
                                },
                                contentDescription = node.name,
                                tint = when {
                                    unlocked -> bColor
                                    canUp -> EmberGold
                                    else -> MistGray.copy(alpha = 0.4f)
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = 2.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(VoidNight)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "$lvl/${node.maxLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) IceWhite else MistGray,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Kéo để di chuyển • Chụm 2 ngón để thu phóng",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistGray.copy(alpha = 0.65f),
                    fontSize = 8.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                )
            }

            // Right: Selected Node Detail Card
            SkillDetailPanel(
                node = selectedNode,
                progress = progress,
                onUpgrade = { onUpgrade(selectedNode.id) },
                onEquip = { onEquip(selectedNode.id) },
                modifier = Modifier
                    .width(248.dp)
                    .fillMaxHeight()
                    .background(PanelSlate)
                    .border(1.dp, PanelBorder)
                    .padding(14.dp)
            )
        }
    }
}

@Composable
private fun SkillDetailPanel(
    node: SkillNodeData,
    progress: PlayerProgress,
    onUpgrade: () -> Unit,
    onEquip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val curLvl = progress.skillLevels[node.id] ?: 0
    val unlocked = curLvl > 0
    val canUpgrade = SkillTreeManager.canUpgrade(progress, node)
    val bColor = branchColor(node.branch)
    val isEquipped = node.activeSlotIndex != null && progress.equippedSkills[node.activeSlotIndex] == node.id

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = node.branch.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = bColor,
                    fontSize = 9.sp
                )
                Text(
                    text = if (node.type == SkillType.ACTIVE) "CHỦ ĐỘNG" else "BỊ ĐỘNG",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmberGold,
                    fontSize = 9.sp
                )
            }

            Text(
                text = node.name,
                style = MaterialTheme.typography.headlineMedium,
                color = IceWhite,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Cấp hiện tại: $curLvl / ${node.maxLevel}",
                style = MaterialTheme.typography.labelLarge,
                color = if (unlocked) JadeEnergy else MistGray
            )

            Text(
                text = node.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MistGray
            )

            if (node.type == SkillType.ACTIVE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNight.copy(alpha = 0.65f))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Năng lượng: ${node.energyCost.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StormCyan,
                        fontSize = 9.sp
                    )
                    Text(
                        text = "Hồi: ${node.cooldownSec}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmberGold,
                        fontSize = 9.sp
                    )
                }
            }

            node.prerequisiteId?.let { preId ->
                val preNode = GameCatalog.getSkillById(preId)
                val met = (progress.skillLevels[preId] ?: 0) > 0
                if (preNode != null) {
                    Text(
                        text = "Yêu cầu: ${preNode.name} (${if (met) "Đã mở" else "Chưa mở"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (met) JadeEnergy else Color(0xFFFF7A8F),
                        fontSize = 8.sp
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (node.type == SkillType.ACTIVE && unlocked && node.activeSlotIndex != null) {
                OutlinedButton(
                    onClick = onEquip,
                    enabled = !isEquipped,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    if (isEquipped) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = JadeEnergy)
                        Spacer(Modifier.width(4.dp))
                        Text("ĐANG TRANG BỊ", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp, color = JadeEnergy)
                    } else {
                        Text("GẮN VÀO Ô S${node.activeSlotIndex + 1}", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                    }
                }
            }

            Button(
                onClick = onUpgrade,
                enabled = canUpgrade,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StormCyan,
                    contentColor = VoidNight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("upgrade_skill_button")
            ) {
                Text(
                    text = when {
                        curLvl >= node.maxLevel -> "ĐÃ TỐI ĐA"
                        unlocked -> "NÂNG CẤP (1 ĐIỂM)"
                        else -> "MỞ KHÓA (1 ĐIỂM)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun branchColor(branch: SkillBranch): Color = when (branch) {
    SkillBranch.OFFENSE -> BranchOffense
    SkillBranch.DEFENSE -> BranchDefense
    SkillBranch.SUPPORT -> BranchSupport
}
