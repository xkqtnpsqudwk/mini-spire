package com.example.afinal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.afinal.data.InMemoryRunSaveRepository
import com.example.afinal.data.RunRecordRepository
import com.example.afinal.data.RunSaveRepository
import com.example.afinal.data.SavedRunSnapshot
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardAnimMotion
import com.example.afinal.domain.card.CardType
import com.example.afinal.domain.card.CardVfxStyle
import com.example.afinal.domain.engine.ActKey
import com.example.afinal.domain.engine.BattleReward
import com.example.afinal.domain.engine.BossReward
import com.example.afinal.domain.engine.GameSession
import com.example.afinal.domain.engine.SessionPhase
import com.example.afinal.domain.engine.ShopInventory
import com.example.afinal.domain.event.RandomEvent
import com.example.afinal.domain.intent.IntentCategory
import com.example.afinal.domain.map.MapNode
import com.example.afinal.domain.model.HeroCatalog
import com.example.afinal.domain.model.HeroClass
import com.example.afinal.domain.model.IronKnightHero
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.model.RunRecord
import com.example.afinal.domain.potion.Potion
import com.example.afinal.domain.relic.Relic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

enum class AppScreen {
    TITLE,
    CHARACTER_SELECT,
    HISTORY,
    COMPENDIUM,
    MAP,
    BATTLE,
    REWARD,
    BOSS_REWARD,
    EVENT,
    REST,
    SHOP,
    RESULT
}

enum class CombatTarget {
    PLAYER,
    ENEMY
}

data class CombatEffectEvent(
    val eventId: Long,
    val target: CombatTarget,
    val vfxStyle: CardVfxStyle,
    val animMotion: CardAnimMotion = CardAnimMotion.LUNGE_SLASH,
    val floatingText: String,
    val isPlayerAttacking: Boolean = false,
    val isEnemyAttacking: Boolean = false
)

data class StatusUiModel(
    val id: String,
    val name: String,
    val spriteKey: String,
    val stacks: Int,
    val isDebuff: Boolean
)

data class CombatantUiModel(
    val name: String,
    val spriteKey: String,
    val baseSpriteKey: String = spriteKey,
    val hp: Int,
    val maxHp: Int,
    val block: Int,
    val statuses: List<StatusUiModel>,
    val gimmickBadgeText: String? = null
)

data class IntentUiModel(
    val category: IntentCategory,
    val spriteKey: String,
    val displayValue: String,
    val description: String
)

data class BattleUiState(
    val turnNumber: Int,
    val energy: Int,
    val maxEnergy: Int,
    val player: CombatantUiModel,
    val enemy: CombatantUiModel,
    val enemyIntent: IntentUiModel,
    val hand: List<Card>,
    val drawPile: List<Card> = emptyList(),
    val discardPile: List<Card> = emptyList(),
    val drawPileCount: Int,
    val discardPileCount: Int,
    val exhaustPileCount: Int,
    val selectedCardId: String?,
    val recentLogs: List<String>,
    val latestEffect: CombatEffectEvent? = null,
    val isBossBattle: Boolean = false
)

data class GameUiState(
    val screen: AppScreen = AppScreen.TITLE,
    val isPaused: Boolean = false,
    val availableHeroes: List<HeroClass> = HeroCatalog.allHeroes(),
    val selectedHeroId: String = "knight",
    val selectedAscension: Int = 0,
    val maxUnlockedAscension: Int = 0,
    val ascensionLevel: Int = 0,
    val currentAct: Int = 1,
    val actTitle: String = "1막: 석조 첨탑",
    val acquiredKeys: Set<ActKey> = emptySet(),
    val canForgeRedKeyAtRest: Boolean = false,
    val floor: Int = 0,
    val gold: Int = 0,
    val playerHp: Int = 0,
    val playerMaxHp: Int = 0,
    val relics: List<Relic> = emptyList(),
    val potions: List<Potion> = emptyList(),
    val masterDeck: List<Card> = emptyList(),
    val mapNodes: List<MapNode> = emptyList(),
    val currentNodeId: String? = null,
    val visitedNodeIds: Set<String> = emptySet(),
    val availableNodeIds: Set<String> = emptySet(),
    val battle: BattleUiState? = null,
    val reward: BattleReward? = null,
    val bossReward: BossReward? = null,
    val activeEvent: RandomEvent? = null,
    val shop: ShopInventory? = null,
    val lastResultRecord: RunRecord? = null,
    val runHistory: List<RunRecord> = emptyList(),
    val savedRunSummary: String? = null,
    val statusMessage: String? = null
)

/**
 * 순수 Kotlin 도메인 엔진([GameSession])과 Jetpack Compose UI를 연결하는 프레젠테이션 ViewModel.
 * - 단일 상태 스트림([uiState]: [StateFlow]<[GameUiState]>)으로 단방향 데이터 흐름(UDF)을 유지합니다.
 * - 카드 사용·턴 종료 시 HP/방어도 변화량을 계산해 전투 애니메이션 및 VFX 이벤트([CombatEffectEvent])를 발행합니다.
 * - 페이즈·노드 전환 및 앱 일시정지 시점에만 스로틀링 자동 저장을 수행해 전투 중 프레임 드랍을 방지합니다.
 */
class GameViewModel(
    private val repository: RunRecordRepository,
    private val saveRepository: RunSaveRepository = InMemoryRunSaveRepository()
) : ViewModel() {

    private var session: GameSession? = null
    private var selectedCardId: String? = null
    private var lastSavedRunRecord: RunRecord? = null
    private val effectIdGen = AtomicLong(1L)
    private var latestEffect: CombatEffectEvent? = null
    private var selectedHero: HeroClass = IronKnightHero()
    private var selectedAscension: Int = 0
    private var compendiumReturnScreen: AppScreen = AppScreen.TITLE
    private var lastAutoSavedPhase: SessionPhase? = null
    private var lastAutoSavedNodeId: String? = null

    private val _uiState = MutableStateFlow(
        GameUiState(
            screen = AppScreen.TITLE,
            maxUnlockedAscension = repository.getMaxUnlockedAscension(),
            runHistory = repository.loadRecords(),
            savedRunSummary = formatSavedSummary(saveRepository.loadRun())
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private fun formatSavedSummary(snapshot: SavedRunSnapshot?): String? {
        if (snapshot == null) return null
        val floorText = if (snapshot.currentFloor > 0) "${snapshot.currentFloor}층" else "입구"
        return "${snapshot.heroName} · ${snapshot.currentAct}막 $floorText (HP ${snapshot.hp}/${snapshot.maxHp})"
    }

    fun persistActiveRun() {
        val snapshot = session?.toSaveSnapshot() ?: return
        saveRepository.saveRun(snapshot)
    }

    fun continueSavedRun(): Boolean {
        val snapshot = saveRepository.loadRun() ?: return false
        val restored = GameSession.fromSaveSnapshot(snapshot)
        session = restored
        selectedHero = restored.player.heroClass
        selectedCardId = null
        lastSavedRunRecord = null
        latestEffect = null
        publishSessionState(statusMessage = "${restored.player.heroClass.name}의 모험을 이어합니다!")
        return true
    }

    fun openCharacterSelect() {
        val maxAsc = repository.getMaxUnlockedAscension()
        selectedAscension = selectedAscension.coerceIn(0, maxAsc)
        _uiState.value = _uiState.value.copy(
            screen = AppScreen.CHARACTER_SELECT,
            isPaused = false,
            selectedHeroId = selectedHero.id,
            selectedAscension = selectedAscension,
            maxUnlockedAscension = maxAsc,
            statusMessage = null
        )
    }

    fun selectAscension(level: Int) {
        val maxAsc = repository.getMaxUnlockedAscension()
        selectedAscension = level.coerceIn(0, maxAsc)
        _uiState.value = _uiState.value.copy(selectedAscension = selectedAscension)
    }

    fun chooseHero(heroId: String) {
        val found = HeroCatalog.allHeroes().find { it.id == heroId } ?: return
        selectedHero = found
        _uiState.value = _uiState.value.copy(selectedHeroId = found.id)
    }

    fun startNewRun() {
        startNewRunWithHero(selectedHero)
    }

    fun startNewRunWithHero(hero: HeroClass) {
        selectedHero = hero
        session = GameSession(player = Player(heroClass = hero), ascensionLevel = selectedAscension)
        selectedCardId = null
        lastSavedRunRecord = null
        latestEffect = null
        val ascText = if (selectedAscension > 0) " [승천 $selectedAscension]" else ""
        publishSessionState(statusMessage = "${hero.name}$ascText 출정! 아래 1층 방을 선택해 모험을 시작하세요.")
    }

    fun openHistory() {
        _uiState.value = _uiState.value.copy(
            screen = AppScreen.HISTORY,
            isPaused = false,
            runHistory = repository.loadRecords(),
            statusMessage = null
        )
    }

    fun openCompendium() {
        val current = _uiState.value
        compendiumReturnScreen = if (current.screen == AppScreen.COMPENDIUM) {
            compendiumReturnScreen
        } else {
            current.screen
        }
        _uiState.value = current.copy(
            screen = AppScreen.COMPENDIUM,
            isPaused = false,
            statusMessage = null
        )
    }

    fun closeCompendium() {
        val target = compendiumReturnScreen
        if (target == AppScreen.TITLE) {
            _uiState.value = _uiState.value.copy(screen = AppScreen.TITLE, isPaused = false)
        } else {
            _uiState.value = _uiState.value.copy(screen = target, isPaused = true)
        }
    }

    fun togglePause() {
        val current = _uiState.value
        val pausable = current.screen in setOf(
            AppScreen.MAP, AppScreen.BATTLE, AppScreen.REWARD, AppScreen.REST, AppScreen.SHOP
        )
        if (!pausable) return
        _uiState.value = current.copy(isPaused = !current.isPaused)
    }

    fun resumeGame() {
        if (_uiState.value.isPaused) {
            _uiState.value = _uiState.value.copy(isPaused = false)
        }
    }

    fun returnToTitle() {
        // Auto-save ongoing run before returning to Title so player can continue anytime
        persistActiveRun()
        session = null
        selectedCardId = null
        latestEffect = null
        _uiState.value = GameUiState(
            screen = AppScreen.TITLE,
            isPaused = false,
            selectedHeroId = selectedHero.id,
            runHistory = repository.loadRecords(),
            savedRunSummary = formatSavedSummary(saveRepository.loadRun())
        )
    }

    fun selectMapNode(nodeId: String) {
        val currentSession = session ?: return
        if (currentSession.selectMapNode(nodeId)) {
            selectedCardId = null
            latestEffect = null
            publishSessionState()
        }
    }

    fun onCardTapped(cardInstanceId: String) {
        val currentSession = session ?: return
        if (currentSession.phase != SessionPhase.BATTLE) return

        if (selectedCardId == cardInstanceId) {
            playCardWithFeedback(currentSession, cardInstanceId)
        } else {
            selectedCardId = cardInstanceId
            publishSessionState()
        }
    }

    private fun playCardWithFeedback(currentSession: GameSession, cardInstanceId: String) {
        val battle = currentSession.activeBattle ?: return
        val card = battle.deck.findInHand(cardInstanceId)
        val enemyHpBefore = battle.enemy.hp
        val enemyBlockBefore = battle.enemy.block
        val playerBlockBefore = battle.player.block
        val playerHpBefore = battle.player.hp
        val actBefore = currentSession.currentAct

        val played = currentSession.playCardInBattle(cardInstanceId)
        selectedCardId = null

        if (!played) {
            publishSessionState(statusMessage = "에너지가 부족합니다.")
            return
        }

        if (currentSession.currentAct > actBefore) {
            latestEffect = null
            publishSessionState(statusMessage = "${currentSession.actTitle}에 진입했습니다! HP가 회복되었습니다.")
            return
        }

        val enemyHpDiff = enemyHpBefore - battle.enemy.hp
        val enemyBlockDiff = enemyBlockBefore - battle.enemy.block
        val playerBlockGain = battle.player.block - playerBlockBefore
        val playerHealGain = battle.player.hp - playerHpBefore
        val cardVfx = card?.vfxStyle ?: CardVfxStyle.SLASH
        val cardMotion = card?.animMotion ?: CardAnimMotion.LUNGE_SLASH

        latestEffect = when {
            card?.type == CardType.ATTACK -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.ENEMY,
                vfxStyle = cardVfx,
                animMotion = cardMotion,
                floatingText = when {
                    enemyHpDiff > 0 && playerHealGain > 0 -> "-$enemyHpDiff / +$playerHealGain HP"
                    enemyHpDiff > 0 -> "-$enemyHpDiff"
                    enemyBlockDiff > 0 -> "방어됨!"
                    else -> card.displayName
                },
                isPlayerAttacking = true
            )
            playerHealGain > 0 -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.PLAYER,
                vfxStyle = CardVfxStyle.HEAL,
                animMotion = cardMotion,
                floatingText = "+$playerHealGain HP"
            )
            playerBlockGain > 0 -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.PLAYER,
                vfxStyle = cardVfx,
                animMotion = cardMotion,
                floatingText = "+$playerBlockGain 방어"
            )
            card?.type == CardType.POWER -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = if (cardVfx == CardVfxStyle.POISON_NOVA) CombatTarget.ENEMY else CombatTarget.PLAYER,
                vfxStyle = cardVfx,
                animMotion = cardMotion,
                floatingText = "${card.displayName}!"
            )
            else -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.ENEMY,
                vfxStyle = cardVfx,
                animMotion = cardMotion,
                floatingText = card?.displayName ?: "효과 발동!"
            )
        }

        publishSessionState()
    }

    fun clearCardSelection() {
        if (selectedCardId != null) {
            selectedCardId = null
            publishSessionState()
        }
    }

    fun endPlayerTurn() {
        val currentSession = session ?: return
        if (currentSession.phase != SessionPhase.BATTLE) return
        val battle = currentSession.activeBattle ?: return

        val playerHpBefore = battle.player.hp
        val enemyIntentCategory = battle.enemy.currentIntent.category
        val enemyBlockBefore = battle.enemy.block
        val actBefore = currentSession.currentAct

        selectedCardId = null
        currentSession.endTurnInBattle()

        if (currentSession.currentAct > actBefore) {
            latestEffect = null
            publishSessionState(statusMessage = "${currentSession.actTitle}에 진입했습니다! HP가 회복되었습니다.")
            return
        }

        val playerHpLost = playerHpBefore - battle.player.hp
        val enemyBlockGain = battle.enemy.block - enemyBlockBefore
        val bossVfx = battle.enemy.attackVfxStyle
        val bossMotion = battle.enemy.attackMotion

        latestEffect = when {
            playerHpLost > 0 -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.PLAYER,
                vfxStyle = bossVfx,
                animMotion = bossMotion,
                floatingText = "-$playerHpLost",
                isEnemyAttacking = true
            )
            enemyIntentCategory == IntentCategory.ATTACK || enemyIntentCategory == IntentCategory.ATTACK_DEFEND -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.PLAYER,
                vfxStyle = CardVfxStyle.SHIELD,
                animMotion = bossMotion,
                floatingText = "완벽 방어!",
                isEnemyAttacking = true
            )
            enemyIntentCategory == IntentCategory.DEBUFF -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.PLAYER,
                vfxStyle = if (battle.enemy.isBoss) bossVfx else CardVfxStyle.DEBUFF,
                animMotion = bossMotion,
                floatingText = "디버프!",
                isEnemyAttacking = true
            )
            enemyBlockGain > 0 -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.ENEMY,
                vfxStyle = CardVfxStyle.SHIELD,
                animMotion = CardAnimMotion.FORTIFY_STANCE,
                floatingText = "+$enemyBlockGain 방어"
            )
            else -> CombatEffectEvent(
                eventId = effectIdGen.incrementAndGet(),
                target = CombatTarget.ENEMY,
                vfxStyle = if (battle.enemy.isBoss) bossVfx else CardVfxStyle.BUFF,
                animMotion = CardAnimMotion.POWER_AWAKEN,
                floatingText = "적 강화!"
            )
        }

        publishSessionState()
    }

    fun claimRewardPotion() {
        val currentSession = session ?: return
        val ok = currentSession.claimRewardPotion()
        publishSessionState(statusMessage = if (ok) "물약을 챙겼습니다!" else "물약 슬롯(최대 3개)이 가득 찼습니다.")
    }

    fun usePotion(slotIndex: Int) {
        val currentSession = session ?: return
        val msg = currentSession.usePotion(slotIndex)
        if (msg != null) {
            publishSessionState(statusMessage = msg)
        } else {
            publishSessionState(statusMessage = "이 물약은 전투 중에만 사용할 수 있습니다.")
        }
    }

    fun chooseEventOption(optionId: String) {
        val currentSession = session ?: return
        val resultMsg = currentSession.resolveEventOption(optionId)
        if (resultMsg != null) {
            publishSessionState(statusMessage = resultMsg)
        }
    }

    fun claimBossCard(cardInstanceId: String) {
        val currentSession = session ?: return
        if (currentSession.claimBossCard(cardInstanceId)) {
            publishSessionState(statusMessage = "희귀 카드를 덱에 추가했습니다!")
        }
    }

    fun claimBossRelic(relicId: String) {
        val currentSession = session ?: return
        if (currentSession.claimBossRelic(relicId)) {
            publishSessionState(statusMessage = "보스 유물을 획득했습니다!")
        }
    }

    fun proceedFromBossReward() {
        val currentSession = session ?: return
        currentSession.proceedFromBossReward()
        publishSessionState(statusMessage = "${currentSession.actTitle}에 진입했습니다! HP가 회복되었습니다.")
    }

    fun buyShopPotion() {
        val currentSession = session ?: return
        val ok = currentSession.buyShopPotion()
        publishSessionState(statusMessage = if (ok) "물약을 구매했습니다." else "골드가 부족하거나 물약 슬롯이 가득 찼습니다.")
    }

    fun claimCardReward(cardInstanceId: String) {
        val currentSession = session ?: return
        if (currentSession.claimCardReward(cardInstanceId)) {
            publishSessionState(statusMessage = "카드를 덱에 추가했습니다.")
        }
    }

    fun skipCardReward() {
        val currentSession = session ?: return
        currentSession.skipCardReward()
        publishSessionState()
    }

    fun restHeal() {
        val currentSession = session ?: return
        val healed = currentSession.restHeal()
        publishSessionState(statusMessage = "휴식으로 HP를 $healed 회복했습니다.")
    }

    fun restUpgradeCard(cardInstanceId: String) {
        val currentSession = session ?: return
        if (currentSession.restUpgradeCard(cardInstanceId)) {
            publishSessionState(statusMessage = "카드를 강화했습니다!")
        }
    }

    fun restForgeRedKey() {
        val currentSession = session ?: return
        if (currentSession.restForgeRedKey()) {
            publishSessionState(statusMessage = "붉은 열쇠를 품에 지녔습니다...")
        }
    }

    fun buyShopCard(cardInstanceId: String) {
        val currentSession = session ?: return
        val ok = currentSession.buyShopCard(cardInstanceId)
        publishSessionState(statusMessage = if (ok) "카드를 구매했습니다." else "골드가 부족합니다.")
    }

    fun buyShopRelic() {
        val currentSession = session ?: return
        val ok = currentSession.buyShopRelic()
        publishSessionState(statusMessage = if (ok) "유물을 구매했습니다." else "골드가 부족합니다.")
    }

    fun claimBlueKeyAtShop() {
        val currentSession = session ?: return
        if (currentSession.claimBlueKeyAtShop()) {
            publishSessionState(statusMessage = "푸른 열쇠를 품에 지녔습니다...")
        }
    }

    fun removeShopCard(cardInstanceId: String) {
        val currentSession = session ?: return
        val ok = currentSession.removeCardAtShop(cardInstanceId)
        publishSessionState(statusMessage = if (ok) "카드를 제거했습니다." else "골드가 부족하거나 제거할 수 없습니다.")
    }

    fun leaveShop() {
        val currentSession = session ?: return
        currentSession.leaveShop()
        publishSessionState()
    }

    private fun publishSessionState(statusMessage: String? = null) {
        val s = session ?: return

        val screen = when (s.phase) {
            SessionPhase.MAP -> AppScreen.MAP
            SessionPhase.BATTLE -> AppScreen.BATTLE
            SessionPhase.REWARD -> AppScreen.REWARD
            SessionPhase.BOSS_REWARD -> AppScreen.BOSS_REWARD
            SessionPhase.EVENT -> AppScreen.EVENT
            SessionPhase.REST -> AppScreen.REST
            SessionPhase.SHOP -> AppScreen.SHOP
            SessionPhase.VICTORY, SessionPhase.DEFEAT -> {
                saveRepository.clearSavedRun()
                if (lastSavedRunRecord == null) {
                    val record = s.toRunRecord()
                    repository.saveRecord(record)
                    if (s.phase == SessionPhase.VICTORY) {
                        repository.unlockAscensionUpTo(s.ascensionLevel + 1)
                    }
                    lastSavedRunRecord = record
                }
                AppScreen.RESULT
            }
        }

        // Auto-save on phase/node transitions & non-battle updates (skip redundant mid-battle card-by-card JSON writes)
        if (s.phase != SessionPhase.VICTORY && s.phase != SessionPhase.DEFEAT) {
            val shouldSave = s.phase != SessionPhase.BATTLE ||
                lastAutoSavedPhase != SessionPhase.BATTLE ||
                lastAutoSavedNodeId != s.currentNodeId
            if (shouldSave) {
                s.toSaveSnapshot()?.let { saveRepository.saveRun(it) }
                lastAutoSavedPhase = s.phase
                lastAutoSavedNodeId = s.currentNodeId
            }
        } else {
            lastAutoSavedPhase = null
            lastAutoSavedNodeId = null
        }

        val battleUi = s.activeBattle?.let { b ->
            val intent = b.enemy.currentIntent
            BattleUiState(
                turnNumber = b.turnNumber,
                energy = b.player.energy,
                maxEnergy = b.player.maxEnergy,
                player = CombatantUiModel(
                    name = b.player.name,
                    spriteKey = b.player.spriteKey,
                    hp = b.player.hp,
                    maxHp = b.player.maxHp,
                    block = b.player.block,
                    statuses = b.player.statusEffects.map {
                        StatusUiModel(it.id, it.name, it.spriteKey, it.stacks, it.isDebuff)
                    }
                ),
                enemy = CombatantUiModel(
                    name = b.enemy.name,
                    spriteKey = b.enemy.activeSpriteKey,
                    baseSpriteKey = b.enemy.spriteKey,
                    hp = b.enemy.hp,
                    maxHp = b.enemy.maxHp,
                    block = b.enemy.block,
                    statuses = b.enemy.statusEffects.map {
                        StatusUiModel(it.id, it.name, it.spriteKey, it.stacks, it.isDebuff)
                    },
                    gimmickBadgeText = b.enemy.gimmickBadgeText
                ),
                enemyIntent = IntentUiModel(
                    category = intent.category,
                    spriteKey = intent.spriteKey,
                    displayValue = intent.displayValue,
                    description = intent.description
                ),
                hand = b.deck.hand,
                drawPile = b.deck.drawPile,
                discardPile = b.deck.discardPile,
                drawPileCount = b.deck.drawPile.size,
                discardPileCount = b.deck.discardPile.size,
                exhaustPileCount = b.deck.exhaustPile.size,
                selectedCardId = selectedCardId,
                recentLogs = b.combatLog.takeLast(4),
                latestEffect = latestEffect,
                isBossBattle = b.enemy.isBoss
            )
        }

        _uiState.value = GameUiState(
            screen = screen,
            isPaused = false,
            availableHeroes = HeroCatalog.allHeroes(),
            selectedHeroId = selectedHero.id,
            selectedAscension = selectedAscension,
            maxUnlockedAscension = repository.getMaxUnlockedAscension(),
            ascensionLevel = s.ascensionLevel,
            currentAct = s.currentAct,
            actTitle = s.actTitle,
            acquiredKeys = s.acquiredKeys,
            canForgeRedKeyAtRest = s.canForgeRedKeyAtRest,
            floor = s.currentFloor,
            gold = s.player.gold,
            playerHp = s.player.hp,
            playerMaxHp = s.player.maxHp,
            relics = s.player.relics,
            potions = s.player.potions,
            masterDeck = s.player.masterDeck,
            mapNodes = s.mapNodes,
            currentNodeId = s.currentNodeId,
            visitedNodeIds = s.visitedNodeIds,
            availableNodeIds = s.availableNextNodeIds(),
            battle = battleUi,
            reward = s.pendingReward,
            bossReward = s.pendingBossReward,
            activeEvent = s.activeEvent,
            shop = s.shopInventory,
            lastResultRecord = lastSavedRunRecord,
            runHistory = repository.loadRecords(),
            savedRunSummary = formatSavedSummary(saveRepository.loadRun()),
            statusMessage = statusMessage
        )
    }

    class Factory(
        private val repository: RunRecordRepository,
        private val saveRepository: RunSaveRepository = InMemoryRunSaveRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, saveRepository) as T
        }
    }
}
