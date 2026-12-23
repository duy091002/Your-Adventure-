package com.example.data

import androidx.compose.ui.graphics.Color

enum class SkillBranch(val displayName: String) {
    OFFENSE("Tấn Công"),
    DEFENSE("Phòng Thủ"),
    SUPPORT("Hỗ Trợ")
}

enum class SkillType {
    ACTIVE,
    PASSIVE
}

enum class EquipmentRarity(val displayName: String, val multiplier: Float) {
    COMMON("Thường", 1.0f),
    RARE("Hiếm", 1.35f),
    EPIC("Sử Thi", 1.75f),
    MYTHIC("Thần Thoại", 2.3f)
}

enum class EquipmentSlot(val displayName: String) {
    WEAPON("Vũ khí"),
    ARMOR("Giáp"),
    RELIC("Bùa hộ mệnh")
}

enum class MaterialType(val displayName: String, val shortName: String) {
    IRON_SHARD("Mảnh Sắt Đen", "Sắt"),
    STORM_CORE("Lõi Sấm Sét", "Lõi Sấm"),
    EMBER_HEART("Tim Hỏa Ngục", "Tim Hỏa"),
    ASTRAL_DUST("Bụi Tinh Tú", "Tinh Tú")
}

enum class BossTheme {
    RAIN_VILLAGE,
    EMBER_TEMPLE,
    ASTRAL_CITADEL
}

enum class TriggerKind {
    ELITE,
    BOSS
}

data class SavePointDef(
    val id: String,
    val name: String,
    val regionName: String,
    val theme: BossTheme,
    val x: Float,
    val y: Float
)

data class WorldRegionDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val theme: BossTheme,
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float,
    val recommendedLevel: Int
)

data class MonsterCampDef(
    val id: String,
    val x: Float,
    val y: Float,
    val radius: Float,
    val count: Int,
    val levelScale: Float,
    val theme: BossTheme
)

data class AmbushTriggerDef(
    val id: String,
    val kind: TriggerKind,
    val name: String,
    val title: String,
    val theme: BossTheme,
    val x: Float,
    val y: Float,
    val triggerRadius: Float,
    val maxHp: Float,
    val hpBars: Int,
    val damage: Float,
    val moveSpeed: Float,
    val enemyRadius: Float,
    val goldReward: Int,
    val xpReward: Int,
    val materialDrops: Map<MaterialType, Int>,
    val primaryColor: Color
)

data class SkillNodeData(
    val id: String,
    val name: String,
    val branch: SkillBranch,
    val type: SkillType,
    val description: String,
    val maxLevel: Int,
    val tier: Int,
    val column: Int,
    val prerequisiteId: String? = null,
    val energyCost: Float = 0f,
    val cooldownSec: Float = 0f,
    val basePower: Float = 1f,
    val powerPerLevel: Float = 0.25f,
    val activeSlotIndex: Int? = null
)

data class BossData(
    val id: String,
    val name: String,
    val title: String,
    val maxHp: Float,
    val hpBars: Int,
    val damage: Float,
    val moveSpeed: Float,
    val radius: Float,
    val phase2Threshold: Float = 0.65f,
    val phase3Threshold: Float = 0.32f,
    val primaryColor: Color,
    val auraColor: Color
)

data class StageData(
    val id: Int,
    val name: String,
    val subtitle: String,
    val theme: BossTheme,
    val recommendedLevel: Int,
    val boss: BossData,
    val goldReward: Int,
    val xpReward: Int,
    val materialDrops: Map<MaterialType, Int>
)

data class EquipmentTemplate(
    val id: String,
    val name: String,
    val slot: EquipmentSlot,
    val rarity: EquipmentRarity,
    val description: String,
    val baseAtk: Float = 0f,
    val baseDef: Float = 0f,
    val baseHp: Float = 0f,
    val baseCrit: Float = 0f,
    val baseSpeed: Float = 0f,
    val goldCost: Int,
    val recipe: Map<MaterialType, Int>
)

data class OwnedEquipment(
    val templateId: String,
    val enhanceLevel: Int = 0
)

data class PlayerStats(
    val maxHp: Float,
    val maxEnergy: Float,
    val energyRegen: Float,
    val attack: Float,
    val defense: Float,
    val critChance: Float,
    val moveSpeed: Float,
    val cooldownReduction: Float,
    val lifeSteal: Float
)

data class PlayerProgress(
    val level: Int = 1,
    val xp: Int = 0,
    val skillPoints: Int = 2,
    val gold: Int = 260,
    val materials: Map<MaterialType, Int> = mapOf(
        MaterialType.IRON_SHARD to 8,
        MaterialType.STORM_CORE to 3,
        MaterialType.EMBER_HEART to 1,
        MaterialType.ASTRAL_DUST to 0
    ),
    val skillLevels: Map<String, Int> = mapOf(
        "off_storm_slash" to 1,
        "sup_thunder_step" to 1,
        "def_jade_guard" to 1,
        "off_astral_tempest" to 1
    ),
    val equippedSkills: Map<Int, String> = mapOf(
        0 to "off_storm_slash",
        1 to "def_jade_guard",
        2 to "sup_thunder_step",
        3 to "off_astral_tempest"
    ),
    val ownedEquipment: List<OwnedEquipment> = listOf(
        OwnedEquipment("wpn_iron_katana", 0),
        OwnedEquipment("arm_wanderer_cloak", 0)
    ),
    val equippedWeaponId: String = "wpn_iron_katana",
    val equippedArmorId: String = "arm_wanderer_cloak",
    val equippedRelicId: String? = null,
    val clearedStages: Set<Int> = emptySet(),
    val bestTimesSec: Map<Int, Int> = emptyMap(),
    // Open world save point & discovered shrines
    val lastSavePointId: String = "sp_start",
    val unlockedSavePoints: Set<String> = setOf("sp_start"),
    val defeatedTriggers: Set<String> = emptySet(),
    // Five Elements (Ngũ Hành) loadout
    val primaryElement: ElementType = ElementType.KIM,
    val slotElements: Map<Int, ElementType> = mapOf(
        0 to ElementType.KIM,
        1 to ElementType.MOC,
        2 to ElementType.HOA,
        3 to ElementType.THUY
    )
) {
    val xpToNextLevel: Int
        get() = 100 + (level - 1) * 75
}
