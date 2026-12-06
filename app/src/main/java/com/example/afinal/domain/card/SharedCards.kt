package com.example.afinal.domain.card

import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.status.ArtifactEffect
import com.example.afinal.domain.status.BombEffect
import com.example.afinal.domain.status.NoBlockEffect
import com.example.afinal.domain.status.SadisticNatureEffect
import com.example.afinal.domain.status.TempStrengthDownEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import java.util.UUID

// ==================== SHARED / COLORLESS UTILITY CARDS (24 NEW + 6 EXISTING = 30 TOTAL) ====================

class BandageUpCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("bandage_up", "붕대 감기", 0, "art_defend", 75, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val healAmt = if (isUpgraded) 6 else 4
    override val vfxStyle = CardVfxStyle.HEAL
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "HP +$healAmt 회복 (소멸)"

    override fun play(context: BattleContext) {
        val healed = context.player.heal(healAmt)
        context.log("붕대 감기! HP +$healed")
    }

    override fun upgrade(): Card = BandageUpCard(true, instanceId)
}

class BlindCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("blind", "실명", 0, "art_intimidate", 65, isUpgraded, instanceId = instanceId) {
    private val weak = if (isUpgraded) 3 else 2
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "적 약화 $weak"

    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, WeakEffect(weak))
    }

    override fun upgrade(): Card = BlindCard(true, instanceId)
}

class DarkShacklesCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("dark_shackles", "어둠의 족쇄", 0, "art_intimidate", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val strDown = if (isUpgraded) 15 else 9
    override val vfxStyle = CardVfxStyle.DARK_SHACKLES
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "이번 턴 적 힘 -$strDown (소멸)"

    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, TempStrengthDownEffect(strDown))
    }

    override fun upgrade(): Card = DarkShacklesCard(true, instanceId)
}

class DeepBreathCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("deep_breath", "심호흡", 0, "art_trance", 65, isUpgraded, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 2 else 1
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "버린 더미 섞고 드로우 $drawCount"

    override fun play(context: BattleContext) {
        context.shuffleDiscardIntoDraw()
        context.drawCards(drawCount)
    }

    override fun upgrade(): Card = DeepBreathCard(true, instanceId)
}

class DiscoveryCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("discovery", "발견", 1, "art_trance", 75, isUpgraded, exhaustOnPlay = !isUpgraded, instanceId = instanceId) {
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String
        get() = if (isUpgraded) "무작위 공용 1장 손패 (이번 턴 0비용)" else "무작위 공용 1장 손패 (0비용, 소멸)"

    override fun play(context: BattleContext) {
        val generated = CardCatalog.commonRewardFactories.shuffled(context.random).first()()
        generated.setTurnCostOverride(0)
        context.addCardToHand(generated)
    }

    override fun upgrade(): Card = DiscoveryCard(true, instanceId)
}

class DramaticEntranceCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard("dramatic_entrance", "화려한 등장", 0, "art_strike", 75, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 12 else 8
    override val isInnate = true
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "선천성. 피해 $dmg (소멸)"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }

    override fun upgrade(): Card = DramaticEntranceCard(true, instanceId)
}

class EnlightenmentCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("enlightenment", "깨달음", 0, "art_adrenaline", 85, isUpgraded, instanceId = instanceId) {
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String
        get() = if (isUpgraded) "전투 중 손패 비용 최대 1" else "이번 턴 손패 비용 최대 1"

    override fun play(context: BattleContext) {
        context.capHandCosts(maxCost = 1, permanentForCombat = isUpgraded)
    }

    override fun upgrade(): Card = EnlightenmentCard(true, instanceId)
}

class FinesseCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("finesse", "섬세함", 0, "art_defend", 75, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 4 else 2
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "방어도 +$blk, 드로우 1"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
        context.drawCards(1)
    }

    override fun upgrade(): Card = FinesseCard(true, instanceId)
}

class FlashOfSteelCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard("flash_of_steel", "강철의 섬광", 0, "art_pommel", 75, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 6 else 3
    override val vfxStyle = CardVfxStyle.PIERCE
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "피해 $dmg, 드로우 1"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        context.drawCards(1)
    }

    override fun upgrade(): Card = FlashOfSteelCard(true, instanceId)
}

class GoodInstinctsCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("good_instincts", "뛰어난 직감", 0, "art_defend", 65, isUpgraded, instanceId = instanceId) {
    private val blk = if (isUpgraded) 9 else 6
    override val vfxStyle = CardVfxStyle.SHIELD
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "0비용 방어도 +$blk"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk)
    }

    override fun upgrade(): Card = GoodInstinctsCard(true, instanceId)
}

class ImpatienceCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("impatience", "조급함", 0, "art_trance", 70, isUpgraded, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 3 else 2
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "손패에 공격 없으면 드로우 $drawCount"

    override fun play(context: BattleContext) {
        if (context.deck.hand.none { it.type == CardType.ATTACK }) {
            context.drawCards(drawCount)
        }
    }

    override fun upgrade(): Card = ImpatienceCard(true, instanceId)
}

class JackOfAllTradesCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("jack_of_all_trades", "만능 재주꾼", 0, "art_trance", 70, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val count = if (isUpgraded) 2 else 1
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "무작위 공용 ${count}장 추가 (소멸)"

    override fun play(context: BattleContext) {
        val picks = CardCatalog.commonRewardFactories.shuffled(context.random).take(count)
        picks.forEach { factory -> context.addCardToHand(factory()) }
    }

    override fun upgrade(): Card = JackOfAllTradesCard(true, instanceId)
}

class MadnessCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("madness", "광기", if (isUpgraded) 0 else 1, "art_adrenaline", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "손패 무작위 1장 비용 0 (소멸)"

    override fun play(context: BattleContext) {
        context.reduceRandomHandCardCostToZero()
    }

    override fun upgrade(): Card = MadnessCard(true, instanceId)
}

class MindBlastCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard("mind_blast", "정신 폭발", if (isUpgraded) 1 else 2, "art_lightning", 80, isUpgraded, instanceId = instanceId) {
    override val isInnate = true
    override val vfxStyle = CardVfxStyle.MIND_BLAST
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "선천성. 뽑을 더미 수만큼 피해"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, context.deck.drawPile.size)
    }

    override fun upgrade(): Card = MindBlastCard(true, instanceId)
}

class PanaceaCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("panacea", "만병통치약", 0, "art_frost_armor", 85, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val stacks = if (isUpgraded) 2 else 1
    override val vfxStyle = CardVfxStyle.PANACEA_CLEANSE
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "디버프 면역 $stacks (소멸)"

    override fun play(context: BattleContext) {
        context.applyStatus(context.player, ArtifactEffect(stacks))
    }

    override fun upgrade(): Card = PanaceaCard(true, instanceId)
}

class PanicButtonCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("panic_button", "비상 버튼", 0, "art_iron_wall", 90, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val blk = if (isUpgraded) 40 else 30
    override val vfxStyle = CardVfxStyle.IRON_FORTRESS
    override val animMotion = CardAnimMotion.FORTIFY_STANCE
    override val description: String get() = "방어도 +$blk, 2턴 방어불가 (소멸)"

    override fun play(context: BattleContext) {
        context.grantBlock(context.player, blk, ignoreNoBlock = true)
        context.applyStatus(context.player, NoBlockEffect(2))
    }

    override fun upgrade(): Card = PanicButtonCard(true, instanceId)
}

class PurityCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("purity", "정화", 0, "art_frost_armor", 80, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val maxExhaust = if (isUpgraded) 5 else 3
    override val vfxStyle = CardVfxStyle.PANACEA_CLEANSE
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "손패 최대 ${maxExhaust}장 정화 소멸 (소멸)"

    override fun play(context: BattleContext) {
        context.exhaustUpToFromHand(maxExhaust)
    }

    override fun upgrade(): Card = PurityCard(true, instanceId)
}

class SwiftStrikeCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard("swift_strike", "신속 일격", 0, "art_strike", 65, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 10 else 7
    override val vfxStyle = CardVfxStyle.SLASH
    override val animMotion = CardAnimMotion.LUNGE_SLASH
    override val description: String get() = "0비용 피해 $dmg"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
    }

    override fun upgrade(): Card = SwiftStrikeCard(true, instanceId)
}

class TripCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("trip", "걸려 넘어지기", 0, "art_intimidate", 70, isUpgraded, instanceId = instanceId) {
    private val vuln = if (isUpgraded) 3 else 2
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val description: String get() = "적 취약 $vuln"

    override fun play(context: BattleContext) {
        context.applyStatus(context.enemy, VulnerableEffect(vuln))
    }

    override fun upgrade(): Card = TripCard(true, instanceId)
}

class ApotheosisCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("apotheosis", "신격화", if (isUpgraded) 1 else 2, "art_demon_form", 150, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    override val vfxStyle = CardVfxStyle.APOTHEOSIS
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "전투 중 모든 카드 강화 (소멸)"

    override fun play(context: BattleContext) {
        context.upgradeAllCardsInCombat()
    }

    override fun upgrade(): Card = ApotheosisCard(true, instanceId)
}

class HandOfGreedCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : AttackCard("hand_of_greed", "탐욕의 손길", 2, "art_bash", 130, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 25 else 20
    private val goldGain = if (isUpgraded) 25 else 20
    override val vfxStyle = CardVfxStyle.HAND_OF_GREED
    override val animMotion = CardAnimMotion.HEAVY_SLAM
    override val description: String get() = "피해 $dmg, 처치 시 골드 +$goldGain"

    override fun play(context: BattleContext) {
        context.dealAttackDamage(context.player, context.enemy, dmg)
        if (!context.enemy.isAlive) {
            context.player.addGold(goldGain)
            context.log("탐욕의 손길! 골드 +$goldGain")
        }
    }

    override fun upgrade(): Card = HandOfGreedCard(true, instanceId)
}

class MasterOfStrategyCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("master_of_strategy", "전략의 대가", 0, "art_trance", 125, isUpgraded, exhaustOnPlay = true, instanceId = instanceId) {
    private val drawCount = if (isUpgraded) 4 else 3
    override val vfxStyle = CardVfxStyle.BUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "드로우 $drawCount (소멸)"

    override fun play(context: BattleContext) {
        context.drawCards(drawCount)
    }

    override fun upgrade(): Card = MasterOfStrategyCard(true, instanceId)
}

class SadisticNatureCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : PowerCard("sadistic_nature", "가학적 본성", 0, "art_poison_nova", 120, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 7 else 5
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val animMotion = CardAnimMotion.POWER_AWAKEN
    override val description: String get() = "적 디버프 부여마다 피해 $dmg"

    override fun play(context: BattleContext) {
        context.applyStatus(context.player, SadisticNatureEffect(dmg))
    }

    override fun upgrade(): Card = SadisticNatureCard(true, instanceId)
}

class TheBombCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : SkillCard("the_bomb", "시한폭탄", 2, "art_meteor", 125, isUpgraded, instanceId = instanceId) {
    private val dmg = if (isUpgraded) 50 else 40
    override val vfxStyle = CardVfxStyle.BOMB_EXPLODE
    override val animMotion = CardAnimMotion.METEOR_DROP
    override val description: String get() = "3턴 후 적에게 피해 $dmg"

    override fun play(context: BattleContext) {
        context.applyStatus(context.player, BombEffect(initialTurns = 3, damage = dmg))
    }

    override fun upgrade(): Card = TheBombCard(true, instanceId)
}
