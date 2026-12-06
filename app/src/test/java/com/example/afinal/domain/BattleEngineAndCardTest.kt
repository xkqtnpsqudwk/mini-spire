package com.example.afinal.domain

import com.example.afinal.domain.card.AdrenalineCard
import com.example.afinal.domain.card.BashCard
import com.example.afinal.domain.card.BodySlamCard
import com.example.afinal.domain.card.DefendCard
import com.example.afinal.domain.card.InflameCard
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.engine.BattleOutcome
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.relic.AnchorRelic
import com.example.afinal.domain.relic.BurningBloodRelic
import com.example.afinal.domain.relic.GoldenIdolRelic
import com.example.afinal.domain.relic.LanternRelic
import com.example.afinal.domain.relic.VajraRelic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BattleEngineAndCardTest {

    @Test
    fun startBattleAppliesRelicsAndDrawsInitialHand() {
        val player = Player(
            maxHp = 70,
            initialRelics = listOf(BurningBloodRelic(), AnchorRelic(), LanternRelic(), VajraRelic())
        )
        val enemy = SlimeEnemy(maxHp = 35)
        val engine = BattleEngine(player, enemy, random = Random(42))

        engine.startBattle()

        assertEquals(1, engine.turnNumber)
        assertEquals(10, player.block) // Anchor
        assertEquals(4, player.energy) // 3 base + 1 Lantern on turn 1
        assertEquals(1, player.getStatusStacks("strength")) // Vajra
        assertEquals(5, engine.deck.hand.size)
        assertEquals(BattleOutcome.ONGOING, engine.outcome)
    }

    @Test
    fun polymorphicCardPlayPowerExhaustsAndBodySlamUsesBlock() {
        val inflame = InflameCard()
        val defend = DefendCard(isUpgraded = true) // +8 block
        val bodySlam = BodySlamCard(isUpgraded = true) // 0 cost, damage = block
        val adrenaline = AdrenalineCard() // 0 cost, +1 energy, +1 draw, exhaust
        val strike = StrikeCard()

        val player = Player(
            maxHp = 60,
            maxEnergy = 3,
            initialDeck = listOf(inflame, defend, bodySlam, adrenaline, strike),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 40)
        val engine = BattleEngine(player, enemy, random = Random(7))
        engine.startBattle()

        assertTrue(engine.playCard(inflame.instanceId)) // cost 1 -> energy 2, strength +2, exhausts
        assertEquals(2, player.getStatusStacks("strength"))
        assertTrue(engine.deck.exhaustPile.any { it.instanceId == inflame.instanceId })

        assertTrue(engine.playCard(defend.instanceId)) // cost 1 -> energy 1, block 8
        assertEquals(8, player.block)

        assertTrue(engine.playCard(bodySlam.instanceId)) // cost 0 -> deals 8 + 2(strength) = 10
        assertEquals(30, enemy.hp)

        assertTrue(engine.playCard(adrenaline.instanceId)) // cost 0 -> energy 2, exhausts
        assertEquals(2, player.energy)
        assertEquals(2, engine.deck.exhaustPile.size)
    }

    @Test
    fun insufficientEnergyPreventsCardPlay() {
        val bash1 = BashCard() // cost 2
        val bash2 = BashCard() // cost 2
        val player = Player(
            maxEnergy = 3,
            initialDeck = listOf(bash1, bash2),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 50)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(bash1.instanceId))
        assertEquals(1, player.energy)
        assertFalse(engine.playCard(bash2.instanceId))
        assertEquals(1, player.energy)
    }

    @Test
    fun enemyExecutesIntentOnEndTurnAndBurningBloodHealsOnVictory() {
        val strike1 = StrikeCard(isUpgraded = true) // 9
        val strike2 = StrikeCard(isUpgraded = true) // 9
        val player = Player(
            maxHp = 60,
            initialDeck = listOf(strike1, strike2),
            initialRelics = listOf(BurningBloodRelic(), GoldenIdolRelic())
        )
        val enemy = SlimeEnemy(maxHp = 15)
        val engine = BattleEngine(player, enemy, random = Random(3))
        engine.startBattle()

        // End turn 1 without blocking -> Slime turn 1 intent is Attack(7)
        engine.endPlayerTurn()
        assertEquals(53, player.hp)
        assertEquals(2, engine.turnNumber)

        // Kill enemy on turn 2 -> BurningBlood heals +6 (53 -> 59)
        assertTrue(engine.playCard(strike1.instanceId))
        assertTrue(engine.playCard(strike2.instanceId))
        assertEquals(BattleOutcome.VICTORY, engine.outcome)
        assertEquals(59, player.hp)

        // GoldenIdol boosts 20 -> 25
        assertEquals(25, player.calculateModifiedGoldReward(20))
    }
}
