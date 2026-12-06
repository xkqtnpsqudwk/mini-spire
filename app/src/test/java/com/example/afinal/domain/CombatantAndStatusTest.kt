package com.example.afinal.domain

import com.example.afinal.domain.enemy.SlimeEnemy
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.MetallicizeEffect
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.ThornsEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatantAndStatusTest {

    @Test
    fun blockAbsorbsDamageBeforeHpAndResetsOnTurnStart() {
        val player = Player(maxHp = 50)
        player.gainBlock(10)

        val hpLost = player.takeDamage(14)
        assertEquals(4, hpLost)
        assertEquals(0, player.block)
        assertEquals(46, player.hp)

        player.gainBlock(8)
        player.onTurnStart()
        assertEquals(0, player.block)
    }

    @Test
    fun healCapsAtMaxHpAndCannotReviveDeadCombatant() {
        val player = Player(maxHp = 30)
        player.takeDamage(10)
        assertEquals(10, player.heal(25))
        assertEquals(30, player.hp)

        player.takeDamage(50)
        assertFalse(player.isAlive)
        assertEquals(0, player.hp)
        assertEquals(0, player.heal(10))
        assertEquals(0, player.hp)
    }

    @Test
    fun vulnerableWeakStrengthModifyDamagePolymorphically() {
        val player = Player(maxHp = 50)
        val enemy = SlimeEnemy(maxHp = 50)

        player.addStatus(StrengthEffect(2)) // 6 + 2 = 8
        assertEquals(8, player.calculateOutgoingDamage(6))

        player.addStatus(WeakEffect(2)) // floor(8 * 0.75) = 6
        assertEquals(6, player.calculateOutgoingDamage(6))

        enemy.addStatus(VulnerableEffect(2)) // floor(6 * 1.5) = 9
        val outgoing = player.calculateOutgoingDamage(6)
        val hpLost = enemy.takeDamage(outgoing, attacker = player)
        assertEquals(9, hpLost)
        assertEquals(41, enemy.hp)
    }

    @Test
    fun poisonBypassesBlockAndDecaysEachTurnEnd() {
        val enemy = SlimeEnemy(maxHp = 20)
        enemy.gainBlock(15)
        enemy.addStatus(PoisonEffect(4))

        enemy.onTurnEnd()
        assertEquals(16, enemy.hp)
        assertEquals(15, enemy.block)
        assertEquals(3, enemy.getStatusStacks("poison"))
    }

    @Test
    fun metallicizeGrantsBlockAndThornsRetaliates() {
        val player = Player(maxHp = 50)
        val enemy = SlimeEnemy(maxHp = 40)

        player.addStatus(MetallicizeEffect(5))
        player.onTurnEnd()
        assertEquals(5, player.block)

        enemy.addStatus(ThornsEffect(3))
        enemy.takeDamage(6, attacker = player)
        assertEquals(47, player.hp)
        assertTrue(player.isAlive)
    }
}
