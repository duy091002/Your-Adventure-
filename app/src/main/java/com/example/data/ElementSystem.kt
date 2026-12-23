package com.example.data

import androidx.compose.ui.graphics.Color

/**
 * Hệ thống Ngũ Hành (Kim / Mộc / Thủy / Hỏa / Thổ) — tinh gọn phần cốt lõi:
 * 5 hệ, 10 phản ứng 2 hệ, 10 phản ứng 3 hệ (Chiêu Cuối), hiệu ứng khống chế & vùng nguyên tố.
 */
enum class ElementType(
    val displayName: String,
    val shortName: String,
    val color: Color,
    val skillNames: List<String> // S1 Gắn Ấn, S2 Khống Chế, S3 Hộ Thể/Cơ Động, ULT Hợp Kích
) {
    KIM(
        displayName = "Kim (Gió/Khí)",
        shortName = "KIM",
        color = Color(0xFF00E5FF),
        skillNames = listOf("Phong Nhẫn", "Lốc Cuốn", "Hư Không Bộ", "Vạn Phong Trảm")
    ),
    MOC(
        displayName = "Mộc (Rừng/Rễ)",
        shortName = "MỘC",
        color = Color(0xFF2EE6A6),
        skillNames = listOf("Mộc Thứ", "Rễ Trói", "Giáp Dây Leo", "Rừng Già Phán Quyết")
    ),
    THUY(
        displayName = "Thủy (Băng/Nước)",
        shortName = "THỦY",
        color = Color(0xFF38BDF8),
        skillNames = listOf("Thủy Tiễn", "Triều Dâng", "Sương Mù Thân", "Hồng Thủy Trận")
    ),
    HOA(
        displayName = "Hỏa (Lửa)",
        shortName = "HỎA",
        color = Color(0xFFFF6D00),
        skillNames = listOf("Hỏa Cầu", "Bộc Viêm", "Viêm Giáp", "Thiên Hỏa Phần Thành")
    ),
    THO(
        displayName = "Thổ (Đá/Cát)",
        shortName = "THỔ",
        color = Color(0xFFD4A359),
        skillNames = listOf("Thạch Đạn", "Địa Chấn", "Nham Giáp", "Cát Trời Chôn Vùi")
    )
}

data class ElementalReaction(
    val name: String,
    val effectSummary: String,
    val color: Color,
    val damageMult: Float,
    val isUltimate3: Boolean = false,
    val knockback: Float = 0f,
    val rootSec: Float = 0f,
    val slowSec: Float = 0f,
    val blindSec: Float = 0f,
    val lifeStealPct: Float = 0f,
    val zoneRadius: Float = 0f,
    val zoneDuration: Float = 0f,
    val zoneDotMult: Float = 0f
)

object ElementSystem {

    val allTwoReactions: List<Pair<String, ElementalReaction>> = listOf(
        "KIM+MỘC" to ElementalReaction("Phong Diệp", "Trói lan + DoT", Color(0xFF54FFB4), 1.85f, rootSec = 1.6f, zoneRadius = 110f, zoneDuration = 3.2f, zoneDotMult = 0.25f),
        "KIM+HỎA" to ElementalReaction("Phong Hỏa", "Lửa lan + Đẩy lùi", Color(0xFFFF9100), 2.1f, knockback = 130f, zoneRadius = 125f, zoneDuration = 3.5f, zoneDotMult = 0.34f),
        "KIM+THỦY" to ElementalReaction("Bão Tố", "Đẩy mạnh + Chậm rộng", Color(0xFF00D4FF), 1.95f, knockback = 190f, slowSec = 3.2f, zoneRadius = 130f, zoneDuration = 3.0f, zoneDotMult = 0.2f),
        "KIM+THỔ" to ElementalReaction("Sa Bão", "Mù + Chậm + DoT", Color(0xFFE0BA6E), 1.8f, blindSec = 1.6f, slowSec = 2.6f, zoneRadius = 125f, zoneDuration = 3.6f, zoneDotMult = 0.26f),
        "KIM+KIM" to ElementalReaction("Lốc Xoáy", "Hất văng + Hồi năng lượng", Color(0xFF64FFDA), 1.75f, knockback = 160f, lifeStealPct = 0.06f),
        "MỘC+HỎA" to ElementalReaction("Hỏa Lan", "Cháy lan + Vùng lửa", Color(0xFFFF5722), 2.25f, zoneRadius = 125f, zoneDuration = 4.0f, zoneDotMult = 0.38f),
        "MỘC+THỦY" to ElementalReaction("Rễ Lụt", "Trói + DoT + Hút máu", Color(0xFF00E676), 1.9f, rootSec = 1.8f, lifeStealPct = 0.16f, zoneRadius = 110f, zoneDuration = 3.2f, zoneDotMult = 0.25f),
        "THỦY+HỎA" to ElementalReaction("Hơi Nước", "Nổ đẩy lùi + Mù", Color(0xFFECEFF1), 2.15f, knockback = 150f, blindSec = 1.5f),
        "THỦY+THỔ" to ElementalReaction("Bùn", "Chậm mạnh + Dính chân", Color(0xFF8D6E63), 1.7f, slowSec = 3.8f, rootSec = 1.2f, zoneRadius = 120f, zoneDuration = 4.0f, zoneDotMult = 0.18f),
        "HỎA+THỔ" to ElementalReaction("Nham Thạch", "Vũng dung nham + Chậm", Color(0xFFFF3D00), 2.35f, slowSec = 2.8f, zoneRadius = 128f, zoneDuration = 4.4f, zoneDotMult = 0.42f)
    )

    val allThreeReactions: List<Pair<String, ElementalReaction>> = listOf(
        "KIM+MỘC+THỦY" to ElementalReaction("Hồng Thủy Lâm", "Trói + Chậm rộng + Hút máu", Color(0xFF00E5B0), 3.4f, true, rootSec = 2.2f, slowSec = 4.0f, lifeStealPct = 0.2f, zoneRadius = 185f, zoneDuration = 4.5f, zoneDotMult = 0.38f),
        "KIM+MỘC+HỎA" to ElementalReaction("Hỏa Lâm Phong", "Trói + Thiêu đốt lớn", Color(0xFFFF7043), 3.8f, true, rootSec = 2.0f, zoneRadius = 195f, zoneDuration = 4.5f, zoneDotMult = 0.48f),
        "KIM+MỘC+THỔ" to ElementalReaction("Sa Lâm Trận", "Mù + Trói + Choáng", Color(0xFFDCE775), 3.5f, true, rootSec = 2.2f, blindSec = 2.0f, zoneRadius = 185f, zoneDuration = 4.2f, zoneDotMult = 0.34f),
        "KIM+THỦY+HỎA" to ElementalReaction("Lôi Bão", "Đẩy lùi + Mù + Sốc điện", Color(0xFF7C4DFF), 3.9f, true, knockback = 210f, blindSec = 1.8f, zoneRadius = 195f, zoneDuration = 4.0f, zoneDotMult = 0.45f),
        "KIM+THỦY+THỔ" to ElementalReaction("Bão Bùn", "Chậm cực mạnh + Dính + Mù", Color(0xFF90A4AE), 3.4f, true, slowSec = 4.5f, rootSec = 1.9f, blindSec = 1.8f, zoneRadius = 190f, zoneDuration = 4.5f, zoneDotMult = 0.34f),
        "KIM+HỎA+THỔ" to ElementalReaction("Tro Lửa", "Mù + Thiêu đốt + Chậm", Color(0xFFFFAB40), 3.75f, true, blindSec = 1.9f, slowSec = 3.6f, zoneRadius = 190f, zoneDuration = 4.5f, zoneDotMult = 0.46f),
        "MỘC+THỦY+HỎA" to ElementalReaction("Chưng Hơi Lâm", "Giữ chân + Bỏng + Đẩy lùi", Color(0xFFFFCA28), 3.65f, true, rootSec = 1.8f, knockback = 160f, zoneRadius = 185f, zoneDuration = 4.2f, zoneDotMult = 0.42f),
        "MỘC+THỦY+THỔ" to ElementalReaction("Đầm Lầy", "Trói + Chậm + Hút máu", Color(0xFF4CAF50), 3.45f, true, rootSec = 2.4f, slowSec = 4.0f, lifeStealPct = 0.22f, zoneRadius = 190f, zoneDuration = 4.8f, zoneDotMult = 0.36f),
        "MỘC+HỎA+THỔ" to ElementalReaction("Than Lâm", "Vùng than nóng + Trói", Color(0xFFFF5252), 3.85f, true, rootSec = 2.1f, zoneRadius = 190f, zoneDuration = 4.8f, zoneDotMult = 0.50f),
        "THỦY+HỎA+THỔ" to ElementalReaction("Suối Lửa", "Vùng nóng + Chậm + Bỏng", Color(0xFFFF6E40), 3.8f, true, slowSec = 3.8f, zoneRadius = 195f, zoneDuration = 4.8f, zoneDotMult = 0.48f)
    )

    fun resolveReaction2(a: ElementType, b: ElementType): ElementalReaction? {
        val pair = setOf(a, b)
        return when {
            pair == setOf(ElementType.KIM, ElementType.MOC) -> lookup2("KIM+MỘC")
            pair == setOf(ElementType.KIM, ElementType.HOA) -> lookup2("KIM+HỎA")
            pair == setOf(ElementType.KIM, ElementType.THUY) -> lookup2("KIM+THỦY")
            pair == setOf(ElementType.KIM, ElementType.THO) -> lookup2("KIM+THỔ")
            a == ElementType.KIM && b == ElementType.KIM -> lookup2("KIM+KIM")
            pair == setOf(ElementType.MOC, ElementType.HOA) -> lookup2("MỘC+HỎA")
            pair == setOf(ElementType.MOC, ElementType.THUY) -> lookup2("MỘC+THỦY")
            pair == setOf(ElementType.THUY, ElementType.HOA) -> lookup2("THỦY+HỎA")
            pair == setOf(ElementType.THUY, ElementType.THO) -> lookup2("THỦY+THỔ")
            pair == setOf(ElementType.HOA, ElementType.THO) -> lookup2("HỎA+THỔ")
            else -> null
        }
    }

    fun resolveReaction3(elements: Set<ElementType>): ElementalReaction {
        val sortedKey = elements.toList().sortedBy { it.ordinal }.take(3).joinToString("+") { it.shortName }
        return allThreeReactions.firstOrNull { it.first == sortedKey }?.second
            ?: allThreeReactions.first().second
    }

    private fun lookup2(key: String): ElementalReaction =
        allTwoReactions.first { it.first == key }.second

    fun getSlotSkillName(element: ElementType, slot: Int): String =
        element.skillNames.getOrElse(slot) { element.skillNames.first() }
}
