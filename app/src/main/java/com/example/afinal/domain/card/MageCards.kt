package com.example.afinal.domain.card

import com.example.afinal.domain.intent.AttackAndDefendIntent
import com.example.afinal.domain.intent.AttackIntent
import com.example.afinal.domain.intent.MultiAttackIntent
import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.status.AmplifyEffect
import com.example.afinal.domain.status.ArtifactEffect
import com.example.afinal.domain.status.BiasDecayEffect
import com.example.afinal.domain.status.BufferEffect
import com.example.afinal.domain.status.CapacitorBlockEffect
import com.example.afinal.domain.status.CapacitorStrengthEffect
import com.example.afinal.domain.status.CreativeAiEffect
import com.example.afinal.domain.status.EchoFormEffect
import com.example.afinal.domain.status.ElectrodynamicsEffect
import com.example.afinal.domain.status.FusionEffect
import com.example.afinal.domain.status.HeatsinksEffect
import com.example.afinal.domain.status.MachineLearningEffect
import com.example.afinal.domain.status.MetallicizeEffect
import com.example.afinal.domain.status.MultiCastEffect
import com.example.afinal.domain.status.NextTurnEnergyEffect
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.ReboundEffect
import com.example.afinal.domain.status.RetainHandTurnEffect
import com.example.afinal.domain.status.SelfRepairEffect
import com.example.afinal.domain.status.SpellChargeEffect
import com.example.afinal.domain.status.StaticDischargeEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.TempStrengthEffect
import com.example.afinal.domain.status.ThornsEffect
import com.example.afinal.domain.status.TurnEndLightningEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import java.util.UUID
import kotlin.random.Random

// ==================== ARCANE MAGE BASIC (2 NEW) ====================

class MageDefendCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("mage_defend", "마력 장막", 1, "art_defend", 45, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk"
    override fun play(context: BattleContext) { context.grantBlock(context.player, blk) }
    override fun upgrade(): Card = MageDefendCard(true, instanceId)
}

class FrostSparkCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("frost_spark", "서리 불꽃", 0, "art_frost_armor", 50, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.FROST_ARMOR
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "방어도 +$blk, 적 약화 1"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.enemy, WeakEffect(1))
    }
    override fun upgrade(): Card = FrostSparkCard(true, instanceId)
}

// ==================== ARCANE MAGE COMMON (21 NEW) ====================

class BallLightningCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("ball_lightning", "구체 번개", 1, "art_lightning", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 7
    private val zap = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 턴 종료 추가 번개 피해 $zap"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.player, TurnEndLightningEffect(zap))
    }
    override fun upgrade(): Card = BallLightningCard(true, instanceId)
}

class BarrageCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("barrage", "마력 집중포화", 1, "art_inflame", 60, isUpgraded, instanceId = instanceId) {
    private val perHit = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $perHit × (보유 버프 수 + 1)"
    override fun play(context: BattleContext) {
        val hits = context.player.statusEffects.count { !it.isDebuff && it.stacks > 0 } + 1
        repeat(hits) {
            if (context.enemy.isAlive) {
                context.dealAttackDamage(context.player, context.enemy, perHit)
            }
        }
    }
    override fun upgrade(): Card = BarrageCard(true, instanceId)
}

class BeamCellCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("beam_cell", "광선 세포", 0, "art_lightning", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 4 else 3
    private val vuln = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 취약 $vuln"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, VulnerableEffect(vuln))
    }
    override fun upgrade(): Card = BeamCellCard(true, instanceId)
}

class ClawBeamCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("claw_beam", "비전 할퀴기", 0, "art_inflame", 55, isUpgraded, instanceId = instanceId) {
    private val baseDmg = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $baseDmg, 이번 전투 모든 비전 할퀴기 피해 +2"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, baseDmg + context.clawBonusDamage)
        context.clawBonusDamage += 2
    }
    override fun upgrade(): Card = ClawBeamCard(true, instanceId)
}

class ColdSnapCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("cold_snap", "한파", 1, "art_frost_armor", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 6
    private val blk = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BLIZZARD_STORM
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = ColdSnapCard(true, instanceId)
}

class CompileDriverCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("compile_driver", "주문 편집", 1, "art_trance", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 활성 상태 종류당 드로우 1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        val distinctStatuses = context.player.statusEffects.count { it.stacks > 0 }.coerceAtLeast(1)
        context.drawCards(distinctStatuses)
    }
    override fun upgrade(): Card = CompileDriverCard(true, instanceId)
}

class GoForTheEyesCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("go_for_the_eyes", "눈 노리기", 0, "art_lightning", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 4 else 3
    private val weak = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 적이 공격 의도면 약화 $weak"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        val intent = context.enemy.currentIntent
        if (intent is AttackIntent || intent is AttackAndDefendIntent || intent is MultiAttackIntent) {
            context.applyStatus(context.enemy, WeakEffect(weak))
        }
    }
    override fun upgrade(): Card = GoForTheEyesCard(true, instanceId)
}

class ReboundCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("rebound", "반사 주문", 1, "art_inflame", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 12 else 9
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 이번 턴 다음 카드를 뽑을 더미 위로"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.player, ReboundEffect(1))
    }
    override fun upgrade(): Card = ReboundCard(true, instanceId)
}

class StreamlineCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("streamline", "유선형 마력", 2, "art_lightning", 65, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 20 else 15
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 사용할 때마다 이번 전투 비용 -1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        setCombatCostOverride((cost - 1).coerceAtLeast(0))
    }
    override fun upgrade(): Card = StreamlineCard(true, instanceId)
}

class SweepingBeamCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("sweeping_beam", "광역 광선", 1, "art_lightning", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 6
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 드로우 1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.drawCards(1)
    }
    override fun upgrade(): Card = SweepingBeamCard(true, instanceId)
}

class ChargeBatteryCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("charge_battery", "마력 충전", 1, "art_defend", 60, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 다음 턴 에너지 +1"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, NextTurnEnergyEffect(1))
    }
    override fun upgrade(): Card = ChargeBatteryCard(true, instanceId)
}

class CoolheadedCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("coolheaded", "냉철함", 1, "art_frost_armor", 60, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 6 else 4
    private val draw = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.FROST_ARMOR
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "방어도 +$blk, 드로우 $draw"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.drawCards(draw)
    }
    override fun upgrade(): Card = CoolheadedCard(true, instanceId)
}

class HologramCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("hologram", "환영 투영", 1, "art_trance", 65, isUpgraded, exhaustOnPlay = !isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = if (isUpgraded) "방어도 +$blk, 버린 더미 카드 1장 손패로" else "방어도 +$blk, 버린 더미 카드 1장 손패로 (소멸)"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.deck.returnTopDiscardToHand()
    }
    override fun upgrade(): Card = HologramCard(true, instanceId)
}

class LeapCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("leap", "공간 도약", 1, "art_frost_armor", 55, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 12 else 9
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.FROST_ARMOR
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk"
    override fun play(context: BattleContext) { context.grantBlock(context.player, blk) }
    override fun upgrade(): Card = LeapCard(true, instanceId)
}

class RecursionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("recursion", "순환 마력", if (isUpgraded) 0 else 1, "art_adrenaline", 60, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "방어도 +5, 에너지 +1"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, 5)
        context.gainEnergy(1)
    }
    override fun upgrade(): Card = RecursionCard(true, instanceId)
}

class StackManaCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("stack_mana", "마력 적층", 1, "art_iron_wall", 60, isUpgraded, instanceId = instanceId) {
    private val bonus = if (isUpgraded) 3 else 0
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = if (bonus > 0) "버린 더미 카드 수 + $bonus 방어도" else "버린 더미 카드 수만큼 방어도 획득"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, context.deck.discardPile.size + bonus)
    }
    override fun upgrade(): Card = StackManaCard(true, instanceId)
}

class SteamBarrierCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("steam_barrier", "증기 장벽", 0, "art_smoke_bomb", 55, isUpgraded, instanceId = instanceId) {
    private var currentBlock = if (isUpgraded) 8 else 6
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.SMOKE_BOMB
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$currentBlock (사용할 때마다 -1)"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, currentBlock)
        currentBlock = (currentBlock - 1).coerceAtLeast(0)
    }
    override fun upgrade(): Card = SteamBarrierCard(true, instanceId)
}

class TurboCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("turbo", "과충전", 0, "art_adrenaline", 60, isUpgraded, instanceId = instanceId) {
    private val en = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "에너지 +$en, 버린 더미에 공허 1장 추가"
    override fun play(context: BattleContext) {
        context.gainEnergy(en)
        context.addCardToDiscard(VoidStatusCard())
    }
    override fun upgrade(): Card = TurboCard(true, instanceId)
}

class ZapBoltCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("zap_bolt", "전격 파편", 0, "art_lightning", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 4
    private val bonus = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 다음 공격 피해 +$bonus"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.player, SpellChargeEffect(bonus))
    }
    override fun upgrade(): Card = ZapBoltCard(true, instanceId)
}

class IceShardCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("ice_shard", "얼음 파편", 1, "art_frost_armor", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 8 else 6
    private val blk = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.FROST_ARMOR
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 방어도 +$blk, 약화 1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.grantBlock(context.player, blk)
        context.applyStatus(context.enemy, WeakEffect(1))
    }
    override fun upgrade(): Card = IceShardCard(true, instanceId)
}

class ManaFocusCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("mana_focus", "마력 응집", 1, "art_inflame", 60, isUpgraded, instanceId = instanceId) {
    private val str = if (isUpgraded) 3 else 2
    private val blk = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 힘 +$str, 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, TempStrengthEffect(str))
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = ManaFocusCard(true, instanceId)
}

// ==================== ARCANE MAGE UNCOMMON (30 NEW) ====================

class BlizzardCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("blizzard", "눈보라", 1, "art_frost_armor", 85, isUpgraded, instanceId = instanceId) {
    private val perBlock = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BLIZZARD_STORM
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "이번 전투 방어도 획득 횟수 × 피해 $perBlock"
    override fun play(context: BattleContext) {
        val dmg = context.blockGainCountInBattle * perBlock
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = BlizzardCard(true, instanceId)
}

class BullseyeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("bullseye", "정조준", 1, "art_lightning", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 11 else 8
    private val vuln = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 취약 $vuln"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, VulnerableEffect(vuln))
    }
    override fun upgrade(): Card = BullseyeCard(true, instanceId)
}

class DoomAndGloomCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("doom_and_gloom", "파멸과 암울", 2, "art_poison_nova", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 14 else 10
    private val psn = if (isUpgraded) 5 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 적에게 중독 $psn"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, PoisonEffect(psn))
    }
    override fun upgrade(): Card = DoomAndGloomCard(true, instanceId)
}

class FtlCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("ftl", "광속 타격", 0, "art_lightning", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 5
    private val limit = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 이번 턴 ${limit}장 미만 사용 시 드로우 1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (context.cardsPlayedThisTurn <= limit) {
            context.drawCards(1)
        }
    }
    override fun upgrade(): Card = FtlCard(true, instanceId)
}

class MelterCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("melter", "용해 광선", 1, "art_meteor", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 14 else 10
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.HYPERBEAM
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적의 모든 방어도 제거 후 피해 $dmg"
    override fun play(context: BattleContext) {
        context.enemy.resetBlock()
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = MelterCard(true, instanceId)
}

class RipAndTearCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("rip_and_tear", "찢어발기기", 1, "art_twin_strike", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 7
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $dmg × 2회"
    override fun play(context: BattleContext) {
        repeat(2) {
            if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg)
        }
    }
    override fun upgrade(): Card = RipAndTearCard(true, instanceId)
}

class ScrapeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("scrape", "마력 긁기", 1, "art_trance", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 7
    private val draw = if (isUpgraded) 5 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 드로우 $draw (0비용만 유지)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        val drawn = context.deck.draw(draw)
        drawn.forEach { card ->
            card.onDrawn(context)
            if (card.cost != 0) {
                context.deck.discardFromHand(card)
                card.onDiscarded(context)
            }
        }
    }
    override fun upgrade(): Card = ScrapeCard(true, instanceId)
}

class SunderCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("sunder", "분쇄", 3, "art_meteor", 90, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 32 else 24
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.METEOR
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 적 처치 시 에너지 +3"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (!context.enemy.isAlive) {
            context.gainEnergy(3)
        }
    }
    override fun upgrade(): Card = SunderCard(true, instanceId)
}

class AggregateCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("aggregate", "마력 집결", 1, "art_adrenaline", 80, isUpgraded, instanceId = instanceId) {
    private val divisor = if (isUpgraded) 3 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "뽑을 더미 ${divisor}장당 에너지 +1"
    override fun play(context: BattleContext) {
        val gain = context.deck.drawPile.size / divisor
        if (gain > 0) context.gainEnergy(gain)
    }
    override fun upgrade(): Card = AggregateCard(true, instanceId)
}

class AutoShieldsCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("auto_shields", "자동 방어막", 1, "art_iron_wall", 80, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 15 else 11
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도가 0일 때 방어도 +$blk"
    override fun play(context: BattleContext) {
        if (context.player.block == 0) {
            context.grantBlock(context.player, blk)
        }
    }
    override fun upgrade(): Card = AutoShieldsCard(true, instanceId)
}

class BootSequenceCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("boot_sequence", "기동 시퀀스", 0, "art_frost_armor", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val blk = if (isUpgraded) 13 else 10
    override val affiliation = CardAffiliation.MAGE
    override val isInnate = true
    override val vfxStyle = CardVfxStyle.BUFFER_SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "선천성, 방어도 +$blk (소멸)"
    override fun play(context: BattleContext) { context.grantBlock(context.player, blk) }
    override fun upgrade(): Card = BootSequenceCard(true, instanceId)
}

class ChaosCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("chaos", "혼돈의 주문", 1, "art_inflame", 80, isUpgraded, instanceId = instanceId) {
    private val times = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "무작위 효과 ${times}회 발동 (피해10/방어10/힘2)"
    override fun play(context: BattleContext) {
        repeat(times) {
            when (context.random.nextInt(3)) {
                0 -> context.dealAttackDamage(context.player, context.enemy, 10)
                1 -> context.grantBlock(context.player, 10)
                else -> context.applyStatus(context.player, StrengthEffect(2))
            }
        }
    }
    override fun upgrade(): Card = ChaosCard(true, instanceId)
}

class ChillCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("chill", "냉기 파동", 0, "art_frost_armor", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val blk = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.MAGE
    override val isInnate get() = isUpgraded
    override val vfxStyle = CardVfxStyle.BLIZZARD_STORM
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = if (isUpgraded) "선천성, 약화 2, 방어도 +$blk (소멸)" else "적 약화 2, 방어도 +$blk (소멸)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, WeakEffect(2))
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = ChillCard(true, instanceId)
}

class ConsumeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("consume", "마력 동화", 2, "art_metallicize", 85, isUpgraded, instanceId = instanceId) {
    private val amt = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "힘 +$amt, 금속화 +$amt"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, StrengthEffect(amt))
        context.applyStatus(context.player, MetallicizeEffect(amt))
    }
    override fun upgrade(): Card = ConsumeCard(true, instanceId)
}

class DarknessCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("darkness", "어둠 응축", 1, "art_poison_nova", 80, isUpgraded, instanceId = instanceId) {
    private val psn = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적에게 취약 2, 중독 $psn"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, VulnerableEffect(2))
        context.applyStatus(context.enemy, PoisonEffect(psn))
    }
    override fun upgrade(): Card = DarknessCard(true, instanceId)
}

class DoubleEnergyCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("double_energy", "에너지 증폭", if (isUpgraded) 0 else 1, "art_adrenaline", 90, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ELECTRODYNAMICS
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "현재 에너지 2배 (소멸)"
    override fun play(context: BattleContext) {
        val current = context.player.energy
        if (current > 0) context.gainEnergy(current)
    }
    override fun upgrade(): Card = DoubleEnergyCard(true, instanceId)
}

class EquilibriumCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("equilibrium", "균형", 2, "art_frost_armor", 85, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 16 else 13
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFFER_SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 이번 턴 손패 유지"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, RetainHandTurnEffect(1))
    }
    override fun upgrade(): Card = EquilibriumCard(true, instanceId)
}

class ForceFieldCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("force_field", "역장", 4, "art_iron_wall", 85, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 16 else 12
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFFER_SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk (전투 중 사용한 파워당 비용 -1)"
    override fun canBePlayed(context: BattleContext): Boolean {
        val reduced = (cost - context.powersPlayedInBattle).coerceAtLeast(0)
        return context.player.energy >= reduced
    }
    override fun play(context: BattleContext) { context.grantBlock(context.player, blk) }
    override fun upgrade(): Card = ForceFieldCard(true, instanceId)
}

class FusionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("fusion", "핵융합", if (isUpgraded) 1 else 2, "art_meteor", 90, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "매 턴 시작 에너지 +1 (2턴 지속)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, FusionEffect(2))
    }
    override fun upgrade(): Card = FusionCard(true, instanceId)
}

class GeneticAlgorithmCard(
    isUpgraded: Boolean = false,
    private var accumulatedBlock: Int = 3,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("genetic_algorithm", "진화 방벽", 1, "art_iron_wall", 90, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val growth = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFFER_SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$accumulatedBlock, 사용마다 영구 +$growth (소멸)"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, accumulatedBlock)
        accumulatedBlock += growth
    }
    override fun upgrade(): Card = GeneticAlgorithmCard(true, accumulatedBlock, instanceId)
}

class GlacierCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("glacier", "빙하", 2, "art_frost_armor", 90, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 16 else 12
    private val thorns = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BLIZZARD_STORM
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 가시 +$thorns"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, ThornsEffect(thorns))
    }
    override fun upgrade(): Card = GlacierCard(true, instanceId)
}

class OverclockCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("overclock", "오버클럭", 0, "art_trance", 80, isUpgraded, instanceId = instanceId) {
    private val draw = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "드로우 $draw, 버린 더미에 화상 1장 추가"
    override fun play(context: BattleContext) {
        context.drawCards(draw)
        context.addCardToDiscard(BurnStatusCard())
    }
    override fun upgrade(): Card = OverclockCard(true, instanceId)
}

class RecycleCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("recycle", "마력 재활용", if (isUpgraded) 0 else 1, "art_adrenaline", 85, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "손패 1장 소멸, 그 카드의 비용만큼 에너지 획득"
    override fun play(context: BattleContext) {
        val target = context.deck.hand.maxByOrNull { it.cost } ?: return
        val gained = target.cost.coerceAtLeast(0)
        if (context.exhaustFromHandWithHooks(target) && gained > 0) {
            context.gainEnergy(gained)
        }
    }
    override fun upgrade(): Card = RecycleCard(true, instanceId)
}

class ReinforcedBodyCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("reinforced_body", "강화 마력체", 0, "art_iron_wall", 85, isUpgraded, instanceId = instanceId) {
    private val perEnergy = if (isUpgraded) 9 else 7
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "남은 에너지 전부 소모, 에너지당 방어도 +$perEnergy"
    override fun play(context: BattleContext) {
        val x = context.player.energy
        if (x > 0) {
            context.player.spendEnergy(x)
            context.grantBlock(context.player, x * perEnergy)
        }
    }
    override fun upgrade(): Card = ReinforcedBodyCard(true, instanceId)
}

class ReprogramCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("reprogram", "재설계", 1, "art_inflame", 80, isUpgraded, instanceId = instanceId) {
    private val str = if (isUpgraded) 3 else 2
    private val blk = if (isUpgraded) 9 else 6
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "힘 +$str, 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, StrengthEffect(str))
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = ReprogramCard(true, instanceId)
}

class SkimCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("skim", "마력 훑기", 1, "art_trance", 80, isUpgraded, instanceId = instanceId) {
    private val draw = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "드로우 $draw"
    override fun play(context: BattleContext) { context.drawCards(draw) }
    override fun upgrade(): Card = SkimCard(true, instanceId)
}

class TempestCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("tempest", "폭풍 소환", 2, "art_lightning", 90, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 5
    private val hits = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ELECTRODYNAMICS
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적에게 번개 피해 $dmg × ${hits}회 (소멸)"
    override fun play(context: BattleContext) {
        repeat(hits) {
            if (context.enemy.isAlive) context.enemy.takeDirectDamage(dmg)
        }
    }
    override fun upgrade(): Card = TempestCard(true, instanceId)
}

class WhiteNoiseCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("white_noise", "백색 잡음", if (isUpgraded) 0 else 1, "art_inflame", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "무작위 파워 1장 생성 (이번 턴 비용 0, 소멸)"
    override fun play(context: BattleContext) {
        val power = MageCardCatalog.randomMagePowerCard(context.random)
        power.setTurnCostOverride(0)
        context.addCardToHand(power)
    }
    override fun upgrade(): Card = WhiteNoiseCard(true, instanceId)
}

class CapacitorCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("capacitor", "마력 축전기", 1, "art_metallicize", 90, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 4 else 3
    private val str = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "턴 종료 시 방어도 +$blk, 힘 +$str"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, CapacitorBlockEffect(blk))
        context.applyStatus(context.player, CapacitorStrengthEffect(str))
    }
    override fun upgrade(): Card = CapacitorCard(true, instanceId)
}

class HeatsinksCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("heatsinks", "마력 방열판", 1, "art_trance", 90, isUpgraded, instanceId = instanceId) {
    private val draw = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "파워 카드 사용마다 드로우 $draw"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, HeatsinksEffect(draw))
    }
    override fun upgrade(): Card = HeatsinksCard(true, instanceId)
}

// ==================== ARCANE MAGE RARE (17 NEW) ====================

class AllForOneCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("all_for_one", "하나를 위한 모두", 2, "art_inflame", 125, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 14 else 10
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 버린 더미의 모든 0비용 카드 손패로"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.deck.returnAllZeroCostFromDiscardToHand()
    }
    override fun upgrade(): Card = AllForOneCard(true, instanceId)
}

class CoreSurgeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("core_surge", "코어 폭주", 1, "art_lightning", 120, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 15 else 11
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ELECTRODYNAMICS
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "피해 $dmg, 디버프 면역 1회 (소멸)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.player, ArtifactEffect(1))
    }
    override fun upgrade(): Card = CoreSurgeCard(true, instanceId)
}

class HyperbeamCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("hyperbeam", "하이퍼 빔", 2, "art_meteor", 125, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 34 else 26
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.HYPERBEAM
    override val animMotion = CardAnimMotion.METEOR_DROP
    override val description get() = "피해 $dmg, 자신의 힘 -2"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.player.reduceStrength(2)
    }
    override fun upgrade(): Card = HyperbeamCard(true, instanceId)
}

class AmplifyCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("amplify", "주문 증폭", 1, "art_inflame", 120, isUpgraded, instanceId = instanceId) {
    private val stacks = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ECHO_FORM
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 다음 파워 카드 ${stacks}장 2회 발동"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, AmplifyEffect(stacks))
    }
    override fun upgrade(): Card = AmplifyCard(true, instanceId)
}

class FissionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("fission", "마력 분열", 0, "art_adrenaline", 130, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val amt = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "에너지 +$amt, 드로우 $amt (소멸)"
    override fun play(context: BattleContext) {
        context.gainEnergy(amt)
        context.drawCards(amt)
    }
    override fun upgrade(): Card = FissionCard(true, instanceId)
}

class MultiCastCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("multi_cast", "다중 시전", 2, "art_adrenaline", 130, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val totalCasts = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ECHO_FORM
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "이번 턴 다음 공격 카드 ${totalCasts}회 발동 (소멸)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, MultiCastEffect(totalCasts - 1))
    }
    override fun upgrade(): Card = MultiCastCard(true, instanceId)
}

class RainbowCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("rainbow", "무지개 마력", 2, "art_inflame", 120, isUpgraded, exhaustOnPlay = !isUpgraded, instanceId = instanceId) {
    private val amt = if (isUpgraded) 10 else 8
    private val str = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = if (isUpgraded) "피해 $amt, 방어도 +$amt, 힘 +$str" else "피해 $amt, 방어도 +$amt, 힘 +$str (소멸)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, amt)
        context.grantBlock(context.player, amt)
        context.applyStatus(context.player, StrengthEffect(str))
    }
    override fun upgrade(): Card = RainbowCard(true, instanceId)
}

class RebootCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("reboot", "마력 재부팅", 0, "art_trance", 120, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val draw = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "손패·버린 더미 전부 덱에 섞고 드로우 $draw (소멸)"
    override fun play(context: BattleContext) {
        val drawn = context.deck.rebootAndDraw(draw)
        drawn.forEach { it.onDrawn(context) }
    }
    override fun upgrade(): Card = RebootCard(true, instanceId)
}

class SeekCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("seek", "마력 탐색", 0, "art_trance", 135, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val count = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_BOLT
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "뽑을 더미에서 핵심 카드 ${count}장 손패로 (소멸)"
    override fun play(context: BattleContext) {
        context.deck.seekFromDrawToHand(count)
    }
    override fun upgrade(): Card = SeekCard(true, instanceId)
}

class BiasedCognitionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("biased_cognition", "편향된 지성", 1, "art_inflame", 130, isUpgraded, instanceId = instanceId) {
    private val str = if (isUpgraded) 5 else 4
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ARCANE_NOVA
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "힘 +$str, 매 턴 힘 -1"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, StrengthEffect(str))
        context.applyStatus(context.player, BiasDecayEffect(1))
    }
    override fun upgrade(): Card = BiasedCognitionCard(true, instanceId)
}

class BufferCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("buffer", "마력 완충", 2, "art_frost_armor", 130, isUpgraded, instanceId = instanceId) {
    private val stacks = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.BUFFER_SHIELD
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "다음 HP 피해 ${stacks}회 완전 무효화"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, BufferEffect(stacks))
    }
    override fun upgrade(): Card = BufferCard(true, instanceId)
}

class CreativeAiCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("creative_ai", "창조적 지성", if (isUpgraded) 2 else 3, "art_inflame", 130, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ECHO_FORM
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "매 턴 시작 무작위 파워 카드 1장 손패 추가"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, CreativeAiEffect(1))
    }
    override fun upgrade(): Card = CreativeAiCard(true, instanceId)
}

class EchoFormCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("echo_form", "메아리의 형상", 3, "art_adrenaline", 140, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val isEthereal get() = !isUpgraded
    override val vfxStyle = CardVfxStyle.ECHO_FORM
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = if (isUpgraded) "매 턴 첫 번째 카드 2회 발동" else "휘발성, 매 턴 첫 번째 카드 2회 발동"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, EchoFormEffect(1))
    }
    override fun upgrade(): Card = EchoFormCard(true, instanceId)
}

class ElectrodynamicsCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("electrodynamics", "전자기 역학", 2, "art_lightning", 130, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 6
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ELECTRODYNAMICS
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "매 턴 종료 적에게 번개 피해 $dmg"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, ElectrodynamicsEffect(dmg))
    }
    override fun upgrade(): Card = ElectrodynamicsCard(true, instanceId)
}

class MachineLearningCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("machine_learning", "마력 학습", 1, "art_trance", 120, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.MAGE
    override val isInnate get() = isUpgraded
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = if (isUpgraded) "선천성, 매 턴 시작 드로우 +1" else "매 턴 시작 드로우 +1"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, MachineLearningEffect(1))
    }
    override fun upgrade(): Card = MachineLearningCard(true, instanceId)
}

class SelfRepairCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("self_repair", "자가 수복", 1, "art_frost_armor", 125, isUpgraded, instanceId = instanceId) {
    private val heal = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.HEAL
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "전투 종료 시 HP +$heal 회복"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, SelfRepairEffect(heal))
    }
    override fun upgrade(): Card = SelfRepairCard(true, instanceId)
}

class StaticDischargeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("static_discharge", "정전기 방전", 1, "art_lightning", 120, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 6
    override val affiliation = CardAffiliation.MAGE
    override val vfxStyle = CardVfxStyle.ELECTRODYNAMICS
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "HP 피해를 받을 때마다 적에게 번개 피해 $dmg 반격"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, StaticDischargeEffect(dmg))
    }
    override fun upgrade(): Card = StaticDischargeCard(true, instanceId)
}

// ==================== ARCANE MAGE COMPLETE 75-CARD CATALOG ====================

object MageCardCatalog {
    fun all75MageFactories(): List<() -> Card> = listOf(
        // Basic (4)
        { ArcaneBoltCard() }, { MageDefendCard() }, { ManaSurgeCard() }, { FrostSparkCard() },
        // Common (23)
        { LightningChainCard() }, { FrostArmorCard() }, { BallLightningCard() }, { BarrageCard() },
        { BeamCellCard() }, { ClawBeamCard() }, { ColdSnapCard() }, { CompileDriverCard() },
        { GoForTheEyesCard() }, { ReboundCard() }, { StreamlineCard() }, { SweepingBeamCard() },
        { ChargeBatteryCard() }, { CoolheadedCard() }, { HologramCard() }, { LeapCard() },
        { RecursionCard() }, { StackManaCard() }, { SteamBarrierCard() }, { TurboCard() },
        { ZapBoltCard() }, { IceShardCard() }, { ManaFocusCard() },
        // Uncommon (30)
        { BlizzardCard() }, { BullseyeCard() }, { DoomAndGloomCard() }, { FtlCard() },
        { MelterCard() }, { RipAndTearCard() }, { ScrapeCard() }, { SunderCard() },
        { AggregateCard() }, { AutoShieldsCard() }, { BootSequenceCard() }, { ChaosCard() },
        { ChillCard() }, { ConsumeCard() }, { DarknessCard() }, { DoubleEnergyCard() },
        { EquilibriumCard() }, { ForceFieldCard() }, { FusionCard() }, { GeneticAlgorithmCard() },
        { GlacierCard() }, { OverclockCard() }, { RecycleCard() }, { ReinforcedBodyCard() },
        { ReprogramCard() }, { SkimCard() }, { TempestCard() }, { WhiteNoiseCard() },
        { CapacitorCard() }, { HeatsinksCard() },
        // Rare (18)
        { MeteorStrikeCard() }, { AllForOneCard() }, { CoreSurgeCard() }, { HyperbeamCard() },
        { AmplifyCard() }, { FissionCard() }, { MultiCastCard() }, { RainbowCard() },
        { RebootCard() }, { SeekCard() }, { BiasedCognitionCard() }, { BufferCard() },
        { CreativeAiCard() }, { EchoFormCard() }, { ElectrodynamicsCard() },
        { MachineLearningCard() }, { SelfRepairCard() }, { StaticDischargeCard() }
    )

    fun mageRewardFactories(): List<() -> Card> =
        all75MageFactories().drop(4) // Exclude Basic starter cards from rewards

    fun randomMagePowerCard(random: Random): Card {
        val powerFactories: List<() -> Card> = listOf(
            { CapacitorCard() },
            { HeatsinksCard() },
            { BiasedCognitionCard() },
            { BufferCard() },
            { CreativeAiCard() },
            { EchoFormCard() },
            { ElectrodynamicsCard() },
            { MachineLearningCard() },
            { SelfRepairCard() },
            { StaticDischargeCard() }
        )
        return powerFactories[random.nextInt(powerFactories.size)]()
    }
}
