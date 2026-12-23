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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EquipmentRarity
import com.example.data.EquipmentSlot
import com.example.data.EquipmentTemplate
import com.example.data.GameCatalog
import com.example.data.MaterialType
import com.example.data.PlayerProgress
import com.example.manager.EquipmentSystem
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EmberGold
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JadeEnergy
import com.example.ui.theme.MistGray
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight

@Composable
fun BlacksmithScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onCraft: (String) -> Unit,
    onEnhance: (String) -> Unit,
    onEquip: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var filterSlot by remember { mutableStateOf<EquipmentSlot?>(null) }
    val filteredItems = remember(filterSlot) {
        if (filterSlot == null) GameCatalog.equipmentTemplates
        else GameCatalog.equipmentTemplates.filter { it.slot == filterSlot }
    }
    var selectedItemId by remember { mutableStateOf(filteredItems.first().id) }
    val selectedTemplate = GameCatalog.getEquipmentById(selectedItemId) ?: filteredItems.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidNight)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header + material inventory bar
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("blacksmith_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = IceWhite)
                }
                Text("LÒ RÈN THẦN BINH", style = MaterialTheme.typography.headlineMedium, color = IceWhite)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MatBadge("VÀNG", progress.gold, EmberGold)
                MaterialType.entries.forEach { mat ->
                    MatBadge(mat.shortName.uppercase(), progress.materials[mat] ?: 0, StormCyan)
                }
            }
        }

        // Main Split Content
        Row(modifier = Modifier.fillMaxSize()) {
            // Left: Equipment List + Filters
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = filterSlot == null,
                        onClick = { filterSlot = null },
                        label = { Text("Tất cả", fontSize = 11.sp) }
                    )
                    EquipmentSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = filterSlot == slot,
                            onClick = {
                                filterSlot = slot
                                GameCatalog.equipmentTemplates.firstOrNull { it.slot == slot }?.let {
                                    selectedItemId = it.id
                                }
                            },
                            label = { Text(slot.displayName, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        val owned = EquipmentSystem.getOwned(progress, item.id)
                        val isEquipped = progress.equippedWeaponId == item.id ||
                            progress.equippedArmorId == item.id ||
                            progress.equippedRelicId == item.id
                        val rColor = rarityColor(item.rarity)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedItemId == item.id) rColor.copy(alpha = 0.16f) else PanelSlate)
                                .border(
                                    width = if (selectedItemId == item.id) 2.dp else 1.dp,
                                    color = if (selectedItemId == item.id) rColor else PanelBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedItemId = item.id }
                                .padding(10.dp)
                                .testTag("gear_item_${item.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when (item.slot) {
                                        EquipmentSlot.WEAPON -> Icons.Filled.Whatshot
                                        EquipmentSlot.ARMOR -> Icons.Filled.Shield
                                        EquipmentSlot.RELIC -> Icons.Filled.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = rColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.name + (owned?.takeIf { it.enhanceLevel > 0 }?.let { " +${it.enhanceLevel}" } ?: ""),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IceWhite,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${item.slot.displayName} • ${item.rarity.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rColor,
                                        fontSize = 8.sp
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    isEquipped -> "ĐANG MANG"
                                    owned != null -> "SỞ HỮU"
                                    else -> "CHƯA RÈN"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isEquipped -> JadeEnergy
                                    owned != null -> StormCyan
                                    else -> MistGray
                                },
                                fontSize = 8.sp
                            )
                        }
                    }
                }
            }

            // Right: Forge / Enhance Workshop Panel
            BlacksmithDetailPanel(
                template = selectedTemplate,
                progress = progress,
                onCraft = { onCraft(selectedTemplate.id) },
                onEnhance = { onEnhance(selectedTemplate.id) },
                onEquip = { onEquip(selectedTemplate.id) },
                modifier = Modifier
                    .width(276.dp)
                    .fillMaxHeight()
                    .background(PanelSlate)
                    .border(1.dp, PanelBorder)
                    .padding(14.dp)
            )
        }
    }
}

@Composable
private fun BlacksmithDetailPanel(
    template: EquipmentTemplate,
    progress: PlayerProgress,
    onCraft: () -> Unit,
    onEnhance: () -> Unit,
    onEquip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val owned = EquipmentSystem.getOwned(progress, template.id)
    val isEquipped = progress.equippedWeaponId == template.id ||
        progress.equippedArmorId == template.id ||
        progress.equippedRelicId == template.id
    val rColor = rarityColor(template.rarity)
    val currentBonus = EquipmentSystem.computeItemBonus(template, owned?.enhanceLevel ?: 0)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = template.rarity.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = rColor,
                    fontSize = 9.sp
                )
                Text(
                    text = template.slot.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MistGray,
                    fontSize = 9.sp
                )
            }

            Text(
                text = template.name + (owned?.takeIf { it.enhanceLevel > 0 }?.let { " +${it.enhanceLevel}" } ?: ""),
                style = MaterialTheme.typography.headlineMedium,
                color = IceWhite,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = template.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MistGray
            )

            // Stats Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(VoidNight.copy(alpha = 0.7f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (currentBonus.atk > 0f) StatRow("Công kích (ATK)", "+${currentBonus.atk.toInt()}", EmberGold)
                if (currentBonus.def > 0f) StatRow("Phòng thủ (DEF)", "+${currentBonus.def.toInt()}", StormCyan)
                if (currentBonus.hp > 0f) StatRow("Máu tối đa (HP)", "+${currentBonus.hp.toInt()}", JadeEnergy)
                if (currentBonus.crit > 0f) StatRow("Chí mạng (CRIT)", "+${(currentBonus.crit * 100).toInt()}%", rColor)
                if (currentBonus.speed > 0f) StatRow("Tốc chạy", "+${currentBonus.speed.toInt()}", IceWhite)
            }

            // Recipe or Enhance Cost
            if (owned == null) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("NGUYÊN LIỆU RÈN:", style = MaterialTheme.typography.labelSmall, color = EmberGold, fontSize = 9.sp)
                    Text(
                        text = "• ${template.goldCost} Vàng (Có ${progress.gold})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (progress.gold >= template.goldCost) JadeEnergy else Color(0xFFFF7A8F)
                    )
                    template.recipe.forEach { (mat, qty) ->
                        val have = progress.materials[mat] ?: 0
                        Text(
                            text = "• $qty ${mat.displayName} (Có $have)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (have >= qty) JadeEnergy else Color(0xFFFF7A8F)
                        )
                    }
                }
            } else if (owned.enhanceLevel < EquipmentSystem.MAX_ENHANCE_LEVEL) {
                val goldNeed = EquipmentSystem.enhanceCostGold(owned)
                val ironNeed = EquipmentSystem.enhanceCostIron(owned)
                val haveIron = progress.materials[MaterialType.IRON_SHARD] ?: 0
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "CƯỜNG HÓA +${owned.enhanceLevel + 1} (+14% chỉ số):",
                        style = MaterialTheme.typography.labelSmall,
                        color = StormCyan,
                        fontSize = 9.sp
                    )
                    Text(
                        text = "• $goldNeed Vàng (Có ${progress.gold})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (progress.gold >= goldNeed) JadeEnergy else Color(0xFFFF7A8F)
                    )
                    Text(
                        text = "• $ironNeed Mảnh Sắt Đen (Có $haveIron)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (haveIron >= ironNeed) JadeEnergy else Color(0xFFFF7A8F)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (owned == null) {
                val canCraft = EquipmentSystem.canCraft(progress, template)
                Button(
                    onClick = onCraft,
                    enabled = canCraft,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberGold, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("craft_button")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("RÈN TRANG BỊ", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                val canEnhance = EquipmentSystem.canEnhance(progress, template.id)
                OutlinedButton(
                    onClick = onEquip,
                    enabled = !isEquipped,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("equip_button")
                ) {
                    if (isEquipped) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = JadeEnergy, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ĐANG TRANG BỊ", color = JadeEnergy, style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                    } else {
                        Text("TRANG BỊ NGAY", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = onEnhance,
                    enabled = canEnhance,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StormCyan, contentColor = VoidNight),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("enhance_button")
                ) {
                    Text(
                        text = if (owned.enhanceLevel >= EquipmentSystem.MAX_ENHANCE_LEVEL) "ĐÃ CỰC ĐẠI"
                        else "CƯỜNG HÓA +${owned.enhanceLevel + 1}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MistGray)
        Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontSize = 12.sp)
    }
}

@Composable
private fun MatBadge(label: String, count: Int, accent: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(VoidNight.copy(alpha = 0.78f))
            .border(1.dp, PanelBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$label $count",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontSize = 9.sp
        )
    }
}

private fun rarityColor(rarity: EquipmentRarity): Color = when (rarity) {
    EquipmentRarity.COMMON -> RarityCommon
    EquipmentRarity.RARE -> RarityRare
    EquipmentRarity.EPIC -> RarityEpic
    EquipmentRarity.MYTHIC -> RarityMythic
}
