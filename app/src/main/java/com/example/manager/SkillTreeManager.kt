package com.example.manager

import com.example.data.GameCatalog
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.data.SkillNodeData
import com.example.data.SkillType

/**
 * Quản lý cây kỹ năng 3 nhánh (Tấn Công / Phòng Thủ / Hỗ Trợ):
 * kiểm tra node điều kiện, mở khóa, nâng cấp, gắn kỹ năng chủ động và cộng chỉ số bị động.
 */
object SkillTreeManager {

    fun isUnlocked(progress: PlayerProgress, node: SkillNodeData): Boolean {
        return (progress.skillLevels[node.id] ?: 0) > 0
    }

    fun canUpgrade(progress: PlayerProgress, node: SkillNodeData): Boolean {
        if (progress.skillPoints <= 0) return false
        val currentLvl = progress.skillLevels[node.id] ?: 0
        if (currentLvl >= node.maxLevel) return false
        val prereq = node.prerequisiteId ?: return true
        return (progress.skillLevels[prereq] ?: 0) > 0
    }

    fun upgradeSkill(progress: PlayerProgress, nodeId: String): PlayerProgress {
        val node = GameCatalog.getSkillById(nodeId) ?: return progress
        if (!canUpgrade(progress, node)) return progress
        val currentLvl = progress.skillLevels[nodeId] ?: 0
        val newLevels = progress.skillLevels.toMutableMap().apply {
            put(nodeId, currentLvl + 1)
        }
        val newEquipped = progress.equippedSkills.toMutableMap()
        if (node.type == SkillType.ACTIVE && node.activeSlotIndex != null && currentLvl == 0) {
            newEquipped[node.activeSlotIndex] = node.id
        }
        return progress.copy(
            skillPoints = progress.skillPoints - 1,
            skillLevels = newLevels,
            equippedSkills = newEquipped
        )
    }

    fun equipActiveSkill(progress: PlayerProgress, nodeId: String): PlayerProgress {
        val node = GameCatalog.getSkillById(nodeId) ?: return progress
        if (node.type != SkillType.ACTIVE || node.activeSlotIndex == null) return progress
        if (!isUnlocked(progress, node)) return progress
        val newEquipped = progress.equippedSkills.toMutableMap().apply {
            put(node.activeSlotIndex, node.id)
        }
        return progress.copy(equippedSkills = newEquipped)
    }

    fun getSkillPower(progress: PlayerProgress, skillId: String): Float {
        val node = GameCatalog.getSkillById(skillId) ?: return 1f
        val level = (progress.skillLevels[skillId] ?: 1).coerceAtLeast(1)
        return node.basePower + (level - 1) * node.powerPerLevel
    }

    fun computeTotalStats(progress: PlayerProgress): PlayerStats {
        val lvlBonus = (progress.level - 1)
        var maxHp = 520f + lvlBonus * 55f
        var maxEnergy = 100f + lvlBonus * 6f
        var energyRegen = 11f
        var atk = 28f + lvlBonus * 6f
        var def = 8f + lvlBonus * 2f
        var crit = 0.08f
        var moveSpeed = 248f
        var cdr = 0f
        var lifeSteal = 0f

        // Cộng chỉ số từ trang bị Blacksmith
        val eqBonus = EquipmentSystem.computeEquipmentBonuses(progress)
        atk += eqBonus.atk
        def += eqBonus.def
        maxHp += eqBonus.hp
        crit += eqBonus.crit
        moveSpeed += eqBonus.speed

        // Cộng chỉ số bị động từ Skill Tree
        var atkPctBonus = 0f
        progress.skillLevels.forEach { (id, level) ->
            if (level <= 0) return@forEach
            val node = GameCatalog.getSkillById(id) ?: return@forEach
            val power = node.basePower + (level - 1) * node.powerPerLevel
            when (id) {
                "off_sharp_edge" -> atkPctBonus += power
                "off_crit_instinct" -> crit += power
                "def_iron_body" -> maxHp += power
                "def_stone_skin" -> def += power
                "def_blood_oath" -> lifeSteal += power
                "sup_swift_wind" -> moveSpeed += power
                "sup_flow_qi" -> {
                    maxEnergy += power
                    energyRegen += level * 2.2f
                }
                "sup_cooldown_master" -> cdr += power
            }
        }
        atk *= (1f + atkPctBonus)

        return PlayerStats(
            maxHp = maxHp,
            maxEnergy = maxEnergy,
            energyRegen = energyRegen,
            attack = atk,
            defense = def,
            critChance = crit.coerceIn(0f, 0.75f),
            moveSpeed = moveSpeed.coerceIn(200f, 380f),
            cooldownReduction = cdr.coerceIn(0f, 0.45f),
            lifeSteal = lifeSteal.coerceIn(0f, 0.30f)
        )
    }
}
