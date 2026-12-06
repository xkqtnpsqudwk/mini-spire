package com.example.afinal.domain.model

import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardType
import com.example.afinal.domain.enemy.Enemy
import com.example.afinal.domain.engine.Deck
import com.example.afinal.domain.status.StatusEffect
import com.example.afinal.domain.status.StrengthEffect
import kotlin.random.Random

/**
 * Facade passed to Cards, EnemyIntents, and Relics during combat so they can
 * execute actions without directly mutating internal BattleEngine state.
 */
class BattleContext(
    val player: Player,
    val enemy: Enemy,
    val deck: Deck,
    val random: Random = Random.Default,
    private val onLog: (String) -> Unit = {}
) {
    var cardsPlayedThisTurn: Int = 0
    var attacksPlayedThisTurn: Int = 0
    var skillsPlayedThisTurn: Int = 0
    var attacksPlayedInBattle: Int = 0
    var cardsDiscardedThisTurn: Int = 0
    var playerHpLossCountInBattle: Int = 0
    var clawBonusDamage: Int = 0
    var blockGainCountInBattle: Int = 0
    var powersPlayedInBattle: Int = 0

    fun dealAttackDamage(attacker: Combatant, defender: Combatant, baseDamage: Int): Int {
        var effectiveBase = baseDamage
        if (attacker === player) {
            val spellCharge = player.getStatusStacks("spell_charge")
            if (spellCharge > 0) {
                player.consumeStatusStacks("spell_charge", spellCharge)
                effectiveBase += spellCharge
            }
        }
        val outgoing = attacker.calculateOutgoingDamage(effectiveBase)
        val hpLost = defender.takeDamage(outgoing, attacker = attacker)
        if (defender === player && hpLost > 0) {
            playerHpLossCountInBattle += 1
            val staticDischarge = player.getStatusStacks("static_discharge")
            if (staticDischarge > 0 && attacker === enemy && enemy.isAlive) {
                val dmg = enemy.takeDirectDamage(staticDischarge)
                onLog("정전기 방전! ${enemy.name}에게 $dmg 번개 반격")
            }
        }
        onLog("${attacker.name}이(가) ${defender.name}에게 $outgoing 피해 (HP -$hpLost)")

        // Envenom: apply Poison whenever player attack deals HP damage
        if (attacker === player && defender === enemy && hpLost > 0 && enemy.isAlive) {
            val envenom = player.getStatusStacks("envenom")
            if (envenom > 0) {
                applyStatus(enemy, com.example.afinal.domain.status.PoisonEffect(envenom))
            }
        }
        // Venom Coat: next attack applies bonus Poison
        if (attacker === player && defender === enemy && enemy.isAlive) {
            val venomCoat = player.getStatusStacks("venom_coat")
            if (venomCoat > 0) {
                player.consumeStatusStacks("venom_coat", venomCoat)
                applyStatus(enemy, com.example.afinal.domain.status.PoisonEffect(venomCoat))
            }
        }
        return hpLost
    }

    /**
     * Self-damage caused by a player card effect (Hemokinesis, Bloodletting, Offering, Combust, Brutality).
     * Triggers Rupture (+Strength) and increments Blood for Blood cost reduction counter.
     */
    fun loseHpFromCard(amount: Int): Int {
        val lost = player.takeDirectDamage(amount)
        if (lost > 0) {
            playerHpLossCountInBattle += 1
            onLog("자해 효과! ${player.name} HP -$lost")
            val rupture = player.getStatusStacks("rupture")
            if (rupture > 0 && player.isAlive) {
                applyStatus(player, StrengthEffect(rupture))
            }
        }
        return lost
    }

    fun grantBlock(target: Combatant, amount: Int, ignoreNoBlock: Boolean = false) {
        var adjusted = amount
        if (target === player && !ignoreNoBlock) {
            val dex = player.getStatusStacks("dexterity")
            adjusted += dex
            val frostbiteCount = deck.hand.count { it.cardId == "status_frostbite" }
            if (frostbiteCount > 0) {
                adjusted = (adjusted - frostbiteCount * 2).coerceAtLeast(0)
            }
        }
        val before = target.block
        target.gainBlock(adjusted, ignoreNoBlock = ignoreNoBlock)
        val gained = target.block - before
        if (gained > 0) {
            onLog("${target.name} 방어도 +$gained")
            // Juggernaut & Blizzard counter: whenever player gains block
            if (target === player) {
                blockGainCountInBattle += 1
                val juggernaut = player.getStatusStacks("juggernaut")
                if (juggernaut > 0 && enemy.isAlive) {
                    val dmg = enemy.takeDirectDamage(juggernaut)
                    onLog("저거너트 발동! ${enemy.name}에게 $dmg 피해")
                }
            }
        }
    }

    fun applyStatus(target: Combatant, effect: StatusEffect) {
        val applied = target.addStatus(effect)
        if (!applied) {
            onLog("${target.name}이(가) 면역으로 ${effect.name}을(를) 무효화!")
            return
        }
        onLog("${target.name}에게 ${effect.name} ${effect.stacks} 부여")

        if (target === enemy && effect.isDebuff) {
            val sadistic = player.getStatusStacks("sadistic_nature")
            if (sadistic > 0 && enemy.isAlive) {
                val lost = enemy.takeDirectDamage(sadistic)
                onLog("가학적 본성 발동! ${enemy.name}에게 $lost 피해")
            }
        }
    }

    fun drawCards(count: Int) {
        if (player.getStatusStacks("no_draw_turn") > 0) return
        val drawn = deck.draw(count)
        if (drawn.isNotEmpty()) {
            onLog("카드 ${drawn.size}장 드로우")
            val evolve = player.getStatusStacks("evolve")
            var bonusDraws = 0
            drawn.forEach { card ->
                card.onDrawn(this)
                if (evolve > 0 && card.type == CardType.STATUS) {
                    bonusDraws += evolve
                }
            }
            if (bonusDraws > 0) {
                val extra = deck.draw(bonusDraws)
                extra.forEach { it.onDrawn(this) }
            }
        }
    }

    fun gainEnergy(amount: Int) {
        player.gainEnergy(amount)
        onLog("에너지 +$amount")
    }

    fun addCardToHand(card: Card) {
        deck.addCardToHand(card)
        onLog("${card.displayName} 손패에 추가")
    }

    fun addCardToDiscard(card: Card) {
        deck.addCardToDiscard(card)
        onLog("${card.displayName} 버린 더미에 추가")
    }

    fun addCardToDrawPile(card: Card) {
        deck.addCardToDrawPile(card)
        onLog("${card.displayName} 뽑을 더미에 추가")
    }

    fun notifyCardExhausted(card: Card) {
        card.onExhausted(this)
        val feelNoPain = player.getStatusStacks("feel_no_pain")
        if (feelNoPain > 0) {
            grantBlock(player, feelNoPain)
        }
        val darkEmbrace = player.getStatusStacks("dark_embrace")
        if (darkEmbrace > 0) {
            drawCards(darkEmbrace)
        }
    }

    fun exhaustFromHandWithHooks(card: Card): Boolean {
        val ok = deck.exhaustFromHand(card)
        if (ok) {
            onLog("${card.displayName} 소멸")
            notifyCardExhausted(card)
        }
        return ok
    }

    fun exhaustUpToFromHand(maxCount: Int): Int {
        val candidates = deck.hand.sortedBy { if (it.isPlayable) 1 else 0 }.take(maxCount)
        var count = 0
        candidates.forEach { card ->
            if (exhaustFromHandWithHooks(card)) {
                count += 1
            }
        }
        return count
    }

    fun exhaustNonAttacksFromHand(): Int {
        val candidates = deck.hand.filter { it.type != CardType.ATTACK }.toList()
        var count = 0
        candidates.forEach { card ->
            if (exhaustFromHandWithHooks(card)) {
                count += 1
            }
        }
        return count
    }

    fun exhaustAllHand(): Int {
        val candidates = deck.hand.toList()
        var count = 0
        candidates.forEach { card ->
            if (exhaustFromHandWithHooks(card)) {
                count += 1
            }
        }
        return count
    }

    /**
     * Discards up to [count] cards from hand (prioritizing Reflex/Tactician & unplayables)
     * and invokes [Card.onDiscarded] hooks polymorphically.
     */
    fun discardFromHand(count: Int): Int {
        val candidates = deck.hand
            .sortedBy {
                when {
                    it.cardId == "reflex" || it.cardId == "tactician" -> 0
                    !it.isPlayable -> 1
                    else -> 2
                }
            }
            .take(count)
        var discarded = 0
        candidates.forEach { card ->
            if (deck.discardFromHand(card)) {
                discarded += 1
                cardsDiscardedThisTurn += 1
                onLog("${card.displayName} 버림")
                card.onDiscarded(this)
            }
        }
        return discarded
    }

    fun discardAllHand(): Int {
        val all = deck.hand.toList()
        var discarded = 0
        all.forEach { card ->
            if (deck.discardFromHand(card)) {
                discarded += 1
                cardsDiscardedThisTurn += 1
                card.onDiscarded(this)
            }
        }
        return discarded
    }

    fun discardNonAttacksFromHand(): Int {
        val targets = deck.hand.filter { it.type != CardType.ATTACK }.toList()
        var discarded = 0
        targets.forEach { card ->
            if (deck.discardFromHand(card)) {
                discarded += 1
                cardsDiscardedThisTurn += 1
                card.onDiscarded(this)
            }
        }
        return discarded
    }

    fun shuffleDiscardIntoDraw() {
        deck.shuffleDiscardIntoDraw()
        onLog("버린 더미를 뽑을 더미에 섞었습니다")
    }

    fun upgradeAllCardsInCombat() {
        deck.upgradeAllCardsInCombat()
        onLog("전투 중 모든 카드가 강화되었습니다!")
    }

    fun capHandCosts(maxCost: Int, permanentForCombat: Boolean) {
        deck.hand.filter { it.isPlayable && it.cost > maxCost }.forEach { card ->
            if (permanentForCombat) {
                card.setCombatCostOverride(maxCost)
            } else {
                card.setTurnCostOverride(maxCost)
            }
        }
        onLog("손패 카드 비용 최대 ${maxCost}(으)로 감소")
    }

    fun reduceRandomHandCardCostToZero() {
        val target = deck.hand.filter { it.isPlayable && it.cost > 0 }.shuffled(random).firstOrNull()
        if (target != null) {
            target.setCombatCostOverride(0)
            onLog("${target.displayName} 비용이 0이 되었습니다")
        }
    }

    fun log(message: String) {
        onLog(message)
    }
}
