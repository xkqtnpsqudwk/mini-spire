package com.example.afinal.domain

import com.example.afinal.domain.card.AThousandCutsCard
import com.example.afinal.domain.card.AccuracyCard
import com.example.afinal.domain.card.AcrobaticsCard
import com.example.afinal.domain.card.AfterImageCard
import com.example.afinal.domain.card.BladeDanceCard
import com.example.afinal.domain.card.CardAffiliation
import com.example.afinal.domain.card.CatalystCard
import com.example.afinal.domain.card.DeadlyPoisonCard
import com.example.afinal.domain.card.FootworkCard
import com.example.afinal.domain.card.ReflexCard
import com.example.afinal.domain.card.RogueCardCatalog
import com.example.afinal.domain.card.RogueDefendCard
import com.example.afinal.domain.card.ShadowShivCard
import com.example.afinal.domain.card.TacticianCard
import com.example.afinal.domain.card.WraithFormCard
import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.model.ShadowRogueHero
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RogueCardsTest {

    @Test
    fun rogueCatalogHasAll75UniqueRogueAffiliatedCards() {
        val all75 = RogueCardCatalog.all75RogueFactories().map { it() }
        assertEquals(75, all75.size)
        assertEquals(75, all75.map { it.cardId }.toSet().size)
        assertEquals(75, all75.map { it.baseName }.toSet().size)
        assertTrue(all75.all { it.affiliation == CardAffiliation.ROGUE })
    }

    @Test
    fun shivComboArchetypeAccuracyBladeDanceAfterImageAndThousandCuts() {
        val accuracy = AccuracyCard() // +4 shiv dmg
        val afterImage = AfterImageCard() // +1 block per card
        val cuts = AThousandCutsCard() // +1 dmg per card
        val bladeDance = BladeDanceCard() // adds 3 shivs
        val player = Player(
            heroClass = ShadowRogueHero(),
            maxEnergy = 6,
            initialDeck = listOf(accuracy, afterImage, cuts, bladeDance),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 80)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(accuracy.instanceId))
        assertTrue(engine.playCard(afterImage.instanceId))
        assertTrue(engine.playCard(cuts.instanceId))
        assertTrue(engine.playCard(bladeDance.instanceId))

        val shiv = engine.deck.hand.first { it is ShadowShivCard }
        val hpBefore = enemy.hp
        assertTrue(engine.playCard(shiv.instanceId))
        // Shiv deals 4 + 4(accuracy) = 8 + 1(Thousand Cuts) = 9
        assertEquals(hpBefore - 9, enemy.hp)
        assertTrue(player.block >= 2)
    }

    @Test
    fun poisonCatalystTriplesEnemyPoison() {
        val poison = DeadlyPoisonCard() // 5 poison
        val catalyst = CatalystCard(isUpgraded = true) // 3x poison -> 15
        val player = Player(
            heroClass = ShadowRogueHero(),
            maxEnergy = 3,
            initialDeck = listOf(poison, catalyst),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 80)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(poison.instanceId))
        assertEquals(5, enemy.getStatusStacks("poison"))
        assertTrue(engine.playCard(catalyst.instanceId))
        assertEquals(15, enemy.getStatusStacks("poison"))
    }

    @Test
    fun discardEngineTriggersTacticianAndReflex() {
        val acro = AcrobaticsCard() // draw 3, discard 1 (prioritizes Reflex/Tactician!)
        val tactician = TacticianCard() // +1 energy when discarded
        val player = Player(
            heroClass = ShadowRogueHero(),
            maxEnergy = 3,
            initialDeck = listOf(acro, tactician),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 50)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(acro.instanceId))
        // Acrobatics costs 1 (3 -> 2), discards Tactician -> +1 energy (2 -> 3)
        assertEquals(3, player.energy)
        assertTrue(engine.deck.discardPile.any { it.cardId == "tactician" })
    }

    @Test
    fun evasionArchetypeFootworkAndWraithFormCapDamageToOne() {
        val footwork = FootworkCard() // +2 dexterity
        val defend = RogueDefendCard() // 5 + 2 = 7 block
        val wraith = WraithFormCard() // intangible 2 turns
        val player = Player(
            heroClass = ShadowRogueHero(),
            maxHp = 70,
            maxEnergy = 5,
            initialDeck = listOf(footwork, defend, wraith),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 50)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(footwork.instanceId))
        assertTrue(engine.playCard(defend.instanceId))
        assertEquals(7, player.block)

        assertTrue(engine.playCard(wraith.instanceId))
        player.resetBlock()
        val hpLost = player.takeDamage(25)
        assertEquals(1, hpLost)
    }
}
