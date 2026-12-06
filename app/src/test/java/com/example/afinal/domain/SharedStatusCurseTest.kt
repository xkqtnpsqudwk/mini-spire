package com.example.afinal.domain

import com.example.afinal.domain.card.ApotheosisCard
import com.example.afinal.domain.card.BlindCard
import com.example.afinal.domain.card.BurnStatusCard
import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.DazedStatusCard
import com.example.afinal.domain.card.DefendCard
import com.example.afinal.domain.card.FrostbiteStatusCard
import com.example.afinal.domain.card.HandOfGreedCard
import com.example.afinal.domain.card.NormalityCurseCard
import com.example.afinal.domain.card.PainCurseCard
import com.example.afinal.domain.card.PanaceaCard
import com.example.afinal.domain.card.ParasiteCurseCard
import com.example.afinal.domain.card.RegretCurseCard
import com.example.afinal.domain.card.SadisticNatureCard
import com.example.afinal.domain.card.ShadowShivCard
import com.example.afinal.domain.card.SpireBaneCurseCard
import com.example.afinal.domain.card.StatusAndCurseCatalog
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.card.TheBombCard
import com.example.afinal.domain.card.VoidStatusCard
import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.VulnerableEffect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SharedStatusCurseTest {

    @Test
    fun allSharedStatusAndCurseCardsExistWithUniqueIds() {
        val shared = CardCatalog.commonRewardFactories.map { it() }
        val statuses = StatusAndCurseCatalog.allStatusCards().map { it() }
        val curses = StatusAndCurseCatalog.allCurseCards().map { it() }

        assertEquals(30, shared.size)
        assertEquals(8, statuses.size)
        assertEquals(12, curses.size)

        val allIds = (shared + statuses + curses).map { it.cardId }.toSet()
        assertEquals(50, allIds.size)
    }

    @Test
    fun panaceaArtifactNegatesDebuffAndSadisticNatureDealsBonusDamage() {
        val panacea = PanaceaCard()
        val sadistic = SadisticNatureCard()
        val blind = BlindCard()
        val player = Player(maxHp = 80, initialDeck = listOf(panacea, sadistic, blind), initialRelics = emptyList())
        val enemy = SlimeEnemy(maxHp = 40)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        // Panacea grants 1 Artifact -> negates Vulnerable
        assertTrue(engine.playCard(panacea.instanceId))
        assertEquals(1, player.getStatusStacks("artifact"))
        assertFalse(player.addStatus(VulnerableEffect(2)))
        assertEquals(0, player.getStatusStacks("vulnerable"))
        assertEquals(0, player.getStatusStacks("artifact"))

        // Sadistic Nature deals 5 direct damage when Blind applies Weak
        assertTrue(engine.playCard(sadistic.instanceId))
        assertTrue(engine.playCard(blind.instanceId))
        assertEquals(35, enemy.hp)
    }

    @Test
    fun theBombDetonatesAfterThreeTurnsAndHandOfGreedGrantsGoldOnKill() {
        val bomb = TheBombCard()
        val player = Player(maxHp = 80, initialDeck = listOf(bomb), initialRelics = emptyList())
        val enemy = SlimeEnemy(maxHp = 60)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(bomb.instanceId))
        engine.endPlayerTurn() // 2 left
        assertEquals(60, enemy.hp)
        engine.endPlayerTurn() // 1 left
        assertEquals(60, enemy.hp)
        engine.endPlayerTurn() // 0 -> detonates for 40!
        assertEquals(20, enemy.hp)

        // Hand of Greed grants +20 gold when killing enemy
        val greed = HandOfGreedCard()
        val player2 = Player(startingGold = 100, initialDeck = listOf(greed), initialRelics = emptyList())
        val weakEnemy = SlimeEnemy(maxHp = 15)
        val engine2 = BattleEngine(player2, weakEnemy, random = Random(1))
        engine2.startBattle()
        assertTrue(engine2.playCard(greed.instanceId))
        assertEquals(120, player2.gold)
    }

    @Test
    fun apotheosisUpgradesEntireCombatDeck() {
        val apotheosis = ApotheosisCard()
        val strike = StrikeCard()
        val player = Player(maxEnergy = 3, initialDeck = listOf(apotheosis, strike), initialRelics = emptyList())
        val enemy = SlimeEnemy(maxHp = 50)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertTrue(engine.playCard(apotheosis.instanceId))
        assertTrue(engine.deck.hand.first().isUpgraded)
    }

    @Test
    fun statusCardsBurnVoidDazedAndFrostbiteBehaveCorrectly() {
        val burn = BurnStatusCard()
        val dazed = DazedStatusCard()
        val voidCard = VoidStatusCard()
        val frostbite = FrostbiteStatusCard()
        val defend = DefendCard() // 5 block -> reduced to 3 by Frostbite in hand

        val player = Player(
            maxHp = 80,
            maxEnergy = 3,
            initialDeck = listOf(burn, dazed, voidCard, frostbite, defend),
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 50)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        // Void drained 1 energy on draw -> 2 energy left
        assertEquals(2, player.energy)
        // Unplayable status cards cannot be played
        assertFalse(engine.playCard(burn.instanceId))
        assertFalse(engine.playCard(dazed.instanceId))

        // Frostbite reduces Defend block from 5 to 3
        assertTrue(engine.playCard(defend.instanceId))
        assertEquals(3, player.block)

        // End turn: Burn deals 2 direct HP damage; Dazed & Void exhaust via Ethereal
        val hpBeforeEnd = player.hp
        engine.endPlayerTurn()
        assertTrue(player.hp <= hpBeforeEnd - 2)
        assertTrue(engine.deck.exhaustPile.any { it.cardId == "status_dazed" })
        assertTrue(engine.deck.exhaustPile.any { it.cardId == "status_void" })
    }

    @Test
    fun curseCardsPainRegretNormalityParasiteAndSpireBaneWork() {
        // Pain + Normality
        val pain = PainCurseCard()
        val normality = NormalityCurseCard()
        val shivs = List(4) { ShadowShivCard() }
        val player = Player(
            maxHp = 80,
            initialDeck = listOf(pain, normality) + shivs,
            initialRelics = emptyList()
        )
        val enemy = SlimeEnemy(maxHp = 80)
        val engine = BattleEngine(player, enemy, random = Random(1), cardsPerTurn = 6)
        engine.startBattle()

        // Playing 3 shivs deals 3 Pain damage; 4th shiv is blocked by Normality!
        assertTrue(engine.playCard(shivs[0].instanceId))
        assertTrue(engine.playCard(shivs[1].instanceId))
        assertTrue(engine.playCard(shivs[2].instanceId))
        assertEquals(77, player.hp)
        assertFalse(engine.playCard(shivs[3].instanceId))

        // Parasite reduces maxHp by 3 when removed; SpireBane cannot be removed
        val parasite = ParasiteCurseCard()
        val bane = SpireBaneCurseCard()
        val player2 = Player(maxHp = 80, initialDeck = listOf(parasite, bane), initialRelics = emptyList())
        assertTrue(player2.removeCardFromMasterDeck(parasite.instanceId))
        assertEquals(77, player2.maxHp)
        assertFalse(player2.removeCardFromMasterDeck(bane.instanceId))
        assertEquals(1, player2.masterDeck.size)

        // Regret deals hand-size damage at turn end
        val regret = RegretCurseCard()
        val player3 = Player(maxHp = 80, initialDeck = listOf(regret, StrikeCard(), DefendCard()), initialRelics = emptyList())
        val enemy3 = SlimeEnemy(maxHp = 50)
        val engine3 = BattleEngine(player3, enemy3, random = Random(1))
        engine3.startBattle()
        engine3.endPlayerTurn() // 3 cards in hand -> Regret deals 3 + Slime attack 7 = 10
        assertEquals(70, player3.hp)
    }
}
