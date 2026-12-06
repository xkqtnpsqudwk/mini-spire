package com.example.afinal.domain

import com.example.afinal.domain.card.ShadowShivCard
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.enemy.CollectorBoss
import com.example.afinal.domain.enemy.GuardianBoss
import com.example.afinal.domain.enemy.SpireHeartBoss
import com.example.afinal.domain.enemy.TimeEaterBoss
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BossGimmickTest {

    @Test
    fun guardianBossShiftsIntoDefensiveModeAfter30Damage() {
        val boss = GuardianBoss(maxHp = 110)
        assertFalse(boss.isDefensiveMode)
        assertEquals("enemy_guardian", boss.activeSpriteKey)

        boss.takeDamage(20)
        assertFalse(boss.isDefensiveMode)

        boss.takeDamage(12) // total 32 >= 30 -> transforms!
        assertTrue(boss.isDefensiveMode)
        assertEquals("enemy_guardian_defensive", boss.activeSpriteKey)
        assertEquals(16, boss.block)
        assertEquals(3, boss.getStatusStacks("thorns"))

        // Lasts 2 enemy turns then shifts back
        boss.onTurnEnd()
        assertTrue(boss.isDefensiveMode)
        boss.onTurnEnd()
        assertFalse(boss.isDefensiveMode)
        assertEquals("enemy_guardian", boss.activeSpriteKey)
    }

    @Test
    fun collectorBossGathersSoulFlamesAndCanBeDisruptedWith15Damage() {
        val boss = CollectorBoss(maxHp = 150)
        assertEquals(0, boss.soulFlames)

        boss.onTurnEnd()
        boss.onTurnEnd()
        assertEquals(2, boss.soulFlames)

        // Dealing 15+ damage in one turn disrupts 1 Soul Flame stack
        boss.takeDamage(16)
        assertEquals(1, boss.soulFlames)
    }

    @Test
    fun timeEaterBossForcesTurnEndOnTwelfthCardPlayed() {
        val shivs = List(12) { ShadowShivCard() }
        val player = Player(maxHp = 80, initialDeck = shivs, initialRelics = emptyList())
        val boss = TimeEaterBoss(maxHp = 190)
        val engine = BattleEngine(player, boss, random = Random(1), cardsPerTurn = 6)
        engine.startBattle()

        assertEquals(1, engine.turnNumber)
        // Turn 1: play 6 cards from hand -> clock = 6
        engine.deck.hand.map { it.instanceId }.forEach { id ->
            assertTrue(engine.playCard(id))
        }
        assertEquals(6, boss.cardClock)
        engine.endPlayerTurn()
        assertEquals(2, engine.turnNumber)

        // Turn 2: play 5 cards -> clock = 11, still turn 2
        val turn2Hand = engine.deck.hand.map { it.instanceId }
        assertEquals(6, turn2Hand.size)
        for (i in 0 until 5) {
            assertTrue(engine.playCard(turn2Hand[i]))
        }
        assertEquals(2, engine.turnNumber)
        assertEquals(11, boss.cardClock)

        // 12th card triggers Time Warp -> forces end of turn -> turn 3 starts & boss gains Strength +2
        assertTrue(engine.playCard(turn2Hand[5]))
        assertEquals(3, engine.turnNumber)
        assertEquals(0, boss.cardClock)
        assertTrue(boss.getStatusStacks("strength") >= 2)
    }

    @Test
    fun spireHeartBossDealsBeatOfDeathAndCapsDamagePerTurnAt40() {
        val shiv = ShadowShivCard()
        val player = Player(maxHp = 80, initialDeck = listOf(shiv), initialRelics = emptyList())
        val boss = SpireHeartBoss(maxHp = 240)
        val engine = BattleEngine(player, boss, random = Random(1))
        engine.startBattle()

        // Beat of Death deals 1 damage when playing a card
        val hpBefore = player.hp
        assertTrue(engine.playCard(shiv.instanceId))
        assertEquals(hpBefore - 1, player.hp)

        // Invincible caps total HP loss per turn at 40 (already took 4 from shiv -> max 36 more)
        val extraLost = boss.takeDamage(100)
        assertEquals(36, extraLost)
        assertEquals(0, boss.remainingDamageCap)
        assertEquals(200, boss.hp)
    }
}
