package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "player_save")
data class PlayerSaveEntity(
    @PrimaryKey val id: Int = 1,
    val level: Int,
    val xp: Int,
    val skillPoints: Int,
    val gold: Int,
    val materialsJson: String,
    val skillLevelsJson: String,
    val equippedSkillsJson: String,
    val ownedEquipmentJson: String,
    val equippedWeaponId: String,
    val equippedArmorId: String,
    val equippedRelicId: String?,
    val clearedStagesCsv: String,
    val bestTimesJson: String,
    val lastSavePointId: String = "sp_start",
    val unlockedSavePointsCsv: String = "sp_start",
    val defeatedTriggersCsv: String = "",
    val primaryElement: String = ElementType.KIM.name,
    val slotElementsJson: String = "0:KIM;1:MOC;2:HOA;3:THUY"
)

@Dao
interface PlayerSaveDao {
    @Query("SELECT * FROM player_save WHERE id = 1 LIMIT 1")
    fun observeSave(): Flow<PlayerSaveEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(save: PlayerSaveEntity)
}

@Database(entities = [PlayerSaveEntity::class], version = 3, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun playerSaveDao(): PlayerSaveDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "your_adventure_save.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class GameRepository(private val dao: PlayerSaveDao) {

    val playerProgress: Flow<PlayerProgress> = dao.observeSave().map { entity ->
        entity?.toDomain() ?: PlayerProgress()
    }

    suspend fun saveProgress(progress: PlayerProgress) {
        dao.upsertSave(progress.toEntity())
    }

    private fun PlayerProgress.toEntity(): PlayerSaveEntity {
        val matStr = materials.entries.joinToString(";") { "${it.key.name}:${it.value}" }
        val skillStr = skillLevels.entries.joinToString(";") { "${it.key}:${it.value}" }
        val eqSkillStr = equippedSkills.entries.joinToString(";") { "${it.key}:${it.value}" }
        val ownedStr = ownedEquipment.joinToString(";") { "${it.templateId}:${it.enhanceLevel}" }
        val clearedStr = clearedStages.joinToString(",")
        val timesStr = bestTimesSec.entries.joinToString(";") { "${it.key}:${it.value}" }
        val slotElemStr = slotElements.entries.joinToString(";") { "${it.key}:${it.value.name}" }
        return PlayerSaveEntity(
            id = 1,
            level = level,
            xp = xp,
            skillPoints = skillPoints,
            gold = gold,
            materialsJson = matStr,
            skillLevelsJson = skillStr,
            equippedSkillsJson = eqSkillStr,
            ownedEquipmentJson = ownedStr,
            equippedWeaponId = equippedWeaponId,
            equippedArmorId = equippedArmorId,
            equippedRelicId = equippedRelicId,
            clearedStagesCsv = clearedStr,
            bestTimesJson = timesStr,
            lastSavePointId = lastSavePointId,
            unlockedSavePointsCsv = unlockedSavePoints.joinToString(","),
            defeatedTriggersCsv = defeatedTriggers.joinToString(","),
            primaryElement = primaryElement.name,
            slotElementsJson = slotElemStr
        )
    }

    private fun PlayerSaveEntity.toDomain(): PlayerProgress {
        val materials = mutableMapOf<MaterialType, Int>()
        materialsJson.split(";").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) runCatching { materials[MaterialType.valueOf(parts[0])] = parts[1].toInt() }
        }
        val skillLevels = mutableMapOf<String, Int>()
        skillLevelsJson.split(";").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) parts[1].toIntOrNull()?.let { skillLevels[parts[0]] = it }
        }
        val equippedSkills = mutableMapOf<Int, String>()
        equippedSkillsJson.split(";").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) parts[0].toIntOrNull()?.let { equippedSkills[it] = parts[1] }
        }
        val ownedEquipment = ownedEquipmentJson.split(";").mapNotNull { token ->
            val parts = token.split(":")
            if (parts.size == 2) parts[1].toIntOrNull()?.let { OwnedEquipment(parts[0], it) } else null
        }
        val cleared = clearedStagesCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        val bestTimes = mutableMapOf<Int, Int>()
        bestTimesJson.split(";").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val k = parts[0].toIntOrNull(); val v = parts[1].toIntOrNull()
                if (k != null && v != null) bestTimes[k] = v
            }
        }
        val unlockedSps = unlockedSavePointsCsv.split(",").filter { it.isNotBlank() }.toSet().ifEmpty { setOf("sp_start") }
        val defeatedTrigs = defeatedTriggersCsv.split(",").filter { it.isNotBlank() }.toSet()
        val pElem = runCatching { ElementType.valueOf(primaryElement) }.getOrDefault(ElementType.KIM)
        val sElems = mutableMapOf<Int, ElementType>()
        slotElementsJson.split(";").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val slot = parts[0].toIntOrNull()
                if (slot != null) runCatching { sElems[slot] = ElementType.valueOf(parts[1]) }
            }
        }
        return PlayerProgress(
            level = level,
            xp = xp,
            skillPoints = skillPoints,
            gold = gold,
            materials = materials.ifEmpty { PlayerProgress().materials },
            skillLevels = skillLevels.ifEmpty { PlayerProgress().skillLevels },
            equippedSkills = equippedSkills.ifEmpty { PlayerProgress().equippedSkills },
            ownedEquipment = ownedEquipment.ifEmpty { PlayerProgress().ownedEquipment },
            equippedWeaponId = equippedWeaponId,
            equippedArmorId = equippedArmorId,
            equippedRelicId = equippedRelicId,
            clearedStages = cleared,
            bestTimesSec = bestTimes,
            lastSavePointId = lastSavePointId.ifBlank { "sp_start" },
            unlockedSavePoints = unlockedSps,
            defeatedTriggers = defeatedTrigs,
            primaryElement = pElem,
            slotElements = sElems.ifEmpty { PlayerProgress().slotElements }
        )
    }
}
