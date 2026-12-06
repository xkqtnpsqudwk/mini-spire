package com.example.afinal.domain

import com.example.afinal.domain.card.CardAffiliation
import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.CardRarity
import com.example.afinal.domain.card.KnightCardCatalog
import com.example.afinal.domain.card.RewardSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CardDropRateTest {

    @Test
    fun all275CardsMatchExactCsvRarityCounts() {
        val counts = CardCatalog.allCompendiumCards().groupingBy { it.rarity }.eachCount()
        assertEquals(11, counts[CardRarity.BASIC])
        assertEquals(70, counts[CardRarity.COMMON])
        assertEquals(114, counts[CardRarity.UNCOMMON])
        assertEquals(60, counts[CardRarity.RARE])
        assertEquals(8, counts[CardRarity.SPECIAL])
        assertEquals(12, counts[CardRarity.CURSE])
    }

    @Test
    fun normalAndEliteBattleDropsFollowRarityWeightsWithNoDuplicates() {
        val rng = Random(2026)
        val knightRewards = KnightCardCatalog.knightRewardFactories()

        var normalCommon = 0
        var normalUncommon = 0
        var normalRare = 0
        repeat(1000) {
            val choices = CardCatalog.randomRewardChoices(3, knightRewards, RewardSource.NORMAL_BATTLE, rng)
            assertEquals(3, choices.size)
            assertEquals(3, choices.map { it.cardId }.toSet().size)
            assertTrue(choices.all { it.affiliation == CardAffiliation.KNIGHT && it.rarity != CardRarity.BASIC })
            choices.forEach {
                when (it.rarity) {
                    CardRarity.COMMON -> normalCommon++
                    CardRarity.UNCOMMON -> normalUncommon++
                    CardRarity.RARE -> normalRare++
                    else -> {}
                }
            }
        }
        // Expected ~60% Common (1800), ~37% Uncommon (1110), ~3% Rare (90) out of 3000 cards
        assertTrue("Normal common rate should be ~60%: $normalCommon/3000", normalCommon in 1650..1950)
        assertTrue("Normal uncommon rate should be ~37%: $normalUncommon/3000", normalUncommon in 960..1260)
        assertTrue("Normal rare rate should be ~3%: $normalRare/3000", normalRare in 40..150)

        var eliteRare = 0
        repeat(1000) {
            val choices = CardCatalog.randomRewardChoices(3, knightRewards, RewardSource.ELITE_BATTLE, rng)
            eliteRare += choices.count { it.rarity == CardRarity.RARE }
        }
        // Expected ~10% Rare (~300 out of 3000)
        assertTrue("Elite rare rate should be ~10%: $eliteRare/3000", eliteRare in 220..380)
    }

    @Test
    fun bossRewardsAre100PercentRareAndShopHasTwoClassPlusOneShared() {
        val rng = Random(77)
        val knightRewards = KnightCardCatalog.knightRewardFactories()

        val bossCards = CardCatalog.randomRewardChoices(3, knightRewards, RewardSource.BOSS_BATTLE, rng)
        assertEquals(3, bossCards.size)
        assertTrue(bossCards.all { it.rarity == CardRarity.RARE && it.affiliation == CardAffiliation.KNIGHT })

        repeat(20) {
            val shopCards = CardCatalog.generateShopCards(knightRewards, rng)
            assertEquals(3, shopCards.size)
            assertEquals(2, shopCards.count { it.affiliation == CardAffiliation.KNIGHT })
            assertEquals(1, shopCards.count { it.affiliation == CardAffiliation.SHARED })
        }
    }
}
