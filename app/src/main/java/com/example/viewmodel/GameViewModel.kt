package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameCatalog
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.data.PlayerProgress
import com.example.data.PlayerStats
import com.example.data.SavePointDef
import com.example.engine.GameEngine
import com.example.engine.KillRewardEvent
import com.example.engine.Vec2
import com.example.engine.WorldRenderSnapshot
import com.example.manager.EquipmentSystem
import com.example.manager.SkillTreeManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class GameScreen {
    TITLE,
    STAGE_SELECT,
    SKILL_TREE,
    BLACKSMITH,
    BATTLE
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(GameDatabase.getInstance(application).playerSaveDao())
    val engine = GameEngine()

    private val _screen = MutableStateFlow(GameScreen.TITLE)
    val screen: StateFlow<GameScreen> = _screen.asStateFlow()

    private val _progress = MutableStateFlow(PlayerProgress())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _stats = MutableStateFlow(SkillTreeManager.computeTotalStats(PlayerProgress()))
    val stats: StateFlow<PlayerStats> = _stats.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _renderSnapshot = MutableStateFlow(engine.snapshot())
    val renderSnapshot: StateFlow<WorldRenderSnapshot> = _renderSnapshot.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Remember whether Skill Tree / Blacksmith was opened from inside the open world
    private var returnScreenAfterSubmenu: GameScreen = GameScreen.TITLE
    private var worldStarted: Boolean = false

    init {
        viewModelScope.launch {
            val saved = repository.playerProgress.first()
            applyProgress(saved, persist = false)
        }
        engine.onKillReward = { event -> handleKillReward(event) }
        engine.onSavePointActivated = { sp, isNew -> handleSavePoint(sp, isNew) }
    }

    private fun applyProgress(newProgress: PlayerProgress, persist: Boolean = true) {
        _progress.value = newProgress
        _stats.value = SkillTreeManager.computeTotalStats(newProgress)
        if (worldStarted) {
            engine.syncProgress(newProgress)
        }
        if (persist) {
            viewModelScope.launch {
                repository.saveProgress(newProgress)
            }
        }
    }

    fun navigateTo(target: GameScreen) {
        if (target == GameScreen.TITLE || target == GameScreen.STAGE_SELECT) {
            returnScreenAfterSubmenu = GameScreen.TITLE
        }
        _isPaused.value = false
        _screen.value = target
    }

    fun openSubmenuFromBattle(target: GameScreen) {
        returnScreenAfterSubmenu = GameScreen.BATTLE
        _isPaused.value = true
        _screen.value = target
    }

    fun returnFromSubmenu() {
        _isPaused.value = false
        _screen.value = returnScreenAfterSubmenu
        if (returnScreenAfterSubmenu == GameScreen.BATTLE) {
            _renderSnapshot.value = engine.snapshot()
        }
    }

    fun enterOpenWorld(spawnSavePointId: String? = null) {
        val spId = spawnSavePointId ?: _progress.value.lastSavePointId
        worldStarted = true
        _isPaused.value = false
        engine.enterOpenWorld(_progress.value, spId)
        _renderSnapshot.value = engine.snapshot()
        _screen.value = GameScreen.BATTLE
    }

    fun respawnAtSavePoint() {
        _isPaused.value = false
        engine.respawnAtSavePoint()
        _renderSnapshot.value = engine.snapshot()
    }

    fun saveAtNearbyCheckpoint() {
        val sp = engine.saveAtNearbyCheckpoint()
        if (sp == null) {
            showToast("Hãy đứng gần Trụ Lưu Trữ (ngọn lửa xanh).")
        } else {
            _renderSnapshot.value = engine.snapshot()
        }
    }

    fun togglePause() {
        _isPaused.value = !_isPaused.value
    }

    fun setPaused(paused: Boolean) {
        _isPaused.value = paused
    }

    fun stepGame(dt: Float) {
        if (_screen.value != GameScreen.BATTLE || _isPaused.value) return
        _renderSnapshot.value = engine.step(dt)
    }

    fun setMoveInput(vec: Vec2) {
        engine.moveInput = vec
    }

    fun setManualAim(vec: Vec2?) {
        engine.manualAimInput = vec
    }

    fun onBasicAttack() = engine.triggerBasicAttack()
    fun onBasicAttackPress() = engine.beginBasicAttackHold()
    fun onBasicAttackRelease() = engine.releaseBasicAttack()
    fun onDash() = engine.triggerDash()
    fun onCastSkill(slot: Int) = engine.triggerSkill(slot)
    fun onReleaseSkill(slot: Int) = engine.releaseSkill(slot)
    fun onZoomIn() {
        engine.zoomIn()
        _renderSnapshot.value = engine.snapshot()
    }
    fun onZoomOut() {
        engine.zoomOut()
        _renderSnapshot.value = engine.snapshot()
    }

    fun upgradeSkill(nodeId: String) {
        val current = _progress.value
        val updated = SkillTreeManager.upgradeSkill(current, nodeId)
        if (updated != current) {
            applyProgress(updated)
            val nodeName = GameCatalog.getSkillById(nodeId)?.name ?: "Kỹ năng"
            showToast("Đã học/nâng cấp $nodeName!")
        }
    }

    fun equipActiveSkill(nodeId: String, targetSlot: Int) {
        val current = _progress.value
        val updated = SkillTreeManager.equipActiveSkill(current, nodeId, targetSlot)
        if (updated != current) {
            applyProgress(updated)
            val nodeName = GameCatalog.getSkillById(nodeId)?.name ?: "Kỹ năng"
            showToast("Đã gắn $nodeName vào Ô ${targetSlot + 1}!")
        }
    }

    fun unequipSlot(targetSlot: Int) {
        val current = _progress.value
        val updated = SkillTreeManager.unequipSlot(current, targetSlot)
        if (updated != current) {
            applyProgress(updated)
            showToast("Đã tháo kỹ năng khỏi Ô ${targetSlot + 1}.")
        }
    }

    fun resetSkills() {
        val current = _progress.value
        val spent = current.skillLevels.values.sum()
        val updated = SkillTreeManager.resetSkills(current)
        if (updated != current) {
            applyProgress(updated)
            showToast("Đã hoàn lại $spent điểm kỹ năng!")
        } else {
            showToast("Chưa có điểm kỹ năng nào để reset.")
        }
    }

    fun craftItem(templateId: String) {
        val current = _progress.value
        val updated = EquipmentSystem.craftEquipment(current, templateId)
        if (updated != current) {
            applyProgress(updated)
            val name = GameCatalog.getEquipmentById(templateId)?.name ?: "Trang bị"
            showToast("Rèn thành công $name!")
        } else {
            showToast("Không đủ vàng hoặc nguyên liệu.")
        }
    }

    fun enhanceItem(templateId: String) {
        val current = _progress.value
        val updated = EquipmentSystem.enhanceEquipment(current, templateId)
        if (updated != current) {
            applyProgress(updated)
            val newLvl = EquipmentSystem.getOwned(updated, templateId)?.enhanceLevel ?: 0
            showToast("Cường hóa thành công +$newLvl!")
        } else {
            showToast("Cần thêm vàng hoặc Mảnh Sắt Đen.")
        }
    }

    fun equipItem(templateId: String) {
        val current = _progress.value
        val updated = EquipmentSystem.equipEquipment(current, templateId)
        if (updated != current) {
            applyProgress(updated)
            val name = GameCatalog.getEquipmentById(templateId)?.name ?: "Trang bị"
            showToast("Đã mang $name!")
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun handleKillReward(event: KillRewardEvent) {
        val cur = _progress.value
        var lvl = cur.level
        var remXp = cur.xp + event.xpGained
        var gainedSp = 0
        while (remXp >= (80 + (lvl - 1) * 65)) {
            remXp -= (80 + (lvl - 1) * 65)
            lvl++
            gainedSp += 2
        }
        val newMats = cur.materials.toMutableMap()
        event.materials.forEach { (mat, qty) ->
            newMats[mat] = (newMats[mat] ?: 0) + qty
        }
        val newDefeated = if (event.triggerIdCompleted != null) {
            cur.defeatedTriggers + event.triggerIdCompleted
        } else cur.defeatedTriggers

        applyProgress(
            cur.copy(
                level = lvl,
                xp = remXp,
                skillPoints = cur.skillPoints + gainedSp,
                gold = cur.gold + event.goldGained,
                materials = newMats,
                defeatedTriggers = newDefeated
            )
        )
    }

    private fun handleSavePoint(sp: SavePointDef, isNew: Boolean) {
        val cur = _progress.value
        applyProgress(
            cur.copy(
                lastSavePointId = sp.id,
                unlockedSavePoints = cur.unlockedSavePoints + sp.id
            )
        )
        showToast(if (isNew) "Đã mở khóa điểm lưu: ${sp.name}!" else "Đã lưu tiến trình tại ${sp.name}!")
    }
}
