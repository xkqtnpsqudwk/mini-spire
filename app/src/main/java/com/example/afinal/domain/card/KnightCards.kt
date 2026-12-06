package com.example.afinal.domain.card

import com.example.afinal.domain.intent.IntentCategory
import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.status.BarricadeEffect
import com.example.afinal.domain.status.BerserkEffect
import com.example.afinal.domain.status.BrutalityEffect
import com.example.afinal.domain.status.CombustEffect
import com.example.afinal.domain.status.CorruptionEffect
import com.example.afinal.domain.status.DarkEmbraceEffect
import com.example.afinal.domain.status.DoubleTapEffect
import com.example.afinal.domain.status.EvolveEffect
import com.example.afinal.domain.status.FeelNoPainEffect
import com.example.afinal.domain.status.FlameBarrierEffect
import com.example.afinal.domain.status.JuggernautEffect
import com.example.afinal.domain.status.NextTurnBlockEffect
import com.example.afinal.domain.status.RageEffect
import com.example.afinal.domain.status.RuptureEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.TempStrengthEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import java.util.UUID

// ==================== IRON KNIGHT COMMON CARDS (22 NEW) ====================

class IronWaveKCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("iron_wave_k", "강철 파동", 1, "art_iron_wall", 55, isUpgraded, instanceId = instanceId) {
    private val amt = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD_BASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $amt, 방어도 +$amt"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, amt)
        context.dealAttackDamage(context.player, context.enemy, amt)
    }
    override fun upgrade(): Card = IronWaveKCard(true, instanceId)
}

class AngerCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("anger", "분노", 0, "art_strike", 50, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 8 else 6
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 복사본 버린 더미 추가"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.addCardToDiscard(AngerCard(isUpgraded))
    }
    override fun upgrade(): Card = AngerCard(true, instanceId)
}

class CleaveCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("cleave", "가르기", 1, "art_whirlwind", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 11 else 8
    private val pierce = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.WHIRLWIND
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description get() = "피해 $dmg (관통 $pierce)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (context.enemy.isAlive) context.enemy.takeDirectDamage(pierce)
    }
    override fun upgrade(): Card = CleaveCard(true, instanceId)
}

class ClotheslineCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("clothesline", "후려치기", 2, "art_bash", 65, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 14 else 12
    private val weak = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 약화 $weak"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, WeakEffect(weak))
    }
    override fun upgrade(): Card = ClotheslineCard(true, instanceId)
}

class HeadbuttCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("headbutt", "박치기", 1, "art_bash", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 12 else 9
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 버린 더미 1장 덱 위로"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.deck.moveTopDiscardToTopDraw()
    }
    override fun upgrade(): Card = HeadbuttCard(true, instanceId)
}

class HeavyBladeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("heavy_blade", "무거운 검", 2, "art_execute", 65, isUpgraded, instanceId = instanceId) {
    private val mult = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.EXECUTE
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 14 (힘 효과 ${mult}배)"
    override fun play(context: BattleContext) {
        val str = context.player.getStatusStacks("strength") + context.player.getStatusStacks("temp_strength")
        val extra = str * (mult - 1)
        context.dealAttackDamage(context.player, context.enemy, 14 + extra)
    }
    override fun upgrade(): Card = HeavyBladeCard(true, instanceId)
}

class PerfectedStrikeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("perfected_strike", "완벽한 타격", 2, "art_strike", 60, isUpgraded, instanceId = instanceId) {
    private val bonusPer = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 6 + 타격 카드당 +$bonusPer"
    override fun play(context: BattleContext) {
        val allCards = context.deck.drawPile + context.deck.hand + context.deck.discardPile
        val strikeCount = allCards.count { it.baseName.contains("타격") }
        context.dealAttackDamage(context.player, context.enemy, 6 + strikeCount * bonusPer)
    }
    override fun upgrade(): Card = PerfectedStrikeCard(true, instanceId)
}

class SwordBoomerangCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("sword_boomerang", "검 부메랑", 1, "art_twin_strike", 60, isUpgraded, instanceId = instanceId) {
    private val hits = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 3 × ${hits}회"
    override fun play(context: BattleContext) {
        repeat(hits) {
            if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, 3)
        }
    }
    override fun upgrade(): Card = SwordBoomerangCard(true, instanceId)
}

class ThunderclapCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("thunderclap", "천둥 강타", 1, "art_lightning", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 7 else 4
    private val vuln = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.LIGHTNING
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 취약 $vuln"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, VulnerableEffect(vuln))
    }
    override fun upgrade(): Card = ThunderclapCard(true, instanceId)
}

class WildStrikeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("wild_strike", "거친 일격", 1, "art_strike", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 17 else 12
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 덱에 상처 1 추가"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.addCardToDrawPile(WoundStatusCard())
    }
    override fun upgrade(): Card = WildStrikeCard(true, instanceId)
}

class ArmamentsCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("armaments", "무장", 1, "art_defend", 60, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = if (isUpgraded) "방어도 +5, 모든 손패 강화" else "방어도 +5, 손패 1장 강화"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, 5)
        context.deck.upgradeHandCards(all = isUpgraded)
    }
    override fun upgrade(): Card = ArmamentsCard(true, instanceId)
}

class FlexCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("flex", "근육 단련", 0, "art_inflame", 50, isUpgraded, instanceId = instanceId) {
    private val str = if (isUpgraded) 4 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 힘 +$str"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, TempStrengthEffect(str))
    }
    override fun upgrade(): Card = FlexCard(true, instanceId)
}

class HavocCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("havoc", "파괴", if (isUpgraded) 0 else 1, "art_bash", 55, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "덱 맨 위 카드 무료 실행 후 소멸"
    override fun play(context: BattleContext) {
        val top = context.deck.popTopDrawCard() ?: return
        if (top.isPlayable) top.play(context)
        context.notifyCardExhausted(top)
    }
    override fun upgrade(): Card = HavocCard(true, instanceId)
}

class ShrugItOffCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("shrug_it_off", "어깨 으쓱", 1, "art_defend", 60, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 11 else 8
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 드로우 1"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.drawCards(1)
    }
    override fun upgrade(): Card = ShrugItOffCard(true, instanceId)
}

class TrueGritCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("true_grit", "진정한 용기", 1, "art_iron_wall", 55, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 9 else 7
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 손패 1장 소멸"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.exhaustUpToFromHand(1)
    }
    override fun upgrade(): Card = TrueGritCard(true, instanceId)
}

class WarcryCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("warcry", "전쟁의 함성", 0, "art_intimidate", 50, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "드로우 $drawCount, 1장 덱 위로 (소멸)"
    override fun play(context: BattleContext) {
        context.drawCards(drawCount)
        context.deck.hand.lastOrNull()?.let { context.deck.moveHandCardToTopDraw(it) }
    }
    override fun upgrade(): Card = WarcryCard(true, instanceId)
}

class ClashCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("clash", "격돌", 0, "art_execute", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 18 else 14
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.EXECUTE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "손패가 공격뿐일 때: 피해 $dmg"
    override fun canBePlayed(context: BattleContext): Boolean =
        context.deck.hand.all { it.type == CardType.ATTACK }
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = ClashCard(true, instanceId)
}

class TwinCleaveCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("twin_cleave", "연속 베기", 1, "art_twin_strike", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $dmg × 2회"
    override fun play(context: BattleContext) {
        repeat(2) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg) }
    }
    override fun upgrade(): Card = TwinCleaveCard(true, instanceId)
}

class ShieldBraceCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("shield_brace", "방패 자세", 1, "art_defend", 55, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 8 else 6
    private val nextBlk = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 다음 턴 +$nextBlk"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, NextTurnBlockEffect(nextBlk))
    }
    override fun upgrade(): Card = ShieldBraceCard(true, instanceId)
}

class PommelBashCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("pommel_bash", "자루 치기", 1, "art_pommel", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 6
    private val weak = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 약화 $weak"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, WeakEffect(weak))
    }
    override fun upgrade(): Card = PommelBashCard(true, instanceId)
}

class BattleShoutCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("battle_shout", "전투의 외침", 1, "art_intimidate", 55, isUpgraded, instanceId = instanceId) {
    private val amt = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "적 약화 $amt, 이번 턴 힘 +$amt"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, WeakEffect(amt))
        context.applyStatus(context.player, TempStrengthEffect(amt))
    }
    override fun upgrade(): Card = BattleShoutCard(true, instanceId)
}

class SteelThrustCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("steel_thrust", "강철 찌르기", 1, "art_pommel", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 11 else 8
    private val blk = if (isUpgraded) 4 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = SteelThrustCard(true, instanceId)
}

// ==================== IRON KNIGHT UNCOMMON CARDS (28 NEW) ====================

class BloodForBloodCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("blood_for_blood", "피에는 피", if (isUpgraded) 3 else 4, "art_reaper", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 22 else 18
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg (HP 손실마다 비용 -1)"
    override fun onDrawn(context: BattleContext) {
        val base = if (isUpgraded) 3 else 4
        setCombatCostOverride((base - context.playerHpLossCountInBattle).coerceAtLeast(0))
    }
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = BloodForBloodCard(true, instanceId)
}

class CarnageCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("carnage", "대학살", 2, "art_execute", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 28 else 20
    override val affiliation = CardAffiliation.KNIGHT
    override val isEthereal = true
    override val vfxStyle = CardVfxStyle.BLUDGEON_CRUSH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "휘발성. 피해 $dmg"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = CarnageCard(true, instanceId)
}

class DropkickCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("dropkick", "드롭킥", 1, "art_pommel", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg (적 취약 시 에너지+1·드로우1)"
    override fun play(context: BattleContext) {
        val wasVuln = context.enemy.getStatusStacks("vulnerable") > 0
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (wasVuln) {
            context.gainEnergy(1)
            context.drawCards(1)
        }
    }
    override fun upgrade(): Card = DropkickCard(true, instanceId)
}

class HemokinesisCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("hemokinesis", "혈기 폭발", 1, "art_reaper", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 20 else 15
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.DRAIN_PULSE
    override val description get() = "HP 2 소모, 피해 $dmg"
    override fun play(context: BattleContext) {
        context.loseHpFromCard(2)
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = HemokinesisCard(true, instanceId)
}

class PummelCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("pummel", "난타", 1, "art_twin_strike", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val hits = if (isUpgraded) 5 else 4
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 2 × ${hits}회 (소멸)"
    override fun play(context: BattleContext) {
        repeat(hits) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, 2) }
    }
    override fun upgrade(): Card = PummelCard(true, instanceId)
}

class RampageCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("rampage", "광란", 1, "art_bash", 85, isUpgraded, instanceId = instanceId) {
    private var bonusDmg = 0
    private val step = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 ${8 + bonusDmg} (사용마다 +$step)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, 8 + bonusDmg)
        bonusDmg += step
    }
    override fun upgrade(): Card = RampageCard(true, instanceId)
}

class RecklessChargeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("reckless_charge", "무모한 돌격", 0, "art_strike", 75, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 덱에 어지러움 추가"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.addCardToDrawPile(DazedStatusCard())
    }
    override fun upgrade(): Card = RecklessChargeCard(true, instanceId)
}

class SearingBlowCard(
    private val upgradeLevel: Int = 0,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard("searing_blow", "작열 타격", 2, "art_meteor", 85, isUpgraded = upgradeLevel > 0, instanceId = instanceId) {
    private val dmg = 12 + upgradeLevel * (upgradeLevel + 7) / 2
    override val affiliation = CardAffiliation.KNIGHT
    override val canBeUpgraded = true
    override val vfxStyle = CardVfxStyle.METEOR
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg (무한 강화 +$upgradeLevel)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = SearingBlowCard(upgradeLevel + 1, instanceId)
}

class SeverSoulCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("sever_soul", "영혼 절단", 2, "art_execute", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 22 else 16
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.EXECUTE
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "비공격 손패 소멸, 피해 $dmg"
    override fun play(context: BattleContext) {
        context.exhaustNonAttacksFromHand()
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = SeverSoulCard(true, instanceId)
}

class UppercutCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("uppercut", "어퍼컷", 2, "art_bash", 85, isUpgraded, instanceId = instanceId) {
    private val stacks = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 13, 약화 $stacks, 취약 $stacks"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, 13)
        context.applyStatus(context.enemy, WeakEffect(stacks))
        context.applyStatus(context.enemy, VulnerableEffect(stacks))
    }
    override fun upgrade(): Card = UppercutCard(true, instanceId)
}

class BloodlettingCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("bloodletting", "사혈", 0, "art_reaper", 75, isUpgraded, instanceId = instanceId) {
    private val energy = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.DRAIN_PULSE
    override val description get() = "HP 3 소모, 에너지 +$energy"
    override fun play(context: BattleContext) {
        context.loseHpFromCard(3)
        context.gainEnergy(energy)
    }
    override fun upgrade(): Card = BloodlettingCard(true, instanceId)
}

class BurningPactCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("burning_pact", "불타는 서약", 1, "art_demon_form", 80, isUpgraded, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.DEMON_AURA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "손패 1장 소멸, 드로우 $drawCount"
    override fun play(context: BattleContext) {
        context.exhaustUpToFromHand(1)
        context.drawCards(drawCount)
    }
    override fun upgrade(): Card = BurningPactCard(true, instanceId)
}

class DisarmCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("disarm", "무장 해제", 1, "art_intimidate", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val amt = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적 힘 -$amt (소멸)"
    override fun play(context: BattleContext) {
        context.enemy.reduceStrength(amt)
        context.applyStatus(context.enemy, WeakEffect(1))
    }
    override fun upgrade(): Card = DisarmCard(true, instanceId)
}

class DualWieldCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("dual_wield", "이도류", 1, "art_twin_strike", 80, isUpgraded, instanceId = instanceId) {
    private val copies = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "손패 공격/파워 ${copies}장 복사 추가"
    override fun play(context: BattleContext) {
        val target = context.deck.hand.firstOrNull { it.type == CardType.ATTACK || it.type == CardType.POWER } ?: return
        repeat(copies) {
            context.addCardToHand(if (target.isUpgraded) target.upgrade() else StrikeCard())
        }
    }
    override fun upgrade(): Card = DualWieldCard(true, instanceId)
}

class EntrenchCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("entrench", "참호 구축", if (isUpgraded) 1 else 2, "art_iron_wall", 85, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BARRICADE_WALL
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "현재 방어도 2배"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, context.player.block)
    }
    override fun upgrade(): Card = EntrenchCard(true, instanceId)
}

class FlameBarrierCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("flame_barrier", "화염 장벽", 2, "art_frost_armor", 85, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 16 else 12
    private val thorns = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.FLAME_BARRIER
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 이번 턴 반사 $thorns"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, FlameBarrierEffect(thorns))
    }
    override fun upgrade(): Card = FlameBarrierCard(true, instanceId)
}

class GhostlyArmorCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("ghostly_armor", "유령 갑옷", 1, "art_iron_wall", 75, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 13 else 10
    override val affiliation = CardAffiliation.KNIGHT
    override val isEthereal = true
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "휘발성. 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = GhostlyArmorCard(true, instanceId)
}

class InfernalBladeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("infernal_blade", "지옥의 검날", if (isUpgraded) 0 else 1, "art_demon_form", 75, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.DEMON_AURA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "무작위 용사 공격 1장 생성 (0비용, 소멸)"
    override fun play(context: BattleContext) {
        val atk = KnightCardCatalog.knightAttackFactories().shuffled(context.random).first()()
        atk.setTurnCostOverride(0)
        context.addCardToHand(atk)
    }
    override fun upgrade(): Card = InfernalBladeCard(true, instanceId)
}

class PowerThroughCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("power_through", "돌파", 1, "art_iron_wall", 80, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 20 else 15
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk, 손패에 상처 2 추가"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.addCardToHand(WoundStatusCard())
        context.addCardToHand(WoundStatusCard())
    }
    override fun upgrade(): Card = PowerThroughCard(true, instanceId)
}

class RageCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("rage", "격노", 0, "art_inflame", 80, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 공격마다 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, RageEffect(blk))
    }
    override fun upgrade(): Card = RageCard(true, instanceId)
}

class SecondWindCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("second_wind", "재기", 1, "art_iron_wall", 85, isUpgraded, instanceId = instanceId) {
    private val perCard = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "비공격 손패 소멸, 장당 방어도 +$perCard"
    override fun play(context: BattleContext) {
        val count = context.exhaustNonAttacksFromHand()
        if (count > 0) context.grantBlock(context.player, count * perCard)
    }
    override fun upgrade(): Card = SecondWindCard(true, instanceId)
}

class SeeingRedCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("seeing_red", "분노 폭발", if (isUpgraded) 0 else 1, "art_adrenaline", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "에너지 +2 (소멸)"
    override fun play(context: BattleContext) {
        context.gainEnergy(2)
    }
    override fun upgrade(): Card = SeeingRedCard(true, instanceId)
}

class SentinelCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("sentinel", "파수꾼", 1, "art_defend", 80, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 8 else 5
    private val exhaustEnergy = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk (소멸 시 에너지 +$exhaustEnergy)"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
    }
    override fun onExhausted(context: BattleContext) {
        context.gainEnergy(exhaustEnergy)
    }
    override fun upgrade(): Card = SentinelCard(true, instanceId)
}

class ShockwaveCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("shockwave", "충격파", 2, "art_intimidate", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val stacks = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "약화 $stacks, 취약 $stacks (소멸)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, WeakEffect(stacks))
        context.applyStatus(context.enemy, VulnerableEffect(stacks))
    }
    override fun upgrade(): Card = ShockwaveCard(true, instanceId)
}

class SpotWeaknessCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("spot_weakness", "약점 간파", 1, "art_inflame", 80, isUpgraded, instanceId = instanceId) {
    private val str = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "적이 공격 의도면 힘 +$str"
    override fun play(context: BattleContext) {
        val cat = context.enemy.currentIntent.category
        if (cat == IntentCategory.ATTACK || cat == IntentCategory.ATTACK_DEFEND) {
            context.applyStatus(context.player, StrengthEffect(str))
        }
    }
    override fun upgrade(): Card = SpotWeaknessCard(true, instanceId)
}

class CombustCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("combust", "연소", 1, "art_demon_form", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.FIEND_FIRE
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "턴 종료 HP -1, 적 피해 $dmg"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, CombustEffect(dmg))
    }
    override fun upgrade(): Card = CombustCard(true, instanceId)
}

class DarkEmbraceCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("dark_embrace", "어둠의 포옹", if (isUpgraded) 1 else 2, "art_demon_form", 90, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.CORRUPTION_BURST
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "카드 소멸마다 드로우 1"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, DarkEmbraceEffect(1))
    }
    override fun upgrade(): Card = DarkEmbraceCard(true, instanceId)
}

class FeelNoPainCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("feel_no_pain", "고통 망각", 1, "art_iron_wall", 90, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BARRICADE_WALL
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "카드 소멸마다 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, FeelNoPainEffect(blk))
    }
    override fun upgrade(): Card = FeelNoPainCard(true, instanceId)
}

// ==================== IRON KNIGHT RARE CARDS (16 NEW) ====================

class BludgeonCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("bludgeon", "몽둥이질", 3, "art_bash", 125, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 42 else 32
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLUDGEON_CRUSH
    override val animMotion = CardAnimMotion.METEOR_DROP
    override val description get() = "피해 $dmg"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = BludgeonCard(true, instanceId)
}

class FeedCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("feed", "포식", 1, "art_reaper", 120, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 12 else 10
    private val maxHpGain = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.DRAIN_PULSE
    override val description get() = "피해 $dmg, 처치 시 최대HP +$maxHpGain (소멸)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (!context.enemy.isAlive) {
            context.player.increaseMaxHp(maxHpGain)
            context.log("포식 성공! 최대 HP +$maxHpGain")
        }
    }
    override fun upgrade(): Card = FeedCard(true, instanceId)
}

class FiendFireCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("fiend_fire", "악마의 불길", 2, "art_meteor", 125, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val perCard = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.FIEND_FIRE
    override val animMotion = CardAnimMotion.METEOR_DROP
    override val description get() = "모든 손패 소멸, 장당 피해 $perCard (소멸)"
    override fun play(context: BattleContext) {
        val count = context.exhaustAllHand()
        repeat(count) {
            if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, perCard)
        }
    }
    override fun upgrade(): Card = FiendFireCard(true, instanceId)
}

class ImmolateCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("immolate", "분신 화염", 2, "art_meteor", 120, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 28 else 21
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.FIEND_FIRE
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 버린 더미에 화상 1 추가"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.addCardToDiscard(BurnStatusCard())
    }
    override fun upgrade(): Card = ImmolateCard(true, instanceId)
}

class DoubleTapCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("double_tap", "이중 타격", 1, "art_twin_strike", 115, isUpgraded, instanceId = instanceId) {
    private val count = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 다음 공격 ${count}장 2회 발동"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, DoubleTapEffect(count))
    }
    override fun upgrade(): Card = DoubleTapCard(true, instanceId)
}

class ExhumeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("exhume", "발굴", if (isUpgraded) 0 else 1, "art_trance", 110, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "소멸 더미 1장 손패로 복구 (소멸)"
    override fun play(context: BattleContext) {
        context.deck.exhumeOneToHand()
    }
    override fun upgrade(): Card = ExhumeCard(true, instanceId)
}

class ImperviousCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("impervious", "난공불락", 2, "art_iron_wall", 125, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val blk = if (isUpgraded) 40 else 30
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BARRICADE_WALL
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk (소멸)"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = ImperviousCard(true, instanceId)
}

class LimitBreakCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("limit_break", "한계 돌파", 1, "art_demon_form", 125, isUpgraded, exhaustOnPlay = !isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.DEMON_AURA
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = if (isUpgraded) "현재 힘 2배" else "현재 힘 2배 (소멸)"
    override fun play(context: BattleContext) {
        val str = context.player.getStatusStacks("strength")
        if (str > 0) context.applyStatus(context.player, StrengthEffect(str))
    }
    override fun upgrade(): Card = LimitBreakCard(true, instanceId)
}

class OfferingCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("offering", "제물", 0, "art_reaper", 130, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "HP 6 소모, 에너지+2, 드로우 $drawCount (소멸)"
    override fun play(context: BattleContext) {
        context.loseHpFromCard(6)
        context.gainEnergy(2)
        context.drawCards(drawCount)
    }
    override fun upgrade(): Card = OfferingCard(true, instanceId)
}

class BarricadeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("barricade", "바리케이드", if (isUpgraded) 2 else 3, "art_iron_wall", 130, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BARRICADE_WALL
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "턴 시작 시 방어도 유지"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, BarricadeEffect())
    }
    override fun upgrade(): Card = BarricadeCard(true, instanceId)
}

class BerserkCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("berserk", "광전사", 0, "art_demon_form", 120, isUpgraded, instanceId = instanceId) {
    private val selfVuln = if (isUpgraded) 1 else 2
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.DEMON_AURA
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "자신 취약 $selfVuln, 매 턴 에너지 +1"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, VulnerableEffect(selfVuln))
        context.applyStatus(context.player, BerserkEffect(1))
    }
    override fun upgrade(): Card = BerserkCard(true, instanceId)
}

class BrutalityCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("brutality", "잔혹함", 0, "art_reaper", 115, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val isInnate = isUpgraded
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = if (isUpgraded) "선천성. 턴 시작 HP-1, 드로우+1" else "턴 시작 HP-1, 드로우+1"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, BrutalityEffect(1))
    }
    override fun upgrade(): Card = BrutalityCard(true, instanceId)
}

class CorruptionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("corruption", "타락", if (isUpgraded) 2 else 3, "art_demon_form", 135, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.CORRUPTION_BURST
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "모든 스킬 비용 0, 사용 시 소멸"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, CorruptionEffect())
    }
    override fun upgrade(): Card = CorruptionCard(true, instanceId)
}

class JuggernautCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("juggernaut", "저거너트", 2, "art_body_slam", 125, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 7 else 5
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.SHIELD_BASH
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "방어도 획득마다 적 피해 $dmg"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, JuggernautEffect(dmg))
    }
    override fun upgrade(): Card = JuggernautCard(true, instanceId)
}

class RuptureCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("rupture", "파열", 1, "art_reaper", 115, isUpgraded, instanceId = instanceId) {
    private val str = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BLOOD_SLASH
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "카드 자해마다 힘 +$str"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, RuptureEffect(str))
    }
    override fun upgrade(): Card = RuptureCard(true, instanceId)
}

class EvolveCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("evolve", "진화", 1, "art_trance", 110, isUpgraded, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.KNIGHT
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "상태이상 드로우마다 드로우 $drawCount"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, EvolveEffect(drawCount))
    }
    override fun upgrade(): Card = EvolveCard(true, instanceId)
}

/**
 * Full 75-card Iron Knight catalog (3 Basic + 72 Reward/Shop pool).
 */
object KnightCardCatalog {
    fun all75KnightFactories(): List<() -> Card> = listOf(
        { StrikeCard() }, { DefendCard() }, { BashCard() }
    ) + knightRewardFactories()

    fun knightAttackFactories(): List<() -> Card> = listOf(
        { BashCard() }, { BodySlamCard() }, { PommelStrikeCard() }, { IronWaveKCard() },
        { AngerCard() }, { CleaveCard() }, { ClotheslineCard() }, { HeadbuttCard() },
        { HeavyBladeCard() }, { PerfectedStrikeCard() }, { SwordBoomerangCard() }, { ThunderclapCard() },
        { WildStrikeCard() }, { ClashCard() }, { TwinCleaveCard() }, { PommelBashCard() },
        { SteelThrustCard() }, { WhirlwindCard() }, { ExecuteCard() }, { BloodForBloodCard() },
        { CarnageCard() }, { DropkickCard() }, { HemokinesisCard() }, { PummelCard() },
        { RampageCard() }, { RecklessChargeCard() }, { SearingBlowCard() }, { SeverSoulCard() },
        { UppercutCard() }, { ReaperCard() }, { BludgeonCard() }, { FeedCard() },
        { FiendFireCard() }, { ImmolateCard() }
    )

    fun knightRewardFactories(): List<() -> Card> = listOf(
        // Common (24)
        { BodySlamCard() }, { PommelStrikeCard() }, { IronWaveKCard() }, { AngerCard() },
        { CleaveCard() }, { ClotheslineCard() }, { HeadbuttCard() }, { HeavyBladeCard() },
        { PerfectedStrikeCard() }, { SwordBoomerangCard() }, { ThunderclapCard() }, { WildStrikeCard() },
        { ArmamentsCard() }, { FlexCard() }, { HavocCard() }, { ShrugItOffCard() },
        { TrueGritCard() }, { WarcryCard() }, { ClashCard() }, { TwinCleaveCard() },
        { ShieldBraceCard() }, { PommelBashCard() }, { BattleShoutCard() }, { SteelThrustCard() },
        // Uncommon (30)
        { WhirlwindCard() }, { ExecuteCard() }, { BloodForBloodCard() }, { CarnageCard() },
        { DropkickCard() }, { HemokinesisCard() }, { PummelCard() }, { RampageCard() },
        { RecklessChargeCard() }, { SearingBlowCard() }, { SeverSoulCard() }, { UppercutCard() },
        { BloodlettingCard() }, { BurningPactCard() }, { DisarmCard() }, { DualWieldCard() },
        { EntrenchCard() }, { FlameBarrierCard() }, { GhostlyArmorCard() }, { InfernalBladeCard() },
        { PowerThroughCard() }, { RageCard() }, { SecondWindCard() }, { SeeingRedCard() },
        { SentinelCard() }, { ShockwaveCard() }, { SpotWeaknessCard() }, { CombustCard() },
        { DarkEmbraceCard() }, { FeelNoPainCard() },
        // Rare (18)
        { ReaperCard() }, { DemonFormCard() }, { BludgeonCard() }, { FeedCard() },
        { FiendFireCard() }, { ImmolateCard() }, { DoubleTapCard() }, { ExhumeCard() },
        { ImperviousCard() }, { LimitBreakCard() }, { OfferingCard() }, { BarricadeCard() },
        { BerserkCard() }, { BrutalityCard() }, { CorruptionCard() }, { JuggernautCard() },
        { RuptureCard() }, { EvolveCard() }
    )
}
