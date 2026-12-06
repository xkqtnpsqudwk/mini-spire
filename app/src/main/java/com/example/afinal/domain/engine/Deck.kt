package com.example.afinal.domain.engine

import com.example.afinal.domain.card.Card
import kotlin.random.Random

/**
 * Encapsulates combat card piles: drawPile, hand, discardPile, and exhaustPile.
 * Supports Innate opening draw priority, Ethereal auto-exhaust, combat card injection,
 * and automatic reshuffling when drawing from an empty drawPile.
 */
class Deck(
    masterCards: List<Card>,
    private val random: Random = Random.Default
) {
    private val _drawPile: MutableList<Card> = buildInitialDrawPile(masterCards, random)
    private val _hand: MutableList<Card> = mutableListOf()
    private val _discardPile: MutableList<Card> = mutableListOf()
    private val _exhaustPile: MutableList<Card> = mutableListOf()

    val drawPile: List<Card> get() = _drawPile.toList()
    val hand: List<Card> get() = _hand.toList()
    val discardPile: List<Card> get() = _discardPile.toList()
    val exhaustPile: List<Card> get() = _exhaustPile.toList()

    fun draw(count: Int, maxHandSize: Int = 10): List<Card> {
        val drawn = mutableListOf<Card>()
        repeat(count) {
            if (_hand.size >= maxHandSize) return@repeat
            if (_drawPile.isEmpty()) {
                reshuffleDiscardIntoDraw()
            }
            if (_drawPile.isEmpty()) return@repeat
            val card = _drawPile.removeAt(0)
            _hand.add(card)
            drawn.add(card)
        }
        return drawn
    }

    fun findInHand(instanceId: String): Card? =
        _hand.find { it.instanceId == instanceId }

    fun addCardToHand(card: Card, maxHandSize: Int = 10): Boolean {
        return if (_hand.size < maxHandSize) {
            _hand.add(card)
            true
        } else {
            _discardPile.add(card)
            false
        }
    }

    fun addCardToDiscard(card: Card) {
        _discardPile.add(card)
    }

    fun addCardToDrawPile(card: Card) {
        _drawPile.add(card)
        _drawPile.shuffle(random)
    }

    fun addCardToTopOfDrawPile(card: Card) {
        _drawPile.add(0, card)
    }

    fun popTopDrawCard(): Card? {
        if (_drawPile.isEmpty()) reshuffleDiscardIntoDraw()
        if (_drawPile.isEmpty()) return null
        return _drawPile.removeAt(0)
    }

    fun moveTopDiscardToTopDraw(): Card? {
        if (_discardPile.isEmpty()) return null
        val card = _discardPile.removeAt(_discardPile.lastIndex)
        _drawPile.add(0, card)
        return card
    }

    fun moveHandCardToTopDraw(card: Card): Boolean {
        val removed = _hand.removeAll { it.instanceId == card.instanceId }
        if (removed) _drawPile.add(0, card)
        return removed
    }

    fun exhumeOneToHand(): Card? {
        val candidate = _exhaustPile.lastOrNull { it.cardId != "exhume" } ?: return null
        _exhaustPile.remove(candidate)
        addCardToHand(candidate)
        return candidate
    }

    fun upgradeHandCards(all: Boolean) {
        if (all) {
            upgradeListInPlace(_hand)
        } else {
            val idx = _hand.indexOfFirst { !it.isUpgraded && it.canBeUpgraded }
            if (idx != -1) _hand[idx] = _hand[idx].upgrade()
        }
    }

    fun moveHandCardAfterPlay(card: Card, forceExhaust: Boolean = false): Boolean {
        val removed = _hand.removeAll { it.instanceId == card.instanceId }
        if (!removed) return false
        if (card.exhaustOnPlay || forceExhaust) {
            _exhaustPile.add(card)
        } else {
            _discardPile.add(card)
        }
        return true
    }

    fun exhaustFromHand(card: Card): Boolean {
        val removed = _hand.removeAll { it.instanceId == card.instanceId }
        if (!removed) return false
        _exhaustPile.add(card)
        return true
    }

    fun discardFromHand(card: Card): Boolean {
        val removed = _hand.removeAll { it.instanceId == card.instanceId }
        if (!removed) return false
        _discardPile.add(card)
        return true
    }

    /**
     * Discards all cards remaining in hand; Ethereal cards exhaust instead.
     * Clears per-turn cost overrides on all cards.
     */
    fun discardHand(retainHand: Boolean = false) {
        if (retainHand) {
            val ethereals = _hand.filter { it.isEthereal }
            _hand.forEach { it.clearTurnCostOverride() }
            ethereals.forEach {
                _hand.remove(it)
                _exhaustPile.add(it)
            }
            return
        }
        for (card in _hand) {
            card.clearTurnCostOverride()
            if (card.isEthereal) {
                _exhaustPile.add(card)
            } else {
                _discardPile.add(card)
            }
        }
        _hand.clear()
    }

    fun moveHandCardToTopDrawAfterPlay(card: Card): Boolean {
        val removed = _hand.removeAll { it.instanceId == card.instanceId }
        if (!removed) return false
        _drawPile.add(0, card)
        return true
    }

    fun returnTopDiscardToHand(): Card? {
        if (_discardPile.isEmpty()) return null
        val card = _discardPile.removeAt(_discardPile.lastIndex)
        addCardToHand(card)
        return card
    }

    fun returnAllZeroCostFromDiscardToHand(): Int {
        val zeros = _discardPile.filter { it.isPlayable && it.cost == 0 }.toList()
        var moved = 0
        zeros.forEach { card ->
            if (_hand.size < 10) {
                _discardPile.remove(card)
                _hand.add(card)
                moved += 1
            }
        }
        return moved
    }

    fun seekFromDrawToHand(count: Int): Int {
        var moved = 0
        repeat(count) {
            if (_drawPile.isEmpty() || _hand.size >= 10) return@repeat
            val best = _drawPile.maxByOrNull { it.shopPrice } ?: return@repeat
            _drawPile.remove(best)
            _hand.add(best)
            moved += 1
        }
        return moved
    }

    fun rebootAndDraw(drawCount: Int): List<Card> {
        _drawPile.addAll(_hand)
        _hand.clear()
        _drawPile.addAll(_discardPile)
        _discardPile.clear()
        _drawPile.shuffle(random)
        return draw(drawCount)
    }

    fun shuffleDiscardIntoDraw() {
        reshuffleDiscardIntoDraw()
    }

    fun upgradeAllCardsInCombat() {
        upgradeListInPlace(_drawPile)
        upgradeListInPlace(_hand)
        upgradeListInPlace(_discardPile)
    }

    private fun upgradeListInPlace(list: MutableList<Card>) {
        for (i in list.indices) {
            val c = list[i]
            if (!c.isUpgraded && c.canBeUpgraded) {
                list[i] = c.upgrade()
            }
        }
    }

    private fun reshuffleDiscardIntoDraw() {
        if (_discardPile.isEmpty()) return
        _drawPile.addAll(_discardPile.shuffled(random))
        _discardPile.clear()
    }

    companion object {
        private fun buildInitialDrawPile(masterCards: List<Card>, random: Random): MutableList<Card> {
            val innate = masterCards.filter { it.isInnate }.shuffled(random)
            val rest = masterCards.filterNot { it.isInnate }.shuffled(random)
            return (innate + rest).toMutableList()
        }
    }
}
