package com.example.afinal

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.afinal.data.SharedPrefsRunRecordRepository
import com.example.afinal.data.SharedPrefsRunSaveRepository
import com.example.afinal.domain.card.CardVfxStyle
import com.example.afinal.ui.audio.BgmTrack
import com.example.afinal.ui.audio.SfxType
import com.example.afinal.ui.audio.SoundManager
import com.example.afinal.ui.components.PauseMenuOverlay
import com.example.afinal.ui.screens.BattleScreen
import com.example.afinal.ui.screens.BossRewardScreen
import com.example.afinal.ui.screens.CharacterSelectScreen
import com.example.afinal.ui.screens.CompendiumScreen
import com.example.afinal.ui.screens.EventScreen
import com.example.afinal.ui.screens.HistoryScreen
import com.example.afinal.ui.screens.MapScreen
import com.example.afinal.ui.screens.RestScreen
import com.example.afinal.ui.screens.ResultScreen
import com.example.afinal.ui.screens.RewardScreen
import com.example.afinal.ui.screens.ShopScreen
import com.example.afinal.ui.screens.TitleScreen
import com.example.afinal.ui.theme.MiniSpireTheme
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.viewmodel.AppScreen
import com.example.afinal.ui.viewmodel.GameViewModel

/**
 * Mini Spire의 메인 진입점 액티비티.
 * - [GameViewModel]의 [StateFlow] 상태를 구독하여 12개 화면([AppScreen])을 선언적으로 라우팅합니다.
 * - 현재 화면 및 보스전 여부에 따라 [SoundManager]의 BGM(타이틀/일반전투/보스전)과 전투 SFX를 자동 전환합니다.
 * - 하드웨어 뒤로가기([BackHandler])로 일시정지 메뉴를 제어하며, 백그라운드 전환([onPause]) 시 진행 중인 런을 자동 저장합니다.
 */
class MainActivity : ComponentActivity() {
    private lateinit var soundManager: SoundManager
    private var activeViewModel: GameViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundManager = SoundManager(applicationContext)
        val repository = SharedPrefsRunRecordRepository(applicationContext)
        val saveRepository = SharedPrefsRunSaveRepository(applicationContext)

        setContent {
            MiniSpireTheme {
                val viewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(repository, saveRepository)
                )
                activeViewModel = viewModel
                val uiState by viewModel.uiState.collectAsState()
                var isBgmMuted by remember { mutableStateOf(soundManager.isBgmMuted) }
                var isSfxMuted by remember { mutableStateOf(soundManager.isSfxMuted) }
                var bgmVolume by remember { mutableStateOf(soundManager.bgmVolume) }
                var sfxVolume by remember { mutableStateOf(soundManager.sfxVolume) }

                // Dynamic BGM switcher based on current screen & boss status
                val targetTrack = when {
                    uiState.screen == AppScreen.BATTLE && uiState.battle?.isBossBattle == true -> BgmTrack.BOSS
                    uiState.screen == AppScreen.BATTLE -> BgmTrack.BATTLE
                    else -> BgmTrack.TITLE_MAP
                }
                LaunchedEffect(targetTrack) {
                    Log.d("MiniSpireCoroutine", "[BgmSwitch] START track=$targetTrack")
                    soundManager.playBgm(targetTrack)
                }

                // Combat SFX synced to CombatEffectEvent
                val latestEventId = uiState.battle?.latestEffect?.eventId
                LaunchedEffect(latestEventId) {
                    val eff = uiState.battle?.latestEffect ?: return@LaunchedEffect
                    val sfx = when (eff.vfxStyle) {
                        CardVfxStyle.HEAL, CardVfxStyle.PANACEA_CLEANSE -> SfxType.HEAL
                        CardVfxStyle.SHIELD, CardVfxStyle.IRON_FORTRESS, CardVfxStyle.FROST_ARMOR,
                        CardVfxStyle.FLAME_BARRIER, CardVfxStyle.BARRICADE_WALL, CardVfxStyle.BUFFER_SHIELD -> SfxType.BLOCK
                        CardVfxStyle.HEAVY_SMASH, CardVfxStyle.SHIELD_BASH, CardVfxStyle.METEOR,
                        CardVfxStyle.BOMB_EXPLODE, CardVfxStyle.BLUDGEON_CRUSH, CardVfxStyle.FIEND_FIRE,
                        CardVfxStyle.BOSS_GUARDIAN_SLAM, CardVfxStyle.BOSS_HEART_PULSE -> SfxType.HEAVY
                        CardVfxStyle.LIGHTNING, CardVfxStyle.ELECTRODYNAMICS -> SfxType.LIGHTNING
                        CardVfxStyle.HYPERBEAM, CardVfxStyle.MIND_BLAST -> SfxType.LASER
                        CardVfxStyle.ARCANE_BOLT, CardVfxStyle.ARCANE_NOVA, CardVfxStyle.BLIZZARD_STORM,
                        CardVfxStyle.ACROBATICS_DASH, CardVfxStyle.BLADE_DANCE -> SfxType.MAGIC
                        CardVfxStyle.BUFF, CardVfxStyle.DEMON_AURA, CardVfxStyle.APOTHEOSIS,
                        CardVfxStyle.ECHO_FORM, CardVfxStyle.BULLET_TIME, CardVfxStyle.WRAITH_FORM -> SfxType.BUFF
                        CardVfxStyle.DEBUFF, CardVfxStyle.SMOKE_BOMB, CardVfxStyle.INTIMIDATE_WAVE,
                        CardVfxStyle.POISON_NOVA, CardVfxStyle.DARK_SHACKLES, CardVfxStyle.CURSE_TRIGGER,
                        CardVfxStyle.CATALYST_BURST, CardVfxStyle.CORRUPTION_BURST,
                        CardVfxStyle.BOSS_SOUL_FLAME, CardVfxStyle.BOSS_TIME_WARP -> SfxType.DEBUFF
                        CardVfxStyle.HAND_OF_GREED -> SfxType.COIN
                        else -> SfxType.ATTACK
                    }
                    soundManager.playSfx(sfx)
                }

                // Victory / Defeat fanfare SFX
                LaunchedEffect(uiState.screen) {
                    if (uiState.screen == AppScreen.RESULT) {
                        val won = uiState.lastResultRecord?.isVictory == true
                        soundManager.playSfx(if (won) SfxType.VICTORY else SfxType.DEFEAT)
                    } else if (uiState.screen == AppScreen.REWARD) {
                        soundManager.playSfx(SfxType.COIN)
                    }
                }

                val toggleBgm = {
                    isBgmMuted = soundManager.toggleBgmMute()
                    bgmVolume = soundManager.bgmVolume
                }
                val toggleSfx = {
                    isSfxMuted = soundManager.toggleSfxMute()
                    sfxVolume = soundManager.sfxVolume
                }
                val changeBgmVolume: (Float) -> Unit = { v ->
                    bgmVolume = soundManager.setBgmVolume(v)
                    isBgmMuted = soundManager.isBgmMuted
                }
                val changeSfxVolume: (Float) -> Unit = { v ->
                    sfxVolume = soundManager.setSfxVolume(v)
                    isSfxMuted = soundManager.isSfxMuted
                }
                val previewSfx = {
                    soundManager.playSfx(SfxType.CLICK)
                }

                // Hardware/gesture Back during an active run opens/closes the Pause Menu
                val inActiveRun = uiState.screen in setOf(
                    AppScreen.MAP, AppScreen.BATTLE, AppScreen.REWARD, AppScreen.BOSS_REWARD,
                    AppScreen.EVENT, AppScreen.REST, AppScreen.SHOP
                )
                BackHandler(enabled = inActiveRun) {
                    soundManager.playSfx(SfxType.CLICK)
                    viewModel.togglePause()
                }
                BackHandler(enabled = uiState.screen == AppScreen.CHARACTER_SELECT || uiState.screen == AppScreen.HISTORY) {
                    soundManager.playSfx(SfxType.CLICK)
                    viewModel.returnToTitle()
                }
                BackHandler(enabled = uiState.screen == AppScreen.COMPENDIUM) {
                    soundManager.playSfx(SfxType.CLICK)
                    viewModel.closeCompendium()
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = StoneBg
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                    ) {
                        when (uiState.screen) {
                            AppScreen.TITLE -> TitleScreen(
                                runHistory = uiState.runHistory,
                                savedRunSummary = uiState.savedRunSummary,
                                bgmVolume = bgmVolume,
                                sfxVolume = sfxVolume,
                                isBgmMuted = isBgmMuted,
                                isSfxMuted = isSfxMuted,
                                onBgmVolumeChange = changeBgmVolume,
                                onSfxVolumeChange = changeSfxVolume,
                                onSfxPreview = previewSfx,
                                onToggleBgm = toggleBgm,
                                onToggleSfx = toggleSfx,
                                onContinueRun = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.continueSavedRun()
                                },
                                onStartRun = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.openCharacterSelect()
                                },
                                onOpenCompendium = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.openCompendium()
                                },
                                onOpenHistory = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.openHistory()
                                }
                            )
                            AppScreen.CHARACTER_SELECT -> CharacterSelectScreen(
                                heroes = uiState.availableHeroes,
                                selectedHeroId = uiState.selectedHeroId,
                                selectedAscension = uiState.selectedAscension,
                                maxUnlockedAscension = uiState.maxUnlockedAscension,
                                onSelectHero = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.chooseHero(it)
                                },
                                onSelectAscension = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.selectAscension(it)
                                },
                                onStartRun = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.startNewRun()
                                },
                                onBack = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.returnToTitle()
                                }
                            )
                            AppScreen.HISTORY -> HistoryScreen(
                                records = uiState.runHistory,
                                onBack = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.returnToTitle()
                                }
                            )
                            AppScreen.COMPENDIUM -> CompendiumScreen(
                                onBack = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.closeCompendium()
                                }
                            )
                            AppScreen.MAP -> MapScreen(
                                uiState = uiState,
                                onSelectNode = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.selectMapNode(it)
                                },
                                onUsePotion = {
                                    soundManager.playSfx(SfxType.HEAL)
                                    viewModel.usePotion(it)
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.BATTLE -> BattleScreen(
                                uiState = uiState,
                                onCardTapped = viewModel::onCardTapped,
                                onClearSelection = viewModel::clearCardSelection,
                                onUsePotion = {
                                    soundManager.playSfx(SfxType.MAGIC)
                                    viewModel.usePotion(it)
                                },
                                onEndTurn = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.endPlayerTurn()
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.REWARD -> RewardScreen(
                                uiState = uiState,
                                onSelectCard = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.claimCardReward(it)
                                },
                                onClaimPotion = {
                                    soundManager.playSfx(SfxType.COIN)
                                    viewModel.claimRewardPotion()
                                },
                                onSkip = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.skipCardReward()
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.BOSS_REWARD -> BossRewardScreen(
                                uiState = uiState,
                                onClaimBossCard = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.claimBossCard(it)
                                },
                                onClaimBossRelic = {
                                    soundManager.playSfx(SfxType.VICTORY)
                                    viewModel.claimBossRelic(it)
                                },
                                onProceedNextAct = {
                                    soundManager.playSfx(SfxType.HEAL)
                                    viewModel.proceedFromBossReward()
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.EVENT -> EventScreen(
                                uiState = uiState,
                                onChooseOption = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.chooseEventOption(it)
                                },
                                onUsePotion = {
                                    soundManager.playSfx(SfxType.HEAL)
                                    viewModel.usePotion(it)
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.REST -> RestScreen(
                                uiState = uiState,
                                onHeal = {
                                    soundManager.playSfx(SfxType.HEAL)
                                    viewModel.restHeal()
                                },
                                onUpgradeCard = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.restUpgradeCard(it)
                                },
                                onForgeRedKey = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.restForgeRedKey()
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.SHOP -> ShopScreen(
                                uiState = uiState,
                                onBuyCard = {
                                    soundManager.playSfx(SfxType.COIN)
                                    viewModel.buyShopCard(it)
                                },
                                onBuyRelic = {
                                    soundManager.playSfx(SfxType.COIN)
                                    viewModel.buyShopRelic()
                                },
                                onBuyPotion = {
                                    soundManager.playSfx(SfxType.COIN)
                                    viewModel.buyShopPotion()
                                },
                                onClaimBlueKey = {
                                    soundManager.playSfx(SfxType.BUFF)
                                    viewModel.claimBlueKeyAtShop()
                                },
                                onRemoveCard = {
                                    soundManager.playSfx(SfxType.COIN)
                                    viewModel.removeShopCard(it)
                                },
                                onLeave = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.leaveShop()
                                },
                                onPauseClick = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.togglePause()
                                }
                            )
                            AppScreen.RESULT -> ResultScreen(
                                uiState = uiState,
                                onNewRun = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.openCharacterSelect()
                                },
                                onReturnTitle = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.returnToTitle()
                                }
                            )
                        }

                        if (uiState.isPaused) {
                            PauseMenuOverlay(
                                actTitle = uiState.actTitle,
                                floor = uiState.floor,
                                masterDeck = uiState.masterDeck,
                                bgmVolume = bgmVolume,
                                sfxVolume = sfxVolume,
                                isBgmMuted = isBgmMuted,
                                isSfxMuted = isSfxMuted,
                                onBgmVolumeChange = changeBgmVolume,
                                onSfxVolumeChange = changeSfxVolume,
                                onSfxPreview = previewSfx,
                                onToggleBgm = toggleBgm,
                                onToggleSfx = toggleSfx,
                                onOpenCompendium = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.openCompendium()
                                },
                                onResume = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.resumeGame()
                                },
                                onReturnToTitle = {
                                    soundManager.playSfx(SfxType.CLICK)
                                    viewModel.returnToTitle()
                                },
                                onExitApp = { finish() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        activeViewModel?.persistActiveRun()
        soundManager.pauseBgm()
    }

    override fun onResume() {
        super.onResume()
        soundManager.resumeBgm()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
    }
}
