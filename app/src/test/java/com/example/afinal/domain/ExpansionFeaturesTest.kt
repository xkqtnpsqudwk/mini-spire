package com.example.afinal.domain

import com.example.afinal.domain.enemy.CenturionEnemy
import com.example.afinal.domain.enemy.CultistEnemy
import com.example.afinal.domain.enemy.DarkKnightElite
import com.example.afinal.domain.enemy.EnemyFactory
import com.example.afinal.domain.enemy.JawWormEnemy
import com.example.afinal.domain.enemy.OrbWalkerEnemy
import com.example.afinal.domain.enemy.ShadowAssassinElite
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.engine.GameSession
import com.example.afinal.domain.engine.SessionPhase
import com.example.afinal.domain.event.RandomEventCatalog
import com.example.afinal.domain.map.BossNode
import com.example.afinal.domain.map.EventNode
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.potion.FirePotion
import com.example.afinal.domain.potion.HealPotion
import com.example.afinal.domain.potion.PotionCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExpansionFeaturesTest {

    @Test
    fun potionsWorkInCombatAndOutOfCombatWithThreeSlotCap() {
        val player = Player(maxHp = 80, initialPotions = listOf(FirePotion(), HealPotion()))
        player.takeDirectDamage(30) // 50/80
        assertEquals(2, player.potions.size)

        // HealPotion works out of combat (+20% of 80 = +16 -> 66)
        val session = GameSession(player = player, random = Random(1))
        val healMsg = session.usePotion(1)
        assertNotNull(healMsg)
        assertEquals(66, player.hp)
        assertEquals(1, player.potions.size)

        // FirePotion deals 20 direct damage in combat
        val enemy = CultistEnemy(maxHp = 44)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()
        val fireMsg = engine.usePotion(0)
        assertNotNull(fireMsg)
        assertEquals(24, enemy.hp)
        assertEquals(0, player.potions.size)

        // 8 unique potions in catalog, max 3 slots
        assertEquals(8, PotionCatalog.all8Potions().map { it.id }.toSet().size)
        repeat(5) { player.addPotion(FirePotion()) }
        assertEquals(3, player.potions.size)
    }

    @Test
    fun mysteryEventNodeEntersEventPhaseAndResolvesCleanly() {
        assertEquals(10, RandomEventCatalog.allEvents().map { it.id }.toSet().size)
        val eventNode = EventNode("ev_1", floor = 1, column = 0, nextNodeIds = emptyList(), act = 1)
        val session = GameSession(initialMapNodes = listOf(eventNode), random = Random(3))

        assertTrue(session.selectMapNode("ev_1"))
        assertEquals(SessionPhase.EVENT, session.phase)
        val ev = session.activeEvent
        assertNotNull(ev)

        val lastOption = ev!!.options.last()
        val msg = session.resolveEventOption(lastOption.id)
        assertNotNull(msg)
        assertEquals(SessionPhase.MAP, session.phase)
    }

    @Test
    fun actSpecificMonstersAndAscensionFiveScalingWorkProperly() {
        assertTrue(EnemyFactory.createEliteEnemy(act = 2, floor = 8) is ShadowAssassinElite)
        assertTrue(EnemyFactory.createEliteEnemy(act = 3, floor = 8) is DarkKnightElite)

        val newMonsters = listOf(CultistEnemy(), JawWormEnemy(), CenturionEnemy(), OrbWalkerEnemy())
        assertEquals(4, newMonsters.map { it.spriteKey }.toSet().size)

        // Ascension 3 boosts Boss HP by 20% (140 -> 168)
        val normalBoss = EnemyFactory.createBossEnemy(act = 1, ascensionLevel = 0)
        val asc3Boss = EnemyFactory.createBossEnemy(act = 1, ascensionLevel = 3)
        assertEquals(140, normalBoss.maxHp)
        assertEquals(168, asc3Boss.maxHp)

        // Ascension 5 injects Spire's Bane curse at start of run
        val asc5Session = GameSession(ascensionLevel = 5, random = Random(1))
        assertTrue(asc5Session.player.masterDeck.any { it.cardId == "curse_ascender_bane" })

        // BossNode enters Boss Reward phase when defeated
        val bossNode = BossNode("boss_1", floor = 1, column = 1, act = 1)
        val bossSession = GameSession(initialMapNodes = listOf(bossNode), random = Random(1))
        assertTrue(bossSession.selectMapNode("boss_1"))
        bossSession.activeBattle!!.enemy.takeDirectDamage(500)
        bossSession.playCardInBattle(bossSession.activeBattle!!.deck.hand.first().instanceId)
        assertEquals(SessionPhase.BOSS_REWARD, bossSession.phase)
        assertNotNull(bossSession.pendingBossReward)
        assertEquals(3, bossSession.pendingBossReward!!.rareCardChoices.size)
        bossSession.proceedFromBossReward()
        assertEquals(2, bossSession.currentAct)
        assertEquals(SessionPhase.MAP, bossSession.phase)
    }
}
