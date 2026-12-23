package com.example.data

import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan

/**
 * Kho dữ liệu tĩnh của Thế Giới Mở "Your Adventure" (3600 x 2160).
 */
object GameCatalog {

    const val WORLD_WIDTH = 3600f
    const val WORLD_HEIGHT = 2160f

    val worldRegions: List<WorldRegionDef> = listOf(
        WorldRegionDef(
            id = "reg_start",
            name = "Thung Lũng Khởi Đầu",
            subtitle = "Vùng an toàn • Trại Lữ Khách",
            theme = BossTheme.RAIN_VILLAGE,
            minX = 0f, minY = 1150f, maxX = 1100f, maxY = WORLD_HEIGHT,
            recommendedLevel = 1
        ),
        WorldRegionDef(
            id = "reg_bamboo",
            name = "Rừng Tre Sương Mù",
            subtitle = "Bãi luyện quái • Ẩn chứa Tinh Anh",
            theme = BossTheme.RAIN_VILLAGE,
            minX = 0f, minY = 0f, maxX = 1200f, maxY = 1150f,
            recommendedLevel = 1
        ),
        WorldRegionDef(
            id = "reg_rain_outpost",
            name = "Làng Đêm Mưa",
            subtitle = "Miếu cổ & Ấn ký Vô Diện Tướng",
            theme = BossTheme.RAIN_VILLAGE,
            minX = 1100f, minY = 980f, maxX = 2400f, maxY = WORLD_HEIGHT,
            recommendedLevel = 2
        ),
        WorldRegionDef(
            id = "reg_ash_marsh",
            name = "Đầm Lầy Tro Tàn",
            subtitle = "Đao khách phục kích • Huyết Kiếm Ma",
            theme = BossTheme.EMBER_TEMPLE,
            minX = 1200f, minY = 0f, maxX = 2400f, maxY = 980f,
            recommendedLevel = 3
        ),
        WorldRegionDef(
            id = "reg_ember",
            name = "Thánh Địa Hỏa Ngục",
            subtitle = "Khe dung nham • Lãnh địa Hỏa Kỳ Lân",
            theme = BossTheme.EMBER_TEMPLE,
            minX = 2400f, minY = 1050f, maxX = WORLD_WIDTH, maxY = WORLD_HEIGHT,
            recommendedLevel = 4
        ),
        WorldRegionDef(
            id = "reg_astral",
            name = "Đỉnh Hư Không",
            subtitle = "Tinh tú cổ đài • Lãnh địa Bạch Diện Đế",
            theme = BossTheme.ASTRAL_CITADEL,
            minX = 2400f, minY = 0f, maxX = WORLD_WIDTH, maxY = 1050f,
            recommendedLevel = 5
        )
    )

    val savePoints: List<SavePointDef> = listOf(
        SavePointDef("sp_start", "Trại Khởi Đầu", "Thung Lũng Khởi Đầu", BossTheme.RAIN_VILLAGE, 420f, 1680f),
        SavePointDef("sp_rain", "Miếu Cổ Trung Tâm", "Làng Đêm Mưa", BossTheme.RAIN_VILLAGE, 1480f, 1480f),
        SavePointDef("sp_ember", "Trạm Đá Hỏa Ngục", "Thánh Địa Hỏa Ngục", BossTheme.EMBER_TEMPLE, 2660f, 1640f),
        SavePointDef("sp_astral", "Cổng Đài Tinh Tú", "Đỉnh Hư Không", BossTheme.ASTRAL_CITADEL, 2620f, 540f)
    )

    val monsterCamps: List<MonsterCampDef> = listOf(
        // Gần khu khởi đầu (dễ cày cấp đầu game)
        MonsterCampDef("camp_start_east", 820f, 1520f, 180f, 3, 0.85f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_start_north", 680f, 1260f, 190f, 3, 0.95f, BossTheme.RAIN_VILLAGE),
        // Rừng tre sương mù
        MonsterCampDef("camp_bamboo_1", 460f, 780f, 200f, 4, 1.0f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_bamboo_2", 920f, 760f, 210f, 4, 1.15f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_bamboo_3", 480f, 360f, 190f, 3, 1.2f, BossTheme.RAIN_VILLAGE),
        // Làng đêm mưa
        MonsterCampDef("camp_rain_1", 1760f, 1780f, 210f, 4, 1.25f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_rain_2", 2140f, 1220f, 200f, 4, 1.35f, BossTheme.RAIN_VILLAGE),
        // Đầm lầy tro tàn
        MonsterCampDef("camp_ash_1", 1560f, 680f, 210f, 4, 1.55f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ash_2", 2060f, 380f, 210f, 4, 1.65f, BossTheme.EMBER_TEMPLE),
        // Thánh địa hỏa ngục
        MonsterCampDef("camp_ember_1", 2880f, 1280f, 210f, 4, 1.85f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ember_2", 2960f, 1920f, 200f, 3, 1.95f, BossTheme.EMBER_TEMPLE),
        // Đỉnh hư không
        MonsterCampDef("camp_astral_1", 2920f, 780f, 210f, 4, 2.2f, BossTheme.ASTRAL_CITADEL)
    )

    // Các điểm phục kích ẩn: đi lạc vào sẽ tự động kích hoạt Tinh Anh (Elite) hoặc Đại Boss!
    val ambushTriggers: List<AmbushTriggerDef> = listOf(
        // === ELITES (TINH ANH) ===
        AmbushTriggerDef(
            id = "elite_iron_bamboo",
            kind = TriggerKind.ELITE,
            name = "Thiết Giáp Rừng Tre",
            title = "TINH ANH",
            theme = BossTheme.RAIN_VILLAGE,
            x = 920f, y = 400f,
            triggerRadius = 210f,
            maxHp = 900f, hpBars = 2,
            damage = 24f, moveSpeed = 122f, enemyRadius = 36f,
            goldReward = 110, xpReward = 120,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 5, MaterialType.STORM_CORE to 2),
            primaryColor = EmberGold
        ),
        AmbushTriggerDef(
            id = "elite_crimson_marsh",
            kind = TriggerKind.ELITE,
            name = "Huyết Kiếm Ma",
            title = "TINH ANH",
            theme = BossTheme.EMBER_TEMPLE,
            x = 1800f, y = 480f,
            triggerRadius = 210f,
            maxHp = 1550f, hpBars = 2,
            damage = 31f, moveSpeed = 136f, enemyRadius = 38f,
            goldReward = 175, xpReward = 185,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.EMBER_HEART to 2),
            primaryColor = CrimsonHp
        ),
        AmbushTriggerDef(
            id = "elite_astral_warden",
            kind = TriggerKind.ELITE,
            name = "Vệ Thần Tinh Tú",
            title = "TINH ANH",
            theme = BossTheme.ASTRAL_CITADEL,
            x = 2960f, y = 260f,
            triggerRadius = 210f,
            maxHp = 2300f, hpBars = 3,
            damage = 38f, moveSpeed = 148f, enemyRadius = 40f,
            goldReward = 260, xpReward = 260,
            materialDrops = mapOf(MaterialType.STORM_CORE to 4, MaterialType.ASTRAL_DUST to 2),
            primaryColor = StormCyan
        ),

        // === WORLD BOSSES (ĐẠI BOSS ĐA PHASE) ===
        AmbushTriggerDef(
            id = "boss_wraith_lord",
            kind = TriggerKind.BOSS,
            name = "Vô Diện Tướng",
            title = "CHÚA TỂ BÓNG ĐÊM",
            theme = BossTheme.RAIN_VILLAGE,
            x = 1980f, y = 1600f,
            triggerRadius = 250f,
            maxHp = 2600f, hpBars = 3,
            damage = 25f, moveSpeed = 134f, enemyRadius = 46f,
            goldReward = 240, xpReward = 220,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.STORM_CORE to 4),
            primaryColor = MysticViolet
        ),
        AmbushTriggerDef(
            id = "boss_ember_kirin",
            kind = TriggerKind.BOSS,
            name = "Hỏa Kỳ Lân",
            title = "CHIẾN THẦN LÔI HỎA",
            theme = BossTheme.EMBER_TEMPLE,
            x = 3240f, y = 1620f,
            triggerRadius = 250f,
            maxHp = 4400f, hpBars = 4,
            damage = 33f, moveSpeed = 152f, enemyRadius = 50f,
            goldReward = 380, xpReward = 320,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 8, MaterialType.EMBER_HEART to 4),
            primaryColor = EmberOrange
        ),
        AmbushTriggerDef(
            id = "boss_astral_arbiter",
            kind = TriggerKind.BOSS,
            name = "Bạch Diện Đế",
            title = "PHÁN QUAN TINH TÚ",
            theme = BossTheme.ASTRAL_CITADEL,
            x = 3260f, y = 580f,
            triggerRadius = 260f,
            maxHp = 6800f, hpBars = 5,
            damage = 42f, moveSpeed = 166f, enemyRadius = 54f,
            goldReward = 620, xpReward = 480,
            materialDrops = mapOf(
                MaterialType.STORM_CORE to 6,
                MaterialType.EMBER_HEART to 4,
                MaterialType.ASTRAL_DUST to 4
            ),
            primaryColor = StormCyan
        )
    )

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
                maxHp = 2600f,
                hpBars = 3,
                damage = 25f,
                moveSpeed = 134f,
                radius = 46f,
                primaryColor = MysticViolet,
                auraColor = MysticViolet
            ),
            goldReward = 240,
            xpReward = 220,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.STORM_CORE to 4)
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
                maxHp = 4400f,
                hpBars = 4,
                damage = 33f,
                moveSpeed = 152f,
                radius = 50f,
                primaryColor = EmberOrange,
                auraColor = EmberOrange
            ),
            goldReward = 380,
            xpReward = 320,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 8, MaterialType.EMBER_HEART to 4)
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
                maxHp = 6800f,
                hpBars = 5,
                damage = 42f,
                moveSpeed = 166f,
                radius = 54f,
                primaryColor = StormCyan,
                auraColor = StormCyan
            ),
            goldReward = 620,
            xpReward = 480,
            materialDrops = mapOf(
                MaterialType.STORM_CORE to 6,
                MaterialType.EMBER_HEART to 4,
                MaterialType.ASTRAL_DUST to 4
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
            recipe = mapOf(MaterialType.IRON_SHARD to 10, MaterialType.STORM_CORE to 4, MaterialType.EMBER_HEART to 3)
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
            recipe = mapOf(MaterialType.STORM_CORE to 6, MaterialType.EMBER_HEART to 4, MaterialType.ASTRAL_DUST to 3)
        ),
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
            recipe = mapOf(MaterialType.IRON_SHARD to 10, MaterialType.EMBER_HEART to 3)
        ),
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
    fun getSavePointById(id: String): SavePointDef = savePoints.find { it.id == id } ?: savePoints.first()
    fun getRegionAt(x: Float, y: Float): WorldRegionDef {
        return worldRegions.firstOrNull { x in it.minX..it.maxX && y in it.minY..it.maxY } ?: worldRegions.first()
    }
}
