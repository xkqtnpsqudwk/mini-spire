package com.example.afinal.domain.relic

import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardType
import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.status.BufferEffect
import com.example.afinal.domain.status.DexterityEffect
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.SpellChargeEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.TempStrengthEffect
import com.example.afinal.domain.status.ThornsEffect
import com.example.afinal.domain.status.VulnerableEffect
import kotlin.math.roundToInt

enum class RelicRarity(val label: String) {
    STARTER("기본"),
    COMMON("일반"),
    UNCOMMON("고급"),
    RARE("희귀"),
    BOSS("보스")
}

/**
 * Abstraction for passive Relics that hook into battle lifecycle and rewards polymorphically.
 */
interface Relic {
    val id: String
    val name: String
    val description: String
    val spriteKey: String
    val shopPrice: Int
    val rarity: RelicRarity get() = RelicRarity.COMMON

    fun onBattleStart(context: BattleContext) {}
    fun onTurnStart(context: BattleContext, turnNumber: Int) {}
    fun onCardPlayed(card: Card, context: BattleContext) {}
    fun onTurnEnd(context: BattleContext) {}
    fun onBattleEnd(player: Player) {}
    fun modifyGoldReward(baseGold: Int): Int = baseGold
}

// ==================== STARTER RELICS (3) ====================

class BurningBloodRelic : Relic {
    override val id = "burning_blood"
    override val name = "불타는 피"
    override val description = "전투 승리 시 HP를 6 회복합니다."
    override val spriteKey = "ic_relic_blood"
    override val shopPrice = 150
    override val rarity = RelicRarity.STARTER

    override fun onBattleEnd(player: Player) {
        player.heal(6)
    }
}

class VenomFangRelic : Relic {
    override val id = "venom_fang"
    override val name = "독사의 송곳니"
    override val description = "전투 시작 시 적에게 중독 3을 부여합니다."
    override val spriteKey = "ic_status_poison"
    override val shopPrice = 150
    override val rarity = RelicRarity.STARTER

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.enemy, PoisonEffect(3))
    }
}

class ArcaneCrystalRelic : Relic {
    override val id = "arcane_crystal"
    override val name = "마력의 수정"
    override val description = "전투 첫 턴에 에너지 +1과 카드 1장을 추가로 뽑습니다."
    override val spriteKey = "ic_relic_lantern"
    override val shopPrice = 150
    override val rarity = RelicRarity.STARTER

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        if (turnNumber == 1) {
            context.gainEnergy(1)
            context.drawCards(1)
        }
    }
}

// ==================== COMMON RELICS (9) ====================

class AnchorRelic : Relic {
    override val id = "anchor"
    override val name = "닻"
    override val description = "전투 시작 시 방어도를 10 얻습니다."
    override val spriteKey = "ic_relic_anchor"
    override val shopPrice = 120
    override val rarity = RelicRarity.COMMON

    override fun onBattleStart(context: BattleContext) {
        context.grantBlock(context.player, 10)
    }
}

class LanternRelic : Relic {
    override val id = "lantern"
    override val name = "랜턴"
    override val description = "전투 첫 턴에 에너지를 1 추가로 얻습니다."
    override val spriteKey = "ic_relic_lantern"
    override val shopPrice = 130
    override val rarity = RelicRarity.COMMON

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        if (turnNumber == 1) {
            context.gainEnergy(1)
        }
    }
}

class VajraRelic : Relic {
    override val id = "vajra"
    override val name = "바즈라"
    override val description = "전투 시작 시 힘 1을 얻습니다."
    override val spriteKey = "ic_relic_vajra"
    override val shopPrice = 140
    override val rarity = RelicRarity.COMMON

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.player, StrengthEffect(1))
    }
}

class GoldenIdolRelic : Relic {
    override val id = "golden_idol"
    override val name = "황금 우상"
    override val description = "전투 승리 시 골드 보상이 25% 증가합니다."
    override val spriteKey = "ic_relic_idol"
    override val shopPrice = 160
    override val rarity = RelicRarity.COMMON

    override fun modifyGoldReward(baseGold: Int): Int =
        (baseGold * 1.25).roundToInt()
}

class BagOfPreparationRelic : Relic {
    override val id = "bag_of_preparation"
    override val name = "준비의 가방"
    override val description = "전투 첫 턴에 카드를 2장 추가로 뽑습니다."
    override val spriteKey = "ic_relic_bag_prep"
    override val shopPrice = 135
    override val rarity = RelicRarity.COMMON

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        if (turnNumber == 1) {
            context.drawCards(2)
        }
    }
}

class BagOfMarblesRelic : Relic {
    override val id = "bag_of_marbles"
    override val name = "구슬 주머니"
    override val description = "전투 시작 시 적에게 취약 1을 부여합니다."
    override val spriteKey = "ic_relic_marbles"
    override val shopPrice = 130
    override val rarity = RelicRarity.COMMON

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.enemy, VulnerableEffect(1))
    }
}

class AkabekoRelic : Relic {
    override val id = "akabeko"
    override val name = "붉은 황소 인형"
    override val description = "전투 중 첫 번째 공격 카드의 피해가 +8 증가합니다."
    override val spriteKey = "ic_relic_akabeko"
    override val shopPrice = 140
    override val rarity = RelicRarity.COMMON

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.player, SpellChargeEffect(8))
    }
}

class OrichalcumRelic : Relic {
    override val id = "orichalcum"
    override val name = "오리할콘"
    override val description = "턴 종료 시 방어도가 0이면 방어도 +6을 얻습니다."
    override val spriteKey = "ic_relic_orichalcum"
    override val shopPrice = 145
    override val rarity = RelicRarity.COMMON

    override fun onTurnEnd(context: BattleContext) {
        if (context.player.block == 0) {
            context.grantBlock(context.player, 6, ignoreNoBlock = true)
        }
    }
}

class OddlySmoothStoneRelic : Relic {
    override val id = "oddly_smooth_stone"
    override val name = "매끄러운 조약돌"
    override val description = "전투 시작 시 민첩 1을 얻습니다."
    override val spriteKey = "ic_relic_anchor"
    override val shopPrice = 140
    override val rarity = RelicRarity.COMMON

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.player, DexterityEffect(1))
    }
}

// ==================== UNCOMMON RELICS (7) ====================

class MercuryHourglassRelic : Relic {
    override val id = "mercury_hourglass"
    override val name = "수은 모래시계"
    override val description = "매 턴 시작 시 적에게 피해 3을 줍니다."
    override val spriteKey = "ic_relic_hourglass"
    override val shopPrice = 175
    override val rarity = RelicRarity.UNCOMMON

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        if (context.enemy.isAlive) {
            context.enemy.takeDirectDamage(3)
            context.log("수은 모래시계! ${context.enemy.name}에게 3 피해")
        }
    }
}

class ShurikenRelic : Relic {
    override val id = "shuriken"
    override val name = "수리검"
    override val description = "한 턴에 공격 카드를 3장 사용할 때마다 힘 +1을 얻습니다."
    override val spriteKey = "ic_relic_shuriken"
    override val shopPrice = 190
    override val rarity = RelicRarity.UNCOMMON

    override fun onCardPlayed(card: Card, context: BattleContext) {
        if (card.type == CardType.ATTACK && context.attacksPlayedThisTurn > 0 && context.attacksPlayedThisTurn % 3 == 0) {
            context.applyStatus(context.player, StrengthEffect(1))
            context.log("수리검 발동! 힘 +1")
        }
    }
}

class KunaiRelic : Relic {
    override val id = "kunai"
    override val name = "쿠나이"
    override val description = "한 턴에 공격 카드를 3장 사용할 때마다 민첩 +1을 얻습니다."
    override val spriteKey = "ic_relic_kunai"
    override val shopPrice = 190
    override val rarity = RelicRarity.UNCOMMON

    override fun onCardPlayed(card: Card, context: BattleContext) {
        if (card.type == CardType.ATTACK && context.attacksPlayedThisTurn > 0 && context.attacksPlayedThisTurn % 3 == 0) {
            context.applyStatus(context.player, DexterityEffect(1))
            context.log("쿠나이 발동! 민첩 +1")
        }
    }
}

class LetterOpenerRelic : Relic {
    override val id = "letter_opener"
    override val name = "편지 칼"
    override val description = "한 턴에 스킬 카드를 3장 사용할 때마다 적에게 피해 5를 줍니다."
    override val spriteKey = "ic_relic_letter_opener"
    override val shopPrice = 180
    override val rarity = RelicRarity.UNCOMMON

    override fun onCardPlayed(card: Card, context: BattleContext) {
        if (card.type == CardType.SKILL && context.skillsPlayedThisTurn > 0 && context.skillsPlayedThisTurn % 3 == 0 && context.enemy.isAlive) {
            context.enemy.takeDirectDamage(5)
            context.log("편지 칼 발동! ${context.enemy.name}에게 5 피해")
        }
    }
}

class MeatOnTheBoneRelic : Relic {
    override val id = "meat_on_the_bone"
    override val name = "뼈다귀 고기"
    override val description = "전투 종료 시 HP가 50% 이하면 HP를 12 회복합니다."
    override val spriteKey = "ic_relic_meat_bone"
    override val shopPrice = 185
    override val rarity = RelicRarity.UNCOMMON

    override fun onBattleEnd(player: Player) {
        if (player.hp * 2 <= player.maxHp) {
            player.heal(12)
        }
    }
}

class HornCleatRelic : Relic {
    override val id = "horn_cleat"
    override val name = "뿔 쐐기"
    override val description = "2턴 시작 시 방어도 +14를 얻습니다."
    override val spriteKey = "ic_relic_anchor"
    override val shopPrice = 175
    override val rarity = RelicRarity.UNCOMMON

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        if (turnNumber == 2) {
            context.grantBlock(context.player, 14)
        }
    }
}

class SneckoSkullRelic : Relic {
    override val id = "snecko_skull"
    override val name = "독사 해골"
    override val description = "전투 시작 시 적에게 중독 2, 자신에게 가시 2를 부여합니다."
    override val spriteKey = "ic_relic_snecko_skull"
    override val shopPrice = 180
    override val rarity = RelicRarity.UNCOMMON

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.enemy, PoisonEffect(2))
        context.applyStatus(context.player, ThornsEffect(2))
    }
}

// ==================== RARE RELICS (3) ====================

class PenNibRelic : Relic {
    override val id = "pen_nib"
    override val name = "만년필 촉"
    override val description = "전투 중 공격 카드를 4장 사용할 때마다 이번 턴 임시 힘 +8을 얻습니다."
    override val spriteKey = "ic_relic_pen_nib"
    override val shopPrice = 220
    override val rarity = RelicRarity.RARE

    override fun onCardPlayed(card: Card, context: BattleContext) {
        if (card.type == CardType.ATTACK && context.attacksPlayedInBattle > 0 && context.attacksPlayedInBattle % 4 == 0) {
            context.applyStatus(context.player, TempStrengthEffect(8))
            context.log("만년필 촉 충전 완료! 임시 힘 +8")
        }
    }
}

class CaptainsWheelRelic : Relic {
    override val id = "captains_wheel"
    override val name = "선장의 타륜"
    override val description = "3턴 시작 시 방어도 +18을 얻습니다."
    override val spriteKey = "ic_relic_anchor"
    override val shopPrice = 215
    override val rarity = RelicRarity.RARE

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        if (turnNumber == 3) {
            context.grantBlock(context.player, 18)
        }
    }
}

class TungstenRodRelic : Relic {
    override val id = "tungsten_rod"
    override val name = "텅스텐 막대"
    override val description = "전투 시작 시 마력 완충 1(HP 피해 1회 완전 무효화)을 얻습니다."
    override val spriteKey = "ic_relic_orichalcum"
    override val shopPrice = 230
    override val rarity = RelicRarity.RARE

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.player, BufferEffect(1))
    }
}

// ==================== BOSS RELICS (2) ====================

class BustedCrownRelic : Relic {
    override val id = "busted_crown"
    override val name = "제왕의 왕관"
    override val description = "매 턴 시작 시 에너지를 +1 추가로 얻습니다."
    override val spriteKey = "ic_relic_crown"
    override val shopPrice = 280
    override val rarity = RelicRarity.BOSS

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        context.gainEnergy(1)
    }
}

class PhilosophersStoneRelic : Relic {
    override val id = "philosophers_stone"
    override val name = "현자의 돌"
    override val description = "매 턴 시작 시 에너지 +1을 얻지만, 전투 시작 시 적이 힘 +1을 얻습니다."
    override val spriteKey = "ic_relic_idol"
    override val shopPrice = 260
    override val rarity = RelicRarity.BOSS

    override fun onBattleStart(context: BattleContext) {
        context.applyStatus(context.enemy, StrengthEffect(1))
    }

    override fun onTurnStart(context: BattleContext, turnNumber: Int) {
        context.gainEnergy(1)
    }
}

object RelicCatalog {
    fun starterRelic(): Relic = BurningBloodRelic()

    fun allStarterRelics(): List<Relic> = listOf(
        BurningBloodRelic(),
        VenomFangRelic(),
        ArcaneCrystalRelic()
    )

    fun allBossRelics(): List<Relic> = listOf(
        BustedCrownRelic(),
        PhilosophersStoneRelic()
    )

    fun allObtainableRelics(): List<Relic> = listOf(
        AnchorRelic(),
        LanternRelic(),
        VajraRelic(),
        GoldenIdolRelic(),
        BagOfPreparationRelic(),
        BagOfMarblesRelic(),
        AkabekoRelic(),
        OrichalcumRelic(),
        OddlySmoothStoneRelic(),
        MercuryHourglassRelic(),
        ShurikenRelic(),
        KunaiRelic(),
        LetterOpenerRelic(),
        MeatOnTheBoneRelic(),
        HornCleatRelic(),
        SneckoSkullRelic(),
        PenNibRelic(),
        CaptainsWheelRelic(),
        TungstenRodRelic()
    )

    fun all24Relics(): List<Relic> =
        allStarterRelics() + allObtainableRelics() + allBossRelics()

    fun createById(relicId: String): Relic? =
        all24Relics().find { it.id == relicId }
}
