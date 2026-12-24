package com.example.data

import com.example.ui.theme.CrimsonHp
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.StormCyan

/**
 * Kho dữ liệu tĩnh của Thế Giới Mở "Your Adventure" — mở rộng gấp 10 lần diện tích (11400 x 6840),
 * với 6 vùng đất rộng lớn, 8 Điểm Lưu Trữ, 30 bãi quái cày cấp, 4 Tinh Anh, 3 Đại Boss
 * và cây kỹ năng độc lập cân bằng (Ngũ Hành chủ động + Phân Thân + Võ Kỹ + Nội Tại).
 */
object GameCatalog {

    const val WORLD_WIDTH = 11400f
    const val WORLD_HEIGHT = 6840f

    val worldRegions: List<WorldRegionDef> = listOf(
        WorldRegionDef(
            id = "reg_start",
            name = "Thung Lũng Khởi Đầu",
            subtitle = "Vùng an toàn • Trại Lữ Khách & bãi quái đầu",
            theme = BossTheme.RAIN_VILLAGE,
            minX = 0f, minY = 3420f, maxX = 3800f, maxY = WORLD_HEIGHT,
            recommendedLevel = 1
        ),
        WorldRegionDef(
            id = "reg_bamboo",
            name = "Rừng Tre Sương Mù",
            subtitle = "Rừng sâu bạt ngàn • Ẩn chứa Tinh Anh",
            theme = BossTheme.RAIN_VILLAGE,
            minX = 0f, minY = 0f, maxX = 3800f, maxY = 3420f,
            recommendedLevel = 2
        ),
        WorldRegionDef(
            id = "reg_rain_outpost",
            name = "Làng Đêm Mưa",
            subtitle = "Miếu cổ rộng lớn & Ấn ký Vô Diện Tướng",
            theme = BossTheme.RAIN_VILLAGE,
            minX = 3800f, minY = 3420f, maxX = 7600f, maxY = WORLD_HEIGHT,
            recommendedLevel = 3
        ),
        WorldRegionDef(
            id = "reg_ash_marsh",
            name = "Đầm Lầy Tro Tàn",
            subtitle = "Vùng phục kích • Huyết Kiếm Ma",
            theme = BossTheme.EMBER_TEMPLE,
            minX = 3800f, minY = 0f, maxX = 7600f, maxY = 3420f,
            recommendedLevel = 4
        ),
        WorldRegionDef(
            id = "reg_ember",
            name = "Thánh Địa Hỏa Ngục",
            subtitle = "Đồng bằng dung nham • Lãnh địa Hỏa Kỳ Lân",
            theme = BossTheme.EMBER_TEMPLE,
            minX = 7600f, minY = 3420f, maxX = WORLD_WIDTH, maxY = WORLD_HEIGHT,
            recommendedLevel = 5
        ),
        WorldRegionDef(
            id = "reg_astral",
            name = "Đỉnh Hư Không",
            subtitle = "Tinh tú cổ đài • Lãnh địa Bạch Diện Đế",
            theme = BossTheme.ASTRAL_CITADEL,
            minX = 7600f, minY = 0f, maxX = WORLD_WIDTH, maxY = 3420f,
            recommendedLevel = 6
        )
    )

    // 8 Save Points connecting the 10x open world (roads rendered sequentially between them)
    val savePoints: List<SavePointDef> = listOf(
        SavePointDef("sp_start", "Trại Khởi Đầu", "Thung Lũng Khởi Đầu", BossTheme.RAIN_VILLAGE, 1200f, 5200f),
        SavePointDef("sp_valley_east", "Cổng Đông Thung Lũng", "Thung Lũng Khởi Đầu", BossTheme.RAIN_VILLAGE, 3200f, 4950f),
        SavePointDef("sp_bamboo", "Trạm Rừng Tre", "Rừng Tre Sương Mù", BossTheme.RAIN_VILLAGE, 1950f, 2050f),
        SavePointDef("sp_rain", "Miếu Cổ Trung Tâm", "Làng Đêm Mưa", BossTheme.RAIN_VILLAGE, 5250f, 4850f),
        SavePointDef("sp_ash", "Gò Tro Tàn", "Đầm Lầy Tro Tàn", BossTheme.EMBER_TEMPLE, 5450f, 1900f),
        SavePointDef("sp_ember", "Trạm Đá Hỏa Ngục", "Thánh Địa Hỏa Ngục", BossTheme.EMBER_TEMPLE, 8650f, 5150f),
        SavePointDef("sp_ember_peak", "Đài Dung Nham Bắc", "Thánh Địa Hỏa Ngục", BossTheme.EMBER_TEMPLE, 10200f, 3850f),
        SavePointDef("sp_astral", "Cổng Đài Tinh Tú", "Đỉnh Hư Không", BossTheme.ASTRAL_CITADEL, 8750f, 1850f)
    )

    val roadLinks: List<Pair<String, String>> = listOf(
        "sp_start" to "sp_valley_east",
        "sp_start" to "sp_bamboo",
        "sp_valley_east" to "sp_rain",
        "sp_bamboo" to "sp_ash",
        "sp_rain" to "sp_ash",
        "sp_rain" to "sp_ember",
        "sp_ash" to "sp_astral",
        "sp_ember" to "sp_ember_peak",
        "sp_ember_peak" to "sp_astral"
    )

    // 30 Monster Camps across the massive 11400 x 6840 open world
    val monsterCamps: List<MonsterCampDef> = listOf(
        // === Thung Lũng Khởi Đầu (dễ cày lên Lv.2 ngay gần điểm xuất phát) ===
        MonsterCampDef("camp_start_near", 1560f, 5120f, 190f, 4, 0.78f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_start_south", 1180f, 5950f, 220f, 4, 0.85f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_start_west", 620f, 4450f, 220f, 4, 0.90f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_start_mid", 2250f, 4700f, 240f, 4, 0.98f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_start_far", 2850f, 5880f, 240f, 4, 1.05f, BossTheme.RAIN_VILLAGE),

        // === Rừng Tre Sương Mù ===
        MonsterCampDef("camp_bamboo_1", 1100f, 2850f, 240f, 4, 1.12f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_bamboo_2", 780f, 1380f, 240f, 4, 1.18f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_bamboo_3", 2300f, 2750f, 240f, 4, 1.22f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_bamboo_4", 3150f, 1150f, 240f, 4, 1.28f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_bamboo_5", 1650f, 750f, 230f, 4, 1.32f, BossTheme.RAIN_VILLAGE),

        // === Làng Đêm Mưa ===
        MonsterCampDef("camp_rain_1", 4350f, 5650f, 250f, 4, 1.35f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_rain_2", 4550f, 4150f, 250f, 4, 1.40f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_rain_3", 5950f, 6000f, 250f, 4, 1.48f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_rain_4", 6850f, 4200f, 250f, 4, 1.55f, BossTheme.RAIN_VILLAGE),
        MonsterCampDef("camp_rain_5", 5250f, 3680f, 230f, 4, 1.58f, BossTheme.RAIN_VILLAGE),

        // === Đầm Lầy Tro Tàn ===
        MonsterCampDef("camp_ash_1", 4350f, 2650f, 250f, 4, 1.65f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ash_2", 4500f, 1050f, 250f, 4, 1.72f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ash_3", 6250f, 2850f, 250f, 4, 1.78f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ash_4", 6950f, 1300f, 250f, 4, 1.85f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ash_5", 5500f, 620f, 240f, 4, 1.88f, BossTheme.EMBER_TEMPLE),

        // === Thánh Địa Hỏa Ngục ===
        MonsterCampDef("camp_ember_1", 8250f, 5950f, 250f, 4, 1.98f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ember_2", 8300f, 4150f, 250f, 4, 2.05f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ember_3", 9650f, 6100f, 250f, 4, 2.15f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ember_4", 10750f, 4350f, 250f, 4, 2.22f, BossTheme.EMBER_TEMPLE),
        MonsterCampDef("camp_ember_5", 9400f, 4550f, 250f, 4, 2.25f, BossTheme.EMBER_TEMPLE),

        // === Đỉnh Hư Không ===
        MonsterCampDef("camp_astral_1", 8250f, 2750f, 250f, 4, 2.38f, BossTheme.ASTRAL_CITADEL),
        MonsterCampDef("camp_astral_2", 8250f, 950f, 250f, 4, 2.45f, BossTheme.ASTRAL_CITADEL),
        MonsterCampDef("camp_astral_3", 9650f, 2650f, 250f, 4, 2.55f, BossTheme.ASTRAL_CITADEL),
        MonsterCampDef("camp_astral_4", 9850f, 750f, 250f, 4, 2.62f, BossTheme.ASTRAL_CITADEL),
        MonsterCampDef("camp_astral_5", 10850f, 2650f, 250f, 4, 2.75f, BossTheme.ASTRAL_CITADEL)
    )

    // Hidden proximity ambush triggers: 4 Elites + 3 World Bosses
    val ambushTriggers: List<AmbushTriggerDef> = listOf(
        AmbushTriggerDef(
            id = "elite_iron_bamboo",
            kind = TriggerKind.ELITE,
            name = "Thiết Giáp Rừng Tre",
            title = "TINH ANH",
            theme = BossTheme.RAIN_VILLAGE,
            x = 2780f, y = 1850f,
            triggerRadius = 290f,
            maxHp = 900f, hpBars = 2,
            damage = 24f, moveSpeed = 122f, enemyRadius = 36f,
            goldReward = 120, xpReward = 135,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 5, MaterialType.STORM_CORE to 2),
            primaryColor = EmberGold
        ),
        AmbushTriggerDef(
            id = "elite_valley_golem",
            kind = TriggerKind.ELITE,
            name = "Thủ Vệ Thung Lũng",
            title = "TINH ANH",
            theme = BossTheme.RAIN_VILLAGE,
            x = 2700f, y = 3980f,
            triggerRadius = 270f,
            maxHp = 760f, hpBars = 2,
            damage = 21f, moveSpeed = 118f, enemyRadius = 36f,
            goldReward = 100, xpReward = 115,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 4, MaterialType.STORM_CORE to 1),
            primaryColor = StormCyan
        ),
        AmbushTriggerDef(
            id = "elite_crimson_marsh",
            kind = TriggerKind.ELITE,
            name = "Huyết Kiếm Ma",
            title = "TINH ANH",
            theme = BossTheme.EMBER_TEMPLE,
            x = 6150f, y = 1650f,
            triggerRadius = 290f,
            maxHp = 1550f, hpBars = 2,
            damage = 31f, moveSpeed = 136f, enemyRadius = 38f,
            goldReward = 185, xpReward = 200,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.EMBER_HEART to 2),
            primaryColor = CrimsonHp
        ),
        AmbushTriggerDef(
            id = "elite_astral_warden",
            kind = TriggerKind.ELITE,
            name = "Vệ Thần Tinh Tú",
            title = "TINH ANH",
            theme = BossTheme.ASTRAL_CITADEL,
            x = 9550f, y = 1550f,
            triggerRadius = 290f,
            maxHp = 2300f, hpBars = 3,
            damage = 38f, moveSpeed = 148f, enemyRadius = 40f,
            goldReward = 280, xpReward = 280,
            materialDrops = mapOf(MaterialType.STORM_CORE to 4, MaterialType.ASTRAL_DUST to 2),
            primaryColor = StormCyan
        ),

        // === WORLD BOSSES ===
        AmbushTriggerDef(
            id = "boss_wraith_lord",
            kind = TriggerKind.BOSS,
            name = "Vô Diện Tướng",
            title = "CHÚA TỂ BÓNG ĐÊM",
            theme = BossTheme.RAIN_VILLAGE,
            x = 6400f, y = 5200f,
            triggerRadius = 340f,
            maxHp = 2600f, hpBars = 3,
            damage = 25f, moveSpeed = 134f, enemyRadius = 46f,
            goldReward = 260, xpReward = 240,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.STORM_CORE to 4),
            primaryColor = MysticViolet
        ),
        AmbushTriggerDef(
            id = "boss_ember_kirin",
            kind = TriggerKind.BOSS,
            name = "Hỏa Kỳ Lân",
            title = "CHIẾN THẦN LÔI HỎA",
            theme = BossTheme.EMBER_TEMPLE,
            x = 10450f, y = 5450f,
            triggerRadius = 340f,
            maxHp = 4400f, hpBars = 4,
            damage = 33f, moveSpeed = 152f, enemyRadius = 50f,
            goldReward = 400, xpReward = 350,
            materialDrops = mapOf(MaterialType.IRON_SHARD to 8, MaterialType.EMBER_HEART to 4),
            primaryColor = EmberOrange
        ),
        AmbushTriggerDef(
            id = "boss_astral_arbiter",
            kind = TriggerKind.BOSS,
            name = "Bạch Diện Đế",
            title = "PHÁN QUAN TINH TÚ",
            theme = BossTheme.ASTRAL_CITADEL,
            x = 10550f, y = 1480f,
            triggerRadius = 360f,
            maxHp = 6800f, hpBars = 5,
            damage = 42f, moveSpeed = 166f, enemyRadius = 54f,
            goldReward = 650, xpReward = 520,
            materialDrops = mapOf(
                MaterialType.STORM_CORE to 6,
                MaterialType.EMBER_HEART to 4,
                MaterialType.ASTRAL_DUST to 4
            ),
            primaryColor = StormCyan
        )
    )

    val stages: List<StageData> = emptyList()

    /**
     * Cây kỹ năng cân bằng & độc lập (Bỏ hoàn toàn S1/S2/S3/ULT):
     * - Nhánh NGŨ HÀNH: 5 kỹ năng chủ động đặc trưng (Phun Lửa, Phun Nước, Phong Nhận, Đằng Trói, Thạch Bộc)
     * - Nhánh VÕ KỸ: Phân Thân Ảnh + 4 kỹ năng chiến đấu độc lập cân bằng
     * - Nhánh NỘI TẠI: 6 kỹ năng tăng chỉ số nền
     * Mọi kỹ năng chủ động đều học độc lập từ Lv.2 trở đi và gắn tự do vào bất kỳ ô trống nào (Ô 1–4)!
     */
    val skillNodes: List<SkillNodeData> = listOf(
        // === NHÁNH NGŨ HÀNH (5 KỸ NĂNG CHỦ ĐỘNG ĐỘC LẬP) ===
        SkillNodeData(
            id = "elem_hoa",
            name = "Phun Lửa",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.ACTIVE,
            description = "Ấn/giữ để thổi lửa hình nón liên tục (tốn mana), đốt cháy mặt đất & hợp với Lốc Xoáy tạo Lốc Xoáy Lửa khổng lồ!",
            maxLevel = 5, tier = 0, column = -1,
            energyCost = 8f, cooldownSec = 2.0f,
            basePower = 1.65f, powerPerLevel = 0.28f,
            element = ElementType.HOA, shortLabel = "LỬA"
        ),
        SkillNodeData(
            id = "elem_thuy",
            name = "Phun Nước",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.ACTIVE,
            description = "Bậc 1 (Ấn): Phun luồng nước hình nón đẩy lùi, làm chậm & gắn Ấn Thủy. Học 1 nhánh Bậc 2 để mở khóa Ấn Giữ tụ lực!",
            maxLevel = 5, tier = 0, column = 1,
            energyCost = 18f, cooldownSec = 3.0f,
            basePower = 1.55f, powerPerLevel = 0.26f,
            element = ElementType.THUY, shortLabel = "NƯỚC"
        ),
        SkillNodeData(
            id = "elem_thuy_flood",
            name = "Đại Hồng Thủy",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.PASSIVE,
            description = "Bậc 2 — Nhánh 1 (Ấn Giữ Phun Nước): Tụ khối nước khổng lồ; thả nút phóng cơn sóng thần khổng lồ quét sạch & hất văng kẻ địch. Chỉ chọn 1 nhánh Bậc 2.",
            maxLevel = 5, tier = 0, column = 2,
            prerequisiteId = "elem_thuy",
            energyCost = 34f, cooldownSec = 6.2f,
            basePower = 2.40f, powerPerLevel = 0.38f,
            element = ElementType.THUY, shortLabel = "HỒNG\nTHỦY",
            exclusiveGroup = "thuy_tier2"
        ),
        SkillNodeData(
            id = "elem_thuy_rain",
            name = "Thủy Tinh Vũ",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.PASSIVE,
            description = "Bậc 2 — Nhánh 2 (Ấn Giữ Phun Nước): Tụ tinh thể nước; thả nút bắn lên trời rơi xuống tạo vùng mưa cố định gây sát thương liên tục. Gặp Phong hóa Mưa Băng đóng băng địch. Chỉ chọn 1 nhánh Bậc 2.",
            maxLevel = 5, tier = 0, column = 3,
            prerequisiteId = "elem_thuy",
            energyCost = 32f, cooldownSec = 7.4f,
            basePower = 1.95f, powerPerLevel = 0.32f,
            element = ElementType.THUY, shortLabel = "TINH\nVŨ",
            exclusiveGroup = "thuy_tier2"
        ),
        SkillNodeData(
            id = "elem_kim",
            name = "Phong Long Quyển",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.ACTIVE,
            description = "Phóng 1 lốc xoáy đi thẳng, liên tục xoay & hút kẻ địch vào tâm kèm gắn Ấn Kim.",
            maxLevel = 5, tier = 1, column = 0,
            energyCost = 22f, cooldownSec = 4.6f,
            basePower = 1.60f, powerPerLevel = 0.28f,
            element = ElementType.KIM, shortLabel = "LỐC"
        ),
        SkillNodeData(
            id = "elem_kim_sphere",
            name = "Phong Cầu Bạo Kích",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.ACTIVE,
            description = "Nhấn giữ tụ vòng cầu gió xoáy hút kẻ địch vào tâm; thả nút tung nhát gió hình cầu cực mạnh & hất tung tất cả lên không trung (càng giữ lâu càng mạnh & rộng).",
            maxLevel = 5, tier = 1, column = 1,
            energyCost = 22f, cooldownSec = 5.2f,
            basePower = 1.75f, powerPerLevel = 0.30f,
            element = ElementType.KIM, shortLabel = "CẦU\nGIÓ"
        ),
        SkillNodeData(
            id = "elem_moc",
            name = "Đằng Trói",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.ACTIVE,
            description = "Triệu hồi gai rễ rừng trồi lên trói chân kẻ địch trong vùng & gắn Ấn Mộc.",
            maxLevel = 5, tier = 2, column = -1,
            energyCost = 22f, cooldownSec = 4.8f,
            basePower = 1.55f, powerPerLevel = 0.28f,
            element = ElementType.MOC, shortLabel = "RỄ"
        ),
        SkillNodeData(
            id = "elem_tho",
            name = "Thạch Bộc",
            branch = SkillBranch.ELEMENTAL,
            type = SkillType.ACTIVE,
            description = "Chấn động mặt đất hất đá tung tóe, làm mù/chậm diện rộng & gắn Ấn Thổ.",
            maxLevel = 5, tier = 2, column = 1,
            energyCost = 24f, cooldownSec = 5.0f,
            basePower = 1.70f, powerPerLevel = 0.30f,
            element = ElementType.THO, shortLabel = "ĐÁ"
        ),

        // === NHÁNH VÕ KỸ & PHÂN THÂN ===
        SkillNodeData(
            id = "tech_shadow_clone",
            name = "Phân Thân Ảnh",
            branch = SkillBranch.TECHNIQUE,
            type = SkillType.ACTIVE,
            description = "Triệu hồi 1 phân thân (cấp 3+ gọi 2 phân thân) tự lao vào chém quái hỗ trợ trong 8–13s.",
            maxLevel = 5, tier = 0, column = 0,
            energyCost = 30f, cooldownSec = 10.5f,
            basePower = 0.62f, powerPerLevel = 0.14f,
            shortLabel = "PHÂN\nTHÂN"
        ),
        SkillNodeData(
            id = "tech_crimson_wave",
            name = "Huyết Nguyệt Trảm",
            branch = SkillBranch.TECHNIQUE,
            type = SkillType.ACTIVE,
            description = "Chém vòng cung rộng phía trước gây sát thương ổn định và hút máu hồi HP.",
            maxLevel = 5, tier = 1, column = -1,
            energyCost = 22f, cooldownSec = 4.5f,
            basePower = 1.90f, powerPerLevel = 0.32f,
            shortLabel = "HUYẾT"
        ),
        SkillNodeData(
            id = "tech_jade_guard",
            name = "Khiên Thanh Ngọc",
            branch = SkillBranch.TECHNIQUE,
            type = SkillType.ACTIVE,
            description = "Tạo lá chắn hộ thể, đẩy lùi kẻ địch xung quanh & hồi nhẹ máu.",
            maxLevel = 5, tier = 1, column = 1,
            energyCost = 24f, cooldownSec = 6.5f,
            basePower = 1.10f, powerPerLevel = 0.28f,
            shortLabel = "KHIÊN"
        ),
        SkillNodeData(
            id = "tech_thunder_step",
            name = "Lôi Ảnh Bộ",
            branch = SkillBranch.TECHNIQUE,
            type = SkillType.ACTIVE,
            description = "Lướt sét nhanh về hướng ngắm và làm choáng kẻ địch trúng tia chớp.",
            maxLevel = 5, tier = 2, column = -1,
            energyCost = 20f, cooldownSec = 5.0f,
            basePower = 1.65f, powerPerLevel = 0.28f,
            shortLabel = "LÔI"
        ),
        SkillNodeData(
            id = "tech_blade_storm",
            name = "Vạn Kiếm Quy Tông",
            branch = SkillBranch.TECHNIQUE,
            type = SkillType.ACTIVE,
            description = "Phóng 8 thanh kiếm khí xoay 360° quanh nhân vật, sát thương cân bằng.",
            maxLevel = 5, tier = 2, column = 1,
            energyCost = 30f, cooldownSec = 7.5f,
            basePower = 2.15f, powerPerLevel = 0.36f,
            shortLabel = "KIẾM"
        ),

        // === NHÁNH NỘI TẠI (CỘNG CHỈ SỐ NỀN) ===
        SkillNodeData(
            id = "pas_sharp_edge",
            name = "Bén Sắc",
            branch = SkillBranch.PASSIVE,
            type = SkillType.PASSIVE,
            description = "Tăng công kích cơ bản (+12% ATK mỗi cấp).",
            maxLevel = 5, tier = 0, column = -1,
            basePower = 0.12f, powerPerLevel = 0.08f
        ),
        SkillNodeData(
            id = "pas_iron_body",
            name = "Cường Thể",
            branch = SkillBranch.PASSIVE,
            type = SkillType.PASSIVE,
            description = "Tăng máu tối đa (+100 HP mỗi cấp).",
            maxLevel = 5, tier = 0, column = 1,
            basePower = 100f, powerPerLevel = 75f
        ),
        SkillNodeData(
            id = "pas_flow_qi",
            name = "Tụ Khí",
            branch = SkillBranch.PASSIVE,
            type = SkillType.PASSIVE,
            description = "Tăng năng lượng tối đa & hồi năng lượng mỗi giây.",
            maxLevel = 4, tier = 1, column = -1,
            basePower = 22f, powerPerLevel = 14f
        ),
        SkillNodeData(
            id = "pas_swift_wind",
            name = "Phong Hành",
            branch = SkillBranch.PASSIVE,
            type = SkillType.PASSIVE,
            description = "Tăng tốc độ di chuyển (+18 mỗi cấp).",
            maxLevel = 4, tier = 1, column = 1,
            basePower = 18f, powerPerLevel = 14f
        ),
        SkillNodeData(
            id = "pas_crit_eye",
            name = "Nhãn Lực",
            branch = SkillBranch.PASSIVE,
            type = SkillType.PASSIVE,
            description = "Tăng tỉ lệ chí mạng (+7% mỗi cấp).",
            maxLevel = 4, tier = 2, column = -1,
            basePower = 0.07f, powerPerLevel = 0.05f
        ),
        SkillNodeData(
            id = "pas_cdr",
            name = "Liên Hoàn",
            branch = SkillBranch.PASSIVE,
            type = SkillType.PASSIVE,
            description = "Giảm thời gian hồi chiêu toàn bộ kỹ năng (+6% mỗi cấp).",
            maxLevel = 4, tier = 2, column = 1,
            basePower = 0.06f, powerPerLevel = 0.04f
        )
    )

    val equipmentTemplates: List<EquipmentTemplate> = listOf(
        EquipmentTemplate(
            id = "wpn_iron_katana",
            name = "Thiết Đao Lữ Khách",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.COMMON,
            description = "Thanh kiếm sắc bén khởi đầu của Kael.",
            baseAtk = 36f, baseCrit = 0.06f, goldCost = 0, recipe = emptyMap()
        ),
        EquipmentTemplate(
            id = "wpn_storm_blade",
            name = "Lôi Quang Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.RARE,
            description = "Rèn từ lõi sấm sét, mang lại sát thương điện mạnh mẽ.",
            baseAtk = 68f, baseCrit = 0.14f, goldCost = 180,
            recipe = mapOf(MaterialType.IRON_SHARD to 6, MaterialType.STORM_CORE to 3)
        ),
        EquipmentTemplate(
            id = "wpn_ember_fang",
            name = "Xích Hỏa Nha",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.EPIC,
            description = "Thần binh rèn từ Tim Hỏa Ngục, bùng cháy theo mỗi đường chém.",
            baseAtk = 112f, baseCrit = 0.20f, baseHp = 120f, goldCost = 340,
            recipe = mapOf(MaterialType.IRON_SHARD to 10, MaterialType.STORM_CORE to 4, MaterialType.EMBER_HEART to 3)
        ),
        EquipmentTemplate(
            id = "wpn_astral_sovereign",
            name = "Tinh Tú Đế Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = EquipmentRarity.MYTHIC,
            description = "Thanh kiếm tối thượng kết tinh ánh sáng từ Đỉnh Hư Không.",
            baseAtk = 175f, baseCrit = 0.28f, baseHp = 220f, goldCost = 580,
            recipe = mapOf(MaterialType.STORM_CORE to 6, MaterialType.EMBER_HEART to 4, MaterialType.ASTRAL_DUST to 3)
        ),
        EquipmentTemplate(
            id = "arm_wanderer_cloak",
            name = "Áo Choàng Lữ Khách",
            slot = EquipmentSlot.ARMOR,
            rarity = EquipmentRarity.COMMON,
            description = "Áo choàng vải trắng viền đỏ nhẹ nhàng dễ di chuyển.",
            baseDef = 10f, baseHp = 180f, baseSpeed = 12f, goldCost = 0, recipe = emptyMap()
        ),
        EquipmentTemplate(
            id = "arm_shadow_mail",
            name = "Hắc Ảnh Chiến Y",
            slot = EquipmentSlot.ARMOR,
            rarity = EquipmentRarity.RARE,
            description = "Giáp lụa pha sắt đen giúp giảm sát thương từ boss.",
            baseDef = 24f, baseHp = 380f, baseSpeed = 18f, goldCost = 160,
            recipe = mapOf(MaterialType.IRON_SHARD to 8, MaterialType.STORM_CORE to 2)
        ),
        EquipmentTemplate(
            id = "arm_kirin_plate",
            name = "Kỳ Lân Hỏa Giáp",
            slot = EquipmentSlot.ARMOR,
            rarity = EquipmentRarity.EPIC,
            description = "Bộ giáp nặng tỏa hơi nóng bảo hộ chủ nhân trước đòn kết liễu.",
            baseDef = 42f, baseHp = 650f, baseAtk = 18f, goldCost = 320,
            recipe = mapOf(MaterialType.IRON_SHARD to 10, MaterialType.EMBER_HEART to 3)
        ),
        EquipmentTemplate(
            id = "rel_jade_talisman",
            name = "Ngọc Bội Hộ Tâm",
            slot = EquipmentSlot.RELIC,
            rarity = EquipmentRarity.RARE,
            description = "Bùa ngọc giúp tăng sinh lực và né tránh đòn đánh hiểm.",
            baseHp = 240f, baseDef = 12f, baseSpeed = 24f, goldCost = 150,
            recipe = mapOf(MaterialType.STORM_CORE to 3)
        ),
        EquipmentTemplate(
            id = "rel_astral_crown",
            name = "Ấn Ký Tinh Tú",
            slot = EquipmentSlot.RELIC,
            rarity = EquipmentRarity.MYTHIC,
            description = "Cổ vật tăng toàn diện công kích, chí mạng và máu tối đa.",
            baseAtk = 48f, baseCrit = 0.12f, baseHp = 400f, baseDef = 20f, goldCost = 420,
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
