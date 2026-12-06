package com.example.afinal.domain.card

import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import java.util.UUID

// ==================== STATUS CARDS (8) ====================

class BurnStatusCard(
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_burn",
    baseName = "화상",
    cost = -1,
    artSpriteKey = "art_inflame",
    isUpgraded = isUpgraded,
    instanceId = instanceId
) {
    private val burnDamage = if (isUpgraded) 4 else 2
    override val vfxStyle = CardVfxStyle.STATUS_BURN
    override val description: String get() = "사용 불가. 턴 종료 시 HP -$burnDamage"

    override fun onTurnEndInHand(context: BattleContext) {
        val lost = context.player.takeDirectDamage(burnDamage)
        context.log("화상 피해! HP -$lost")
    }

    override fun upgrade(): Card = BurnStatusCard(isUpgraded = true, instanceId = instanceId)
}

class DazedStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_dazed",
    baseName = "어지러움",
    cost = -1,
    artSpriteKey = "art_trance",
    instanceId = instanceId
) {
    override val isEthereal = true
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val description: String get() = "사용 불가. 휘발성 (턴 종료 소멸)"
}

class WoundStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_wound",
    baseName = "상처",
    cost = -1,
    artSpriteKey = "art_reaper",
    instanceId = instanceId
) {
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val description: String get() = "사용 불가 (손패 점유)"
}

class SlimedStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_slimed",
    baseName = "점액",
    cost = 1,
    artSpriteKey = "art_poison",
    exhaustOnPlay = true,
    instanceId = instanceId
) {
    override val vfxStyle = CardVfxStyle.POISON_NOVA
    override val description: String get() = "비용 1 소모해 소멸"
}

class VoidStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_void",
    baseName = "공허",
    cost = -1,
    artSpriteKey = "art_smoke_bomb",
    instanceId = instanceId
) {
    override val isEthereal = true
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val description: String get() = "사용 불가. 휘발성. 뽑을 때 에너지 -1"

    override fun onDrawn(context: BattleContext) {
        context.player.drainEnergy(1)
        context.log("공허 발동! 에너지 -1")
    }
}

class FrostbiteStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_frostbite",
    baseName = "동상",
    cost = 1,
    artSpriteKey = "art_frost_armor",
    exhaustOnPlay = true,
    instanceId = instanceId
) {
    override val vfxStyle = CardVfxStyle.FROST_ARMOR
    override val description: String get() = "손패 시 방어도 획득 -2 (비용 1 소멸)"
}

class StaticShockStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_static",
    baseName = "과전류",
    cost = -1,
    artSpriteKey = "art_lightning",
    instanceId = instanceId
) {
    override val isEthereal = true
    override val vfxStyle = CardVfxStyle.STATUS_BURN
    override val description: String get() = "사용 불가. 휘발성. 턴 종료 HP -3"

    override fun onTurnEndInHand(context: BattleContext) {
        val lost = context.player.takeDirectDamage(3)
        context.log("과전류 방전! HP -$lost")
    }
}

class SilenceSealStatusCard(
    instanceId: String = UUID.randomUUID().toString()
) : StatusCard(
    cardId = "status_hex",
    baseName = "침묵의 인장",
    cost = 2,
    artSpriteKey = "art_intimidate",
    exhaustOnPlay = true,
    instanceId = instanceId
) {
    override val vfxStyle = CardVfxStyle.DEBUFF
    override val description: String get() = "비용 2 소모해 소멸"
}

// ==================== CURSE CARDS (12) ====================

class InjuryCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_injury", "부상", "art_reaper", instanceId) {
    override val description: String get() = "사용 불가 (덱 순환 방해)"
}

class RegretCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_regret", "후회", "art_intimidate", instanceId) {
    override val description: String get() = "사용 불가. 턴 종료 시 손패 수만큼 피해"

    override fun onTurnEndInHand(context: BattleContext) {
        val count = context.deck.hand.size
        val lost = context.player.takeDirectDamage(count)
        context.log("후회 저주! HP -$lost")
    }
}

class PainCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_pain", "고통", "art_reaper", instanceId) {
    override val description: String get() = "사용 불가. 다른 카드 사용 시 HP -1"

    override fun onOtherCardPlayedWhileInHand(playedCard: Card, context: BattleContext) {
        val lost = context.player.takeDirectDamage(1)
        if (lost > 0) {
            context.log("고통 저주! HP -1")
        }
    }
}

class ShameCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_shame", "수치심", "art_smoke_bomb", instanceId) {
    override val description: String get() = "사용 불가. 턴 종료 시 자신 취약 1"

    override fun onTurnEndInHand(context: BattleContext) {
        context.applyStatus(context.player, VulnerableEffect(1))
    }
}

class DoubtCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_doubt", "의심", "art_smoke_bomb", instanceId) {
    override val description: String get() = "사용 불가. 턴 종료 시 자신 약화 1"

    override fun onTurnEndInHand(context: BattleContext) {
        context.applyStatus(context.player, WeakEffect(1))
    }
}

class DecayCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_decay", "부패", "art_poison_nova", instanceId) {
    override val description: String get() = "사용 불가. 턴 종료 시 HP -2"

    override fun onTurnEndInHand(context: BattleContext) {
        val lost = context.player.takeDirectDamage(2)
        context.log("부패 저주! HP -$lost")
    }
}

class ClumsyCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_clumsy", "서투름", "art_trance", instanceId) {
    override val isEthereal = true
    override val description: String get() = "사용 불가. 휘발성"
}

class WritheCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_writhe", "몸부림", "art_intimidate", instanceId) {
    override val isInnate = true
    override val description: String get() = "사용 불가. 선천성"
}

class ParasiteCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_parasite", "기생충", "art_poison", instanceId) {
    override val description: String get() = "사용 불가. 제거 시 최대 HP -3"

    override fun onRemovedFromMasterDeck(player: Player) {
        player.reduceMaxHp(3)
    }
}

class NormalityCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_normality", "평범함", "art_iron_wall", instanceId) {
    override val description: String get() = "사용 불가. 손패 시 턴당 최대 3장 사용"
}

class GreedChainCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_greed_chain", "탐욕의 사슬", "art_demon_form", instanceId) {
    override val description: String get() = "사용 불가. 전투 종료 시 골드 -10"

    override fun onBattleEndInDeck(player: Player) {
        player.loseGold(10)
    }
}

class SpireBaneCurseCard(
    instanceId: String = UUID.randomUUID().toString()
) : CurseCard("curse_ascender_bane", "첨탑의 낙인", "art_demon_form", instanceId) {
    override val isEthereal = true
    override val canBeRemovedAtShop = false
    override val description: String get() = "사용 불가. 휘발성. 제거 불가"
}

object StatusAndCurseCatalog {
    fun allStatusCards(): List<() -> StatusCard> = listOf(
        { BurnStatusCard() },
        { DazedStatusCard() },
        { WoundStatusCard() },
        { SlimedStatusCard() },
        { VoidStatusCard() },
        { FrostbiteStatusCard() },
        { StaticShockStatusCard() },
        { SilenceSealStatusCard() }
    )

    fun allCurseCards(): List<() -> CurseCard> = listOf(
        { InjuryCurseCard() },
        { RegretCurseCard() },
        { PainCurseCard() },
        { ShameCurseCard() },
        { DoubtCurseCard() },
        { DecayCurseCard() },
        { ClumsyCurseCard() },
        { WritheCurseCard() },
        { ParasiteCurseCard() },
        { NormalityCurseCard() },
        { GreedChainCurseCard() },
        { SpireBaneCurseCard() }
    )
}
