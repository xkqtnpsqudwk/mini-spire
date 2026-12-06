package com.example.afinal.domain.model

import com.example.afinal.domain.card.Card
import com.example.afinal.domain.potion.Potion
import com.example.afinal.domain.potion.PotionCatalog
import com.example.afinal.domain.relic.Relic

/**
 * Player character extending [Combatant].
 * Encapsulates energy, gold, master deck, and collected relics.
 */
class Player(
    val heroClass: HeroClass = IronKnightHero(),
    name: String = heroClass.name,
    maxHp: Int = heroClass.maxHp,
    maxEnergy: Int = heroClass.maxEnergy,
    startingGold: Int = 99,
    initialDeck: List<Card> = heroClass.createStarterDeck(),
    initialRelics: List<Relic> = listOf(heroClass.createStarterRelic()),
    initialPotions: List<Potion> = emptyList()
) : Combatant(
    name = name,
    spriteKey = heroClass.spriteKey,
    maxHp = maxHp
) {
    private val _maxEnergy: Int = maxEnergy.coerceAtLeast(1)
    private var _energy: Int = _maxEnergy
    private var _gold: Int = startingGold.coerceAtLeast(0)
    private val _masterDeck: MutableList<Card> = initialDeck.toMutableList()
    private val _relics: MutableList<Relic> = initialRelics.toMutableList()
    private val _potions: MutableList<Potion> = initialPotions.take(PotionCatalog.MAX_POTION_SLOTS).toMutableList()

    val maxEnergy: Int get() = _maxEnergy
    val energy: Int get() = _energy
    val gold: Int get() = _gold
    val masterDeck: List<Card> get() = _masterDeck.toList()
    val relics: List<Relic> get() = _relics.toList()
    val potions: List<Potion> get() = _potions.toList()
    val hasPotionSpace: Boolean get() = _potions.size < PotionCatalog.MAX_POTION_SLOTS

    fun refillEnergy() {
        _energy = _maxEnergy
    }

    fun gainEnergy(amount: Int) {
        if (amount > 0) {
            _energy += amount
        }
    }

    fun drainEnergy(amount: Int) {
        if (amount > 0) {
            _energy = (_energy - amount).coerceAtLeast(0)
        }
    }

    fun spendEnergy(cost: Int): Boolean {
        if (cost < 0 || _energy < cost) return false
        _energy -= cost
        return true
    }

    fun addGold(amount: Int) {
        if (amount > 0) {
            _gold += amount
        }
    }

    fun loseGold(amount: Int) {
        if (amount > 0) {
            _gold = (_gold - amount).coerceAtLeast(0)
        }
    }

    fun spendGold(amount: Int): Boolean {
        if (amount < 0 || _gold < amount) return false
        _gold -= amount
        return true
    }

    fun addCardToMasterDeck(card: Card) {
        _masterDeck.add(card)
    }

    fun removeCardFromMasterDeck(instanceId: String): Boolean {
        val target = _masterDeck.find { it.instanceId == instanceId } ?: return false
        if (!target.canBeRemovedAtShop) return false
        val removed = _masterDeck.removeAll { it.instanceId == instanceId }
        if (removed) {
            target.onRemovedFromMasterDeck(this)
        }
        return removed
    }

    fun upgradeCardInMasterDeck(instanceId: String): Boolean {
        val index = _masterDeck.indexOfFirst { it.instanceId == instanceId && !it.isUpgraded && it.canBeUpgraded }
        if (index == -1) return false
        _masterDeck[index] = _masterDeck[index].upgrade()
        return true
    }

    fun addRelic(relic: Relic): Boolean {
        if (_relics.any { it.id == relic.id }) return false
        _relics.add(relic)
        return true
    }

    fun hasRelic(relicId: String): Boolean = _relics.any { it.id == relicId }

    fun addPotion(potion: Potion): Boolean {
        if (_potions.size >= PotionCatalog.MAX_POTION_SLOTS) return false
        _potions.add(potion)
        return true
    }

    fun removePotionAt(index: Int): Potion? {
        if (index !in _potions.indices) return null
        return _potions.removeAt(index)
    }

    fun calculateModifiedGoldReward(baseGold: Int): Int {
        var total = baseGold
        for (relic in _relics) {
            total = relic.modifyGoldReward(total)
        }
        return total
    }
}
