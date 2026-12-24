package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ElementSystem
import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.SkillBranch
import com.example.data.SkillNodeData
import com.example.data.SkillType
import com.example.manager.SkillTreeManager
import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.DeepSlate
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
 * Màn Cây Kỹ Năng độc lập & cân bằng (bỏ S1/S2/S3/ULT):
 * - 3 nhánh: NGŨ HÀNH (5 chiêu chủ động), VÕ KỸ (Phân Thân Ảnh + 4 chiêu độc lập), NỘI TẠI.
 * - Mọi kỹ năng đã học đều gắn tự do vào bất kỳ ô nào trong 4 ô (mở dần từ Lv.2 → Lv.5).
 * - Tab PHẢN ỨNG hiển thị 10 phản ứng 2 hệ & 10 phản ứng 3 hệ tự nhiên khi phối hợp chiêu.
 */
@Composable
fun SkillTreeScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onUpgrade: (String) -> Unit,
    onEquip: (String, Int) -> Unit,
    onUnequip: (Int) -> Unit = {},
    onResetSkills: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Kỹ năng, 1 = Phản ứng
    var selectedNodeId by remember { mutableStateOf(GameCatalog.skillNodes.first().id) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val selectedNode = GameCatalog.getSkillById(selectedNodeId) ?: GameCatalog.skillNodes.first()
    val spentPoints = remember(progress.skillLevels) { progress.skillLevels.values.sum() }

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
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("skill_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = IceWhite)
                }
                FilterChip(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    label = { Text("KỸ NĂNG", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp) }
                )
                FilterChip(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    label = { Text("PHẢN ỨNG (10+10)", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp) }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ô MỞ: ${progress.unlockedSkillSlots}/4",
                    style = MaterialTheme.typography.labelSmall,
                    color = StormCyan,
                    fontSize = 10.sp
                )
                Text(
                    text = "ĐIỂM KN: ${progress.skillPoints}",
                    style = MaterialTheme.typography.labelLarge,
                    color = JadeEnergy,
                    fontSize = 12.sp
                )
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    enabled = spentPoints > 0,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(36.dp).testTag("reset_skills_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset điểm kỹ năng", modifier = Modifier.size(14.dp), tint = if (spentPoints > 0) CrimsonHp else MistGray.copy(alpha = 0.4f))
                    Spacer(Modifier.width(4.dp))
                    Text("RESET ($spentPoints)", style = MaterialTheme.typography.labelSmall, color = if (spentPoints > 0) CrimsonHp else MistGray.copy(alpha = 0.4f), fontSize = 9.sp)
                }
            }
        }

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                containerColor = PanelSlate,
                title = { Text("Reset điểm kỹ năng?", color = IceWhite, fontWeight = FontWeight.Bold) },
                text = { Text("Hoàn lại toàn bộ $spentPoints điểm kỹ năng đã dùng để bạn phân bổ lại hoặc đổi nhánh Bậc 2 hệ Thủy.", color = MistGray, fontSize = 12.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            showResetConfirm = false
                            onResetSkills()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonHp, contentColor = IceWhite),
                        modifier = Modifier.testTag("confirm_reset_skills_button")
                    ) { Text("RESET NGAY") }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) { Text("HỦY", color = MistGray) }
                }
            )
        }

        if (activeTab == 1) {
            ReactionGuideTab()
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left: Clean 3-column independent skill catalog
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFF0B1222))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(SkillBranch.ELEMENTAL, SkillBranch.TECHNIQUE, SkillBranch.PASSIVE).forEach { branch ->
                        val nodes = remember(branch) { GameCatalog.skillNodes.filter { it.branch == branch } }
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(VoidNight.copy(alpha = 0.55f))
                                .border(1.dp, PanelBorder.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                Text(
                                    text = branch.displayName.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = branchHeaderColor(branch),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            items(nodes, key = { it.id }) { node ->
                                SkillListItem(
                                    node = node,
                                    progress = progress,
                                    selected = selectedNodeId == node.id,
                                    onClick = { selectedNodeId = node.id }
                                )
                            }
                        }
                    }
                }

                // Right: Detail + Free 4-Slot Equipper
                SkillDetailPanel(
                    node = selectedNode,
                    progress = progress,
                    onUpgrade = { onUpgrade(selectedNode.id) },
                    onEquip = { slot -> onEquip(selectedNode.id, slot) },
                    onUnequip = onUnequip,
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(PanelSlate)
                        .border(1.dp, PanelBorder)
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun SkillListItem(
    node: SkillNodeData,
    progress: PlayerProgress,
    selected: Boolean,
    onClick: () -> Unit
) {
    val lvl = progress.skillLevels[node.id] ?: 0
    val unlocked = lvl > 0
    val canUp = SkillTreeManager.canUpgrade(progress, node)
    val conflict = SkillTreeManager.getConflictingExclusiveNode(progress, node)
    val accent = nodeColor(node)
    val equippedSlot = progress.equippedSkills.entries.firstOrNull { it.value == node.id }?.key

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    selected -> accent.copy(alpha = 0.24f)
                    conflict != null -> VoidNight.copy(alpha = 0.45f)
                    unlocked -> DeepSlate
                    else -> VoidNight.copy(alpha = 0.72f)
                }
            )
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = when {
                    selected -> accent
                    conflict != null -> CrimsonHp.copy(alpha = 0.35f)
                    unlocked -> accent.copy(alpha = 0.55f)
                    canUp -> EmberGold.copy(alpha = 0.7f)
                    else -> PanelBorder
                },
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("skill_node_${node.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (unlocked) 0.25f else 0.10f))
                .border(1.dp, accent.copy(alpha = if (unlocked) 0.9f else 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (conflict != null) Icons.Filled.Lock else nodeIcon(node),
                contentDescription = node.name,
                tint = when {
                    conflict != null -> CrimsonHp.copy(alpha = 0.55f)
                    unlocked || canUp -> accent
                    else -> MistGray.copy(alpha = 0.45f)
                },
                modifier = Modifier.size(16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = node.name,
                style = MaterialTheme.typography.labelLarge,
                color = if (conflict != null) MistGray.copy(alpha = 0.55f) else if (unlocked) IceWhite else MistGray,
                fontSize = 10.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Lv.$lvl/${node.maxLevel}", style = MaterialTheme.typography.labelSmall, color = if (unlocked) accent else MistGray.copy(alpha = 0.65f), fontSize = 8.sp)
                if (node.exclusiveGroup != null) {
                    Text(
                        if (conflict != null) "KHÓA" else "BẬC 2",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (conflict != null) CrimsonHp.copy(alpha = 0.7f) else EmberGold,
                        fontSize = 7.sp
                    )
                }
                if (equippedSlot != null) {
                    Text("Ô ${equippedSlot + 1}", style = MaterialTheme.typography.labelSmall, color = JadeEnergy, fontSize = 8.sp)
                }
            }
        }
    }
}

@Composable
private fun SkillDetailPanel(
    node: SkillNodeData,
    progress: PlayerProgress,
    onUpgrade: () -> Unit,
    onEquip: (Int) -> Unit,
    onUnequip: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val curLvl = progress.skillLevels[node.id] ?: 0
    val unlocked = curLvl > 0
    val canUpgrade = SkillTreeManager.canUpgrade(progress, node)
    val conflict = SkillTreeManager.getConflictingExclusiveNode(progress, node)
    val prereqMissing = node.prerequisiteId?.let { (progress.skillLevels[it] ?: 0) <= 0 } ?: false
    val prereqName = node.prerequisiteId?.let { GameCatalog.getSkillById(it)?.name }
    val accent = nodeColor(node)
    val equippedSlot = progress.equippedSkills.entries.firstOrNull { it.value == node.id }?.key

    Column(modifier = modifier, verticalArrangement = Arrangement.SpaceBetween) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(node.branch.displayName.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent, fontSize = 9.sp)
                Text(
                    when {
                        node.exclusiveGroup != null -> "BẬC 2 • ẤN GIỮ"
                        node.type == SkillType.ACTIVE -> "CHỦ ĐỘNG"
                        else -> "NỘI TẠI"
                    },
                    style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 9.sp
                )
            }
            Text(node.name, style = MaterialTheme.typography.headlineMedium, color = IceWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Cấp hiện tại: $curLvl / ${node.maxLevel}", style = MaterialTheme.typography.labelLarge, color = if (unlocked) JadeEnergy else MistGray, fontSize = 12.sp)
            Text(node.description, style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 11.sp)

            if (node.type == SkillType.ACTIVE || node.exclusiveGroup != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(VoidNight.copy(alpha = 0.65f)).padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Năng lượng: ${node.energyCost.toInt()}", style = MaterialTheme.typography.labelSmall, color = StormCyan, fontSize = 9.sp)
                    Text("Hồi: ${node.cooldownSec}s", style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 9.sp)
                }
            }

            if (conflict != null) {
                Text(
                    text = "Đã chọn nhánh \"${conflict.name}\". Bấm RESET KN ở góc trên để đổi nhánh!",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonHp,
                    fontSize = 9.sp
                )
            } else if (prereqMissing && prereqName != null) {
                Text(
                    text = "Cần học \"$prereqName\" trước để mở khóa nhánh Bậc 2 này.",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmberGold,
                    fontSize = 9.sp
                )
            } else if (progress.unlockedSkillSlots == 0) {
                Text(
                    text = "Đạt Lv.2 để mở Ô Kỹ Năng đầu tiên & nhận 2 điểm KN!",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmberGold,
                    fontSize = 8.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            if (node.type == SkillType.ACTIVE && unlocked) {
                Text("GẮN TỰ DO VÀO Ô:", style = MaterialTheme.typography.labelSmall, color = StormCyan, fontSize = 8.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (slot in 0..3) {
                        val open = slot < progress.unlockedSkillSlots
                        val isHere = equippedSlot == slot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    when {
                                        isHere -> JadeEnergy.copy(alpha = 0.28f)
                                        open -> VoidNight.copy(alpha = 0.72f)
                                        else -> VoidNight.copy(alpha = 0.42f)
                                    }
                                )
                                .border(
                                    width = if (isHere) 2.dp else 1.dp,
                                    color = if (isHere) JadeEnergy else if (open) StormCyan.copy(alpha = 0.6f) else PanelBorder,
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .clickable(enabled = open) {
                                    if (isHere) onUnequip(slot) else onEquip(slot)
                                }
                                .testTag("equip_slot_$slot"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!open) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MistGray.copy(alpha = 0.45f), modifier = Modifier.size(12.dp))
                                    Text("Lv.${slot + 2}", style = MaterialTheme.typography.labelSmall, color = MistGray.copy(alpha = 0.45f), fontSize = 6.sp)
                                }
                            } else if (isHere) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = JadeEnergy, modifier = Modifier.size(12.dp))
                                    Text("${slot + 1}", style = MaterialTheme.typography.labelSmall, color = JadeEnergy, fontSize = 9.sp)
                                }
                            } else {
                                Text("Ô ${slot + 1}", style = MaterialTheme.typography.labelSmall, color = IceWhite, fontSize = 9.sp)
                            }
                        }
                    }
                }
                if (equippedSlot != null) {
                    OutlinedButton(
                        onClick = { onUnequip(equippedSlot) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Text("THÁO KHỎI Ô ${equippedSlot + 1}", style = MaterialTheme.typography.labelLarge, fontSize = 10.sp)
                    }
                }
            }

            Button(
                onClick = onUpgrade,
                enabled = canUpgrade,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upgrade_skill_button")
            ) {
                Text(
                    when {
                        conflict != null -> "ĐÃ CHỌN NHÁNH KHÁC"
                        prereqMissing -> "CẦN HỌC BẬC 1 TRƯỚC"
                        curLvl >= node.maxLevel -> "ĐÃ TỐI ĐA"
                        unlocked -> "NÂNG CẤP (1 ĐIỂM)"
                        else -> "HỌC KỸ NĂNG (1 ĐIỂM)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ReactionGuideTab() {
    Row(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(PanelSlate)
                .border(1.dp, PanelBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text("10 PHẢN ỨNG 2 HỆ (PHỐI HỢP 2 CHIÊU NGŨ HÀNH)", style = MaterialTheme.typography.labelLarge, color = StormCyan, fontSize = 11.sp)
                Text("Ví dụ: Phun Lửa + Phun Nước → Hơi Nước nổ đẩy lùi & mù.", style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 10.sp)
                Spacer(Modifier.height(4.dp))
            }
            items(ElementSystem.allTwoReactions) { (combo, rx) ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(VoidNight.copy(alpha = 0.65f)).padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("$combo → ${rx.name}", style = MaterialTheme.typography.labelSmall, color = rx.color, fontSize = 9.sp)
                    Text(rx.effectSummary, style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 10.sp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(PanelSlate)
                .border(1.dp, PanelBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text("10 PHẢN ỨNG 3 HỆ (THÊM HỆ THỨ 3 TRONG 5.5S)", style = MaterialTheme.typography.labelLarge, color = EmberGold, fontSize = 11.sp)
                Text("Kích hoạt tự nhiên khi dùng thêm chiêu hệ thứ 3 sau phản ứng 2 hệ!", style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 10.sp)
                Spacer(Modifier.height(4.dp))
            }
            items(ElementSystem.allThreeReactions) { (combo, rx) ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(VoidNight.copy(alpha = 0.65f)).padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("$combo → ${rx.name}", style = MaterialTheme.typography.labelSmall, color = rx.color, fontSize = 9.sp)
                    Text(rx.effectSummary, style = MaterialTheme.typography.bodyMedium, color = MistGray, fontSize = 10.sp)
                }
            }
        }
    }
}

private fun branchHeaderColor(branch: SkillBranch): Color = when (branch) {
    SkillBranch.ELEMENTAL -> EmberGold
    SkillBranch.TECHNIQUE -> StormCyan
    SkillBranch.PASSIVE -> JadeEnergy
}

private fun nodeColor(node: SkillNodeData): Color = node.element?.color ?: when (node.id) {
    "tech_shadow_clone" -> StormCyan
    "tech_crimson_wave" -> CrimsonHp
    "tech_jade_guard" -> JadeEnergy
    "tech_thunder_step" -> EmberGold
    "tech_blade_storm" -> MysticViolet
    else -> JadeEnergy
}

private fun nodeIcon(node: SkillNodeData): ImageVector = when (node.id) {
    "elem_hoa" -> Icons.Filled.Whatshot
    "elem_thuy" -> Icons.Filled.WaterDrop
    "elem_thuy_flood" -> Icons.Filled.Waves
    "elem_thuy_rain" -> Icons.Filled.AcUnit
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
