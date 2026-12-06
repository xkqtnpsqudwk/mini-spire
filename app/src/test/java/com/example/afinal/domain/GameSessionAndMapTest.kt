package com.example.afinal.domain

import com.example.afinal.domain.card.ArcaneBoltCard
import com.example.afinal.domain.card.BashCard
import com.example.afinal.domain.card.CardVfxStyle
import com.example.afinal.domain.card.ReaperCard
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.card.TwinStrikeCard
import com.example.afinal.domain.enemy.CollectorBoss
import com.example.afinal.domain.enemy.EnemyFactory
import com.example.afinal.domain.enemy.GuardianBoss
import com.example.afinal.domain.enemy.SpireHeartBoss
import com.example.afinal.domain.enemy.TimeEaterBoss
import com.example.afinal.domain.engine.ActKey
import com.example.afinal.domain.engine.GameSession
import com.example.afinal.domain.engine.SessionPhase
import com.example.afinal.domain.map.MapGenerator
import com.example.afinal.domain.map.NodeType
import com.example.afinal.domain.map.RestNode
import com.example.afinal.domain.map.ShopNode
import com.example.afinal.domain.model.ArcaneMageHero
import com.example.afinal.domain.model.IronKnightHero
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.model.ShadowRogueHero
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameSessionAndMapTest {

    @Test
    fun mapGeneratorCreatesSeventeenFloorsWithZeroConsecutiveRestNodesAcrossAllActs() {
        for (act in 1..4) {
            val map = MapGenerator.generateActMap(act, Random(100 + act))
            assertTrue(map.any { it.floor == 1 && it.type == NodeType.BATTLE })
            assertEquals(1, map.count { it.floor == 16 && it.type == NodeType.REST })
            assertEquals(1, map.count { it.floor == 17 && it.type == NodeType.BOSS })

            val byId = map.associateBy { it.id }
            map.filter { it.floor < 17 }.forEach { node ->
                assertTrue("Node ${node.id} must have outgoing edges", node.nextNodeIds.isNotEmpty())
                node.nextNodeIds.forEach { targetId ->
                    val target = byId[targetId]
                    assertNotNull("Edge $targetId must exist", target)
                    if (node.type == NodeType.REST) {
                        assertFalse(
                            "RestNode ${node.id} must never connect to RestNode $targetId",
                            target!!.type == NodeType.REST
                        )
                    }
                }
            }
        }
    }

    @Test
    fun eachActHasDistinctFinalBossAndHeroClassesHaveDistinctTraits() {
        assertTrue(EnemyFactory.createBossEnemy(1) is GuardianBoss)
        assertTrue(EnemyFactory.createBossEnemy(2) is CollectorBoss)
        assertTrue(EnemyFactory.createBossEnemy(3) is TimeEaterBoss)
        assertTrue(EnemyFactory.createBossEnemy(4) is SpireHeartBoss)

        val knight = Player(heroClass = IronKnightHero())
        val rogue = Player(heroClass = ShadowRogueHero())
        val mage = Player(heroClass = ArcaneMageHero())

        assertEquals("char_player", knight.spriteKey)
        assertEquals("char_rogue", rogue.spriteKey)
        assertEquals("char_mage", mage.spriteKey)
        assertTrue(knight.hasRelic("burning_blood"))
        assertTrue(rogue.hasRelic("venom_fang"))
        assertTrue(mage.hasRelic("arcane_crystal"))

        // Verify strict separation: no class ever drafts another class's exclusive cards
        val knightPool = (com.example.afinal.domain.card.CardCatalog.commonRewardFactories + knight.heroClass.classRewardFactories()).map { it() }
        val roguePool = (com.example.afinal.domain.card.CardCatalog.commonRewardFactories + rogue.heroClass.classRewardFactories()).map { it() }
        val magePool = (com.example.afinal.domain.card.CardCatalog.commonRewardFactories + mage.heroClass.classRewardFactories()).map { it() }

        assertTrue(knightPool.all { it.affiliation == com.example.afinal.domain.card.CardAffiliation.SHARED || it.affiliation == com.example.afinal.domain.card.CardAffiliation.KNIGHT })
        assertTrue(roguePool.all { it.affiliation == com.example.afinal.domain.card.CardAffiliation.SHARED || it.affiliation == com.example.afinal.domain.card.CardAffiliation.ROGUE })
        assertTrue(magePool.all { it.affiliation == com.example.afinal.domain.card.CardAffiliation.SHARED || it.affiliation == com.example.afinal.domain.card.CardAffiliation.MAGE })
    }

    @Test
    fun attackCardsHaveDistinctPolymorphicVfxStyles() {
        val cards = listOf(
            StrikeCard(),
            BashCard(),
            TwinStrikeCard(),
            ReaperCard(),
            ArcaneBoltCard(),
            com.example.afinal.domain.card.WhirlwindCard(),
            com.example.afinal.domain.card.ExecuteCard(),
            com.example.afinal.domain.card.LightningChainCard(),
            com.example.afinal.domain.card.MeteorStrikeCard(),
            com.example.afinal.domain.card.SmokeBombCard(),
            com.example.afinal.domain.card.FrostArmorCard(),
            com.example.afinal.domain.card.DemonFormCard(),
            com.example.afinal.domain.card.PoisonNovaPowerCard()
        )
        // Every card above must have its own distinct VFX sheet!
        val distinctVfx = cards.map { it.vfxStyle }.toSet()
        assertEquals(cards.size, distinctVfx.size)
    }

    @Test
    fun restSiteHealsUpgradesAndForgesRedKeyInAct1() {
        val player = Player(maxHp = 80)
        player.takeDamage(30) // 50/80 HP

        val r1 = RestNode("r1", floor = 1, column = 0, nextNodeIds = listOf("r2"), act = 1)
        val r2 = RestNode("r2", floor = 2, column = 0, nextNodeIds = listOf("r3"), act = 1)
        val r3 = RestNode("r3", floor = 3, column = 0, nextNodeIds = emptyList(), act = 1)
        val session = GameSession(player = player, initialMapNodes = listOf(r1, r2, r3))

        assertTrue(session.selectMapNode("r1"))
        assertEquals(24, session.restHeal())
        assertEquals(74, player.hp)

        assertTrue(session.selectMapNode("r2"))
        val strikeId = player.masterDeck.first { !it.isUpgraded }.instanceId
        assertTrue(session.restUpgradeCard(strikeId))
        assertTrue(player.masterDeck.first { it.instanceId == strikeId }.isUpgraded)

        assertTrue(session.selectMapNode("r3"))
        assertTrue(session.canForgeRedKeyAtRest)
        assertTrue(session.restForgeRedKey())
        assertTrue(ActKey.RED in session.acquiredKeys)
    }

    @Test
    fun shopAllowsBuyingCardRelicAndRemovingCard() {
        val player = Player(startingGold = 400)
        val shopNode = ShopNode("shop_1", floor = 1, column = 0, nextNodeIds = emptyList(), act = 1)
        val session = GameSession(player = player, initialMapNodes = listOf(shopNode), random = Random(9))
        assertTrue(session.selectMapNode("shop_1"))
        assertEquals(SessionPhase.SHOP, session.phase)

        val initialDeckSize = player.masterDeck.size
        val cardToBuy = session.shopInventory!!.cards.first()
        assertTrue(session.buyShopCard(cardToBuy.instanceId))
        assertEquals(initialDeckSize + 1, player.masterDeck.size)

        val initialRelics = player.relics.size
        assertTrue(session.buyShopRelic())
        assertEquals(initialRelics + 1, player.relics.size)

        val cardToRemove = player.masterDeck.first().instanceId
        assertTrue(session.removeCardAtShop(cardToRemove))
        assertEquals(initialDeckSize, player.masterDeck.size)
        assertFalse(session.removeCardAtShop(player.masterDeck.first().instanceId))

        session.leaveShop()
        assertEquals(SessionPhase.MAP, session.phase)
    }
}
