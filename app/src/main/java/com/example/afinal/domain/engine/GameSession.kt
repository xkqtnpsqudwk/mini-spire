package com.example.afinal.domain.engine

import com.example.afinal.data.SavedCardEntry
import com.example.afinal.data.SavedNodeEntry
import com.example.afinal.data.SavedRunSnapshot
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.RewardSource
import com.example.afinal.domain.card.SpireBaneCurseCard
import com.example.afinal.domain.event.RandomEvent
import com.example.afinal.domain.map.MapGenerator
import com.example.afinal.domain.map.MapNode
import com.example.afinal.domain.map.NodeEntryResult
import com.example.afinal.domain.map.NodeType
import com.example.afinal.domain.model.HeroCatalog
import com.example.afinal.domain.model.IronKnightHero
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.model.RunRecord
import com.example.afinal.domain.potion.Potion
import com.example.afinal.domain.potion.PotionCatalog
import com.example.afinal.domain.relic.Relic
import com.example.afinal.domain.relic.RelicCatalog
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

enum class SessionPhase {
    MAP,
    BATTLE,
    REWARD,
    BOSS_REWARD,
    EVENT,
    REST,
    SHOP,
    VICTORY,
    DEFEAT
}

/**
 * Three keys required to unlock Hidden Act 4 (The Spire Heart) after Act 3 Boss:
 * - RED: Forged at an Act 1 Rest Site (or dropped by an Act 1 Elite)
 * - GREEN: Earned by defeating an Act 2 Elite
 * - BLUE: Claimed for free at an Act 3 Shop (or dropped by an Act 3 Elite)
 */
enum class ActKey(val label: String, val spriteKey: String, val requiredAct: Int) {
    RED("붉은 열쇠", "ic_key_red", 1),
    GREEN("초록 열쇠", "ic_key_green", 2),
    BLUE("푸른 열쇠", "ic_key_blue", 3)
}

data class BattleReward(
    val gold: Int,
    val cardChoices: List<Card>,
    val relic: Relic? = null,
    val potion: Potion? = null,
    val unlockedKey: ActKey? = null
)

data class BossReward(
    val gold: Int,
    val rareCardChoices: List<Card>,
    val relicChoices: List<Relic>,
    val cardClaimed: Boolean = false,
    val relicClaimed: Boolean = false
)

data class ShopInventory(
    val cards: List<Card>,
    val relic: Relic?,
    val potion: Potion? = null,
    val cardRemovalPrice: Int = 75,
    val cardRemovalUsed: Boolean = false,
    val blueKeyAvailable: Boolean = false
)

/**
 * 1막~4막(막당 17층) 전체 로그라이크 런(Run)의 진행 상태를 캡슐화하는 최상위 세션 엔진.
 * - 페이즈 전이: [SessionPhase.MAP] ↔ [SessionPhase.BATTLE] / [SessionPhase.EVENT] / [SessionPhase.REST] / [SessionPhase.SHOP]
 *   → [SessionPhase.REWARD] / [SessionPhase.BOSS_REWARD] → [SessionPhase.VICTORY] / [SessionPhase.DEFEAT]
 * - 승천(Ascension 0~5) 페널티, 상점 카드 제거 비용 점진 상승(75G + 25G/회), 포션 3슬롯, 히든 4막 3열쇠 조건을 관리합니다.
 * - [toSaveSnapshot] / [fromSaveSnapshot]으로 언제든 진행 중인 런을 JSON 스냅샷으로 저장·복원합니다.
 */
class GameSession(
    val player: Player = Player(),
    initialMapNodes: List<MapNode>? = null,
    val ascensionLevel: Int = 0,
    private val random: Random = Random.Default,
    applyAscensionStartPenalty: Boolean = true
) {
    private var _currentAct: Int = 1
    private var _mapNodes: List<MapNode> = initialMapNodes ?: MapGenerator.generateActMap(1, random)
    private var _phase: SessionPhase = SessionPhase.MAP
    private var _currentNodeId: String? = null
    private val _visitedNodeIds: MutableSet<String> = mutableSetOf()
    private val _acquiredKeys: MutableSet<ActKey> = mutableSetOf()
    private var _activeBattle: BattleEngine? = null
    private var _pendingReward: BattleReward? = null
    private var _pendingBossReward: BossReward? = null
    private var _activeEvent: RandomEvent? = null
    private var _shopInventory: ShopInventory? = null
    private var _enemiesDefeated: Int = 0
    private var _cardRemovalCount: Int = 0
    private var _isTrueVictory: Boolean = false

    init {
        if (applyAscensionStartPenalty && ascensionLevel >= 5 && player.masterDeck.none { it.cardId == "curse_ascender_bane" }) {
            player.addCardToMasterDeck(SpireBaneCurseCard())
        }
    }

    val currentAct: Int get() = _currentAct
    val actTitle: String get() = MapGenerator.actTitle(_currentAct)
    val mapNodes: List<MapNode> get() = _mapNodes
    val phase: SessionPhase get() = _phase
    val currentNodeId: String? get() = _currentNodeId
    val visitedNodeIds: Set<String> get() = _visitedNodeIds.toSet()
    val acquiredKeys: Set<ActKey> get() = _acquiredKeys.toSet()
    val activeBattle: BattleEngine? get() = _activeBattle
    val pendingReward: BattleReward? get() = _pendingReward
    val pendingBossReward: BossReward? get() = _pendingBossReward
    val activeEvent: RandomEvent? get() = _activeEvent
    val shopInventory: ShopInventory? get() = _shopInventory
    val enemiesDefeated: Int get() = _enemiesDefeated
    val isTrueVictory: Boolean get() = _isTrueVictory

    val currentFloor: Int
        get() = _mapNodes.find { it.id == _currentNodeId }?.floor ?: 0

    val canForgeRedKeyAtRest: Boolean
        get() = _phase == SessionPhase.REST && _currentAct == 1 && ActKey.RED !in _acquiredKeys

    fun availableNextNodeIds(): Set<String> {
        if (_phase != SessionPhase.MAP) return emptySet()
        val current = _mapNodes.find { it.id == _currentNodeId }
        return if (current == null) {
            _mapNodes.filter { it.floor == 1 }.map { it.id }.toSet()
        } else {
            current.nextNodeIds.toSet()
        }
    }

    fun selectMapNode(nodeId: String): Boolean {
        if (_phase != SessionPhase.MAP) return false
        if (nodeId !in availableNextNodeIds()) return false
        val node = _mapNodes.find { it.id == nodeId } ?: return false

        _currentNodeId = node.id
        _visitedNodeIds.add(node.id)

        when (val result = node.enter(random, ascensionLevel)) {
            is NodeEntryResult.StartBattle -> {
                val battle = BattleEngine(player = player, enemy = result.enemy, random = random)
                battle.startBattle()
                _activeBattle = battle
                _phase = SessionPhase.BATTLE
            }
            is NodeEntryResult.OpenEvent -> {
                _activeEvent = result.event
                _phase = SessionPhase.EVENT
            }
            NodeEntryResult.OpenRest -> {
                _phase = SessionPhase.REST
            }
            NodeEntryResult.OpenShop -> {
                _shopInventory = generateShopInventory()
                _phase = SessionPhase.SHOP
            }
        }
        return true
    }

    fun playCardInBattle(cardInstanceId: String): Boolean {
        val battle = _activeBattle ?: return false
        if (_phase != SessionPhase.BATTLE) return false
        val played = battle.playCard(cardInstanceId)
        if (played) {
            syncBattleOutcome(battle)
        }
        return played
    }

    fun endTurnInBattle() {
        val battle = _activeBattle ?: return
        if (_phase != SessionPhase.BATTLE) return
        battle.endPlayerTurn()
        syncBattleOutcome(battle)
    }

    fun usePotion(slotIndex: Int): String? {
        if (_phase == SessionPhase.BATTLE) {
            val battle = _activeBattle ?: return null
            val msg = battle.usePotion(slotIndex) ?: return null
            syncBattleOutcome(battle)
            return msg
        }
        val peek = player.potions.getOrNull(slotIndex) ?: return null
        if (!peek.usableOutOfCombat) return null
        val removed = player.removePotionAt(slotIndex) ?: return null
        return removed.useOutOfCombat(player)
    }

    private fun syncBattleOutcome(battle: BattleEngine) {
        when (battle.outcome) {
            BattleOutcome.ONGOING -> Unit
            BattleOutcome.DEFEAT -> {
                _phase = SessionPhase.DEFEAT
            }
            BattleOutcome.VICTORY -> {
                _enemiesDefeated += 1
                val enemy = battle.enemy
                val bonusGold = if (enemy.isElite && ascensionLevel >= 1) 10 else 0
                val gold = player.calculateModifiedGoldReward(enemy.goldReward + bonusGold)
                player.addGold(gold)

                if (enemy.isBoss) {
                    _activeBattle = null
                    handleActBossDefeated(gold)
                } else {
                    val droppedRelic = if (enemy.isElite) pickUnownedRelic() else null
                    droppedRelic?.let { player.addRelic(it) }

                    // 40% Potion drop chance (higher on Elites: 55%)
                    val potionChance = if (enemy.isElite) 55 else 40
                    val droppedPotion = if (random.nextInt(100) < potionChance) {
                        PotionCatalog.randomPotion(random)
                    } else {
                        null
                    }

                    val unlockedKey = if (enemy.isElite) {
                        val candidate = ActKey.entries.find { it.requiredAct == _currentAct }
                        if (candidate != null && candidate !in _acquiredKeys) {
                            _acquiredKeys.add(candidate)
                            candidate
                        } else {
                            null
                        }
                    } else {
                        null
                    }

                    _pendingReward = BattleReward(
                        gold = gold,
                        cardChoices = CardCatalog.randomRewardChoices(
                            count = 3,
                            extraFactories = player.heroClass.classRewardFactories(),
                            source = if (enemy.isElite) RewardSource.ELITE_BATTLE else RewardSource.NORMAL_BATTLE,
                            random = random
                        ),
                        relic = droppedRelic,
                        potion = droppedPotion,
                        unlockedKey = unlockedKey
                    )
                    _activeBattle = null
                    _phase = SessionPhase.REWARD
                }
            }
        }
    }

    private fun handleActBossDefeated(goldEarned: Int) {
        when (_currentAct) {
            1, 2 -> {
                val rareChoices = CardCatalog.randomRewardChoices(
                    count = 3,
                    extraFactories = player.heroClass.classRewardFactories(),
                    source = RewardSource.BOSS_BATTLE,
                    random = random
                )
                val bossRelics = RelicCatalog.allBossRelics()
                    .filterNot { player.hasRelic(it.id) }
                    .shuffled(random)
                    .ifEmpty {
                        RelicCatalog.allObtainableRelics()
                            .filterNot { player.hasRelic(it.id) }
                            .shuffled(random)
                            .take(2)
                    }
                _pendingBossReward = BossReward(
                    gold = goldEarned,
                    rareCardChoices = rareChoices,
                    relicChoices = bossRelics
                )
                _phase = SessionPhase.BOSS_REWARD
            }
            3 -> {
                if (_acquiredKeys.size == ActKey.entries.size) {
                    advanceToAct(4, healRatio = if (ascensionLevel >= 5) 0.75 else 1.0)
                } else {
                    _isTrueVictory = false
                    _phase = SessionPhase.VICTORY
                }
            }
            else -> {
                _isTrueVictory = true
                _phase = SessionPhase.VICTORY
            }
        }
    }

    fun claimBossCard(cardInstanceId: String): Boolean {
        if (_phase != SessionPhase.BOSS_REWARD) return false
        val boss = _pendingBossReward ?: return false
        if (boss.cardClaimed) return false
        val chosen = boss.rareCardChoices.find { it.instanceId == cardInstanceId } ?: return false
        player.addCardToMasterDeck(chosen)
        _pendingBossReward = boss.copy(cardClaimed = true)
        return true
    }

    fun claimBossRelic(relicId: String): Boolean {
        if (_phase != SessionPhase.BOSS_REWARD) return false
        val boss = _pendingBossReward ?: return false
        if (boss.relicClaimed) return false
        val chosen = boss.relicChoices.find { it.id == relicId } ?: return false
        player.addRelic(chosen)
        _pendingBossReward = boss.copy(relicClaimed = true)
        return true
    }

    fun proceedFromBossReward() {
        if (_phase != SessionPhase.BOSS_REWARD) return
        _pendingBossReward = null
        advanceToAct(_currentAct + 1, healRatio = if (ascensionLevel >= 5) 0.75 else 1.0)
    }

    private fun advanceToAct(nextAct: Int, healRatio: Double) {
        _currentAct = nextAct
        player.heal((player.maxHp * healRatio).roundToInt())
        _mapNodes = MapGenerator.generateActMap(nextAct, random)
        _currentNodeId = null
        _visitedNodeIds.clear()
        _pendingReward = null
        _pendingBossReward = null
        _activeEvent = null
        _shopInventory = null
        _phase = SessionPhase.MAP
    }

    fun resolveEventOption(optionId: String): String? {
        if (_phase != SessionPhase.EVENT) return null
        val event = _activeEvent ?: return null
        val option = event.options.find { it.id == optionId } ?: return null
        if (!option.isEnabled(player)) return null
        val resultMsg = option.execute(player, random)
        _activeEvent = null
        _phase = if (!player.isAlive) SessionPhase.DEFEAT else SessionPhase.MAP
        return resultMsg
    }

    fun claimRewardPotion(): Boolean {
        if (_phase != SessionPhase.REWARD) return false
        val reward = _pendingReward ?: return false
        val potion = reward.potion ?: return false
        if (!player.addPotion(potion)) return false
        _pendingReward = reward.copy(potion = null)
        return true
    }

    fun claimCardReward(cardInstanceId: String): Boolean {
        if (_phase != SessionPhase.REWARD) return false
        val reward = _pendingReward ?: return false
        val chosen = reward.cardChoices.find { it.instanceId == cardInstanceId } ?: return false
        player.addCardToMasterDeck(chosen)
        _pendingReward = null
        _phase = SessionPhase.MAP
        return true
    }

    fun skipCardReward() {
        if (_phase != SessionPhase.REWARD) return
        _pendingReward = null
        _phase = SessionPhase.MAP
    }

    fun restHeal(): Int {
        if (_phase != SessionPhase.REST) return 0
        val healRatio = if (ascensionLevel >= 4) 0.25 else 0.30
        val healAmount = (player.maxHp * healRatio).roundToInt()
        val actualHealed = player.heal(healAmount)
        _phase = SessionPhase.MAP
        return actualHealed
    }

    fun restUpgradeCard(cardInstanceId: String): Boolean {
        if (_phase != SessionPhase.REST) return false
        val upgraded = player.upgradeCardInMasterDeck(cardInstanceId)
        if (upgraded) {
            _phase = SessionPhase.MAP
        }
        return upgraded
    }

    fun restForgeRedKey(): Boolean {
        if (!canForgeRedKeyAtRest) return false
        _acquiredKeys.add(ActKey.RED)
        _phase = SessionPhase.MAP
        return true
    }

    fun buyShopCard(cardInstanceId: String): Boolean {
        if (_phase != SessionPhase.SHOP) return false
        val shop = _shopInventory ?: return false
        val card = shop.cards.find { it.instanceId == cardInstanceId } ?: return false
        if (!player.spendGold(card.shopPrice)) return false

        player.addCardToMasterDeck(card)
        _shopInventory = shop.copy(cards = shop.cards.filterNot { it.instanceId == cardInstanceId })
        return true
    }

    fun buyShopRelic(): Boolean {
        if (_phase != SessionPhase.SHOP) return false
        val shop = _shopInventory ?: return false
        val relic = shop.relic ?: return false
        if (!player.spendGold(relic.shopPrice)) return false

        player.addRelic(relic)
        _shopInventory = shop.copy(relic = null)
        return true
    }

    fun buyShopPotion(): Boolean {
        if (_phase != SessionPhase.SHOP) return false
        val shop = _shopInventory ?: return false
        val potion = shop.potion ?: return false
        if (!player.hasPotionSpace) return false
        if (!player.spendGold(potion.shopPrice)) return false

        player.addPotion(potion)
        _shopInventory = shop.copy(potion = null)
        return true
    }

    fun claimBlueKeyAtShop(): Boolean {
        if (_phase != SessionPhase.SHOP) return false
        val shop = _shopInventory ?: return false
        if (!shop.blueKeyAvailable) return false
        _acquiredKeys.add(ActKey.BLUE)
        _shopInventory = shop.copy(blueKeyAvailable = false)
        return true
    }

    fun removeCardAtShop(cardInstanceId: String): Boolean {
        if (_phase != SessionPhase.SHOP) return false
        val shop = _shopInventory ?: return false
        if (shop.cardRemovalUsed) return false
        if (player.masterDeck.size <= 1) return false
        if (!player.spendGold(shop.cardRemovalPrice)) return false

        val removed = player.removeCardFromMasterDeck(cardInstanceId)
        if (!removed) {
            player.addGold(shop.cardRemovalPrice)
            return false
        }
        _cardRemovalCount += 1
        _shopInventory = shop.copy(cardRemovalUsed = true)
        return true
    }

    fun leaveShop() {
        if (_phase != SessionPhase.SHOP) return
        _shopInventory = null
        _phase = SessionPhase.MAP
    }

    fun toRunRecord(timestampMillis: Long = System.currentTimeMillis()): RunRecord {
        return RunRecord(
            id = UUID.randomUUID().toString(),
            timestampMillis = timestampMillis,
            isVictory = _phase == SessionPhase.VICTORY,
            floorReached = currentFloor.coerceAtLeast(1),
            enemiesDefeated = _enemiesDefeated,
            deckSize = player.masterDeck.size,
            relicCount = player.relics.size,
            heroName = player.heroClass.name,
            actReached = _currentAct,
            isTrueVictory = _isTrueVictory,
            ascensionLevel = ascensionLevel
        )
    }

    private fun generateShopInventory(): ShopInventory {
        return ShopInventory(
            cards = CardCatalog.generateShopCards(
                classFactories = player.heroClass.classRewardFactories(),
                random = random
            ),
            relic = pickUnownedRelic(),
            potion = PotionCatalog.randomPotion(random),
            cardRemovalPrice = 75 + _cardRemovalCount * 25,
            blueKeyAvailable = _currentAct == 3 && ActKey.BLUE !in _acquiredKeys
        )
    }

    private fun pickUnownedRelic(): Relic? {
        return RelicCatalog.allObtainableRelics()
            .filterNot { player.hasRelic(it.id) }
            .shuffled(random)
            .firstOrNull()
    }

    fun toSaveSnapshot(): SavedRunSnapshot? {
        if (_phase == SessionPhase.VICTORY || _phase == SessionPhase.DEFEAT) return null
        return SavedRunSnapshot(
            heroId = player.heroClass.id,
            heroName = player.heroClass.name,
            hp = player.hp,
            maxHp = player.maxHp,
            gold = player.gold,
            masterDeck = player.masterDeck.map { SavedCardEntry(it.cardId, it.isUpgraded) },
            relicIds = player.relics.map { it.id },
            potionIds = player.potions.map { it.id },
            currentAct = _currentAct,
            currentFloor = currentFloor,
            currentNodeId = _currentNodeId,
            visitedNodeIds = _visitedNodeIds.toList(),
            acquiredKeys = _acquiredKeys.map { it.name },
            enemiesDefeated = _enemiesDefeated,
            cardRemovalCount = _cardRemovalCount,
            ascensionLevel = ascensionLevel,
            phase = _phase.name,
            mapNodes = _mapNodes.map {
                SavedNodeEntry(
                    id = it.id,
                    act = it.act,
                    floor = it.floor,
                    column = it.column,
                    type = it.type.name,
                    nextNodeIds = it.nextNodeIds
                )
            }
        )
    }

    companion object {
        fun fromSaveSnapshot(
            snapshot: SavedRunSnapshot,
            random: Random = Random.Default
        ): GameSession {
            val hero = HeroCatalog.allHeroes().find { it.id == snapshot.heroId } ?: IronKnightHero()
            val deck = snapshot.masterDeck
                .mapNotNull { CardCatalog.createById(it.cardId, it.isUpgraded) }
                .ifEmpty { hero.createStarterDeck() }
            val relics = snapshot.relicIds
                .mapNotNull { RelicCatalog.createById(it) }
                .ifEmpty { listOf(hero.createStarterRelic()) }
            val potions = snapshot.potionIds.mapNotNull { PotionCatalog.createById(it) }

            val restoredPlayer = Player(
                heroClass = hero,
                maxHp = snapshot.maxHp,
                startingGold = snapshot.gold,
                initialDeck = deck,
                initialRelics = relics,
                initialPotions = potions
            ).apply {
                restoreVitality(snapshot.hp, snapshot.maxHp)
            }

            val restoredNodes = snapshot.mapNodes.mapNotNull { entry ->
                val nodeType = runCatching { NodeType.valueOf(entry.type) }.getOrNull() ?: return@mapNotNull null
                MapGenerator.createNode(
                    id = entry.id,
                    act = entry.act,
                    floor = entry.floor,
                    column = entry.column,
                    type = nodeType,
                    nextIds = entry.nextNodeIds
                )
            }.ifEmpty { MapGenerator.generateActMap(snapshot.currentAct, random) }

            val session = GameSession(
                player = restoredPlayer,
                initialMapNodes = restoredNodes,
                ascensionLevel = snapshot.ascensionLevel,
                random = random,
                applyAscensionStartPenalty = false
            )
            session._currentAct = snapshot.currentAct.coerceIn(1, 4)
            session._currentNodeId = snapshot.currentNodeId
            session._visitedNodeIds.clear()
            session._visitedNodeIds.addAll(snapshot.visitedNodeIds)
            session._acquiredKeys.clear()
            snapshot.acquiredKeys.forEach { keyName ->
                runCatching { ActKey.valueOf(keyName) }.getOrNull()?.let { session._acquiredKeys.add(it) }
            }
            session._enemiesDefeated = snapshot.enemiesDefeated
            session._cardRemovalCount = snapshot.cardRemovalCount

            val savedPhase = runCatching { SessionPhase.valueOf(snapshot.phase) }.getOrDefault(SessionPhase.MAP)
            when (savedPhase) {
                SessionPhase.REST -> session._phase = SessionPhase.REST
                SessionPhase.SHOP -> {
                    session._shopInventory = session.generateShopInventory()
                    session._phase = SessionPhase.SHOP
                }
                SessionPhase.EVENT -> {
                    val currentNode = restoredNodes.find { it.id == snapshot.currentNodeId }
                    val entry = currentNode?.enter(random, snapshot.ascensionLevel)
                    if (entry is NodeEntryResult.OpenEvent) {
                        session._activeEvent = entry.event
                        session._phase = SessionPhase.EVENT
                    } else {
                        session._phase = SessionPhase.MAP
                    }
                }
                SessionPhase.BATTLE -> {
                    val currentNode = restoredNodes.find { it.id == snapshot.currentNodeId }
                    val entry = currentNode?.enter(random, snapshot.ascensionLevel)
                    if (entry is NodeEntryResult.StartBattle) {
                        val battle = BattleEngine(player = restoredPlayer, enemy = entry.enemy, random = random)
                        battle.startBattle()
                        session._activeBattle = battle
                        session._phase = SessionPhase.BATTLE
                    } else {
                        session._phase = SessionPhase.MAP
                    }
                }
                else -> session._phase = SessionPhase.MAP
            }
            return session
        }
    }
}
