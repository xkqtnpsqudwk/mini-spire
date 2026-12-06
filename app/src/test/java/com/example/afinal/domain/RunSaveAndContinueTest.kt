package com.example.afinal.domain

import com.example.afinal.data.InMemoryRunSaveRepository
import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.MeteorStrikeCard
import com.example.afinal.domain.engine.GameSession
import com.example.afinal.domain.engine.SessionPhase
import com.example.afinal.domain.model.ArcaneMageHero
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.relic.BustedCrownRelic
import com.example.afinal.domain.relic.RelicCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RunSaveAndContinueTest {

    @Test
    fun all275CardsAnd24RelicsRoundTripThroughIdFactories() {
        val allCards = CardCatalog.allCompendiumCards()
        allCards.forEach { card ->
            val recreated = CardCatalog.createById(card.cardId, isUpgraded = false)
            assertNotNull("Card ${card.cardId} should recreate by ID", recreated)
            assertEquals(card.cardId, recreated!!.cardId)
            if (card.canBeUpgraded) {
                val upgraded = CardCatalog.createById(card.cardId, isUpgraded = true)
                assertTrue("Card ${card.cardId} should recreate upgraded", upgraded!!.isUpgraded)
            }
        }

        RelicCatalog.all24Relics().forEach { relic ->
            val recreated = RelicCatalog.createById(relic.id)
            assertNotNull("Relic ${relic.id} should recreate by ID", recreated)
            assertEquals(relic.id, recreated!!.id)
        }
    }

    @Test
    fun saveAndRestorePreservesHeroHpGoldUpgradedDeckRelicsAndMap() {
        val saveRepo = InMemoryRunSaveRepository()
        val player = Player(heroClass = ArcaneMageHero())
        player.takeDirectDamage(15)
        player.addGold(120)
        player.addCardToMasterDeck(MeteorStrikeCard(isUpgraded = true))
        player.addRelic(BustedCrownRelic())

        val original = GameSession(player = player, random = Random(42))
        val firstNodeId = original.availableNextNodeIds().first()
        assertTrue(original.selectMapNode(firstNodeId))
        assertEquals(SessionPhase.BATTLE, original.phase)

        val snapshot = original.toSaveSnapshot()
        assertNotNull(snapshot)
        saveRepo.saveRun(snapshot!!)

        val loaded = saveRepo.loadRun()
        assertNotNull(loaded)
        val restored = GameSession.fromSaveSnapshot(loaded!!, random = Random(42))

        assertEquals("mage", restored.player.heroClass.id)
        assertEquals(player.hp, restored.player.hp)
        assertEquals(player.maxHp, restored.player.maxHp)
        assertEquals(player.gold, restored.player.gold)
        assertEquals(player.masterDeck.size, restored.player.masterDeck.size)
        assertTrue(restored.player.masterDeck.any { it.cardId == "meteor_strike" && it.isUpgraded })
        assertTrue(restored.player.hasRelic("busted_crown"))
        assertEquals(original.currentAct, restored.currentAct)
        assertEquals(original.currentNodeId, restored.currentNodeId)
        assertEquals(original.mapNodes.size, restored.mapNodes.size)
        // Saved mid-battle cleanly resumes at the battle node
        assertEquals(SessionPhase.BATTLE, restored.phase)
        assertNotNull(restored.activeBattle)
    }
}
