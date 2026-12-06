package com.example.afinal.domain.model

import com.example.afinal.domain.card.ArcaneBoltCard
import com.example.afinal.domain.card.BashCard
import com.example.afinal.domain.card.BattleTranceCard
import com.example.afinal.domain.card.BodySlamCard
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.DeadlyPoisonCard
import com.example.afinal.domain.card.DefendCard
import com.example.afinal.domain.card.DemonFormCard
import com.example.afinal.domain.card.ExecuteCard
import com.example.afinal.domain.card.FrostArmorCard
import com.example.afinal.domain.card.KnightCardCatalog
import com.example.afinal.domain.card.LightningChainCard
import com.example.afinal.domain.card.MageCardCatalog
import com.example.afinal.domain.card.MageDefendCard
import com.example.afinal.domain.card.FrostSparkCard
import com.example.afinal.domain.card.ManaSurgeCard
import com.example.afinal.domain.card.MeteorStrikeCard
import com.example.afinal.domain.card.PoisonNovaPowerCard
import com.example.afinal.domain.card.PommelStrikeCard
import com.example.afinal.domain.card.ReaperCard
import com.example.afinal.domain.card.RogueCardCatalog
import com.example.afinal.domain.card.RogueDefendCard
import com.example.afinal.domain.card.RogueStrikeCard
import com.example.afinal.domain.card.ShadowShivCard
import com.example.afinal.domain.card.SmokeBombCard
import com.example.afinal.domain.card.StrikeCard
import com.example.afinal.domain.card.TwinStrikeCard
import com.example.afinal.domain.card.VenomStrikeCard
import com.example.afinal.domain.card.WhirlwindCard
import com.example.afinal.domain.relic.ArcaneCrystalRelic
import com.example.afinal.domain.relic.BurningBloodRelic
import com.example.afinal.domain.relic.Relic
import com.example.afinal.domain.relic.VenomFangRelic

/**
 * Abstraction for playable hero classes.
 * Each subclass provides unique appearance, base stats, passive starter relic, and starter deck.
 */
abstract class HeroClass(
    val id: String,
    val name: String,
    val title: String,
    val traitSummary: String,
    val maxHp: Int,
    val maxEnergy: Int,
    val spriteKey: String,
    val portraitSpriteKey: String
) {
    abstract fun createStarterDeck(): List<Card>
    abstract fun createStarterRelic(): Relic
    abstract fun classRewardFactories(): List<() -> Card>
}

class IronKnightHero : HeroClass(
    id = "knight",
    name = "아이언나이트",
    title = "공수 균형의 강철 기사",
    traitSummary = "시작 유물 [불타는 피]: 전투 승리 시 HP +6 회복",
    maxHp = 80,
    maxEnergy = 3,
    spriteKey = "char_player",
    portraitSpriteKey = "portrait_knight"
) {
    override fun createStarterDeck(): List<Card> = listOf(
        StrikeCard(), StrikeCard(), StrikeCard(), StrikeCard(), StrikeCard(),
        DefendCard(), DefendCard(), DefendCard(), DefendCard(),
        BashCard()
    )

    override fun createStarterRelic(): Relic = BurningBloodRelic()

    override fun classRewardFactories(): List<() -> Card> =
        KnightCardCatalog.knightRewardFactories()
}

class ShadowRogueHero : HeroClass(
    id = "rogue",
    name = "섀도우어쌔신",
    title = "연타와 맹독의 암살자",
    traitSummary = "시작 유물 [독사의 송곳니]: 전투 시작 시 적에게 중독 3 부여",
    maxHp = 70,
    maxEnergy = 3,
    spriteKey = "char_rogue",
    portraitSpriteKey = "portrait_rogue"
) {
    override fun createStarterDeck(): List<Card> = listOf(
        RogueStrikeCard(), RogueStrikeCard(), RogueStrikeCard(),
        RogueDefendCard(), RogueDefendCard(), RogueDefendCard(),
        ShadowShivCard(), ShadowShivCard(),
        VenomStrikeCard()
    )

    override fun createStarterRelic(): Relic = VenomFangRelic()

    override fun classRewardFactories(): List<() -> Card> =
        RogueCardCatalog.rogueRewardFactories()
}

class ArcaneMageHero : HeroClass(
    id = "mage",
    name = "비전위자드",
    title = "마력 폭발과 드로우의 마법사",
    traitSummary = "시작 유물 [마력의 수정]: 첫 턴 에너지 +1, 카드 1장 추가 드로우",
    maxHp = 75,
    maxEnergy = 3,
    spriteKey = "char_mage",
    portraitSpriteKey = "portrait_mage"
) {
    override fun createStarterDeck(): List<Card> = listOf(
        ArcaneBoltCard(), ArcaneBoltCard(), ArcaneBoltCard(),
        MageDefendCard(), MageDefendCard(), MageDefendCard(), MageDefendCard(),
        ManaSurgeCard(),
        FrostSparkCard()
    )

    override fun createStarterRelic(): Relic = ArcaneCrystalRelic()

    override fun classRewardFactories(): List<() -> Card> =
        MageCardCatalog.mageRewardFactories()
}

object HeroCatalog {
    fun allHeroes(): List<HeroClass> = listOf(
        IronKnightHero(),
        ShadowRogueHero(),
        ArcaneMageHero()
    )
}
