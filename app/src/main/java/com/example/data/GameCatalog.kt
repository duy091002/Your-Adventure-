package com.example.data

import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan

/**
 * Kho dữ liệu tĩnh của "Your Adventure" — dễ dàng mở rộng thêm boss, map, kỹ năng, trang bị mới.
 */
object GameCatalog {

    val stages: List<StageData> = listOf(
        StageData(
            id = 1,
            name = "Làng Đêm Mưa",
            subtitle = "Vùng tre mù sương & cổng gỗ cổ",
            theme = BossTheme.RAIN_VILLAGE,
            recommendedLevel = 1,
            boss = BossData(
                id = "boss_wraith_lord",
                name = "Vô Diện Tướng",
                title = "Chúa Tể Bóng Đêm",
                maxHp = 2400f,
                hpBars = 3,
                damage = 22f,
                moveSpeed = 128f,
                radius = 44f,
                primaryColor = MysticViolet,
                auraColor = MysticViolet
            ),
            goldReward = 180,
            xpReward = 140,
            materialDrops = mapOf(
                MaterialType.IRON_SHARD to 6,
                MaterialType.STORM_CORE to 3
            )
        ),
        StageData(
            id = 2,
            name = "Thánh Địa Hỏa Ngục",
            subtitle = "Đền đá bazan & khe dung nham",
            theme = BossTheme.EMBER_TEMPLE,
            recommendedLevel = 3,
            boss = BossData(
                id = "boss_ember_kirin",
                name = "Hỏa Kỳ Lân",
                title = "Chiến Thần Lôi Hỏa",
                maxHp = 4200f,
                hpBars = 4,
                damage = 31f,
                moveSpeed = 148f,
                radius = 48f,
                primaryColor = EmberOrange,
                auraColor = EmberOrange
            ),
            goldReward = 320,
            xpReward = 260,
            materialDrops = mapOf(
                MaterialType.IRON_SHARD to 8,
                MaterialType.STORM_CORE to 4,
                MaterialType.EMBER_HEART to 3
            )
        ),
        StageData(
            id = 3,
            name = "Đỉnh Hư Không",
            subtitle = "Thành đài đá cẩm thạch lơ lửng",
            theme = BossTheme.ASTRAL_CITADEL,
            recommendedLevel = 5,
            boss = BossData(
                id = "boss_astral_arbiter",
                name = "Bạch Diện Đế",
                title = "Phán Quan Tinh Tú",
                maxHp = 6500f,
                hpBars = 5,
                damage = 40f,
                moveSpeed = 162f,
                radius = 52f,
                primaryColor = StormCyan,
                auraColor = StormCyan
            ),
            goldReward = 550,
            xpReward = 420,
            materialDrops = mapOf(
                MaterialType.IRON_SHARD to 10,
                MaterialType.STORM_CORE to 6,
                MaterialType.EMBER_HEART to 4,
                MaterialType.ASTRAL_DUST to 3
            )
        )
    )

    val skillNodes: List<SkillNodeData> = listOf(
        // === NHÁNH TẤN CÔNG (OFFENSE) ===
        SkillNodeData(
            id = "off_storm_slash",
            name = "Trảm Lôi Quang",
            branch = SkillBranch.OFFENSE,
            type = SkillType.ACTIVE,
            description = "Phóng 3 tia kiếm khí sấm sét xuyên mục tiêu theo hướng ngắm.",
            maxLevel = 5,
            tier = 0,
            column = 0,
            energyCost = 22f,
            cooldownSec = 3.2f,
            basePower = 2.1f,
            powerPerLevel = 0.35f,
            activeSlotIndex = 0
        ),
        SkillNodeData(
            id = "off_sharp_edge",
            name = "Bén Sắc Thần Binh",
            branch = SkillBranch.OFFENSE,
            type = SkillType.PASSIVE,
            description = "Tăng trực tiếp công kích cơ bản mỗi cấp (+14% ATK).",
            maxLevel = 5,
            tier = 1,
            column = -1,
            prerequisiteId = "off_storm_slash",
            basePower = 0.14f,
            powerPerLevel = 0.08f
        ),
        SkillNodeData(
            id = "off_crit_instinct",
            name = "Nhãn Lực Sát Thủ",
            branch = SkillBranch.OFFENSE,
            type = SkillType.PASSIVE,
            description = "Tăng tỉ lệ chí mạng (+8% mỗi cấp).",
            maxLevel = 4,
            tier = 1,
            column = 1,
            prerequisiteId = "off_storm_slash",
            basePower = 0.08f,
            powerPerLevel = 0.06f
        ),
        SkillNodeData(
            id = "off_crimson_wave",
            name = "Huyết Nguyệt Trảm",
            branch = SkillBranch.OFFENSE,
            type = SkillType.ACTIVE,
            description = "Kỹ năng S1 thay thế: Chém vòng cung lớn gây sát thương diện rộng và hút máu.",
            maxLevel = 5,
            tier = 2,
            column = 0,
            prerequisiteId = "off_sharp_edge",
            energyCost = 28f,
            cooldownSec = 4.0f,
            basePower = 2.8f,
            powerPerLevel = 0.45f,
            activeSlotIndex = 0
        ),
        SkillNodeData(
            id = "off_astral_tempest",
            name = "Vạn Kiếm Quy Tông",
            branch = SkillBranch.OFFENSE,
            type = SkillType.ACTIVE,
            description = "CHIÊU CUỐI: Bão kiếm sấm sét 360° quanh Kael, gây sát thương cực lớn.",
            maxLevel = 5,
            tier = 3,
            column = 0,
            prerequisiteId = "off_crimson_wave",
            energyCost = 50f,
            cooldownSec = 10.5f,
            basePower = 4.6f,
            powerPerLevel = 0.85f,
            activeSlotIndex = 3
        ),

        // === NHÁNH PHÒNG THỦ (DEFENSE) ===
        SkillNodeData(
            id = "def_jade_guard",
            name = "Khiên Thanh Ngọc",
            branch = SkillBranch.DEFENSE,
            type = SkillType.ACTIVE,
            description = "Tạo lá chắn hộ thể chặn đòn, đẩy lùi kẻ địch gần và hồi nhẹ HP.",
            maxLevel = 5,
            tier = 0,
            column = 0,
            energyCost = 24f,
            cooldownSec = 6.5f,
            basePower = 1.0f,
            powerPerLevel = 0.28f,
            activeSlotIndex = 1
        ),
        SkillNodeData(
            id = "def_iron_body",
            name = "Kim Cương Bất Hoại",
            branch = SkillBranch.DEFENSE,
            type = SkillType.PASSIVE,
            description = "Tăng máu tối đa (+110 HP mỗi cấp).",
            maxLevel = 5,
            tier = 1,
            column = -1,
            prerequisiteId = "def_jade_guard",
            basePower = 110f,
            powerPerLevel = 80f
        ),
        SkillNodeData(
            id = "def_stone_skin",
            name = "Thạch Giáp",
            branch = SkillBranch.DEFENSE,
            type = SkillType.PASSIVE,
            description = "Tăng phòng thủ giảm sát thương nhận vào (+8 DEF mỗi cấp).",
            maxLevel = 4,
            tier = 1,
            column = 1,
            prerequisiteId = "def_jade_guard",
            basePower = 8f,
            powerPerLevel = 6f
        ),
        SkillNodeData(
            id = "def_blood_oath",
            name = "Huyết Ấn Sinh Tồn",
            branch = SkillBranch.DEFENSE,
            type = SkillType.PASSIVE,
            description = "Hút máu khi gây sát thương (+5% mỗi cấp).",
            maxLevel = 4,
            tier = 2,
            column = 0,
            prerequisiteId = "def_iron_body",
            basePower = 0.05f,
            powerPerLevel = 0.03f
        ),

        // === NHÁNH HỖ TRỢ (SUPPORT) ===
        SkillNodeData(
            id = "sup_thunder_step",
            name = "Lôi Ảnh Bộ",
            branch = SkillBranch.SUPPORT,
            type = SkillType.ACTIVE,
            description = "Phóng tia sét định hướng làm choáng nhẹ và đánh dấu boss.",
            maxLevel = 5,
            tier = 0,
            column = 0,
            energyCost = 20f,
            cooldownSec = 4.6f,
            basePower = 1.9f,
            powerPerLevel = 0.35f,
            activeSlotIndex = 2
        ),
        SkillNodeData(
            id = "sup_swift_wind",
            name = "Phong Hành",
            branch = SkillBranch.SUPPORT,
            type = SkillType.PASSIVE,
            description = "Tăng tốc độ di chuyển (+22 tốc độ mỗi cấp).",
            maxLevel = 4,
            tier = 1,
            column = -1,
            prerequisiteId = "sup_thunder_step",
            basePower = 22f,
            powerPerLevel = 16f
        ),
        SkillNodeData(
            id = "sup_flow_qi",
            name = "Linh Khí Trào Dâng",
            branch = SkillBranch.SUPPORT,
            type = SkillType.PASSIVE,
            description = "Tăng năng lượng tối đa & tốc độ hồi năng lượng mỗi giây.",
            maxLevel = 4,
            tier = 1,
            column = 1,
            prerequisiteId = "sup_thunder_step",
            basePower = 22f,
            powerPerLevel = 14f
        ),
        SkillNodeData(
            id = "sup_cooldown_master",
            name = "Bí Pháp Liên Hoàn",
            branch = SkillBranch.SUPPORT,
            type = SkillType.PASSIVE,
            description = "Giảm thời gian hồi chiêu toàn bộ kỹ năng (+7% CDR mỗi cấp).",
            maxLevel = 4,
            tier = 2,
            column = 0,
            prerequisiteId = "sup_flow_qi",
            basePower = 0.07f,
            powerPerLevel = 0.05f
        )
    )

    val equipmentTemplates: List<EquipmentTemplate> = listOf(
        // Weapons
        EquipmentTemplate(
            id = "wpn_iron_katana",
            name = "Thiết Đao Lữ Khách",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.COMMON,
            description = "Thanh kiếm sắc bén khởi đầu của Kael.",
            baseAtk = 36f,
            baseCrit = 0.06f,
            goldCost = 0,
            recipe = emptyMap()
        ),
        EquipmentTemplate(
            id = "wpn_storm_blade",
            name = "Lôi Quang Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.RARE,
            description = "Rèn từ lõi sấm sét, mang lại sát thương điện mạnh mẽ.",
            baseAtk = 68f,
            baseCrit = 0.14f,
            goldCost = 180,
            recipe = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.STORM_CORE to 3)
        ),
        EquipmentTemplate(
            id = "wpn_ember_fang",
            name = "Xích Hỏa Nha",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.EPIC,
            description = "Thần binh rèn từ Tim Hỏa Ngục, bùng cháy theo mỗi đường chém.",
            baseAtk = 112f,
            baseCrit = 0.20f,
            baseHp = 120f,
            goldCost = 340,
            recipe = mapOf(
                MaterialType.IRON_SHARD to 10,
                MaterialType.STORM_CORE to 4,
                MaterialType.EMBER_HEART to 3
            )
        ),
        EquipmentTemplate(
            id = "wpn_astral_sovereign",
            name = "Tinh Tú Đế Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.MYTHIC,
            description = "Thanh kiếm tối thượng kết tinh ánh sáng từ Đỉnh Hư Không.",
            baseAtk = 175f,
            baseCrit = 0.28f,
            baseHp = 220f,
            goldCost = 580,
            recipe = mapOf(
                MaterialType.STORM_CORE to 6,
                MaterialType.EMBER_HEART to 4,
                MaterialType.ASTRAL_DUST to 3
            )
        ),

        // Armor
        EquipmentTemplate(
            id = "arm_wanderer_cloak",
            name = "Áo Choàng Lữ Khách",
            slot = EquipmentSlot.ARMOR,
            rarity = EquipmentRarity.COMMON,
            description = "Áo choàng vải trắng viền đỏ nhẹ nhàng dễ di chuyển.",
            baseDef = 10f,
            baseHp = 180f,
            baseSpeed = 12f,
            goldCost = 0,
            recipe = emptyMap()
        ),
        EquipmentTemplate(
            id = "arm_shadow_mail",
            name = "Hắc Ảnh Chiến Y",
            slot = EquipmentSlot.ARMOR,
            rarity = EquipmentRarity.RARE,
            description = "Giáp lụa pha sắt đen giúp giảm sát thương từ boss.",
            baseDef = 24f,
            baseHp = 380f,
            baseSpeed = 18f,
            goldCost = 160,
            recipe = mapOf(MaterialType.IRON_SHARD to 8, MaterialType.STORM_CORE to 2)
        ),
        EquipmentTemplate(
            id = "arm_kirin_plate",
            name = "Kỳ Lân Hỏa Giáp",
            slot = EquipmentSlot.ARMOR,
            rarity = EquipmentRarity.EPIC,
            description = "Bộ giáp nặng tỏa hơi nóng bảo hộ chủ nhân trước đòn kết liễu.",
            baseDef = 42f,
            baseHp = 650f,
            baseAtk = 18f,
            goldCost = 320,
            recipe = mapOf(
                MaterialType.IRON_SHARD to 10,
                MaterialType.EMBER_HEART to 3
            )
        ),

        // Relics
        EquipmentTemplate(
            id = "rel_jade_talisman",
            name = "Ngọc Bội Hộ Tâm",
            slot = EquipmentSlot.RELIC,
            rarity = EquipmentRarity.RARE,
            description = "Bùa ngọc giúp tăng sinh lực và né tránh đòn đánh hiểm.",
            baseHp = 240f,
            baseDef = 12f,
            baseSpeed = 24f,
            goldCost = 150,
            recipe = mapOf(MaterialType.STORM_CORE to 3)
        ),
        EquipmentTemplate(
            id = "rel_astral_crown",
            name = "Ấn Ký Tinh Tú",
            slot = EquipmentSlot.RELIC,
            rarity = EquipmentRarity.MYTHIC,
            description = "Cổ vật tăng toàn diện công kích, chí mạng và máu tối đa.",
            baseAtk = 48f,
            baseCrit = 0.12f,
            baseHp = 400f,
            baseDef = 20f,
            goldCost = 420,
            recipe = mapOf(MaterialType.EMBER_HEART to 2, MaterialType.ASTRAL_DUST to 2)
        )
    )

    fun getSkillById(id: String): SkillNodeData? = skillNodes.find { it.id == id }
    fun getEquipmentById(id: String): EquipmentTemplate? = equipmentTemplates.find { it.id == id }
    fun getStageById(id: Int): StageData = stages.find { it.id == id } ?: stages.first()
}
