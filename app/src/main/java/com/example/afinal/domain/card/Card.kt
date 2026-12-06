package com.example.afinal.domain.card

import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.model.Player
import java.util.UUID

enum class CardType(val frameSpriteKey: String) {
    ATTACK("card_frame_attack"),
    SKILL("card_frame_skill"),
    POWER("card_frame_power"),
    STATUS("card_frame_status"),
    CURSE("card_frame_curse")
}

/**
 * Separates shared utility cards, class-exclusive cards, status cards, and curse cards.
 */
enum class CardAffiliation(val label: String) {
    SHARED("공용"),
    KNIGHT("아이언나이트"),
    ROGUE("섀도우어쌔신"),
    MAGE("비전위자드"),
    STATUS("상태이상"),
    CURSE("저주")
}

enum class CardRarity(val label: String) {
    BASIC("기본"),
    COMMON("일반"),
    UNCOMMON("고급"),
    RARE("희귀"),
    SPECIAL("특수"),
    CURSE("저주")
}

/**
 * Bespoke combat VFX sprite sheets tailored to each card's distinct action.
 */
enum class CardVfxStyle(val sheetKey: String) {
    SLASH("vfx_slash"),
    HEAVY_SMASH("vfx_heavy_smash"),
    TWIN_SLASH("vfx_twin_slash"),
    PIERCE("vfx_pierce"),
    SHIELD_BASH("vfx_shield_bash"),
    VAMPIRE_DRAIN("vfx_vampire_drain"),
    ARCANE_BOLT("vfx_arcane_bolt"),
    WHIRLWIND("vfx_whirlwind"),
    EXECUTE("vfx_execute"),
    LIGHTNING("vfx_lightning"),
    METEOR("vfx_meteor"),
    SHIELD("vfx_shield"),
    IRON_FORTRESS("vfx_iron_fortress"),
    FROST_ARMOR("vfx_frost_armor"),
    SMOKE_BOMB("vfx_smoke_bomb"),
    INTIMIDATE_WAVE("vfx_intimidate_wave"),
    POISON_NOVA("vfx_poison_nova"),
    DEMON_AURA("vfx_demon_aura"),
    BUFF("vfx_buff"),
    DEBUFF("vfx_debuff"),
    HEAL("vfx_heal"),
    BOMB_EXPLODE("vfx_bomb_explode"),
    APOTHEOSIS("vfx_apotheosis"),
    DARK_SHACKLES("vfx_dark_shackles"),
    MIND_BLAST("vfx_mind_blast"),
    PANACEA_CLEANSE("vfx_panacea_cleanse"),
    HAND_OF_GREED("vfx_hand_of_greed"),
    STATUS_BURN("vfx_status_burn"),
    CURSE_TRIGGER("vfx_curse_trigger"),
    BOSS_GUARDIAN_SLAM("vfx_boss_guardian_slam"),
    BOSS_SOUL_FLAME("vfx_boss_soul_flame"),
    BOSS_TIME_WARP("vfx_boss_time_warp"),
    BOSS_HEART_PULSE("vfx_boss_heart_pulse"),
    FLAME_BARRIER("vfx_flame_barrier"),
    FIEND_FIRE("vfx_fiend_fire"),
    BLOOD_SLASH("vfx_blood_slash"),
    BARRICADE_WALL("vfx_barricade_wall"),
    BLUDGEON_CRUSH("vfx_bludgeon_crush"),
    CORRUPTION_BURST("vfx_corruption_burst"),
    BLADE_DANCE("vfx_blade_dance"),
    CATALYST_BURST("vfx_catalyst_burst"),
    WRAITH_FORM("vfx_wraith_form"),
    BULLET_TIME("vfx_bullet_time"),
    BACKSTAB_CRIT("vfx_backstab_crit"),
    ACROBATICS_DASH("vfx_acrobatics_dash"),
    HYPERBEAM("vfx_hyperbeam"),
    BLIZZARD_STORM("vfx_blizzard_storm"),
    ECHO_FORM("vfx_echo_form"),
    ELECTRODYNAMICS("vfx_electrodynamics"),
    ARCANE_NOVA("vfx_arcane_nova"),
    BUFFER_SHIELD("vfx_buffer_shield")
}

/**
 * Distinct combatant animation choreographies so different cards feel physically unique.
 */
enum class CardAnimMotion {
    LUNGE_SLASH,
    HEAVY_SLAM,
    MULTI_DASH,
    SPIN_STRIKE,
    CAST_CHANNEL,
    METEOR_DROP,
    DRAIN_PULSE,
    FORTIFY_STANCE,
    SMOKE_EVADE,
    POWER_AWAKEN
}

/**
 * 모든 카드(공격·스킬·파워·상태이상·저주, 총 275종)의 최상위 추상 기반 클래스 (OOP 상속·다형성 핵심).
 * - 각 하위 카드는 [play]와 [upgrade]를 다형적으로 구현하며, 필요 시 [onDrawn], [onExhausted], [onDiscarded],
 *   [onTurnEndInHand], [onOtherCardPlayedWhileInHand] 등의 수명주기 훅을 오버라이드합니다.
 * - [affiliation]으로 직업 전용 카드와 공용/상태이상/저주 카드를 분리하고, [rarity]로 슬더슬 등급별 드랍 확률을 결정합니다.
 */
abstract class Card(
    val cardId: String,
    val baseName: String,
    val type: CardType,
    private val baseCost: Int,
    val artSpriteKey: String,
    val shopPrice: Int,
    val isUpgraded: Boolean = false,
    val exhaustOnPlay: Boolean = false,
    val instanceId: String = UUID.randomUUID().toString()
) {
    private var _combatCostOverride: Int? = null
    private var _turnCostOverride: Int? = null

    val cost: Int
        get() = _turnCostOverride ?: _combatCostOverride ?: baseCost

    val displayName: String
        get() = if (isUpgraded) "$baseName+" else baseName

    val frameSpriteKey: String
        get() = type.frameSpriteKey

    open val affiliation: CardAffiliation get() = CardAffiliation.SHARED
    open val rarity: CardRarity
        get() = when {
            type == CardType.STATUS -> CardRarity.SPECIAL
            type == CardType.CURSE -> CardRarity.CURSE
            cardId in BASIC_CARD_IDS -> CardRarity.BASIC
            cardId == "adrenaline" || cardId == "reaper" || shopPrice >= 110 -> CardRarity.RARE
            affiliation == CardAffiliation.SHARED -> CardRarity.UNCOMMON
            cardId in UNCOMMON_75G_IDS -> CardRarity.UNCOMMON
            shopPrice <= 75 -> CardRarity.COMMON
            else -> CardRarity.UNCOMMON
        }
    open val isPlayable: Boolean get() = baseCost >= 0
    open val isInnate: Boolean get() = false
    open val isEthereal: Boolean get() = false
    open val canBeUpgraded: Boolean get() = type != CardType.CURSE && type != CardType.STATUS
    open val canBeRemovedAtShop: Boolean get() = true

    abstract val vfxStyle: CardVfxStyle
    abstract val animMotion: CardAnimMotion
    abstract val description: String

    fun setCombatCostOverride(newCost: Int) {
        if (baseCost >= 0) {
            _combatCostOverride = newCost.coerceAtLeast(0)
        }
    }

    fun setTurnCostOverride(newCost: Int) {
        if (baseCost >= 0) {
            _turnCostOverride = newCost.coerceAtLeast(0)
        }
    }

    fun clearTurnCostOverride() {
        _turnCostOverride = null
    }

    open fun canBePlayed(context: BattleContext): Boolean = isPlayable

    open fun onDrawn(context: BattleContext) {}

    open fun onExhausted(context: BattleContext) {}

    open fun onDiscarded(context: BattleContext) {}

    open fun onOtherCardPlayedWhileInHand(playedCard: Card, context: BattleContext) {}

    open fun onTurnEndInHand(context: BattleContext) {}

    open fun onBattleEndInDeck(player: Player) {}

    open fun onRemovedFromMasterDeck(player: Player) {}

    abstract fun play(context: BattleContext)

    abstract fun upgrade(): Card

    companion object {
        private val BASIC_CARD_IDS = setOf(
            "strike", "defend", "bash",
            "rogue_strike", "rogue_defend", "shadow_shiv", "venom_strike",
            "arcane_bolt", "mage_defend", "mana_surge", "frost_spark"
        )
        private val UNCOMMON_75G_IDS = setOf(
            "reckless_charge", "bloodletting", "ghostly_armor", "infernal_blade",
            "smoke_bomb", "concentrate", "distraction"
        )
    }
}

abstract class AttackCard(
    cardId: String,
    baseName: String,
    cost: Int,
    artSpriteKey: String,
    shopPrice: Int,
    isUpgraded: Boolean = false,
    exhaustOnPlay: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : Card(cardId, baseName, CardType.ATTACK, cost, artSpriteKey, shopPrice, isUpgraded, exhaustOnPlay, instanceId)

abstract class SkillCard(
    cardId: String,
    baseName: String,
    cost: Int,
    artSpriteKey: String,
    shopPrice: Int,
    isUpgraded: Boolean = false,
    exhaustOnPlay: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : Card(cardId, baseName, CardType.SKILL, cost, artSpriteKey, shopPrice, isUpgraded, exhaustOnPlay, instanceId)

abstract class PowerCard(
    cardId: String,
    baseName: String,
    cost: Int,
    artSpriteKey: String,
    shopPrice: Int,
    isUpgraded: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : Card(cardId, baseName, CardType.POWER, cost, artSpriteKey, shopPrice, isUpgraded, exhaustOnPlay = true, instanceId = instanceId)

/**
 * Abstract base class for combat-injected Status cards (Burn, Dazed, Wound, Slimed, Void, etc.).
 */
abstract class StatusCard(
    cardId: String,
    baseName: String,
    cost: Int,
    artSpriteKey: String,
    isUpgraded: Boolean = false,
    exhaustOnPlay: Boolean = false,
    instanceId: String = UUID.randomUUID().toString()
) : Card(cardId, baseName, CardType.STATUS, cost, artSpriteKey, shopPrice = 0, isUpgraded = isUpgraded, exhaustOnPlay = exhaustOnPlay, instanceId = instanceId) {
    override val affiliation = CardAffiliation.STATUS
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override fun play(context: BattleContext) {}
    override fun upgrade(): Card = this
}

/**
 * Abstract base class for persistent Curse cards added to the master deck.
 */
abstract class CurseCard(
    cardId: String,
    baseName: String,
    artSpriteKey: String,
    instanceId: String = UUID.randomUUID().toString()
) : Card(cardId, baseName, CardType.CURSE, baseCost = -1, artSpriteKey = artSpriteKey, shopPrice = 0, isUpgraded = false, exhaustOnPlay = false, instanceId = instanceId) {
    override val affiliation = CardAffiliation.CURSE
    override val vfxStyle = CardVfxStyle.CURSE_TRIGGER
    override val animMotion = CardAnimMotion.CAST_CHANNEL
    override val canBeUpgraded: Boolean = false
    override fun play(context: BattleContext) {}
    override fun upgrade(): Card = this
}
