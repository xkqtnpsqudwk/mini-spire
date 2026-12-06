package com.example.afinal.domain.engine

import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardType
import com.example.afinal.domain.enemy.Enemy
import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.BombEffect
import kotlin.random.Random

enum class BattleOutcome {
    ONGOING,
    VICTORY,
    DEFEAT
}

/**
 * 순수 Kotlin 기반 턴제 전투 엔진 (Android 프레임워크 무의존).
 * - 턴 시작([beginPlayerTurn]): 방어도/에너지 초기화, 유물·파워(광전사·핵융합·편향 감쇠·창조적 지성 등) 훅 실행, 적 다음 의도 결정, 손패 드로우
 * - 카드/포션 사용([playCard], [usePotion]): 비용 계산(타락·역장), 소멸/반사 처리, 이중 시전(메아리의 형상·이중 타격·다중 시전·폭발·증폭) 및 유물·보스 기믹 훅 호출
 * - 턴 종료([endPlayerTurn]): 손패 잔류 효과(화상·후회·휘발성·균형 유지), 턴 종료 피해(연소·시한폭탄·전자기 역학), 적 의도 실행 및 승패 판정([checkOutcome])
 */
class BattleEngine(
    val player: Player,
    val enemy: Enemy,
    random: Random = Random.Default,
    private val cardsPerTurn: Int = 5
) {
    val deck: Deck = Deck(player.masterDeck, random)

    private var _turnNumber: Int = 0
    private var _outcome: BattleOutcome = BattleOutcome.ONGOING
    private val _combatLog: MutableList<String> = mutableListOf()

    val turnNumber: Int get() = _turnNumber
    val outcome: BattleOutcome get() = _outcome
    val combatLog: List<String> get() = _combatLog.toList()

    private val context: BattleContext = BattleContext(
        player = player,
        enemy = enemy,
        deck = deck,
        random = random,
        onLog = { message -> _combatLog.add(message) }
    )

    fun startBattle() {
        player.resetBlock()
        player.clearAllStatuses()
        enemy.resetBlock()
        enemy.clearAllStatuses()

        player.relics.forEach { it.onBattleStart(context) }
        beginPlayerTurn()
    }

    private fun beginPlayerTurn() {
        if (_outcome != BattleOutcome.ONGOING) return
        _turnNumber += 1
        context.cardsPlayedThisTurn = 0
        context.attacksPlayedThisTurn = 0
        context.skillsPlayedThisTurn = 0
        context.cardsDiscardedThisTurn = 0
        if (_turnNumber > 1) {
            player.onTurnStart()
        }
        player.refillEnergy()

        // Berserk + NextTurnEnergy (Flying Knee / Outmaneuver / Doppelganger)
        val berserk = player.getStatusStacks("berserk")
        if (berserk > 0) context.gainEnergy(berserk)

        val nextEnergy = player.getStatusStacks("next_turn_energy")
        if (nextEnergy > 0) {
            player.consumeStatusStacks("next_turn_energy", nextEnergy)
            context.gainEnergy(nextEnergy)
        }

        // Fusion: +1 energy per turn while active
        val fusion = player.getStatusStacks("fusion")
        if (fusion > 0) {
            player.consumeStatusStacks("fusion", 1)
            context.gainEnergy(1)
        }

        // Biased Cognition decay: -1 Strength each turn
        val biasDecay = player.getStatusStacks("bias_decay")
        if (biasDecay > 0) {
            player.reduceStrength(biasDecay)
        }

        // Phantasmal Killer activates double attack damage this turn
        val phantasmal = player.getStatusStacks("phantasmal_next")
        if (phantasmal > 0) {
            player.consumeStatusStacks("phantasmal_next", phantasmal)
            context.applyStatus(player, com.example.afinal.domain.status.DoubleDamageTurnEffect(1))
        }

        // Brutality + NextTurnDraw + ToolsOfTheTrade + MachineLearning
        val brutality = player.getStatusStacks("brutality")
        var bonusDraw = 0
        if (brutality > 0) {
            context.loseHpFromCard(brutality)
            bonusDraw += brutality
            checkOutcome()
            if (_outcome != BattleOutcome.ONGOING) return
        }
        val nextDraw = player.getStatusStacks("next_turn_draw")
        if (nextDraw > 0) {
            player.consumeStatusStacks("next_turn_draw", nextDraw)
            bonusDraw += nextDraw
        }
        val tools = player.getStatusStacks("tools_of_trade")
        if (tools > 0) bonusDraw += tools
        val machineLearning = player.getStatusStacks("machine_learning")
        if (machineLearning > 0) bonusDraw += machineLearning

        player.relics.forEach { it.onTurnStart(context, _turnNumber) }
        enemy.onPlayerTurnStart(context)
        enemy.prepareNextIntent()
        context.drawCards(cardsPerTurn + bonusDraw)
        if (tools > 0) {
            context.discardFromHand(tools)
        }
        // Creative AI: add random Mage power cards to hand at turn start
        val creativeAi = player.getStatusStacks("creative_ai")
        repeat(creativeAi) {
            context.addCardToHand(com.example.afinal.domain.card.MageCardCatalog.randomMagePowerCard(context.random))
        }
        _combatLog.add("--- 턴 $_turnNumber 시작 ---")
    }

    /**
     * Plays a card from hand by its [instanceId].
     */
    fun playCard(instanceId: String): Boolean {
        if (_outcome != BattleOutcome.ONGOING) return false
        val card: Card = deck.findInHand(instanceId) ?: return false
        if (!card.canBePlayed(context)) return false

        if (deck.hand.any { it.cardId == "curse_normality" } && context.cardsPlayedThisTurn >= 3) {
            _combatLog.add("평범함 저주로 인해 이번 턴에는 3장까지만 사용할 수 있습니다!")
            return false
        }

        // Corruption makes all Skill cards cost 0 and exhaust on play; Force Field costs -1 per power played
        val corruptedSkill = card.type == CardType.SKILL && player.getStatusStacks("corruption") > 0
        val effectiveCost = when {
            corruptedSkill -> 0
            card.cardId == "force_field" -> (card.cost - context.powersPlayedInBattle).coerceAtLeast(0)
            else -> card.cost
        }
        if (!player.spendEnergy(effectiveCost)) return false

        val exhausted = card.exhaustOnPlay || corruptedSkill
        val reboundActive = !exhausted && player.getStatusStacks("rebound") > 0
        if (reboundActive) {
            player.consumeStatusStacks("rebound", 1)
            deck.moveHandCardToTopDrawAfterPlay(card)
        } else {
            deck.moveHandCardAfterPlay(card, forceExhaust = exhausted)
        }
        context.cardsPlayedThisTurn += 1
        if (card.type == CardType.ATTACK) {
            context.attacksPlayedThisTurn += 1
            context.attacksPlayedInBattle += 1
        }
        if (card.type == CardType.SKILL) context.skillsPlayedThisTurn += 1
        if (card.type == CardType.POWER) context.powersPlayedInBattle += 1
        _combatLog.add("${card.displayName} 사용 (에너지 $effectiveCost)")

        val echoFormBefore = player.getStatusStacks("echo_form")
        val doubleTapBefore = player.getStatusStacks("double_tap")
        val multiCastBefore = player.getStatusStacks("multi_cast")
        val burstBefore = player.getStatusStacks("burst")
        val amplifyBefore = player.getStatusStacks("amplify")

        card.play(context)

        // Echo Form: replay first N cards played each turn (only if active before this card)
        if (echoFormBefore > 0 && context.cardsPlayedThisTurn <= echoFormBefore && enemy.isAlive) {
            _combatLog.add("메아리의 형상 발동! ${card.displayName} 재발동")
            card.play(context)
        }

        // Double Tap: replay Attack card a second time
        if (card.type == CardType.ATTACK && doubleTapBefore > 0 && enemy.isAlive) {
            player.consumeStatusStacks("double_tap", 1)
            _combatLog.add("이중 타격 발동! ${card.displayName} 재발동")
            card.play(context)
        }

        // Multi-Cast: replay next Attack card extra times
        if (card.type == CardType.ATTACK && multiCastBefore > 0 && enemy.isAlive) {
            player.consumeStatusStacks("multi_cast", multiCastBefore)
            repeat(multiCastBefore) {
                if (enemy.isAlive) card.play(context)
            }
            _combatLog.add("다중 시전 발동! ${card.displayName} ${multiCastBefore + 1}회 시전")
        }

        // Burst: replay Skill card a second time
        if (card.type == CardType.SKILL && burstBefore > 0 && enemy.isAlive) {
            player.consumeStatusStacks("burst", 1)
            _combatLog.add("폭발 연쇄 발동! ${card.displayName} 재발동")
            card.play(context)
        }

        // Amplify: replay Power card a second time
        if (card.type == CardType.POWER && amplifyBefore > 0) {
            player.consumeStatusStacks("amplify", 1)
            _combatLog.add("주문 증폭 발동! ${card.displayName} 재발동")
            card.play(context)
        }

        // Heatsinks: draw cards whenever a Power card is played
        if (card.type == CardType.POWER) {
            val heatsinks = player.getStatusStacks("heatsinks")
            if (heatsinks > 0) context.drawCards(heatsinks)
        }

        // Rage: gain block whenever an Attack card is played
        if (card.type == CardType.ATTACK) {
            val rage = player.getStatusStacks("rage")
            if (rage > 0) context.grantBlock(player, rage)
        }

        // After Image: gain block whenever ANY card is played
        val afterImage = player.getStatusStacks("after_image")
        if (afterImage > 0) context.grantBlock(player, afterImage, ignoreNoBlock = true)

        // A Thousand Cuts: deal direct damage whenever ANY card is played
        val thousandCuts = player.getStatusStacks("thousand_cuts")
        if (thousandCuts > 0 && enemy.isAlive) enemy.takeDirectDamage(thousandCuts)

        // Choke on enemy: enemy loses HP whenever player plays a card
        val choke = enemy.getStatusStacks("choke")
        if (choke > 0 && enemy.isAlive) enemy.takeDirectDamage(choke)

        if (exhausted) {
            context.notifyCardExhausted(card)
        }

        // Trigger hand-reactive cards (e.g., Pain curse) & Relic card-played hooks
        deck.hand.toList().forEach { inHand ->
            inHand.onOtherCardPlayedWhileInHand(card, context)
        }
        player.relics.forEach { it.onCardPlayed(card, context) }

        checkOutcome()
        if (_outcome != BattleOutcome.ONGOING) return true

        val forceEndTurn = enemy.onPlayerCardPlayed(card, context)
        checkOutcome()
        if (forceEndTurn && _outcome == BattleOutcome.ONGOING) {
            endPlayerTurn()
        }
        return true
    }

    fun usePotion(slotIndex: Int): String? {
        if (_outcome != BattleOutcome.ONGOING) return null
        val potion = player.removePotionAt(slotIndex) ?: return null
        val summary = potion.useInBattle(context)
        checkOutcome()
        return summary
    }

    fun endPlayerTurn() {
        if (_outcome != BattleOutcome.ONGOING) return

        deck.hand.toList().forEach { card ->
            if (_outcome == BattleOutcome.ONGOING) {
                card.onTurnEndInHand(context)
                checkOutcome()
            }
        }
        if (_outcome != BattleOutcome.ONGOING) return

        // Ethereal cards in hand trigger exhaust hooks when discarded; Equilibrium retains hand
        val ethereals = deck.hand.filter { it.isEthereal }
        val retainHand = player.getStatusStacks("retain_hand_turn") > 0
        deck.discardHand(retainHand = retainHand)
        ethereals.forEach { context.notifyCardExhausted(it) }

        // Ball Lightning & Electrodynamics: turn-end lightning damage
        val turnLightning = player.getStatusStacks("turn_end_lightning") + player.getStatusStacks("electrodynamics")
        if (turnLightning > 0 && enemy.isAlive) {
            val dmg = enemy.takeDirectDamage(turnLightning)
            _combatLog.add("번개 방전! ${enemy.name}에게 $dmg 피해")
            checkOutcome()
            if (_outcome != BattleOutcome.ONGOING) return
        }

        // Arcane Capacitor: turn-end block & strength
        val capBlock = player.getStatusStacks("capacitor_block")
        if (capBlock > 0) context.grantBlock(player, capBlock, ignoreNoBlock = true)
        val capStr = player.getStatusStacks("capacitor_strength")
        if (capStr > 0) context.applyStatus(player, com.example.afinal.domain.status.StrengthEffect(capStr))

        // Combust: lose 1 HP and deal stacks damage to enemy at turn end
        val combust = player.getStatusStacks("combust")
        if (combust > 0 && enemy.isAlive) {
            context.loseHpFromCard(1)
            val dmg = enemy.takeDirectDamage(combust)
            _combatLog.add("연소 발동! ${enemy.name}에게 $dmg 피해")
            checkOutcome()
            if (_outcome != BattleOutcome.ONGOING) return
        }

        // Tick The Bomb countdowns on player
        val bombs = player.statusEffects.filterIsInstance<BombEffect>()
        bombs.forEach { bomb ->
            if (bomb.tickAndShouldDetonate() && enemy.isAlive) {
                val lost = enemy.takeDirectDamage(bomb.damage)
                _combatLog.add("시한폭탄 폭발! ${enemy.name}에게 $lost 피해!")
            }
        }
        player.pruneExpiredStatuses()
        checkOutcome()
        if (_outcome != BattleOutcome.ONGOING) return

        // Relic turn-end hooks (e.g., Orichalcum)
        player.relics.forEach { it.onTurnEnd(context) }

        player.onTurnEnd()
        checkOutcome()
        if (_outcome != BattleOutcome.ONGOING) return

        // Enemy turn
        enemy.onTurnStart()
        enemy.executeIntent(context)
        checkOutcome()
        if (_outcome != BattleOutcome.ONGOING) return

        enemy.onTurnEnd()
        checkOutcome()
        if (_outcome != BattleOutcome.ONGOING) return

        beginPlayerTurn()
    }

    private fun checkOutcome() {
        when {
            !enemy.isAlive -> {
                _outcome = BattleOutcome.VICTORY
                val selfRepair = player.getStatusStacks("self_repair")
                if (selfRepair > 0) {
                    player.heal(selfRepair)
                }
                player.clearAllStatuses()
                player.resetBlock()
                player.relics.forEach { it.onBattleEnd(player) }
                player.masterDeck.forEach { it.onBattleEndInDeck(player) }
                _combatLog.add("${enemy.name} 처치! 승리!")
            }
            !player.isAlive -> {
                _outcome = BattleOutcome.DEFEAT
                _combatLog.add("${player.name}이(가) 쓰러졌습니다...")
            }
        }
    }
}
