package com.example.afinal.domain.status

import com.example.afinal.domain.model.Combatant
import kotlin.math.floor

/**
 * Abstraction for combat status effects (buffs and debuffs).
 * Applied polymorphically during damage calculation and turn lifecycle hooks.
 */
interface StatusEffect {
    val id: String
    val name: String
    val spriteKey: String
    val stacks: Int
    val isDebuff: Boolean

    fun addStacks(amount: Int)
    fun consumeStacks(amount: Int = 1)
    fun modifyOutgoingDamage(baseDamage: Int): Int = baseDamage
    fun modifyIncomingDamage(baseDamage: Int): Int = baseDamage
    fun onTurnStart(owner: Combatant) {}
    fun onTurnEnd(owner: Combatant) {}
    fun onAttacked(owner: Combatant, attacker: Combatant) {}
    fun isExpired(): Boolean = stacks <= 0
}

/**
 * Shared encapsulated stack management for concrete status effects.
 */
abstract class BaseStatusEffect(
    override val id: String,
    override val name: String,
    override val spriteKey: String,
    initialStacks: Int,
    override val isDebuff: Boolean
) : StatusEffect {
    private var _stacks: Int = initialStacks.coerceAtLeast(0)
    override val stacks: Int
        get() = _stacks

    override fun addStacks(amount: Int) {
        if (amount > 0) {
            _stacks += amount
        }
    }

    override fun consumeStacks(amount: Int) {
        if (amount > 0) {
            _stacks = (_stacks - amount).coerceAtLeast(0)
        }
    }

    protected fun decrementStacks(amount: Int = 1) {
        consumeStacks(amount)
    }
}

class VulnerableEffect(initialStacks: Int) : BaseStatusEffect(
    id = "vulnerable",
    name = "취약",
    spriteKey = "ic_status_vulnerable",
    initialStacks = initialStacks,
    isDebuff = true
) {
    override fun modifyIncomingDamage(baseDamage: Int): Int =
        floor(baseDamage * 1.5).toInt()

    override fun onTurnEnd(owner: Combatant) {
        decrementStacks(1)
    }
}

class WeakEffect(initialStacks: Int) : BaseStatusEffect(
    id = "weak",
    name = "약화",
    spriteKey = "ic_status_weak",
    initialStacks = initialStacks,
    isDebuff = true
) {
    override fun modifyOutgoingDamage(baseDamage: Int): Int =
        floor(baseDamage * 0.75).toInt()

    override fun onTurnEnd(owner: Combatant) {
        decrementStacks(1)
    }
}

class StrengthEffect(initialStacks: Int) : BaseStatusEffect(
    id = "strength",
    name = "힘",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun modifyOutgoingDamage(baseDamage: Int): Int =
        (baseDamage + stacks).coerceAtLeast(0)
}

class PoisonEffect(initialStacks: Int) : BaseStatusEffect(
    id = "poison",
    name = "중독",
    spriteKey = "ic_status_poison",
    initialStacks = initialStacks,
    isDebuff = true
) {
    override fun onTurnEnd(owner: Combatant) {
        if (stacks > 0) {
            owner.takeDirectDamage(stacks)
            decrementStacks(1)
        }
    }
}

class MetallicizeEffect(initialStacks: Int) : BaseStatusEffect(
    id = "metallicize",
    name = "금속화",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        if (stacks > 0) {
            owner.gainBlock(stacks)
        }
    }
}

class ThornsEffect(initialStacks: Int) : BaseStatusEffect(
    id = "thorns",
    name = "가시",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onAttacked(owner: Combatant, attacker: Combatant) {
        if (stacks > 0) {
            attacker.takeDirectDamage(stacks)
        }
    }
}

/**
 * Artifact: negates the next [stacks] debuffs applied to this combatant.
 */
class ArtifactEffect(initialStacks: Int) : BaseStatusEffect(
    id = "artifact",
    name = "면역",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

/**
 * NoBlock: prevents gaining Block from cards for [stacks] turns (e.g. Panic Button).
 */
class NoBlockEffect(initialStacks: Int) : BaseStatusEffect(
    id = "no_block",
    name = "방어불가",
    spriteKey = "ic_status_weak",
    initialStacks = initialStacks,
    isDebuff = true
) {
    override fun onTurnEnd(owner: Combatant) {
        decrementStacks(1)
    }
}

/**
 * Temporary attack reduction for 1 turn (e.g. Dark Shackles).
 */
class TempStrengthDownEffect(initialStacks: Int) : BaseStatusEffect(
    id = "temp_str_down",
    name = "족쇄",
    spriteKey = "ic_status_weak",
    initialStacks = initialStacks,
    isDebuff = true
) {
    override fun modifyOutgoingDamage(baseDamage: Int): Int =
        (baseDamage - stacks).coerceAtLeast(0)

    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

/**
 * Sadistic Nature: whenever the player applies a debuff to an enemy, deal [stacks] direct damage.
 */
class SadisticNatureEffect(initialStacks: Int) : BaseStatusEffect(
    id = "sadistic_nature",
    name = "가학적 본성",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
)

/**
 * The Bomb: counts down [initialTurns] turns, then detonates for [damage] direct damage to the enemy.
 */
class BombEffect(
    initialTurns: Int = 3,
    val damage: Int = 40
) : BaseStatusEffect(
    id = "the_bomb_${damage}",
    name = "시한폭탄($damage)",
    spriteKey = "ic_status_vulnerable",
    initialStacks = initialTurns,
    isDebuff = false
) {
    fun tickAndShouldDetonate(): Boolean {
        decrementStacks(1)
        return stacks <= 0
    }
}

// --- Iron Knight Archetype Status Effects ---

class TempStrengthEffect(initialStacks: Int) : BaseStatusEffect(
    id = "temp_strength",
    name = "임시 힘",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun modifyOutgoingDamage(baseDamage: Int): Int =
        (baseDamage + stacks).coerceAtLeast(0)

    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class NextTurnBlockEffect(initialStacks: Int) : BaseStatusEffect(
    id = "next_turn_block",
    name = "예약 방어",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnStart(owner: Combatant) {
        if (stacks > 0) {
            owner.gainBlock(stacks, ignoreNoBlock = true)
            consumeStacks(stacks)
        }
    }
}

class BarricadeEffect : BaseStatusEffect(
    id = "barricade",
    name = "바리케이드",
    spriteKey = "ic_status_metallicize",
    initialStacks = 1,
    isDebuff = false
)

class DarkEmbraceEffect(initialStacks: Int) : BaseStatusEffect(
    id = "dark_embrace",
    name = "어둠의 포옹",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class FeelNoPainEffect(initialStacks: Int) : BaseStatusEffect(
    id = "feel_no_pain",
    name = "고통 망각",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

class JuggernautEffect(initialStacks: Int) : BaseStatusEffect(
    id = "juggernaut",
    name = "저거너트",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
)

class RageEffect(initialStacks: Int) : BaseStatusEffect(
    id = "rage",
    name = "격노",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class DoubleTapEffect(initialStacks: Int) : BaseStatusEffect(
    id = "double_tap",
    name = "이중 타격",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class CombustEffect(initialStacks: Int) : BaseStatusEffect(
    id = "combust",
    name = "연소",
    spriteKey = "ic_status_vulnerable",
    initialStacks = initialStacks,
    isDebuff = false
)

class BrutalityEffect(initialStacks: Int) : BaseStatusEffect(
    id = "brutality",
    name = "잔혹함",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class BerserkEffect(initialStacks: Int) : BaseStatusEffect(
    id = "berserk",
    name = "광전사",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class CorruptionEffect : BaseStatusEffect(
    id = "corruption",
    name = "타락",
    spriteKey = "ic_status_vulnerable",
    initialStacks = 1,
    isDebuff = false
)

class RuptureEffect(initialStacks: Int) : BaseStatusEffect(
    id = "rupture",
    name = "파열",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class EvolveEffect(initialStacks: Int) : BaseStatusEffect(
    id = "evolve",
    name = "진화",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class FlameBarrierEffect(initialStacks: Int) : BaseStatusEffect(
    id = "flame_barrier",
    name = "화염 장벽",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onAttacked(owner: Combatant, attacker: Combatant) {
        if (stacks > 0) {
            attacker.takeDirectDamage(stacks)
        }
    }

    override fun onTurnStart(owner: Combatant) {
        consumeStacks(stacks)
    }
}

// --- Shadow Rogue Archetype Status Effects ---

class DexterityEffect(initialStacks: Int) : BaseStatusEffect(
    id = "dexterity",
    name = "민첩",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

class AccuracyEffect(initialStacks: Int) : BaseStatusEffect(
    id = "accuracy",
    name = "정확성",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class ThousandCutsEffect(initialStacks: Int) : BaseStatusEffect(
    id = "thousand_cuts",
    name = "천 개의 칼날",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
)

class AfterImageEffect(initialStacks: Int) : BaseStatusEffect(
    id = "after_image",
    name = "잔영",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

class EnvenomEffect(initialStacks: Int) : BaseStatusEffect(
    id = "envenom",
    name = "독 부여",
    spriteKey = "ic_status_poison",
    initialStacks = initialStacks,
    isDebuff = false
)

class ToolsOfTheTradeEffect(initialStacks: Int) : BaseStatusEffect(
    id = "tools_of_trade",
    name = "도적의 연장",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class IntangibleEffect(initialStacks: Int) : BaseStatusEffect(
    id = "intangible",
    name = "망령화",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun modifyIncomingDamage(baseDamage: Int): Int = baseDamage.coerceAtMost(1)

    override fun onTurnEnd(owner: Combatant) {
        decrementStacks(1)
    }
}

class BlurEffect(initialStacks: Int) : BaseStatusEffect(
    id = "blur",
    name = "잔상",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnStart(owner: Combatant) {
        decrementStacks(1)
    }
}

class BurstEffect(initialStacks: Int) : BaseStatusEffect(
    id = "burst",
    name = "폭발 연쇄",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class NextTurnEnergyEffect(initialStacks: Int) : BaseStatusEffect(
    id = "next_turn_energy",
    name = "예약 에너지",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class NextTurnDrawEffect(initialStacks: Int) : BaseStatusEffect(
    id = "next_turn_draw",
    name = "예약 드로우",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class PhantasmalNextTurnEffect(initialStacks: Int) : BaseStatusEffect(
    id = "phantasmal_next",
    name = "환영 대기",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class DoubleDamageTurnEffect(initialStacks: Int) : BaseStatusEffect(
    id = "double_damage_turn",
    name = "피해 2배",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun modifyOutgoingDamage(baseDamage: Int): Int = baseDamage * 2

    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class ChokeEffect(initialStacks: Int) : BaseStatusEffect(
    id = "choke",
    name = "목 조르기",
    spriteKey = "ic_status_vulnerable",
    initialStacks = initialStacks,
    isDebuff = true
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class VenomCoatEffect(initialStacks: Int) : BaseStatusEffect(
    id = "venom_coat",
    name = "독 도포",
    spriteKey = "ic_status_poison",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class NoDrawTurnEffect : BaseStatusEffect(
    id = "no_draw_turn",
    name = "드로우 불가",
    spriteKey = "ic_status_weak",
    initialStacks = 1,
    isDebuff = true
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

// --- Arcane Mage Archetype Status Effects ---

class TurnEndLightningEffect(initialStacks: Int) : BaseStatusEffect(
    id = "turn_end_lightning",
    name = "구체 번개",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class ReboundEffect(initialStacks: Int = 1) : BaseStatusEffect(
    id = "rebound",
    name = "반사 주문",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class SpellChargeEffect(initialStacks: Int) : BaseStatusEffect(
    id = "spell_charge",
    name = "전격 충전",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class RetainHandTurnEffect(initialStacks: Int = 1) : BaseStatusEffect(
    id = "retain_hand_turn",
    name = "손패 유지",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class FusionEffect(initialStacks: Int) : BaseStatusEffect(
    id = "fusion",
    name = "핵융합",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class CapacitorBlockEffect(initialStacks: Int) : BaseStatusEffect(
    id = "capacitor_block",
    name = "축전 방어",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

class CapacitorStrengthEffect(initialStacks: Int) : BaseStatusEffect(
    id = "capacitor_strength",
    name = "축전 마력",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class HeatsinksEffect(initialStacks: Int) : BaseStatusEffect(
    id = "heatsinks",
    name = "마력 방열판",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class AmplifyEffect(initialStacks: Int) : BaseStatusEffect(
    id = "amplify",
    name = "주문 증폭",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class MultiCastEffect(initialStacks: Int) : BaseStatusEffect(
    id = "multi_cast",
    name = "다중 시전",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
) {
    override fun onTurnEnd(owner: Combatant) {
        consumeStacks(stacks)
    }
}

class BiasDecayEffect(initialStacks: Int = 1) : BaseStatusEffect(
    id = "bias_decay",
    name = "편향 감쇠",
    spriteKey = "ic_status_weak",
    initialStacks = initialStacks,
    isDebuff = true
)

class BufferEffect(initialStacks: Int) : BaseStatusEffect(
    id = "buffer",
    name = "마력 완충",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

class CreativeAiEffect(initialStacks: Int) : BaseStatusEffect(
    id = "creative_ai",
    name = "창조적 지성",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class EchoFormEffect(initialStacks: Int) : BaseStatusEffect(
    id = "echo_form",
    name = "메아리의 형상",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class ElectrodynamicsEffect(initialStacks: Int) : BaseStatusEffect(
    id = "electrodynamics",
    name = "전자기 역학",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
)

class MachineLearningEffect(initialStacks: Int) : BaseStatusEffect(
    id = "machine_learning",
    name = "마력 학습",
    spriteKey = "ic_status_strength",
    initialStacks = initialStacks,
    isDebuff = false
)

class SelfRepairEffect(initialStacks: Int) : BaseStatusEffect(
    id = "self_repair",
    name = "자가 수복",
    spriteKey = "ic_status_metallicize",
    initialStacks = initialStacks,
    isDebuff = false
)

class StaticDischargeEffect(initialStacks: Int) : BaseStatusEffect(
    id = "static_discharge",
    name = "정전기 방전",
    spriteKey = "ic_status_thorns",
    initialStacks = initialStacks,
    isDebuff = false
)
