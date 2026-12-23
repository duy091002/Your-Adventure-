package com.example.manager

import com.example.data.EquipmentSlot
import com.example.data.EquipmentTemplate
import com.example.data.GameCatalog
import com.example.data.MaterialType
import com.example.data.OwnedEquipment
import com.example.data.PlayerProgress

data class EquipmentBonus(
    val atk: Float = 0f,
    val def: Float = 0f,
    val hp: Float = 0f,
    val crit: Float = 0f,
    val speed: Float = 0f
)

/**
 * Hệ thống Rèn & Cường Hóa (Blacksmith):
 * thu thập nguyên liệu -> rèn vũ khí/giáp/bùa -> cường hóa (+1 đến +10) -> trang bị.
 */
object EquipmentSystem {

    const val MAX_ENHANCE_LEVEL = 10

    fun isOwned(progress: PlayerProgress, templateId: String): Boolean {
        return progress.ownedEquipment.any { it.templateId == templateId }
    }

    fun getOwned(progress: PlayerProgress, templateId: String): OwnedEquipment? {
        return progress.ownedEquipment.find { it.templateId == templateId }
    }

    fun canCraft(progress: PlayerProgress, template: EquipmentTemplate): Boolean {
        if (isOwned(progress, template.id)) return false
        if (progress.gold < template.goldCost) return false
        return template.recipe.all { (mat, qty) ->
            (progress.materials[mat] ?: 0) >= qty
        }
    }

    fun enhanceCostGold(owned: OwnedEquipment): Int {
        val template = GameCatalog.getEquipmentById(owned.templateId) ?: return 100
        return ((65 + owned.enhanceLevel * 55) * template.rarity.multiplier).toInt()
    }

    fun enhanceCostIron(owned: OwnedEquipment): Int {
        return 2 + owned.enhanceLevel
    }

    fun canEnhance(progress: PlayerProgress, templateId: String): Boolean {
        val owned = getOwned(progress, templateId) ?: return false
        if (owned.enhanceLevel >= MAX_ENHANCE_LEVEL) return false
        val goldNeed = enhanceCostGold(owned)
        val ironNeed = enhanceCostIron(owned)
        return progress.gold >= goldNeed && (progress.materials[MaterialType.IRON_SHARD] ?: 0) >= ironNeed
    }

    fun craftEquipment(progress: PlayerProgress, templateId: String): PlayerProgress {
        val template = GameCatalog.getEquipmentById(templateId) ?: return progress
        if (!canCraft(progress, template)) return progress
        val newMats = progress.materials.toMutableMap()
        template.recipe.forEach { (mat, qty) ->
            newMats[mat] = ((newMats[mat] ?: 0) - qty).coerceAtLeast(0)
        }
        val newOwned = progress.ownedEquipment + OwnedEquipment(template.id, 0)
        return equipEquipment(
            progress.copy(
                gold = progress.gold - template.goldCost,
                materials = newMats,
                ownedEquipment = newOwned
            ),
            template.id
        )
    }

    fun enhanceEquipment(progress: PlayerProgress, templateId: String): PlayerProgress {
        val owned = getOwned(progress, templateId) ?: return progress
        if (!canEnhance(progress, templateId)) return progress
        val goldNeed = enhanceCostGold(owned)
        val ironNeed = enhanceCostIron(owned)
        val newMats = progress.materials.toMutableMap().apply {
            put(MaterialType.IRON_SHARD, ((get(MaterialType.IRON_SHARD) ?: 0) - ironNeed).coerceAtLeast(0))
        }
        val updatedList = progress.ownedEquipment.map {
            if (it.templateId == templateId) it.copy(enhanceLevel = it.enhanceLevel + 1) else it
        }
        return progress.copy(
            gold = progress.gold - goldNeed,
            materials = newMats,
            ownedEquipment = updatedList
        )
    }

    fun equipEquipment(progress: PlayerProgress, templateId: String): PlayerProgress {
        if (!isOwned(progress, templateId)) return progress
        val template = GameCatalog.getEquipmentById(templateId) ?: return progress
        return when (template.slot) {
            EquipmentSlot.WEAPON -> progress.copy(equippedWeaponId = templateId)
            EquipmentSlot.ARMOR -> progress.copy(equippedArmorId = templateId)
            EquipmentSlot.RELIC -> progress.copy(equippedRelicId = templateId)
        }
    }

    fun computeItemBonus(template: EquipmentTemplate, enhanceLevel: Int): EquipmentBonus {
        val mult = 1f + enhanceLevel * 0.14f
        return EquipmentBonus(
            atk = template.baseAtk * mult,
            def = template.baseDef * mult,
            hp = template.baseHp * mult,
            crit = template.baseCrit * (1f + enhanceLevel * 0.04f),
            speed = template.baseSpeed
        )
    }

    fun computeEquipmentBonuses(progress: PlayerProgress): EquipmentBonus {
        val equippedIds = listOfNotNull(
            progress.equippedWeaponId,
            progress.equippedArmorId,
            progress.equippedRelicId
        )
        var atk = 0f
        var def = 0f
        var hp = 0f
        var crit = 0f
        var speed = 0f
        equippedIds.forEach { id ->
            val template = GameCatalog.getEquipmentById(id) ?: return@forEach
            val owned = getOwned(progress, id) ?: return@forEach
            val b = computeItemBonus(template, owned.enhanceLevel)
            atk += b.atk
            def += b.def
            hp += b.hp
            crit += b.crit
            speed += b.speed
        }
        return EquipmentBonus(atk, def, hp, crit, speed)
    }
}
