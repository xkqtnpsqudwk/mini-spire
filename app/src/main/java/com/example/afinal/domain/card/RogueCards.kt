package com.example.afinal.domain.card

import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.status.AccuracyEffect
import com.example.afinal.domain.status.AfterImageEffect
import com.example.afinal.domain.status.BlurEffect
import com.example.afinal.domain.status.BurstEffect
import com.example.afinal.domain.status.ChokeEffect
import com.example.afinal.domain.status.DexterityEffect
import com.example.afinal.domain.status.EnvenomEffect
import com.example.afinal.domain.status.IntangibleEffect
import com.example.afinal.domain.status.NextTurnBlockEffect
import com.example.afinal.domain.status.NextTurnDrawEffect
import com.example.afinal.domain.status.NextTurnEnergyEffect
import com.example.afinal.domain.status.NoDrawTurnEffect
import com.example.afinal.domain.status.PhantasmalNextTurnEffect
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.TempStrengthDownEffect
import com.example.afinal.domain.status.ThousandCutsEffect
import com.example.afinal.domain.status.ToolsOfTheTradeEffect
import com.example.afinal.domain.status.VenomCoatEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import java.util.UUID

// ==================== SHADOW ROGUE BASIC (2 NEW) ====================

class RogueStrikeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("rogue_strike", "단검 타격", 1, "art_strike", 45, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 6
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg"
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = RogueStrikeCard(true, instanceId)
}

class RogueDefendCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("rogue_defend", "회피 자세", 1, "art_defend", 45, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +$blk"
    override fun play(context: BattleContext) { context.grantBlock(context.player, blk) }
    override fun upgrade(): Card = RogueDefendCard(true, instanceId)
}

// ==================== SHADOW ROGUE COMMON (21 NEW) ====================

class BaneCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("bane", "맹독 파멸", 1, "art_poison", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.POISON_NOVA
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg (적 중독 시 $dmg 추가)"
    override fun play(context: BattleContext) {
        val poisoned = context.enemy.getStatusStacks("poison") > 0
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (poisoned && context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg)
    }
    override fun upgrade(): Card = BaneCard(true, instanceId)
}

class DaggerSprayCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("dagger_spray", "단검 난사", 1, "art_twin_strike", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 4
    private val pierce = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $dmg × 2회 (관통 $pierce)"
    override fun play(context: BattleContext) {
        repeat(2) {
            if (context.enemy.isAlive) {
                context.dealAttackDamage(context.player, context.enemy, dmg)
                if (context.enemy.isAlive) context.enemy.takeDirectDamage(pierce)
            }
        }
    }
    override fun upgrade(): Card = DaggerSprayCard(true, instanceId)
}

class DaggerThrowCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("dagger_throw", "단검 투척", 1, "art_pommel", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 12 else 9
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 드로우 1, 1장 버리기"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.drawCards(1)
        context.discardFromHand(1)
    }
    override fun upgrade(): Card = DaggerThrowCard(true, instanceId)
}

class FlyingKneeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("flying_knee", "날아차기", 1, "art_strike", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 11 else 8
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 다음 턴 에너지 +1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.player, NextTurnEnergyEffect(1))
    }
    override fun upgrade(): Card = FlyingKneeCard(true, instanceId)
}

class PoisonedStabCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("poisoned_stab", "독침 찌르기", 1, "art_poison", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 8 else 6
    private val psn = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.POISON_NOVA
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 중독 $psn"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, PoisonEffect(psn))
    }
    override fun upgrade(): Card = PoisonedStabCard(true, instanceId)
}

class QuickSlashCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("quick_slash", "신속 베기", 1, "art_strike", 60, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 12 else 8
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 드로우 1"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.drawCards(1)
    }
    override fun upgrade(): Card = QuickSlashCard(true, instanceId)
}

class SliceCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("slice", "베어내기", 0, "art_strike", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 6
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "0비용 피해 $dmg"
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = SliceCard(true, instanceId)
}

class SneakyStrikeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("sneaky_strike", "기습 타격", 2, "art_pommel", 65, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 16 else 12
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BACKSTAB_CRIT
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg (버린 카드 있으면 에너지+2)"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (context.cardsDiscardedThisTurn > 0) context.gainEnergy(2)
    }
    override fun upgrade(): Card = SneakyStrikeCard(true, instanceId)
}

class SuckerPunchCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("sucker_punch", "기습 펀치", 1, "art_bash", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 7
    private val weak = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.HEAVY_SMASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg, 약화 $weak"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, WeakEffect(weak))
    }
    override fun upgrade(): Card = SuckerPunchCard(true, instanceId)
}

class AcrobaticsCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("acrobatics", "곡예", 1, "art_smoke_bomb", 60, isUpgraded, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "드로우 $drawCount, 1장 버리기"
    override fun play(context: BattleContext) {
        context.drawCards(drawCount)
        context.discardFromHand(1)
    }
    override fun upgrade(): Card = AcrobaticsCard(true, instanceId)
}

class BackflipCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("backflip", "백플립", 1, "art_smoke_bomb", 60, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "방어도 +$blk, 드로우 2"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.drawCards(2)
    }
    override fun upgrade(): Card = BackflipCard(true, instanceId)
}

class BladeDanceCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("blade_dance", "칼날 춤", 1, "art_twin_strike", 65, isUpgraded, instanceId = instanceId) {
    private val count = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description get() = "손패에 그림자 베기 ${count}장 추가"
    override fun play(context: BattleContext) {
        repeat(count) { context.addCardToHand(ShadowShivCard()) }
    }
    override fun upgrade(): Card = BladeDanceCard(true, instanceId)
}

class CloakAndDaggerCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("cloak_and_dagger", "망토와 단검", 1, "art_smoke_bomb", 60, isUpgraded, instanceId = instanceId) {
    private val shivs = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SMOKE_BOMB
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description get() = "방어도 +6, 그림자 베기 ${shivs}장 추가"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, 6)
        repeat(shivs) { context.addCardToHand(ShadowShivCard()) }
    }
    override fun upgrade(): Card = CloakAndDaggerCard(true, instanceId)
}

class DeflectCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("deflect", "흘려내기", 0, "art_defend", 55, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 7 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "0비용 방어도 +$blk"
    override fun play(context: BattleContext) { context.grantBlock(context.player, blk) }
    override fun upgrade(): Card = DeflectCard(true, instanceId)
}

class DodgeAndRollCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("dodge_and_roll", "구르기 회피", 1, "art_smoke_bomb", 60, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "방어도 +$blk, 다음 턴 +$blk"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, NextTurnBlockEffect(blk))
    }
    override fun upgrade(): Card = DodgeAndRollCard(true, instanceId)
}

class OutmaneuverCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("outmaneuver", "선제 기동", 1, "art_adrenaline", 60, isUpgraded, instanceId = instanceId) {
    private val energy = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "다음 턴 에너지 +$energy"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, NextTurnEnergyEffect(energy))
    }
    override fun upgrade(): Card = OutmaneuverCard(true, instanceId)
}

class PiercingWailCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("piercing_wail", "날카로운 비명", 1, "art_intimidate", 65, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val down = if (isUpgraded) 8 else 6
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "이번 턴 적 힘 -$down (소멸)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, TempStrengthDownEffect(down))
    }
    override fun upgrade(): Card = PiercingWailCard(true, instanceId)
}

class PreparedCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("prepared", "사전 준비", 0, "art_trance", 55, isUpgraded, instanceId = instanceId) {
    private val cnt = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "드로우 $cnt, ${cnt}장 버리기"
    override fun play(context: BattleContext) {
        context.drawCards(cnt)
        context.discardFromHand(cnt)
    }
    override fun upgrade(): Card = PreparedCard(true, instanceId)
}

class NeutralizeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("neutralize", "무력화", 0, "art_pommel", 55, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 4 else 3
    private val weak = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "0비용 피해 $dmg, 약화 $weak"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.enemy, WeakEffect(weak))
    }
    override fun upgrade(): Card = NeutralizeCard(true, instanceId)
}

class SurvivorCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("survivor", "생존 본능", 1, "art_smoke_bomb", 55, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 11 else 8
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SMOKE_BOMB
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "방어도 +$blk, 1장 버리기"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.discardFromHand(1)
    }
    override fun upgrade(): Card = SurvivorCard(true, instanceId)
}

class VenomCoatCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("venom_coat", "독 도포", 0, "art_poison", 55, isUpgraded, instanceId = instanceId) {
    private val psn = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.POISON_NOVA
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "다음 공격 시 중독 $psn 추가"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, VenomCoatEffect(psn))
    }
    override fun upgrade(): Card = VenomCoatCard(true, instanceId)
}

// ==================== SHADOW ROGUE UNCOMMON (28 NEW) ====================

class AllOutAttackCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("all_out_attack", "총공격", 1, "art_whirlwind", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 14 else 10
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.WHIRLWIND
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description get() = "피해 $dmg, 1장 버리기"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.discardFromHand(1)
    }
    override fun upgrade(): Card = AllOutAttackCard(true, instanceId)
}

class BackstabCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("backstab", "암습", 0, "art_execute", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 15 else 11
    override val affiliation = CardAffiliation.ROGUE
    override val isInnate = true
    override val vfxStyle = CardVfxStyle.BACKSTAB_CRIT
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "선천성. 피해 $dmg (소멸)"
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = BackstabCard(true, instanceId)
}

class ChokeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("choke", "목 조르기", 2, "art_intimidate", 85, isUpgraded, instanceId = instanceId) {
    private val perCard = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 12, 이번 턴 카드마다 적 HP -$perCard"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, 12)
        context.applyStatus(context.enemy, ChokeEffect(perCard))
    }
    override fun upgrade(): Card = ChokeCard(true, instanceId)
}

class DashCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("dash", "질주", 2, "art_body_slam", 85, isUpgraded, instanceId = instanceId) {
    private val amt = if (isUpgraded) 13 else 10
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "방어도 +$amt, 피해 $amt"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, amt)
        context.dealAttackDamage(context.player, context.enemy, amt)
    }
    override fun upgrade(): Card = DashCard(true, instanceId)
}

class EndlessAgonyCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("endless_agony", "끝없는 고통", 0, "art_twin_strike", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.TWIN_SLASH
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "뽑을 때 복사본 추가. 피해 $dmg (소멸)"
    override fun onDrawn(context: BattleContext) {
        context.addCardToHand(EndlessAgonyCard(isUpgraded))
    }
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = EndlessAgonyCard(true, instanceId)
}

class EviscerateCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("eviscerate", "내장 파열", 3, "art_execute", 90, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 9 else 7
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BACKSTAB_CRIT
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $dmg × 3 (버린 카드당 비용 -1)"
    override fun onOtherCardPlayedWhileInHand(playedCard: Card, context: BattleContext) {
        setTurnCostOverride((3 - context.cardsDiscardedThisTurn).coerceAtLeast(0))
    }
    override fun play(context: BattleContext) {
        repeat(3) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg) }
    }
    override fun upgrade(): Card = EviscerateCard(true, instanceId)
}

class FinisherCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("finisher", "마무리 일격", 1, "art_execute", 90, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 8 else 6
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BACKSTAB_CRIT
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "이번 턴 공격 수 × 피해 $dmg"
    override fun play(context: BattleContext) {
        val hits = (context.attacksPlayedThisTurn - 1).coerceAtLeast(1)
        repeat(hits) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg) }
    }
    override fun upgrade(): Card = FinisherCard(true, instanceId)
}

class FlechettesCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("flechettes", "화살비", 1, "art_pommel", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "손패 스킬 수 × 피해 $dmg"
    override fun play(context: BattleContext) {
        val skills = context.deck.hand.count { it.type == CardType.SKILL }
        repeat(skills) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg) }
    }
    override fun upgrade(): Card = FlechettesCard(true, instanceId)
}

class HeelHookCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("heel_hook", "발뒤꿈치 걸기", 1, "art_strike", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg (적 약화 시 에너지+1·드로우1)"
    override fun play(context: BattleContext) {
        val wasWeak = context.enemy.getStatusStacks("weak") > 0
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (wasWeak) {
            context.gainEnergy(1)
            context.drawCards(1)
        }
    }
    override fun upgrade(): Card = HeelHookCard(true, instanceId)
}

class MasterfulStabCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("masterful_stab", "정교한 찌르기", 0, "art_pommel", 80, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 16 else 12
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description get() = "피해 $dmg (HP 손실마다 비용 +1)"
    override fun onDrawn(context: BattleContext) {
        setCombatCostOverride(context.playerHpLossCountInBattle)
    }
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = MasterfulStabCard(true, instanceId)
}

class PredatorCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("predator", "포식자", 2, "art_bash", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 20 else 15
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BACKSTAB_CRIT
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description get() = "피해 $dmg, 다음 턴 드로우 +2"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.applyStatus(context.player, NextTurnDrawEffect(2))
    }
    override fun upgrade(): Card = PredatorCard(true, instanceId)
}

class RiddleWithHolesCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("riddle_with_holes", "벌집 만들기", 2, "art_twin_strike", 85, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $dmg × 5회"
    override fun play(context: BattleContext) {
        repeat(5) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmg) }
    }
    override fun upgrade(): Card = RiddleWithHolesCard(true, instanceId)
}

class SkewerCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("skewer", "꼬챙이", 2, "art_pommel", 85, isUpgraded, instanceId = instanceId) {
    private val dmgPer = if (isUpgraded) 10 else 7
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "남은 에너지 전부 소모, 당 피해 $dmgPer"
    override fun play(context: BattleContext) {
        val extra = context.player.energy
        context.player.drainEnergy(extra)
        val totalHits = 2 + extra
        repeat(totalHits) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, dmgPer) }
    }
    override fun upgrade(): Card = SkewerCard(true, instanceId)
}

class BlurCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("blur", "잔상", 1, "art_smoke_bomb", 85, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 8 else 5
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.WRAITH_FORM
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "방어도 +$blk, 다음 턴 방어도 유지"
    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.applyStatus(context.player, BlurEffect(1))
    }
    override fun upgrade(): Card = BlurCard(true, instanceId)
}

class BouncingFlaskCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("bouncing_flask", "튀는 독병", 2, "art_poison_nova", 85, isUpgraded, instanceId = instanceId) {
    private val hits = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.CATALYST_BURST
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적에게 중독 3 × ${hits}회"
    override fun play(context: BattleContext) {
        repeat(hits) { context.applyStatus(context.enemy, PoisonEffect(3)) }
    }
    override fun upgrade(): Card = BouncingFlaskCard(true, instanceId)
}

class CalculatedGambleCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("calculated_gamble", "계산된 도박", 0, "art_trance", 85, isUpgraded, exhaustOnPlay = !isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = if (isUpgraded) "손패 전부 버리고 같은 수 드로우" else "손패 전부 버리고 드로우 (소멸)"
    override fun play(context: BattleContext) {
        val n = context.discardAllHand()
        if (n > 0) context.drawCards(n)
    }
    override fun upgrade(): Card = CalculatedGambleCard(true, instanceId)
}

class CatalystCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("catalyst", "촉매", 1, "art_poison_nova", 95, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val mult = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.CATALYST_BURST
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적의 중독 ${mult}배 (소멸)"
    override fun play(context: BattleContext) {
        val cur = context.enemy.getStatusStacks("poison")
        if (cur > 0) context.applyStatus(context.enemy, PoisonEffect(cur * (mult - 1)))
    }
    override fun upgrade(): Card = CatalystCard(true, instanceId)
}

class ConcentrateCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("concentrate", "집중", 0, "art_adrenaline", 75, isUpgraded, instanceId = instanceId) {
    private val disc = if (isUpgraded) 2 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "손패 ${disc}장 버리기, 에너지 +2"
    override fun play(context: BattleContext) {
        context.discardFromHand(disc)
        context.gainEnergy(2)
    }
    override fun upgrade(): Card = ConcentrateCard(true, instanceId)
}

class CripplingCloudCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("crippling_cloud", "무력화 독구름", 2, "art_poison_nova", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val psn = if (isUpgraded) 7 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.CATALYST_BURST
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "중독 $psn, 약화 2 (소멸)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, PoisonEffect(psn))
        context.applyStatus(context.enemy, WeakEffect(2))
    }
    override fun upgrade(): Card = CripplingCloudCard(true, instanceId)
}

class DistractionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("distraction", "주의 분산", if (isUpgraded) 0 else 1, "art_smoke_bomb", 75, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.SMOKE_BOMB
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "무작위 스킬 1장 생성 (0비용, 소멸)"
    override fun play(context: BattleContext) {
        val skill = RogueCardCatalog.rogueRewardFactories().map { it() }.filter { it.type == CardType.SKILL }.shuffled(context.random).first()
        skill.setTurnCostOverride(0)
        context.addCardToHand(skill)
    }
    override fun upgrade(): Card = DistractionCard(true, instanceId)
}

class EscapePlanCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("escape_plan", "탈출 계획", 0, "art_smoke_bomb", 80, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 5 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "드로우 1, 스킬이면 방어도 +$blk"
    override fun play(context: BattleContext) {
        val before = context.deck.hand.size
        context.drawCards(1)
        if (context.deck.hand.size > before && context.deck.hand.last().type == CardType.SKILL) {
            context.grantBlock(context.player, blk)
        }
    }
    override fun upgrade(): Card = EscapePlanCard(true, instanceId)
}

class ExpertiseCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("expertise", "전문 기술", 1, "art_trance", 80, isUpgraded, instanceId = instanceId) {
    private val target = if (isUpgraded) 7 else 6
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "손패가 ${target}장이 될 때까지 드로우"
    override fun play(context: BattleContext) {
        val needed = (target - context.deck.hand.size).coerceAtLeast(0)
        if (needed > 0) context.drawCards(needed)
    }
    override fun upgrade(): Card = ExpertiseCard(true, instanceId)
}

class LegSweepCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("leg_sweep", "다리 걸기", 2, "art_intimidate", 85, isUpgraded, instanceId = instanceId) {
    private val weak = if (isUpgraded) 3 else 2
    private val blk = if (isUpgraded) 14 else 11
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "약화 $weak, 방어도 +$blk"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, WeakEffect(weak))
        context.grantBlock(context.player, blk)
    }
    override fun upgrade(): Card = LegSweepCard(true, instanceId)
}

class ReflexCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("reflex", "반사 신경", 0, "art_trance", 80, isUpgraded, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val isPlayable = false
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "사용 불가. 버려질 때 드로우 $drawCount"
    override fun play(context: BattleContext) {}
    override fun onDiscarded(context: BattleContext) { context.drawCards(drawCount) }
    override fun upgrade(): Card = ReflexCard(true, instanceId)
}

class TacticianCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("tactician", "전술가", 0, "art_adrenaline", 85, isUpgraded, instanceId = instanceId) {
    private val energy = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val isPlayable = false
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "사용 불가. 버려질 때 에너지 +$energy"
    override fun play(context: BattleContext) {}
    override fun onDiscarded(context: BattleContext) { context.gainEnergy(energy) }
    override fun upgrade(): Card = TacticianCard(true, instanceId)
}

class TerrorCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("terror", "공포", if (isUpgraded) 0 else 1, "art_intimidate", 90, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적에게 취약 99 (소멸)"
    override fun play(context: BattleContext) { context.applyStatus(context.enemy, VulnerableEffect(99)) }
    override fun upgrade(): Card = TerrorCard(true, instanceId)
}

class AccuracyCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("accuracy", "정확성", 1, "art_twin_strike", 90, isUpgraded, instanceId = instanceId) {
    private val bonus = if (isUpgraded) 6 else 4
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "그림자 베기 피해 +$bonus"
    override fun play(context: BattleContext) { context.applyStatus(context.player, AccuracyEffect(bonus)) }
    override fun upgrade(): Card = AccuracyCard(true, instanceId)
}

class FootworkCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("footwork", "발놀림", 1, "art_smoke_bomb", 95, isUpgraded, instanceId = instanceId) {
    private val dex = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.ACROBATICS_DASH
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "방어도 획득량 영구 +$dex"
    override fun play(context: BattleContext) { context.applyStatus(context.player, DexterityEffect(dex)) }
    override fun upgrade(): Card = FootworkCard(true, instanceId)
}

// ==================== SHADOW ROGUE RARE (18 NEW) ====================

class DieDieDieCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("die_die_die", "죽어라!", 1, "art_whirlwind", 115, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 17 else 13
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description get() = "피해 $dmg (소멸)"
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = DieDieDieCard(true, instanceId)
}

class GlassKnifeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("glass_knife", "유리 단검", 1, "art_twin_strike", 120, isUpgraded, instanceId = instanceId) {
    private var currentDmg = if (isUpgraded) 12 else 8
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $currentDmg × 2 (사용마다 -2)"
    override fun play(context: BattleContext) {
        repeat(2) { if (context.enemy.isAlive) context.dealAttackDamage(context.player, context.enemy, currentDmg) }
        currentDmg = (currentDmg - 2).coerceAtLeast(0)
    }
    override fun upgrade(): Card = GlassKnifeCard(true, instanceId)
}

class GrandFinaleCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("grand_finale", "대단원", 0, "art_execute", 130, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 60 else 50
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BULLET_TIME
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description get() = "뽑을 더미 0장일 때: 피해 $dmg"
    override fun canBePlayed(context: BattleContext): Boolean = context.deck.drawPile.isEmpty()
    override fun play(context: BattleContext) { context.dealAttackDamage(context.player, context.enemy, dmg) }
    override fun upgrade(): Card = GrandFinaleCard(true, instanceId)
}

class UnloadCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    AttackCard("unload", "전탄 발사", 1, "art_pommel", 115, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 18 else 14
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.MULTI_DASH
    override val description get() = "피해 $dmg, 비공격 손패 전부 버리기"
    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.discardNonAttacksFromHand()
    }
    override fun upgrade(): Card = UnloadCard(true, instanceId)
}

class AlchemizeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("alchemize", "연금술", if (isUpgraded) 0 else 1, "art_poison", 120, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val healAmt = if (isUpgraded) 10 else 8
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.HEAL
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "HP +$healAmt, 힘 +1 (소멸)"
    override fun play(context: BattleContext) {
        context.player.heal(healAmt)
        context.applyStatus(context.player, StrengthEffect(1))
    }
    override fun upgrade(): Card = AlchemizeCard(true, instanceId)
}

class BulletTimeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("bullet_time", "불릿 타임", if (isUpgraded) 2 else 3, "art_adrenaline", 130, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BULLET_TIME
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 드로우 불가, 손패 비용 0"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, NoDrawTurnEffect())
        context.capHandCosts(maxCost = 0, permanentForCombat = false)
    }
    override fun upgrade(): Card = BulletTimeCard(true, instanceId)
}

class BurstCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("burst", "폭발 연쇄", 1, "art_adrenaline", 125, isUpgraded, instanceId = instanceId) {
    private val count = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BULLET_TIME
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "이번 턴 다음 스킬 ${count}장 2회 발동"
    override fun play(context: BattleContext) { context.applyStatus(context.player, BurstEffect(count)) }
    override fun upgrade(): Card = BurstCard(true, instanceId)
}

class CorpseExplosionCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("corpse_explosion", "시체 폭발", 2, "art_poison_nova", 130, isUpgraded, instanceId = instanceId) {
    private val psn = if (isUpgraded) 9 else 6
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.CATALYST_BURST
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적에게 중독 $psn 및 추가 중독 증폭"
    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, PoisonEffect(psn))
        val bonus = (context.enemy.getStatusStacks("poison") / 2).coerceAtLeast(1)
        context.applyStatus(context.enemy, PoisonEffect(bonus))
    }
    override fun upgrade(): Card = CorpseExplosionCard(true, instanceId)
}

class DoppelgangerCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("doppelganger", "도플갱어", 2, "art_smoke_bomb", 120, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val amt = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.WRAITH_FORM
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "다음 턴 에너지+$amt, 드로우+$amt (소멸)"
    override fun play(context: BattleContext) {
        context.applyStatus(context.player, NextTurnEnergyEffect(amt))
        context.applyStatus(context.player, NextTurnDrawEffect(amt))
    }
    override fun upgrade(): Card = DoppelgangerCard(true, instanceId)
}

class MalaiseCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("malaise", "권태", 2, "art_intimidate", 125, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val amt = if (isUpgraded) 4 else 3
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.INTIMIDATE_WAVE
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "적 힘 -$amt, 약화 $amt (소멸)"
    override fun play(context: BattleContext) {
        context.enemy.reduceStrength(amt)
        context.applyStatus(context.enemy, WeakEffect(amt))
    }
    override fun upgrade(): Card = MalaiseCard(true, instanceId)
}

class NightmareCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("nightmare", "악몽", if (isUpgraded) 2 else 3, "art_poison_nova", 130, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.WRAITH_FORM
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description get() = "손패 카드 복사본 3장 덱 위로 (소멸)"
    override fun play(context: BattleContext) {
        val target = context.deck.hand.firstOrNull { it.isPlayable } ?: ShadowShivCard()
        repeat(3) {
            context.deck.addCardToTopOfDrawPile(if (target.isUpgraded) target.upgrade() else ShadowShivCard(true))
        }
    }
    override fun upgrade(): Card = NightmareCard(true, instanceId)
}

class PhantasmalKillerCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("phantasmal_killer", "환영 살인마", if (isUpgraded) 0 else 1, "art_execute", 130, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BACKSTAB_CRIT
    override val animMotion = CardAnimMotion.SMOKE_EVADE
    override val description get() = "다음 턴 모든 공격 피해 2배"
    override fun play(context: BattleContext) { context.applyStatus(context.player, PhantasmalNextTurnEffect(1)) }
    override fun upgrade(): Card = PhantasmalKillerCard(true, instanceId)
}

class StormOfSteelCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    SkillCard("storm_of_steel", "강철 폭풍", 1, "art_twin_strike", 120, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.SPIN_STRIKE
    override val description get() = if (isUpgraded) "손패 전부 버리고 그림자 베기+ 생성" else "손패 전부 버리고 그림자 베기 생성"
    override fun play(context: BattleContext) {
        val discarded = context.discardAllHand()
        repeat(discarded) { context.addCardToHand(ShadowShivCard(isUpgraded = isUpgraded)) }
    }
    override fun upgrade(): Card = StormOfSteelCard(true, instanceId)
}

class AThousandCutsCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("a_thousand_cuts", "천 개의 칼날", 2, "art_twin_strike", 125, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 2 else 1
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BLADE_DANCE
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "카드 사용마다 적 피해 $dmg"
    override fun play(context: BattleContext) { context.applyStatus(context.player, ThousandCutsEffect(dmg)) }
    override fun upgrade(): Card = AThousandCutsCard(true, instanceId)
}

class AfterImageCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("after_image", "잔영", 1, "art_smoke_bomb", 130, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val isInnate = isUpgraded
    override val vfxStyle = CardVfxStyle.WRAITH_FORM
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = if (isUpgraded) "선천성. 카드 사용마다 방어도 +1" else "카드 사용마다 방어도 +1"
    override fun play(context: BattleContext) { context.applyStatus(context.player, AfterImageEffect(1)) }
    override fun upgrade(): Card = AfterImageCard(true, instanceId)
}

class EnvenomCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("envenom", "독 부여", if (isUpgraded) 1 else 2, "art_poison_nova", 125, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.CATALYST_BURST
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "공격 HP 피해마다 중독 1 부여"
    override fun play(context: BattleContext) { context.applyStatus(context.player, EnvenomEffect(1)) }
    override fun upgrade(): Card = EnvenomCard(true, instanceId)
}

class ToolsOfTheTradeCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("tools_of_the_trade", "도적의 연장", if (isUpgraded) 0 else 1, "art_trance", 115, isUpgraded, instanceId = instanceId) {
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "턴 시작 드로우 1, 1장 버리기"
    override fun play(context: BattleContext) { context.applyStatus(context.player, ToolsOfTheTradeEffect(1)) }
    override fun upgrade(): Card = ToolsOfTheTradeCard(true, instanceId)
}

class WraithFormCard(isUpgraded: Boolean = false, instanceId: String = UUID.randomUUID().toString()) :
    PowerCard("wraith_form", "망령의 형상", 3, "art_smoke_bomb", 140, isUpgraded, instanceId = instanceId) {
    private val turns = if (isUpgraded) 3 else 2
    override val affiliation = CardAffiliation.ROGUE
    override val vfxStyle = CardVfxStyle.WRAITH_FORM
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description get() = "${turns}턴간 받는 피해 최대 1로 고정"
    override fun play(context: BattleContext) { context.applyStatus(context.player, IntangibleEffect(turns)) }
    override fun upgrade(): Card = WraithFormCard(true, instanceId)
}

/**
 * Full 75-card Shadow Rogue catalog (4 Basic + 71 Reward/Shop pool).
 */
object RogueCardCatalog {
    fun all75RogueFactories(): List<() -> Card> = listOf(
        { RogueStrikeCard() }, { RogueDefendCard() }, { ShadowShivCard() }, { VenomStrikeCard() }
    ) + rogueRewardFactories()

    fun rogueRewardFactories(): List<() -> Card> = listOf(
        // Common (23)
        { TwinStrikeCard() }, { DeadlyPoisonCard() }, { BaneCard() }, { DaggerSprayCard() },
        { DaggerThrowCard() }, { FlyingKneeCard() }, { PoisonedStabCard() }, { QuickSlashCard() },
        { SliceCard() }, { SneakyStrikeCard() }, { SuckerPunchCard() }, { AcrobaticsCard() },
        { BackflipCard() }, { BladeDanceCard() }, { CloakAndDaggerCard() }, { DeflectCard() },
        { DodgeAndRollCard() }, { OutmaneuverCard() }, { PiercingWailCard() }, { PreparedCard() },
        { NeutralizeCard() }, { SurvivorCard() }, { VenomCoatCard() },
        // Uncommon (30)
        { SmokeBombCard() }, { PoisonNovaPowerCard() }, { AllOutAttackCard() }, { BackstabCard() },
        { ChokeCard() }, { DashCard() }, { EndlessAgonyCard() }, { EviscerateCard() },
        { FinisherCard() }, { FlechettesCard() }, { HeelHookCard() }, { MasterfulStabCard() },
        { PredatorCard() }, { RiddleWithHolesCard() }, { SkewerCard() }, { BlurCard() },
        { BouncingFlaskCard() }, { CalculatedGambleCard() }, { CatalystCard() }, { ConcentrateCard() },
        { CripplingCloudCard() }, { DistractionCard() }, { EscapePlanCard() }, { ExpertiseCard() },
        { LegSweepCard() }, { ReflexCard() }, { TacticianCard() }, { TerrorCard() },
        { AccuracyCard() }, { FootworkCard() },
        // Rare (18)
        { DieDieDieCard() }, { GlassKnifeCard() }, { GrandFinaleCard() }, { UnloadCard() },
        { AlchemizeCard() }, { BulletTimeCard() }, { BurstCard() }, { CorpseExplosionCard() },
        { DoppelgangerCard() }, { MalaiseCard() }, { NightmareCard() }, { PhantasmalKillerCard() },
        { StormOfSteelCard() }, { AThousandCutsCard() }, { AfterImageCard() }, { EnvenomCard() },
        { ToolsOfTheTradeCard() }, { WraithFormCard() }
    )
}
