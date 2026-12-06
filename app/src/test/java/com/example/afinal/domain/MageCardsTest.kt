package com.example.afinal.domain

import com.example.afinal.domain.card.AllForOneCard
import com.example.afinal.domain.card.ArcaneBoltCard
import com.example.afinal.domain.card.BiasedCognitionCard
import com.example.afinal.domain.card.BlizzardCard
import com.example.afinal.domain.card.BufferCard
import com.example.afinal.domain.card.CardAffiliation
import com.example.afinal.domain.card.ClawBeamCard
import com.example.afinal.domain.card.CoreSurgeCard
import com.example.afinal.domain.card.EchoFormCard
import com.example.afinal.domain.card.ElectrodynamicsCard
import com.example.afinal.domain.card.MageCardCatalog
import com.example.afinal.domain.card.MageDefendCard
import com.example.afinal.domain.card.SelfRepairCard
import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.engine.BattleOutcome
import com.example.afinal.domain.model.ArcaneMageHero
import com.example.afinal.domain.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MageCardsTest {

    @Test
    fun mageCatalogContainsAll75UniqueMageCardsAndUpgradesCleanly() {
        val cards = MageCardCatalog.all75MageFactories().map { it() }
        assertEquals(75, cards.size)
        assertEquals(75, cards.map { it.cardId }.toSet().size)
        assertEquals(75, cards.map { it.baseName }.toSet().size)
        assertTrue(cards.all { it.affiliation == CardAffiliation.MAGE })

        cards.forEach { card ->
            val upgraded = card.upgrade()
            assertTrue("${card.cardId} should upgrade cleanly", upgraded.isUpgraded)
        }
    }

    @Test
    fun echoFormReplaysFirstCardAndElectrodynamicsDealsTurnEndLightning() {
        val echo = EchoFormCard() // 3 cost
        val electro = ElectrodynamicsCard() // 2 cost -> 6 dmg at turn end
        val bolt = ArcaneBoltCard() // 1 cost -> 7 dmg, +3 block
        val player = Player(
            heroClass = ArcaneMageHero(),
            maxEnergy = 6,
            initialDeck = listOf(echo, electro, bolt),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 60)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(echo.instanceId))
        assertTrue(engine.playCard(electro.instanceId))
        engine.endPlayerTurn()
        // Turn 1 end: Electrodynamics dealt 6 damage -> enemy HP = 54
        assertEquals(54, enemy.hp)

        // Turn 2: Echo Form replays first card played (ArcaneBolt: 7x2 = 14 dmg, 3x2 = 6 block)
        val boltInHand = engine.deck.hand.first { it.cardId == "arcane_bolt" }
        assertTrue(engine.playCard(boltInHand.instanceId))
        assertEquals(40, enemy.hp)
        assertEquals(6, player.block)
    }

    @Test
    fun bufferNegatesHpLossAndCoreSurgeArtifactBlocksBiasDecay() {
        val buffer = BufferCard()
        val coreSurge = CoreSurgeCard() // Artifact 1
        val biased = BiasedCognitionCard() // +4 Strength, BiasDecay (blocked by Artifact!)
        val player = Player(
            heroClass = ArcaneMageHero(),
            maxHp = 68,
            maxEnergy = 6,
            initialDeck = listOf(buffer, coreSurge, biased),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 60)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(buffer.instanceId))
        assertTrue(engine.playCard(coreSurge.instanceId))
        assertTrue(engine.playCard(biased.instanceId))

        // Artifact negated BiasDecay -> strength stays 4 and bias_decay is 0
        assertEquals(4, player.getStatusStacks("strength"))
        assertEquals(0, player.getStatusStacks("bias_decay"))

        // Buffer negates full HP damage once
        val hpLost = player.takeDamage(30)
        assertEquals(0, hpLost)
        assertEquals(68, player.hp)
        assertEquals(0, player.getStatusStacks("buffer"))
    }

    @Test
    fun clawScalingAndAllForOneZeroCostRecursion() {
        val claw1 = ClawBeamCard()
        val claw2 = ClawBeamCard()
        val allForOne = AllForOneCard()
        val player = Player(
            heroClass = ArcaneMageHero(),
            maxEnergy = 5,
            initialDeck = listOf(claw1, claw2, allForOne),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 80)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(claw1.instanceId)) // 3 dmg
        assertTrue(engine.playCard(claw2.instanceId)) // 5 dmg
        assertEquals(72, enemy.hp)

        // All for One deals 10 dmg and pulls both 0-cost Claws back into hand
        assertTrue(engine.playCard(allForOne.instanceId))
        assertEquals(62, enemy.hp)
        assertEquals(2, engine.deck.hand.count { it.cardId == "claw_beam" })
    }

    @Test
    fun blizzardScalesWithBlockGainsAndSelfRepairHealsOnVictory() {
        val def1 = MageDefendCard()
        val def2 = MageDefendCard()
        val blizzard = BlizzardCard() // 2 * 2 = 4 dmg
        val selfRepair = SelfRepairCard() // +7 HP on victory
        val player = Player(
            heroClass = ArcaneMageHero(),
            maxHp = 68,
            maxEnergy = 6,
            initialDeck = listOf(def1, def2, blizzard, selfRepair),
            initialRelics = emptyList()
        )
        player.takeDirectDamage(20) // HP = 48
        val enemy = SlimeEnemy(maxHp = 4)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(selfRepair.instanceId))
        assertTrue(engine.playCard(def1.instanceId))
        assertTrue(engine.playCard(def2.instanceId))
        assertTrue(engine.playCard(blizzard.instanceId))

        assertEquals(BattleOutcome.VICTORY, engine.outcome)
        assertEquals(55, player.hp) // 48 + 7 from Self Repair
    }
}
