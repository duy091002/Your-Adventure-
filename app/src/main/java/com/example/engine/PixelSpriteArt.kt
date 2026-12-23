package com.example.engine

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Bộ vẽ Sprite Pixel-Art thủ công với viền đen sắc nét 1px (phong cách anime fighting RPG).
 * Toàn bộ nhân vật đều là thiết kế nguyên bản 100%, render bằng FilterQuality.None để giữ sắc nét từng pixel.
 */
object PixelSpriteArt {

    private const val OUTLINE = 0xFF0A0D16.toInt()
    private const val TRANSPARENT = 0x00000000

    val heroIdle0: ImageBitmap by lazy { buildHero(frame = 0, mode = "idle") }
    val heroIdle1: ImageBitmap by lazy { buildHero(frame = 1, mode = "idle") }
    val heroRun0: ImageBitmap by lazy { buildHero(frame = 0, mode = "run") }
    val heroRun1: ImageBitmap by lazy { buildHero(frame = 1, mode = "run") }
    val heroAttack: ImageBitmap by lazy { buildHero(frame = 0, mode = "attack") }
    val heroDash: ImageBitmap by lazy { buildHero(frame = 0, mode = "dash") }

    val imp0: ImageBitmap by lazy { buildImp(0) }
    val imp1: ImageBitmap by lazy { buildImp(1) }
    val ronin0: ImageBitmap by lazy { buildRonin(0) }
    val ronin1: ImageBitmap by lazy { buildRonin(1) }
    val vanguard0: ImageBitmap by lazy { buildVanguard(0) }
    val vanguard1: ImageBitmap by lazy { buildVanguard(1) }

    val boss1Idle0: ImageBitmap by lazy { buildBossWraith(0, enraged = false) }
    val boss1Idle1: ImageBitmap by lazy { buildBossWraith(1, enraged = false) }
    val boss1Enrage: ImageBitmap by lazy { buildBossWraith(1, enraged = true) }

    val boss2Idle0: ImageBitmap by lazy { buildBossKirin(0, enraged = false) }
    val boss2Idle1: ImageBitmap by lazy { buildBossKirin(1, enraged = false) }
    val boss2Enrage: ImageBitmap by lazy { buildBossKirin(1, enraged = true) }

    val boss3Idle0: ImageBitmap by lazy { buildBossAstral(0, enraged = false) }
    val boss3Idle1: ImageBitmap by lazy { buildBossAstral(1, enraged = false) }
    val boss3Enrage: ImageBitmap by lazy { buildBossAstral(1, enraged = true) }

    private class PixelCanvas(val width: Int, val height: Int) {
        val pixels = IntArray(width * height) { TRANSPARENT }

        fun set(x: Int, y: Int, color: Int) {
            if (x in 0 until width && y in 0 until height) {
                pixels[y * width + x] = color
            }
        }

        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) {
            for (dy in 0 until h) {
                for (dx in 0 until w) {
                    set(x + dx, y + dy, color)
                }
            }
        }

        fun line(x0: Int, y0: Int, x1: Int, y1: Int, color: Int, thickness: Int = 1) {
            var cx = x0
            var cy = y0
            val dx = kotlin.math.abs(x1 - x0)
            val dy = -kotlin.math.abs(y1 - y0)
            val sx = if (x0 < x1) 1 else -1
            val sy = if (y0 < y1) 1 else -1
            var err = dx + dy
            while (true) {
                for (ty in 0 until thickness) {
                    for (tx in 0 until thickness) {
                        set(cx + tx, cy + ty, color)
                    }
                }
                if (cx == x1 && cy == y1) break
                val e2 = 2 * err
                if (e2 >= dy) {
                    err += dy
                    cx += sx
                }
                if (e2 <= dx) {
                    err += dx
                    cy += sy
                }
            }
        }

        fun withOutline(outlineColor: Int = OUTLINE): ImageBitmap {
            val out = pixels.copyOf()
            for (y in 1 until height - 1) {
                for (x in 1 until width - 1) {
                    if (pixels[y * width + x] == TRANSPARENT) {
                        val hasNeighbor =
                            pixels[(y - 1) * width + x] != TRANSPARENT ||
                            pixels[(y + 1) * width + x] != TRANSPARENT ||
                            pixels[y * width + (x - 1)] != TRANSPARENT ||
                            pixels[y * width + (x + 1)] != TRANSPARENT
                        if (hasNeighbor) {
                            out[y * width + x] = outlineColor
                        }
                    }
                }
            }
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bmp.setPixels(out, 0, width, 0, 0, width, height)
            return bmp.asImageBitmap()
        }
    }

    /**
     * Kael — Lữ khách Lôi Kiếm (tóc vàng bạc nhọn, khăn xanh ngọc, áo choàng trắng viền đỏ, kiếm cyan)
     */
    private fun buildHero(frame: Int, mode: String): ImageBitmap {
        val c = PixelCanvas(36, 40)
        val bob = if (frame == 1 && mode == "idle") 1 else 0
        val lean = if (mode == "run" || mode == "dash") 1 else 0
        val coatSway = if (frame == 1 || mode == "run" || mode == "dash") 2 else 0

        val hairLight = 0xFFFFE57F.toInt()
        val hairMid = 0xFFF2C94C.toInt()
        val hairShade = 0xFFC49029.toInt()
        val skin = 0xFFF6C6A0.toInt()
        val skinShade = 0xFFD99A73.toInt()
        val eye = 0xFF00E5FF.toInt()
        val scarf = 0xFF00BFA5.toInt()
        val scarfLight = 0xFF54FFE4.toInt()
        val coatWhite = 0xFFF2F5FA.toInt()
        val coatShade = 0xFFB8C4DA.toInt()
        val crimson = 0xFFE53955.toInt()
        val crimsonDark = 0xFF9E1C36.toInt()
        val tunic = 0xFF23324D.toInt()
        val pants = 0xFF1A2540.toInt()
        val boot = 0xFF3E2C27.toInt()
        val bladeCore = 0xFFE0FFFF.toInt()
        val bladeCyan = 0xFF00E5FF.toInt()
        val hilt = 0xFFFFB300.toInt()

        // Flowing back scarf tail
        c.line(13 + lean, 16 + bob, 6 - coatSway, 15 + bob + (if (frame == 1) 1 else 0), scarf, 2)
        c.line(9 - coatSway, 16 + bob, 3 - coatSway, 18 + bob, scarfLight, 1)

        // Flowing white & crimson battle coat tail (behind legs)
        c.rect(10 - coatSway + lean, 23 + bob, 13, 9, coatShade)
        c.rect(11 - coatSway + lean, 22 + bob, 11, 8, coatWhite)
        // Crimson flame trim at coat hem
        c.rect(9 - coatSway + lean, 30 + bob, 4, 2, crimson)
        c.rect(13 - coatSway + lean, 31 + bob, 5, 2, crimsonDark)
        c.rect(18 - coatSway + lean, 30 + bob, 4, 2, crimson)

        // Legs
        val legShift = if (mode == "run") (if (frame == 0) 2 else -2) else 0
        c.rect(13 + legShift + lean, 28 + bob, 4, 6, pants)
        c.rect(19 - legShift + lean, 28 + bob, 4, 6, pants)
        // Boots
        c.rect(13 + legShift + lean, 34 + bob, 4, 3, boot)
        c.rect(19 - legShift + lean, 34 + bob, 4, 3, boot)
        c.rect(13 + legShift + lean, 34 + bob, 4, 1, crimson)
        c.rect(19 - legShift + lean, 34 + bob, 4, 1, crimson)

        // Torso & white coat front
        c.rect(13 + lean, 17 + bob, 10, 9, coatWhite)
        c.rect(16 + lean, 17 + bob, 4, 8, tunic) // inner dark tunic
        c.rect(15 + lean, 17 + bob, 1, 8, crimson) // left red trim
        c.rect(20 + lean, 17 + bob, 1, 8, crimson) // right red trim
        c.rect(14 + lean, 23 + bob, 8, 2, hilt) // belt
        c.rect(17 + lean, 23 + bob, 2, 2, crimson) // belt buckle

        // Scarf wrap around neck
        c.rect(12 + lean, 15 + bob, 12, 3, scarf)
        c.rect(13 + lean, 15 + bob, 9, 1, scarfLight)

        // Head / Face
        c.rect(14 + lean, 8 + bob, 8, 7, skin)
        c.rect(14 + lean, 13 + bob, 8, 2, skinShade)
        // Sharp anime eyes
        c.rect(19 + lean, 11 + bob, 2, 2, 0xFF101828.toInt())
        c.set(20 + lean, 11 + bob, eye)
        c.rect(15 + lean, 11 + bob, 2, 1, 0xFF101828.toInt())

        // Spiky silver-gold hair
        c.rect(12 + lean, 5 + bob, 11, 5, hairMid)
        c.rect(13 + lean, 4 + bob, 9, 3, hairLight)
        // Spikes left/up/right
        c.line(12 + lean, 8 + bob, 9 + lean, 6 + bob, hairShade, 2)
        c.line(13 + lean, 5 + bob, 11 + lean, 2 + bob, hairLight, 2)
        c.line(17 + lean, 4 + bob, 16 + lean, 1 + bob, hairLight, 2)
        c.line(21 + lean, 5 + bob, 23 + lean, 3 + bob, hairMid, 2)
        c.line(22 + lean, 8 + bob, 25 + lean, 7 + bob, hairShade, 1)
        // Side bangs
        c.rect(13 + lean, 9 + bob, 2, 4, hairShade)
        c.rect(21 + lean, 9 + bob, 1, 3, hairMid)

        // Sword arm & glowing Stormblade katana
        if (mode == "attack") {
            // Sweeping forward slash stance
            c.rect(22 + lean, 18 + bob, 5, 3, coatWhite)
            c.rect(25 + lean, 17 + bob, 2, 3, hilt)
            c.line(27 + lean, 18 + bob, 34, 8, bladeCyan, 3)
            c.line(27 + lean, 18 + bob, 34, 9, bladeCore, 1)
            // Slash arc shimmer
            c.line(24, 5, 34, 15, bladeCyan, 1)
            c.line(27, 4, 35, 13, bladeCore, 1)
        } else {
            c.rect(21 + lean, 19 + bob, 4, 4, coatWhite)
            c.rect(23 + lean, 21 + bob, 2, 2, skin)
            // Blade held at ready angle
            c.rect(24 + lean, 21 + bob, 2, 2, hilt)
            c.line(26 + lean, 20 + bob, 33, 12 + bob, bladeCyan, 2)
            c.line(26 + lean, 20 + bob, 33, 12 + bob, bladeCore, 1)
        }

        // Front off-hand glove
        c.rect(11 + lean, 19 + bob, 3, 4, coatShade)
        c.rect(11 + lean, 22 + bob, 2, 2, skin)

        return c.withOutline()
    }

    private fun buildImp(frame: Int): ImageBitmap {
        val c = PixelCanvas(24, 26)
        val bob = if (frame == 1) 1 else 0
        val robe = 0xFF2B1C3D.toInt()
        val robeLight = 0xFF493066.toInt()
        val trim = 0xFF9C27B0.toInt()
        val eye = 0xFFFF4081.toInt()
        val blade = 0xFFC8E6FF.toInt()

        c.rect(7, 6 + bob, 10, 7, robeLight)
        c.rect(6, 12 + bob, 12, 9, robe)
        c.rect(8, 12 + bob, 8, 2, trim)
        // Hood eyes
        c.rect(9, 9 + bob, 2, 2, eye)
        c.rect(14, 9 + bob, 2, 2, eye)
        // Feet
        c.rect(7, 20 + (if (frame == 0) 0 else 1), 3, 3, robeLight)
        c.rect(14, 20 + (if (frame == 1) 0 else 1), 3, 3, robeLight)
        // Little dagger
        c.line(18, 15 + bob, 22, 11 + bob, blade, 2)
        return c.withOutline()
    }

    private fun buildRonin(frame: Int): ImageBitmap {
        val c = PixelCanvas(28, 32)
        val bob = if (frame == 1) 1 else 0
        val hat = 0xFF3E4A59.toInt()
        val hatLight = 0xFF607086.toInt()
        val armor = 0xFF262D38.toInt()
        val sash = 0xFFD93B48.toInt()
        val blade = 0xFFDFE9F3.toInt()
        val eye = 0xFFFFB300.toInt()

        // Wide conical bamboo/iron hat
        c.rect(5, 8 + bob, 18, 2, hat)
        c.rect(8, 6 + bob, 12, 2, hatLight)
        c.rect(11, 4 + bob, 6, 2, hatLight)
        // Masked face
        c.rect(10, 10 + bob, 8, 4, 0xFF151922.toInt())
        c.rect(12, 11 + bob, 2, 1, eye)
        c.rect(15, 11 + bob, 2, 1, eye)
        // Torso
        c.rect(9, 14 + bob, 10, 9, armor)
        c.rect(9, 19 + bob, 10, 2, sash)
        // Legs
        val step = if (frame == 1) 1 else -1
        c.rect(10 + step, 23 + bob, 3, 5, armor)
        c.rect(15 - step, 23 + bob, 3, 5, armor)
        // Katana
        c.line(19, 17 + bob, 26, 10 + bob, blade, 2)
        return c.withOutline()
    }

    private fun buildVanguard(frame: Int): ImageBitmap {
        val c = PixelCanvas(34, 38)
        val bob = if (frame == 1) 1 else 0
        val steel = 0xFF455064.toInt()
        val steelLight = 0xFF7B8CA6.toInt()
        val crimson = 0xFFB71C1C.toInt()
        val gold = 0xFFFFB300.toInt()

        // Horned helmet
        c.rect(11, 7 + bob, 12, 8, steel)
        c.rect(12, 6 + bob, 10, 3, steelLight)
        c.line(10, 7 + bob, 6, 2 + bob, gold, 2)
        c.line(23, 7 + bob, 27, 2 + bob, gold, 2)
        // Glowing visor
        c.rect(13, 11 + bob, 8, 2, 0xFFFF6D00.toInt())
        // Heavy pauldrons & chest
        c.rect(6, 15 + bob, 22, 10, steel)
        c.rect(7, 15 + bob, 6, 5, steelLight)
        c.rect(21, 15 + bob, 6, 5, steelLight)
        c.rect(11, 16 + bob, 12, 7, crimson)
        c.rect(14, 18 + bob, 6, 3, gold)
        // Greaves
        c.rect(10, 25 + bob, 5, 8, steel)
        c.rect(19, 25 + bob, 5, 8, steel)
        // Giant cleaver
        c.rect(27, 10 + bob, 4, 18, steelLight)
        c.rect(26, 22 + bob, 6, 2, gold)
        return c.withOutline()
    }

    /**
     * Boss 1: Vô Diện Tướng — Chúa Tể Bóng Đêm
     * Áo choàng đen rộng, cổ áo tím hoàng gia, mặt nạ vàng khắc hoa văn xoắn ốc phát sáng (thiết kế gốc).
     */
    private fun buildBossWraith(frame: Int, enraged: Boolean): ImageBitmap {
        val c = PixelCanvas(44, 52)
        val floatY = if (frame == 1) -1 else 1
        val cloakDark = 0xFF14131D.toInt()
        val cloakMid = 0xFF231E33.toInt()
        val mantle = if (enraged) 0xFFCE3BFF.toInt() else 0xFF7B46B8.toInt()
        val mantleLight = if (enraged) 0xFFF3B3FF.toInt() else 0xFFA670E8.toInt()
        val maskGold = 0xFFFFB72B.toInt()
        val maskShade = 0xFFB87414.toInt()
        val eyeGlow = if (enraged) 0xFFFF2A6D.toInt() else 0xFF0A0D16.toInt()
        val aura = if (enraged) 0xFFE040FB.toInt() else 0xFF9B4DFF.toInt()

        // Hair spikes behind hood
        c.line(18, 6 + floatY, 15, 2 + floatY, cloakMid, 2)
        c.line(22, 5 + floatY, 22, 1 + floatY, cloakDark, 2)
        c.line(26, 6 + floatY, 29, 2 + floatY, cloakMid, 2)

        // Towering tattered robe
        c.rect(11, 18 + floatY, 22, 26, cloakDark)
        c.rect(13, 19 + floatY, 18, 22, cloakMid)
        c.rect(15, 22 + floatY, 14, 18, cloakDark)
        // Wide flaring bottom hem
        c.rect(8, 38 + floatY, 28, 6, cloakDark)
        c.rect(10, 44 + floatY, 4, 3, cloakMid)
        c.rect(17, 44 + floatY, 4, 4, cloakDark)
        c.rect(25, 44 + floatY, 5, 3, cloakMid)
        c.rect(32, 43 + floatY, 3, 3, cloakDark)

        // Royal violet upturned mantle / collar
        c.rect(12, 15 + floatY, 20, 5, mantle)
        c.rect(10, 14 + floatY, 5, 5, mantleLight)
        c.rect(29, 14 + floatY, 5, 5, mantleLight)
        c.rect(15, 19 + floatY, 14, 2, 0xFF3E1E68.toInt())

        // Golden sculpted rune mask (original geometric pattern)
        c.rect(16, 7 + floatY, 12, 10, maskGold)
        c.rect(16, 14 + floatY, 12, 3, maskShade)
        // Geometric carved lines
        c.rect(18, 8 + floatY, 8, 1, maskShade)
        c.rect(21, 7 + floatY, 2, 6, maskShade)
        c.rect(18, 14 + floatY, 8, 1, cloakDark)
        // Mask eyes
        c.rect(18, 10 + floatY, 3, 2, eyeGlow)
        c.rect(23, 10 + floatY, 3, 2, eyeGlow)
        // Forehead rune diamond
        c.rect(21, 8 + floatY, 2, 2, if (enraged) 0xFFFF2A6D.toInt() else 0xFFFFF3B0.toInt())

        // Floating dark-energy staff & orb on right side
        c.line(36, 10 + floatY, 34, 44 + floatY, 0xFF3D2C56.toInt(), 2)
        c.rect(33, 6 + floatY, 6, 6, aura)
        c.rect(34, 7 + floatY, 4, 4, 0xFFF3D1FF.toInt())

        // Raised left arm casting shadow sparks
        c.rect(6, 20 + floatY, 6, 10, cloakMid)
        c.rect(5, 29 + floatY, 4, 4, aura)

        return c.withOutline()
    }

    /**
     * Boss 2: Hỏa Kỳ Lân — Chiến Thần Lôi Hỏa
     */
    private fun buildBossKirin(frame: Int, enraged: Boolean): ImageBitmap {
        val c = PixelCanvas(46, 52)
        val bob = if (frame == 1) 1 else -1
        val armorDark = 0xFF4A1610.toInt()
        val flameOrange = 0xFFFF6D00.toInt()
        val flameGold = 0xFFFFD54F.toInt()
        val crimson = 0xFFD82D3B.toInt()
        val eye = if (enraged) 0xFF00E5FF.toInt() else 0xFFFFFF8D.toInt()

        // Blazing mane / flame crest
        c.rect(12, 4 + bob, 22, 12, flameOrange)
        c.line(14, 5 + bob, 10, 1 + bob, flameGold, 2)
        c.line(22, 4 + bob, 22, 0, flameGold, 3)
        c.line(30, 5 + bob, 36, 1 + bob, flameGold, 2)

        // Armored warlord body
        c.rect(11, 17 + bob, 24, 24, armorDark)
        c.rect(14, 18 + bob, 18, 16, crimson)
        // Blazing shoulder pauldrons
        c.rect(5, 16 + bob, 8, 9, flameOrange)
        c.rect(6, 17 + bob, 5, 4, flameGold)
        c.rect(33, 16 + bob, 8, 9, flameOrange)
        c.rect(35, 17 + bob, 5, 4, flameGold)

        // Chest emblem
        c.rect(19, 21 + bob, 8, 8, flameGold)
        c.rect(21, 23 + bob, 4, 4, flameOrange)

        // Horned mask face
        c.rect(16, 9 + bob, 14, 9, armorDark)
        c.rect(18, 12 + bob, 3, 2, eye)
        c.rect(25, 12 + bob, 3, 2, eye)
        c.line(15, 9 + bob, 11, 3 + bob, flameGold, 2)
        c.line(31, 9 + bob, 35, 3 + bob, flameGold, 2)

        // Legs
        c.rect(13, 41 + bob, 7, 8, armorDark)
        c.rect(26, 41 + bob, 7, 8, armorDark)
        c.rect(13, 44 + bob, 7, 2, flameGold)
        c.rect(26, 44 + bob, 7, 2, flameGold)

        // Flame halberd
        c.line(40, 4 + bob, 39, 46 + bob, 0xFF6D291C.toInt(), 2)
        c.rect(37, 2 + bob, 6, 11, flameOrange)
        c.rect(39, 3 + bob, 3, 9, flameGold)

        return c.withOutline()
    }

    /**
     * Boss 3: Bạch Diện Đế — Phán Quan Tinh Tú
     */
    private fun buildBossAstral(frame: Int, enraged: Boolean): ImageBitmap {
        val c = PixelCanvas(46, 54)
        val floatY = if (frame == 1) -2 else 0
        val robeWhite = 0xFFEAF2FF.toInt()
        val robeShade = 0xFF9EB4D8.toInt()
        val crimson = 0xFFE53955.toInt()
        val astralCyan = if (enraged) 0xFFFFB300.toInt() else 0xFF00E5FF.toInt()
        val coreWhite = 0xFFFFFFFF.toInt()

        // Floating crystalline halo behind head
        c.line(10, 8 + floatY, 36, 8 + floatY, astralCyan, 1)
        c.line(14, 3 + floatY, 32, 3 + floatY, astralCyan, 1)
        c.rect(22, 1 + floatY, 2, 3, coreWhite)

        // Royal long white coat with crimson inner lining
        c.rect(12, 16 + floatY, 22, 29, robeWhite)
        c.rect(14, 17 + floatY, 18, 26, robeShade)
        c.rect(16, 17 + floatY, 14, 24, robeWhite)
        // Center crimson sash & rune pattern
        c.rect(20, 17 + floatY, 6, 26, 0xFF141C2E.toInt())
        c.rect(22, 19 + floatY, 2, 20, astralCyan)
        c.rect(12, 16 + floatY, 3, 28, crimson)
        c.rect(31, 16 + floatY, 3, 28, crimson)

        // Tall crystal shoulder wings
        c.line(12, 18 + floatY, 4, 11 + floatY, astralCyan, 3)
        c.line(34, 18 + floatY, 42, 11 + floatY, astralCyan, 3)

        // White porcelain mask with glowing cyan cross-eyes
        c.rect(17, 7 + floatY, 12, 10, robeWhite)
        c.rect(19, 10 + floatY, 3, 2, astralCyan)
        c.rect(24, 10 + floatY, 3, 2, astralCyan)
        c.rect(22, 8 + floatY, 2, 2, crimson)

        // Astral floating greatsword
        c.line(41, 6 + floatY, 41, 38 + floatY, astralCyan, 3)
        c.line(41, 6 + floatY, 41, 34 + floatY, coreWhite, 1)
        c.rect(38, 30 + floatY, 7, 2, 0xFFFFB300.toInt())

        return c.withOutline()
    }
}
