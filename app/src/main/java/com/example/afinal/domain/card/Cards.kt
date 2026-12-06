package com.example.afinal.domain.card

import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.status.MetallicizeEffect
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.ThornsEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import java.util.UUID
import kotlin.random.Random

// ==================== ATTACK CARDS (14) ====================

class StrikeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "strike",
    baseName = "타격",
    cost = 1,
    artSpriteKey = "art_strike",
    shopPrice = 45,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 9 else 6
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "피해 $damage"

    override fun play(context: BattleContext) {
        val accuracy = context.player.getStatusStacks("accuracy")
        context.dealAttackDamage(context.player, context.enemy, damage + accuracy)
    }

    override fun upgrade(): Card = StrikeCard(isUpgraded = true, instanceId = instanceId)
}

class BashCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "bash",
    baseName = "강타",
    cost = 2,
    artSpriteKey = "art_bash",
    shopPrice = 75,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 10 else 8
    private val vulnerableStacks = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description: String get() = "피해 $damage, 취약 $vulnerableStacks"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, damage)
        context.applyStatus(context.enemy, VulnerableEffect(vulnerableStacks))
    }

    override fun upgrade(): Card = BashCard(isUpgraded = true, instanceId = instanceId)
}

class TwinStrikeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "twin_strike",
    baseName = "쌍격",
    cost = 1,
    artSpriteKey = "art_twin_strike",
    shopPrice = 65,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damagePerHit = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description: String get() = "피해 $damagePerHit × 2회"

    override fun play(context: BattleContext) {
        repeat(2) {
            if (context.enemy.isAlive) {
                context.dealAttackDamage(context.player, context.enemy, damagePerHit)
            }
        }
    }

    override fun upgrade(): Card = TwinStrikeCard(isUpgraded = true, instanceId = instanceId)
}

class BodySlamCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "body_slam",
    baseName = "방패 강타",
    cost = if (isUpgraded) 0 else 1,
    artSpriteKey = "art_body_slam",
    shopPrice = 60,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD_BASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description: String get() = "방어도만큼 피해"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, context.player.block)
    }

    override fun upgrade(): Card = BodySlamCard(isUpgraded = true, instanceId = instanceId)
}

class PommelStrikeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "pommel_strike",
    baseName = "약점 찌르기",
    cost = 1,
    artSpriteKey = "art_pommel",
    shopPrice = 65,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 9 else 7
    private val drawCount = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "피해 $damage, 드로우 $drawCount"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, damage)
        context.drawCards(drawCount)
    }

    override fun upgrade(): Card = PommelStrikeCard(isUpgraded = true, instanceId = instanceId)
}

class ReaperCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "reaper",
    baseName = "흡혈 베기",
    cost = 2,
    artSpriteKey = "art_reaper",
    shopPrice = 90,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 11 else 8
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.VAMPIRE_DRAIN
    override val animMotion = CardAnimMotion.DRAIN_PULSE
    override val description: String get() = "피해 $damage, 피해 절반 회복"

    override fun play(context: BattleContext) {
        val hpLost = context.dealAttackDamage(context.player, context.enemy, damage)
        val healAmount = hpLost / 2
        if (healAmount > 0) {
            val healed = context.player.heal(healAmount)
            context.log("${context.player.name} HP +$healed 회복")
        }
    }

    override fun upgrade(): Card = ReaperCard(isUpgraded = true, instanceId = instanceId)
}

class WhirlwindCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "whirlwind",
    baseName = "회오리 베기",
    cost = 2,
    artSpriteKey = "art_whirlwind",
    shopPrice = 85,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damagePerHit = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.WHIRLWIND
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description: String get() = "피해 $damagePerHit × 3회"

    override fun play(context: BattleContext) {
        repeat(3) {
            if (context.enemy.isAlive) {
                context.dealAttackDamage(context.player, context.enemy, damagePerHit)
            }
        }
    }

    override fun upgrade(): Card = WhirlwindCard(isUpgraded = true, instanceId = instanceId)
}

class ExecuteCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "execute",
    baseName = "처형",
    cost = 2,
    artSpriteKey = "art_execute",
    shopPrice = 95,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val baseDamage = if (isUpgraded) 16 else 12
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.EXECUTE
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description: String get() = "피해 $baseDamage (적 HP 50%↓ 2배)"

    override fun play(context: BattleContext) {
        val dmg = if (context.enemy.hp * 2 <= context.enemy.maxHp) baseDamage * 2 else baseDamage
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }

    override fun upgrade(): Card = ExecuteCard(isUpgraded = true, instanceId = instanceId)
}

class LightningChainCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "lightning_chain",
    baseName = "연쇄 번개",
    cost = 1,
    artSpriteKey = "art_lightning",
    shopPrice = 75,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 11 else 8
    private val vulnerable = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "피해 $damage, 취약 $vulnerable"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, damage)
        context.applyStatus(context.enemy, VulnerableEffect(vulnerable))
    }

    override fun upgrade(): Card = LightningChainCard(isUpgraded = true, instanceId = instanceId)
}

class MeteorStrikeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "meteor_strike",
    baseName = "유성 낙하",
    cost = 3,
    artSpriteKey = "art_meteor",
    shopPrice = 115,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 30 else 24
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.METEOR
    override val animMotion = CardAnimMotion.METEOR_DROP
    override val description: String get() = "피해 $damage, 에너지 +1"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, damage)
        context.gainEnergy(1)
    }

    override fun upgrade(): Card = MeteorStrikeCard(isUpgraded = true, instanceId = instanceId)
}

// --- Class Signature Attack Cards ---

class ShadowShivCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "shadow_shiv",
    baseName = "그림자 베기",
    cost = 0,
    artSpriteKey = "art_twin_strike",
    shopPrice = 55,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "0비용 피해 $damage"

    override fun play(context: BattleContext) {
        val accuracy = context.player.getStatusStacks("accuracy")
        context.dealAttackDamage(context.player, context.enemy, damage + accuracy)
    }

    override fun upgrade(): Card = ShadowShivCard(isUpgraded = true, instanceId = instanceId)
}

class VenomStrikeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "venom_strike",
    baseName = "맹독 일격",
    cost = 1,
    artSpriteKey = "art_poison",
    shopPrice = 70,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 7 else 5
    private val poison = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.POISON_NOVA
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "피해 $damage, 중독 $poison"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, damage)
        context.applyStatus(context.enemy, PoisonEffect(poison))
    }

    override fun upgrade(): Card = VenomStrikeCard(isUpgraded = true, instanceId = instanceId)
}

class ArcaneBoltCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "arcane_bolt",
    baseName = "비전 화살",
    cost = 1,
    artSpriteKey = "art_inflame",
    shopPrice = 60,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damage = if (isUpgraded) 10 else 7
    private val block = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "피해 $damage, 방어도 +$block"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, damage)
        context.grantBlock(context.player, block)
    }

    override fun upgrade(): Card = ArcaneBoltCard(isUpgraded = true, instanceId = instanceId)
}

class ManaSurgeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard(
    cardId = "mana_surge",
    baseName = "마력 폭풍",
    cost = 2,
    artSpriteKey = "art_adrenaline",
    shopPrice = 85,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val damagePerHit = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description: String get() = "피해 $damagePerHit × 2, 드로우 1"

    override fun play(context: BattleContext) {
        repeat(2) {
            if (context.enemy.isAlive) {
                context.dealAttackDamage(context.player, context.enemy, damagePerHit)
            }
        }
        context.drawCards(1)
    }

    override fun upgrade(): Card = ManaSurgeCard(isUpgraded = true, instanceId = instanceId)
}

// ==================== SKILL CARDS (8) ====================

class DefendCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "defend",
    baseName = "수비",
    cost = 1,
    artSpriteKey = "art_defend",
    shopPrice = 45,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val blockAmount = if (isUpgraded) 8 else 5
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "방어도 +$blockAmount"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blockAmount)
    }

    override fun upgrade(): Card = DefendCard(isUpgraded = true, instanceId = instanceId)
}

class IronWallCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "iron_wall",
    baseName = "철벽",
    cost = 2,
    artSpriteKey = "art_iron_wall",
    shopPrice = 70,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val blockAmount = if (isUpgraded) 16 else 12
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "방어도 +$blockAmount"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blockAmount)
    }

    override fun upgrade(): Card = IronWallCard(isUpgraded = true, instanceId = instanceId)
}

class FrostArmorCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "frost_armor",
    baseName = "서리 갑옷",
    cost = 1,
    artSpriteKey = "art_frost_armor",
    shopPrice = 75,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val blockAmount = if (isUpgraded) 10 else 7
    private val thorns = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.FROST_ARMOR
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "방어도 +$blockAmount, 가시 +$thorns"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blockAmount)
        context.applyStatus(context.player, ThornsEffect(thorns))
    }

    override fun upgrade(): Card = FrostArmorCard(isUpgraded = true, instanceId = instanceId)
}

class SmokeBombCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "smoke_bomb",
    baseName = "연막탄",
    cost = 1,
    artSpriteKey = "art_smoke_bomb",
    shopPrice = 75,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val blockAmount = if (isUpgraded) 11 else 8
    private val weak = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SMOKE_BOMB
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description: String get() = "방어도 +$blockAmount, 약화 $weak, 드로우 1"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blockAmount)
        context.applyStatus(context.enemy, WeakEffect(weak))
        context.drawCards(1)
    }

    override fun upgrade(): Card = SmokeBombCard(isUpgraded = true, instanceId = instanceId)
}

class DeadlyPoisonCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "deadly_poison",
    baseName = "독 바르기",
    cost = 1,
    artSpriteKey = "art_poison",
    shopPrice = 70,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val poisonStacks = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "적에게 중독 $poisonStacks"

    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, PoisonEffect(poisonStacks))
    }

    override fun upgrade(): Card = DeadlyPoisonCard(isUpgraded = true, instanceId = instanceId)
}

class IntimidateCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "intimidate",
    baseName = "위협",
    cost = 1,
    artSpriteKey = "art_intimidate",
    shopPrice = 65,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val weakStacks = if (isUpgraded) 3 else 2
    private val blockAmount = if (isUpgraded) 6 else 4
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "약화 $weakStacks, 방어도 +$blockAmount"

    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, WeakEffect(weakStacks))
        context.grantBlock(context.player, blockAmount)
    }

    override fun upgrade(): Card = IntimidateCard(isUpgraded = true, instanceId = instanceId)
}

class BattleTranceCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "battle_trance",
    baseName = "전술 호흡",
    cost = 0,
    artSpriteKey = "art_trance",
    shopPrice = 75,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val drawCount = if (isUpgraded) 3 else 2
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "카드 ${drawCount}장 드로우"

    override fun play(context: BattleContext) {
        context.drawCards(drawCount)
    }

    override fun upgrade(): Card = BattleTranceCard(isUpgraded = true, instanceId = instanceId)
}

class AdrenalineCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard(
    cardId = "adrenaline",
    baseName = "아드레날린",
    cost = 0,
    artSpriteKey = "art_adrenaline",
    shopPrice = 95,
    isUpgraded = isUpgraded,
    exhaustOnPlay = true,
    instanceId = instanceId
) {
    private val energyGain = if (isUpgraded) 2 else 1
    override val vfxStyle = CardVfxStyle.HEAL
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "에너지 +$energyGain, 드로우 1 (소멸)"

    override fun play(context: BattleContext) {
        context.gainEnergy(energyGain)
        context.drawCards(1)
    }

    override fun upgrade(): Card = AdrenalineCard(isUpgraded = true, instanceId = instanceId)
}

// ==================== POWER CARDS (4) ====================

class InflameCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : PowerCard(
    cardId = "inflame",
    baseName = "전투 집중",
    cost = 1,
    artSpriteKey = "art_inflame",
    shopPrice = 85,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val strengthGain = if (isUpgraded) 3 else 2
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "전투 중 힘 +$strengthGain"

    override fun play(context: BattleContext) {
        context.applyStatus(context.player, StrengthEffect(strengthGain))
    }

    override fun upgrade(): Card = InflameCard(isUpgraded = true, instanceId = instanceId)
}

class MetallicizeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : PowerCard(
    cardId = "metallicize",
    baseName = "금속화",
    cost = 1,
    artSpriteKey = "art_metallicize",
    shopPrice = 85,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val blockPerTurn = if (isUpgraded) 5 else 3
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "턴 종료 방어도 +$blockPerTurn"

    override fun play(context: BattleContext) {
        context.applyStatus(context.player, MetallicizeEffect(blockPerTurn))
    }

    override fun upgrade(): Card = MetallicizeCard(isUpgraded = true, instanceId = instanceId)
}

class DemonFormCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : PowerCard(
    cardId = "demon_form",
    baseName = "악마의 형상",
    cost = 2,
    artSpriteKey = "art_demon_form",
    shopPrice = 110,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val strength = if (isUpgraded) 4 else 3
    private val thorns = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.DEMON_AURA
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "힘 +$strength, 가시 +$thorns"

    override fun play(context: BattleContext) {
        context.applyStatus(context.player, StrengthEffect(strength))
        context.applyStatus(context.player, ThornsEffect(thorns))
    }

    override fun upgrade(): Card = DemonFormCard(isUpgraded = true, instanceId = instanceId)
}

class PoisonNovaPowerCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : PowerCard(
    cardId = "poison_nova",
    baseName = "맹독 확산",
    cost = 1,
    artSpriteKey = "art_poison_nova",
    shopPrice = 95,
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val poison = if (isUpgraded) 6 else 4
    private val weak = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.POISON_NOVA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "적에게 중독 $poison, 약화 $weak"

    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, PoisonEffect(poison))
        context.applyStatus(context.enemy, WeakEffect(weak))
    }

    override fun upgrade(): Card = PoisonNovaPowerCard(isUpgraded = true, instanceId = instanceId)
}

enum class RewardSource {
    NORMAL_BATTLE,
    ELITE_BATTLE,
    BOSS_BATTLE,
    SHOP
}

/**
 * Factory and reward catalog strictly separating Shared Utility cards from Class-Exclusive cards,
 * with Slay-the-Spire style rarity-weighted drop tables.
 */
object CardCatalog {
    fun createStarterDeck(): List<Card> = listOf(
        StrikeCard(),
        StrikeCard(),
        StrikeCard(),
        StrikeCard(),
        DefendCard(),
        DefendCard(),
        DefendCard(),
        DefendCard(),
        BashCard()
    )

    /**
     * All 30 neutral/colorless utility cards shared across all hero classes.
     */
    val commonRewardFactories: List<() -> Card> = listOf(
        { IronWallCard() },
        { IntimidateCard() },
        { BattleTranceCard() },
        { AdrenalineCard() },
        { InflameCard() },
        { MetallicizeCard() },
        { BandageUpCard() },
        { BlindCard() },
        { DarkShacklesCard() },
        { DeepBreathCard() },
        { DiscoveryCard() },
        { DramaticEntranceCard() },
        { EnlightenmentCard() },
        { FinesseCard() },
        { FlashOfSteelCard() },
        { GoodInstinctsCard() },
        { ImpatienceCard() },
        { JackOfAllTradesCard() },
        { MadnessCard() },
        { MindBlastCard() },
        { PanaceaCard() },
        { PanicButtonCard() },
        { PurityCard() },
        { SwiftStrikeCard() },
        { TripCard() },
        { ApotheosisCard() },
        { HandOfGreedCard() },
        { MasterOfStrategyCard() },
        { SadisticNatureCard() },
        { TheBombCard() }
    )

    private data class RarityBuckets(
        val common: List<() -> Card>,
        val uncommon: List<() -> Card>,
        val rare: List<() -> Card>
    )

    private val sharedBuckets: RarityBuckets by lazy { buildBuckets(commonRewardFactories) }
    private val bucketCache = java.util.concurrent.ConcurrentHashMap<Int, RarityBuckets>()

    private fun buildBuckets(pool: List<() -> Card>): RarityBuckets {
        val grouped = pool.groupBy { it().rarity }
        return RarityBuckets(
            common = grouped[CardRarity.COMMON].orEmpty(),
            uncommon = grouped[CardRarity.UNCOMMON].orEmpty(),
            rare = grouped[CardRarity.RARE].orEmpty()
        )
    }

    private fun bucketsFor(pool: List<() -> Card>): RarityBuckets {
        if (pool === commonRewardFactories) return sharedBuckets
        val cacheKey = pool.size * 31 + (pool.firstOrNull()?.invoke()?.cardId?.hashCode() ?: 0)
        return bucketCache.getOrPut(cacheKey) { buildBuckets(pool) }
    }

    /**
     * Rolls [count] unique reward cards using Slay-the-Spire style rarity weights:
     * - NORMAL_BATTLE: Common 60% / Uncommon 37% / Rare 3%
     * - ELITE_BATTLE:  Common 50% / Uncommon 40% / Rare 10%
     * - BOSS_BATTLE:   Rare 100%
     * - SHOP:          Common 54% / Uncommon 37% / Rare 9%
     */
    fun randomRewardChoices(
        count: Int = 3,
        extraFactories: List<() -> Card> = emptyList(),
        source: RewardSource = RewardSource.NORMAL_BATTLE,
        random: Random = Random.Default
    ): List<Card> {
        val pool = if (extraFactories.isNotEmpty()) extraFactories else commonRewardFactories
        val buckets = bucketsFor(pool)

        val picked = mutableListOf<Card>()
        val usedIds = mutableSetOf<String>()

        repeat(count) {
            val targetRarity = rollRarity(source, random)
            val orderedPools = when (targetRarity) {
                CardRarity.RARE -> listOf(buckets.rare, buckets.uncommon, buckets.common, pool)
                CardRarity.UNCOMMON -> listOf(buckets.uncommon, buckets.common, buckets.rare, pool)
                else -> listOf(buckets.common, buckets.uncommon, buckets.rare, pool)
            }
            val chosen = orderedPools.firstNotNullOfOrNull { bucket ->
                bucket.shuffled(random)
                    .map { it() }
                    .firstOrNull { it.cardId !in usedIds }
            }
            if (chosen != null) {
                picked.add(chosen)
                usedIds.add(chosen.cardId)
            }
        }
        return picked
    }

    /**
     * Shop card offering: 2 rarity-weighted Class cards + 1 Shared/Colorless utility card (75% Uncommon / 25% Rare).
     */
    fun generateShopCards(
        classFactories: List<() -> Card>,
        random: Random = Random.Default
    ): List<Card> {
        val classCards = randomRewardChoices(
            count = 2,
            extraFactories = classFactories,
            source = RewardSource.SHOP,
            random = random
        )
        val wantRare = random.nextInt(100) < 25
        val chosenShared = (if (wantRare && sharedBuckets.rare.isNotEmpty()) sharedBuckets.rare else sharedBuckets.uncommon)
            .ifEmpty { commonRewardFactories }
            .random(random)
            .invoke()
        return classCards + chosenShared
    }

    private fun rollRarity(source: RewardSource, random: Random): CardRarity {
        val roll = random.nextInt(100)
        return when (source) {
            RewardSource.NORMAL_BATTLE -> when {
                roll < 60 -> CardRarity.COMMON
                roll < 97 -> CardRarity.UNCOMMON
                else -> CardRarity.RARE
            }
            RewardSource.ELITE_BATTLE -> when {
                roll < 50 -> CardRarity.COMMON
                roll < 90 -> CardRarity.UNCOMMON
                else -> CardRarity.RARE
            }
            RewardSource.BOSS_BATTLE -> CardRarity.RARE
            RewardSource.SHOP -> when {
                roll < 54 -> CardRarity.COMMON
                roll < 91 -> CardRarity.UNCOMMON
                else -> CardRarity.RARE
            }
        }
    }

    /**
     * Returns all 275 unique cards across all 6 catalog sheets for the Card Compendium.
     */
    fun allCompendiumCards(): List<Card> =
        allCardFactoriesById.values.map { it() }

    private val allCardFactoriesById: Map<String, () -> Card> by lazy {
        val allFactories: List<() -> Card> =
            KnightCardCatalog.all75KnightFactories() +
                RogueCardCatalog.all75RogueFactories() +
                MageCardCatalog.all75MageFactories() +
                commonRewardFactories +
                StatusAndCurseCatalog.allStatusCards() +
                StatusAndCurseCatalog.allCurseCards()
        LinkedHashMap<String, () -> Card>(allFactories.size).apply {
            allFactories.forEach { factory ->
                put(factory().cardId, factory)
            }
        }
    }

    fun createById(cardId: String, isUpgraded: Boolean = false): Card? {
        val card = allCardFactoriesById[cardId]?.invoke() ?: return null
        return if (isUpgraded && card.canBeUpgraded) card.upgrade() else card
    }
}
