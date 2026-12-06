package com.example.afinal.domain.intent

import com.example.afinal.domain.enemy.Enemy
import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.status.StatusEffect

enum class IntentCategory {
    ATTACK,
    DEFEND,
    BUFF,
    DEBUFF,
    ATTACK_DEFEND
}

/**
 * Abstraction for an Enemy's telegraphed next action (Slay the Spire Intent system).
 */
interface EnemyIntent {
    val category: IntentCategory
    val spriteKey: String
    val displayValue: String
    val description: String

    fun execute(enemy: Enemy, context: BattleContext)
}

class AttackIntent(
    private val damage: Int
) : EnemyIntent {
    override val category = IntentCategory.ATTACK
    override val spriteKey = "ic_intent_attack"
    override val displayValue = "$damage"
    override val description = "피해 $damage 공격 예정"

    override fun execute(enemy: Enemy, context: BattleContext) {
        context.dealAttackDamage(enemy, context.player, damage)
    }
}

class MultiAttackIntent(
    private val damagePerHit: Int,
    private val hitCount: Int
) : EnemyIntent {
    override val category = IntentCategory.ATTACK
    override val spriteKey = "ic_intent_attack"
    override val displayValue = "${damagePerHit}x$hitCount"
    override val description = "피해 ${damagePerHit}×$hitCount 연타 예정"

    override fun execute(enemy: Enemy, context: BattleContext) {
        repeat(hitCount) {
            if (context.player.isAlive) {
                context.dealAttackDamage(enemy, context.player, damagePerHit)
            }
        }
    }
}

class DefendIntent(
    private val blockAmount: Int
) : EnemyIntent {
    override val category = IntentCategory.DEFEND
    override val spriteKey = "ic_intent_defend"
    override val displayValue = "$blockAmount"
    override val description = "방어도 $blockAmount 획득 예정"

    override fun execute(enemy: Enemy, context: BattleContext) {
        context.grantBlock(enemy, blockAmount)
    }
}

class AttackAndDefendIntent(
    private val damage: Int,
    private val blockAmount: Int
) : EnemyIntent {
    override val category = IntentCategory.ATTACK_DEFEND
    override val spriteKey = "ic_intent_attack_defend"
    override val displayValue = "$damage/$blockAmount"
    override val description = "피해 $damage + 방어도 $blockAmount 예정"

    override fun execute(enemy: Enemy, context: BattleContext) {
        context.grantBlock(enemy, blockAmount)
        context.dealAttackDamage(enemy, context.player, damage)
    }
}

class DebuffIntent(
    private val statusFactory: () -> StatusEffect,
    private val label: String
) : EnemyIntent {
    override val category = IntentCategory.DEBUFF
    override val spriteKey = "ic_intent_debuff"
    override val displayValue = ""
    override val description = "$label 부여 예정"

    override fun execute(enemy: Enemy, context: BattleContext) {
        context.applyStatus(context.player, statusFactory())
    }
}

class BuffIntent(
    private val statusFactory: () -> StatusEffect,
    private val blockBonus: Int = 0,
    private val label: String
) : EnemyIntent {
    override val category = IntentCategory.BUFF
    override val spriteKey = "ic_intent_buff"
    override val displayValue = if (blockBonus > 0) "$blockBonus" else ""
    override val description = label

    override fun execute(enemy: Enemy, context: BattleContext) {
        if (blockBonus > 0) {
            context.grantBlock(enemy, blockBonus)
        }
        context.applyStatus(enemy, statusFactory())
    }
}
