package com.example.afinal.domain

import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.DefendCard
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.engine.BattleEngine
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.relic.AkabekoRelic
import com.example.afinal.domain.relic.BagOfMarblesRelic
import com.example.afinal.domain.relic.BustedCrownRelic
import com.example.afinal.domain.relic.OrichalcumRelic
import com.example.afinal.domain.relic.RelicCatalog
import com.example.afinal.domain.relic.ShurikenRelic
import com.example.afinal.domain.relic.TungstenRodRelic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RelicExpansionTest {

    @Test
    fun compendiumContainsAll275UniqueCardsAnd24UniqueRelics() {
        val cards = CardCatalog.allCompendiumCards()
        assertEquals(275, cards.size)
        assertEquals(275, cards.map { it.cardId }.toSet().size)

        val relics = RelicCatalog.all24Relics()
        assertEquals(24, relics.size)
        assertEquals(24, relics.map { it.id }.toSet().size)
    }

    @Test
    fun shurikenOrichalcumAndBustedCrownTriggerPolymorphically() {
        val s1 = StrikeCard()
        val s2 = StrikeCard()
        val s3 = StrikeCard()
        val player = Player(
            maxEnergy = 3,
            initialDeck = listOf(s1, s2, s3),
            initialRelics = listOf(BustedCrownRelic(), ShurikenRelic(), OrichalcumRelic())
        )
        val enemy = SlimeEnemy(maxHp = 80)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        // Busted Crown gives +1 energy at turn start -> 4 energy
        assertEquals(4, player.energy)

        // Playing 3 Attacks triggers Shuriken (+1 Strength)
        assertTrue(engine.playCard(s1.instanceId))
        assertTrue(engine.playCard(s2.instanceId))
        assertTrue(engine.playCard(s3.instanceId))
        assertEquals(1, player.getStatusStacks("strength"))

        // Orichalcum grants +6 block at turn end if block == 0
        // (Slime attacks for 7 on turn 1 -> 6 absorbed, 1 HP lost)
        val hpBeforeEnd = player.hp
        engine.endPlayerTurn()
        assertEquals(hpBeforeEnd - 1, player.hp)
    }

    @Test
    fun akabekoBagOfMarblesAndTungstenRodWorkAtBattleStart() {
        val strike = StrikeCard()
        val player = Player(
            maxHp = 80,
            maxEnergy = 3,
            initialDeck = listOf(strike, DefendCard()),
            initialRelics = listOf(AkabekoRelic(), BagOfMarblesRelic(), TungstenRodRelic())
        )
        val enemy = SlimeEnemy(maxHp = 60)
        val engine = BattleEngine(player, enemy, random = Random(1))
        engine.startBattle()

        assertEquals(1, enemy.getStatusStacks("vulnerable"))
        assertEquals(1, player.getStatusStacks("buffer"))

        // Strike (6) + Akabeko (+8) = 14 * 1.5 (Vulnerable) = 21 dmg
        assertTrue(engine.playCard(strike.instanceId))
        assertEquals(39, enemy.hp)

        // Tungsten Rod Buffer negates next HP damage completely
        val lost = player.takeDamage(20)
        assertEquals(0, lost)
        assertEquals(80, player.hp)
    }
}
