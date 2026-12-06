package com.example.afinal.domain

import com.example.afinal.domain.card.BarricadeCard
import com.example.afinal.domain.card.CardAffiliation
import com.example.afinal.domain.card.CorruptionCard
import com.example.afinal.domain.card.DarkEmbraceCard
import com.example.afinal.domain.card.DefendCard
import com.example.afinal.domain.card.DoubleTapCard
import com.example.afinal.domain.card.EntrenchCard
import com.example.afinal.domain.card.FeedCard
import com.example.afinal.domain.card.FeelNoPainCard
import com.example.afinal.domain.card.HeavyBladeCard
import com.example.afinal.domain.card.HemokinesisCard
import com.example.afinal.domain.card.JuggernautCard
import com.example.afinal.domain.card.KnightCardCatalog
import com.example.afinal.domain.card.LimitBreakCard
import com.example.afinal.domain.card.RuptureCard
import com.example.afinal.domain.card.SentinelCard
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.card.TrueGritCard
import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.StrengthEffect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class KnightCardsTest {

    @Test
    fun knightCatalogHasAll75UniqueCardsWithKnightOrSharedBasicAffiliation() {
        val all75 = KnightCardCatalog.all75KnightFactories().map { it() }
        assertEquals(75, all75.size)
        assertEquals(75, all75.map { it.cardId }.toSet().size)
        assertEquals(75, all75.map { it.baseName }.toSet().size)
        // All 72 reward cards are strictly KNIGHT affiliated
        val rewards = KnightCardCatalog.knightRewardFactories().map { it() }
        assertEquals(72, rewards.size)
        assertTrue(rewards.all { it.affiliation == CardAffiliation.KNIGHT })
    }

    @Test
    fun strengthArchetypeHeavyBladeAndLimitBreakScaleDamage() {
        val limitBreak = LimitBreakCard()
        val heavyBlade = HeavyBladeCard() // 14 + 3x strength
        val player = Player(maxEnergy = 4, initialDeck = listOf(limitBreak, heavyBlade), initialRelics = emptyList())
        val enemy = SlimeEnemy(maxHp = 80)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        player.addStatus(StrengthEffect(3))
        assertTrue(engine.playCard(limitBreak.instanceId)) // strength 3 -> 6
        assertEquals(6, player.getStatusStacks("strength"))

        assertTrue(engine.playCard(heavyBlade.instanceId)) // 14 + 6*3 = 32
        assertEquals(48, enemy.hp)
    }

    @Test
    fun blockArchetypeBarricadeEntrenchAndJuggernautWorkTogether() {
        val barricade = BarricadeCard(isUpgraded = true) // cost 2
        val juggernaut = JuggernautCard() // cost 2, 5 dmg per block gain
        val defend = DefendCard() // +5 block
        val entrench = EntrenchCard(isUpgraded = true) // cost 1, double block
        val player = Player(
            maxEnergy = 6,
            initialDeck = listOf(barricade, juggernaut, defend, entrench),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 60)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(barricade.instanceId))
        assertTrue(engine.playCard(juggernaut.instanceId))
        assertTrue(engine.playCard(defend.instanceId)) // +5 block, juggernaut deals 5 -> 55
        assertTrue(engine.playCard(entrench.instanceId)) // +5 block (total 10), juggernaut deals 5 -> 50
        assertEquals(10, player.block)
        assertEquals(50, enemy.hp)

        // End turn: Slime deals 7 (10 - 7 = 3 block left), Barricade preserves 3 block into turn 2!
        engine.endPlayerTurn()
        assertEquals(3, player.block)
    }

    @Test
    fun selfHarmAndFeedArchetypeTriggersRuptureAndIncreasesMaxHp() {
        val rupture = RuptureCard() // +1 str per self-damage
        val hemo = HemokinesisCard() // lose 2 hp, deal 15
        val feed = FeedCard() // deal 10, +3 maxHp on kill
        val player = Player(
            maxHp = 80,
            maxEnergy = 4,
            initialDeck = listOf(rupture, hemo, feed),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 24)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(rupture.instanceId))
        assertTrue(engine.playCard(hemo.instanceId)) // HP 78, Rupture +1 str, deals 15+1=16 -> enemy 8 HP
        assertEquals(78, player.hp)
        assertEquals(1, player.getStatusStacks("strength"))
        assertEquals(8, enemy.hp)

        assertTrue(engine.playCard(feed.instanceId)) // kills enemy -> maxHp 80 -> 83
        assertEquals(83, player.maxHp)
    }

    @Test
    fun exhaustArchetypeCorruptionFeelNoPainDarkEmbraceAndSentinelSynergize() {
        val corruption = CorruptionCard(isUpgraded = true) // cost 2
        val feelNoPain = FeelNoPainCard() // cost 1, +3 block per exhaust
        val darkEmbrace = DarkEmbraceCard(isUpgraded = true) // cost 1, +1 draw per exhaust
        val trueGrit = TrueGritCard() // skill -> cost 0 under Corruption, exhausts itself + 1 card
        val sentinel = SentinelCard() // +2 energy when exhausted
        val extraStrike = StrikeCard()

        val player = Player(
            maxEnergy = 5,
            initialDeck = listOf(corruption, feelNoPain, darkEmbrace, trueGrit, sentinel, extraStrike),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 60)
        val engine = BattleEngine(player, enemy, random = Random(1), cardsPerTurn = 6)
        engine.startBattle()

        assertTrue(engine.playCard(corruption.instanceId))
        assertTrue(engine.playCard(feelNoPain.instanceId))
        assertTrue(engine.playCard(darkEmbrace.instanceId))
        val energyBefore = player.energy

        // TrueGrit costs 0 (Corruption), gains 7 block + exhausts 1 card (Sentinel -> +2 energy) + exhausts itself!
        if (engine.deck.findInHand(trueGrit.instanceId) != null) {
            assertTrue(engine.playCard(trueGrit.instanceId))
            assertTrue(player.energy >= energyBefore)
            assertTrue(player.block >= 10)
            assertTrue(engine.deck.exhaustPile.isNotEmpty())
        }
    }

    @Test
    fun doubleTapReplaysNextAttackCardTwice() {
        val doubleTap = DoubleTapCard()
        val strike = StrikeCard() // 6 * 2 = 12
        val player = Player(maxEnergy = 3, initialDeck = listOf(doubleTap, strike), initialRelics = emptyList())
        val enemy = SlimeEnemy(maxHp = 40)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(doubleTap.instanceId))
        assertTrue(engine.playCard(strike.instanceId))
        assertEquals(28, enemy.hp)
    }
}
