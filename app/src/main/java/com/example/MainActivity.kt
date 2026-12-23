package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.BlacksmithScreen
import com.example.ui.screens.SkillTreeScreen
import com.example.ui.screens.StageSelectScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.VoidNight
import com.example.ui.theme.YourAdventureTheme
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YourAdventureTheme {
                val vm: GameViewModel = viewModel()
                val screen by vm.screen.collectAsStateWithLifecycle()
                val progress by vm.progress.collectAsStateWithLifecycle()
                val stats by vm.stats.collectAsStateWithLifecycle()
                val snapshot by vm.renderSnapshot.collectAsStateWithLifecycle()
                val isPaused by vm.isPaused.collectAsStateWithLifecycle()
                val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(toastMessage) {
                    toastMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        vm.clearToast()
                    }
                }

                Scaffold(
                    containerColor = VoidNight,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { _ ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (screen) {
                            GameScreen.TITLE -> TitleScreen(
                                progress = progress,
                                stats = stats,
                                onPlayClick = { vm.enterOpenWorld() },
                                onStagesClick = { vm.navigateTo(GameScreen.STAGE_SELECT) },
                                onSkillTreeClick = { vm.navigateTo(GameScreen.SKILL_TREE) },
                                onBlacksmithClick = { vm.navigateTo(GameScreen.BLACKSMITH) }
                            )
                            GameScreen.STAGE_SELECT -> StageSelectScreen(
                                progress = progress,
                                onBack = { vm.navigateTo(GameScreen.TITLE) },
                                onTeleportSavePoint = { spId -> vm.enterOpenWorld(spId) }
                            )
                            GameScreen.SKILL_TREE -> SkillTreeScreen(
                                progress = progress,
                                onBack = { vm.returnFromSubmenu() },
                                onUpgrade = { vm.upgradeSkill(it) },
                                onEquip = { vm.equipActiveSkill(it) },
                                onSelectPrimaryElement = { vm.setPrimaryElement(it) },
                                onSelectSlotElement = { slot, elem -> vm.setSlotElement(slot, elem) }
                            )
                            GameScreen.BLACKSMITH -> BlacksmithScreen(
                                progress = progress,
                                onBack = { vm.returnFromSubmenu() },
                                onCraft = { vm.craftItem(it) },
                                onEnhance = { vm.enhanceItem(it) },
                                onEquip = { vm.equipItem(it) }
                            )
                            GameScreen.BATTLE -> BattleScreen(
                                viewModel = vm,
                                snapshot = snapshot,
                                progress = progress,
                                isPaused = isPaused,
                                onExitToHome = { vm.navigateTo(GameScreen.TITLE) },
                                onOpenWorldMap = { vm.navigateTo(GameScreen.STAGE_SELECT) },
                                onOpenSubmenu = { target -> vm.openSubmenuFromBattle(target) }
                            )
                        }
                    }
                }
            }
        }
    }
}
