package com.example.afinal.domain.potion

import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.WeakEffect
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Abstraction for single-use Potions carried in the 3-slot Potion Belt.
 */
interface Potion {
    val id: String
    val name: String
    val description: String
    val spriteKey: String
    val shopPrice: Int
    val usableOutOfCombat: Boolean get() = false

    fun useInBattle(context: BattleContext): String
    fun useOutOfCombat(player: Player): String? = null
}

class FirePotion : Potion {
    override val id = "potion_fire"
    override val name = "화염 물약"
    override val description = "적에게 즉시 피해 20을 줍니다."
    override val spriteKey = "ic_potion_fire"
    override val shopPrice = 55

    override fun useInBattle(context: BattleContext): String {
        val lost = context.enemy.takeDirectDamage(20)
        context.log("화염 물약 사용! ${context.enemy.name}에게 $lost 피해")
        return "화염 물약: 적에게 $lost 피해!"
    }
}

class BlockPotion : Potion {
    override val id = "potion_block"
    override val name = "방어 물약"
    override val description = "방어도를 +12 얻습니다."
    override val spriteKey = "ic_potion_block"
    override val shopPrice = 50

    override fun useInBattle(context: BattleContext): String {
        context.grantBlock(context.player, 12, ignoreNoBlock = true)
        return "방어 물약: 방어도 +12!"
    }
}

class StrengthPotion : Potion {
    override val id = "potion_strength"
    override val name = "힘 물약"
    override val description = "전투 종료까지 힘 +2를 얻습니다."
    override val spriteKey = "ic_potion_strength"
    override val shopPrice = 60

    override fun useInBattle(context: BattleContext): String {
        context.applyStatus(context.player, StrengthEffect(2))
        return "힘 물약: 힘 +2!"
    }
}

class EnergyPotion : Potion {
    override val id = "potion_energy"
    override val name = "에너지 물약"
    override val description = "이번 턴 에너지를 +2 얻습니다."
    override val spriteKey = "ic_potion_energy"
    override val shopPrice = 55

    override fun useInBattle(context: BattleContext): String {
        context.gainEnergy(2)
        return "에너지 물약: 에너지 +2!"
    }
}

class HealPotion : Potion {
    override val id = "potion_heal"
    override val name = "회복 물약"
    override val description = "최대 HP의 20%를 즉시 회복합니다. (전투 외 사용 가능)"
    override val spriteKey = "ic_potion_heal"
    override val shopPrice = 65
    override val usableOutOfCombat: Boolean = true

    override fun useInBattle(context: BattleContext): String {
        val amount = (context.player.maxHp * 0.20).roundToInt().coerceAtLeast(1)
        val healed = context.player.heal(amount)
        context.log("회복 물약 사용! HP +$healed")
        return "회복 물약: HP +$healed 회복!"
    }

    override fun useOutOfCombat(player: Player): String {
        val amount = (player.maxHp * 0.20).roundToInt().coerceAtLeast(1)
        val healed = player.heal(amount)
        return "회복 물약으로 HP +$healed 회복했습니다."
    }
}

class PoisonPotion : Potion {
    override val id = "potion_poison"
    override val name = "맹독 물약"
    override val description = "적에게 중독 6을 부여합니다."
    override val spriteKey = "ic_potion_poison"
    override val shopPrice = 55

    override fun useInBattle(context: BattleContext): String {
        context.applyStatus(context.enemy, PoisonEffect(6))
        return "맹독 물약: 적에게 중독 6!"
    }
}

class SwiftPotion : Potion {
    override val id = "potion_swift"
    override val name = "신속 물약"
    override val description = "카드를 3장 즉시 뽑습니다."
    override val spriteKey = "ic_potion_swift"
    override val shopPrice = 55

    override fun useInBattle(context: BattleContext): String {
        context.drawCards(3)
        return "신속 물약: 카드 3장 드로우!"
    }
}

class WeakPotion : Potion {
    override val id = "potion_weak"
    override val name = "약화 물약"
    override val description = "적에게 약화 3을 부여합니다."
    override val spriteKey = "ic_potion_weak"
    override val shopPrice = 50

    override fun useInBattle(context: BattleContext): String {
        context.applyStatus(context.enemy, WeakEffect(3))
        return "약화 물약: 적에게 약화 3!"
    }
}

object PotionCatalog {
    const val MAX_POTION_SLOTS = 3

    fun all8Potions(): List<Potion> = listOf(
        FirePotion(),
        BlockPotion(),
        StrengthPotion(),
        EnergyPotion(),
        HealPotion(),
        PoisonPotion(),
        SwiftPotion(),
        WeakPotion()
    )

    fun randomPotion(random: Random = Random.Default): Potion =
        all8Potions()[random.nextInt(8)]

    fun createById(id: String): Potion? =
        all8Potions().find { it.id == id }
}
