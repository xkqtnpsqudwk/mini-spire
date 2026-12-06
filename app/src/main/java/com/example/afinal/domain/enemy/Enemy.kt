package com.example.afinal.domain.enemy

import com.example.afinal.domain.card.BurnStatusCard
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardAnimMotion
import com.example.afinal.domain.card.CardVfxStyle
import com.example.afinal.domain.intent.AttackAndDefendIntent
import com.example.afinal.domain.intent.AttackIntent
import com.example.afinal.domain.intent.BuffIntent
import com.example.afinal.domain.intent.DebuffIntent
import com.example.afinal.domain.intent.DefendIntent
import com.example.afinal.domain.intent.EnemyIntent
import com.example.afinal.domain.intent.MultiAttackIntent
import com.example.afinal.domain.model.BattleContext
import com.example.afinal.domain.model.Combatant
import com.example.afinal.domain.status.PoisonEffect
import com.example.afinal.domain.status.StrengthEffect
import com.example.afinal.domain.status.ThornsEffect
import com.example.afinal.domain.status.VulnerableEffect
import com.example.afinal.domain.status.WeakEffect
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Abstract base class for all Enemies.
 * Subclasses define unique AI patterns via [decideNextIntent] and optional boss gimmicks
 * polymorphically via [onPlayerTurnStart], [onPlayerCardPlayed], [gimmickBadgeText], and [activeSpriteKey].
 */
abstract class Enemy(
    name: String,
    spriteKey: String,
    maxHp: Int,
    val goldReward: Int,
    val isElite: Boolean = false,
    val isBoss: Boolean = false
) : Combatant(name = name, spriteKey = spriteKey, maxHp = maxHp) {

    private var _turnCounter: Int = 0
    private var _currentIntent: EnemyIntent = DefendIntent(0)

    val currentIntent: EnemyIntent get() = _currentIntent

    /** Current active sprite key (overridden by transforming bosses like GuardianBoss). */
    open val activeSpriteKey: String get() = spriteKey

    /** Optional live gimmick status shown in the battle HUD. */
    open val gimmickBadgeText: String? get() = null

    /** Bespoke VFX played when this enemy attacks. */
    open val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.SLASH

    /** Motion choreography when this enemy attacks. */
    open val attackMotion: CardAnimMotion get() = CardAnimMotion.LUNGE_SLASH

    fun prepareNextIntent() {
        _turnCounter += 1
        _currentIntent = decideNextIntent(_turnCounter)
    }

    fun executeIntent(context: BattleContext) {
        if (!isAlive) return
        _currentIntent.execute(this, context)
    }

    open fun onPlayerTurnStart(context: BattleContext) {}

    /**
     * Hook called after the player plays a card.
     * Return true if the boss gimmick forcibly ends the player's turn (e.g., Time Eater's Time Warp).
     */
    open fun onPlayerCardPlayed(card: Card, context: BattleContext): Boolean = false

    protected abstract fun decideNextIntent(turnNumber: Int): EnemyIntent
}

class SlimeEnemy(
    maxHp: Int = 34,
    private val atkBonus: Int = 0
) : Enemy(
    name = "산성 슬라임",
    spriteKey = "enemy_slime",
    maxHp = maxHp,
    goldReward = 16
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> AttackIntent(7 + atkBonus)
        2 -> DefendIntent(7 + atkBonus)
        else -> AttackAndDefendIntent(6 + atkBonus, 5 + atkBonus)
    }
}

class GoblinEnemy(
    maxHp: Int = 40,
    private val atkBonus: Int = 0
) : Enemy(
    name = "고블린 도적",
    spriteKey = "enemy_goblin",
    maxHp = maxHp,
    goldReward = 20
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> MultiAttackIntent(damagePerHit = 4 + (atkBonus / 2), hitCount = 2)
        2 -> DebuffIntent(statusFactory = { WeakEffect(2) }, label = "약화 2")
        else -> AttackIntent(10 + atkBonus)
    }
}

class SkeletonKnightElite(
    maxHp: Int = 62,
    private val atkBonus: Int = 0
) : Enemy(
    name = "해골 기사",
    spriteKey = "enemy_knight",
    maxHp = maxHp,
    goldReward = 35,
    isElite = true
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> AttackAndDefendIntent(damage = 8 + atkBonus, blockAmount = 8 + atkBonus)
        2 -> BuffIntent(
            statusFactory = { StrengthEffect(1) },
            blockBonus = 8 + atkBonus,
            label = "힘 +1, 방어도 +${8 + atkBonus}"
        )
        else -> AttackIntent(14 + atkBonus)
    }
}

/**
 * Act 1 Boss (50F): Guardian of the Stone Spire.
 * GIMMICK — Mode Shift: taking 30 cumulative HP damage in Offensive Mode transforms it into
 * Defensive Mode (new sprite, +16 Block, +3 Thorns) for 2 turns before shifting back!
 */
class GuardianBoss(
    maxHp: Int = 140
) : Enemy(
    name = "첨탑의 가디언",
    spriteKey = "enemy_guardian",
    maxHp = maxHp,
    goldReward = 100,
    isBoss = true
) {
    private var _isDefensiveMode: Boolean = false
    private var _damageTowardsShift: Int = 0
    private var _defensiveTurnsRemaining: Int = 0
    private val shiftThreshold: Int = 30

    val isDefensiveMode: Boolean get() = _isDefensiveMode

    override val activeSpriteKey: String
        get() = if (_isDefensiveMode) "enemy_guardian_defensive" else "enemy_guardian"

    override val gimmickBadgeText: String
        get() = if (_isDefensiveMode) {
            "방어 태세 변신 중 (남은 ${_defensiveTurnsRemaining}턴)"
        } else {
            "모드 전환까지 피해: $_damageTowardsShift/$shiftThreshold"
        }

    override val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.BOSS_GUARDIAN_SLAM
    override val attackMotion: CardAnimMotion get() = CardAnimMotion.HEAVY_SLAM

    override fun takeDamage(rawDamage: Int, attacker: Combatant?): Int {
        val hpLost = super.takeDamage(rawDamage, attacker)
        if (!_isDefensiveMode && isAlive && hpLost > 0) {
            _damageTowardsShift += hpLost
            if (_damageTowardsShift >= shiftThreshold) {
                enterDefensiveMode()
            }
        }
        return hpLost
    }

    private fun enterDefensiveMode() {
        _isDefensiveMode = true
        _damageTowardsShift = 0
        _defensiveTurnsRemaining = 2
        gainBlock(16)
        addStatus(ThornsEffect(3))
    }

    override fun onTurnEnd() {
        super.onTurnEnd()
        if (_isDefensiveMode) {
            _defensiveTurnsRemaining -= 1
            if (_defensiveTurnsRemaining <= 0) {
                _isDefensiveMode = false
            }
        }
    }

    override fun decideNextIntent(turnNumber: Int): EnemyIntent {
        return if (_isDefensiveMode) {
            if (_defensiveTurnsRemaining == 2) {
                AttackAndDefendIntent(damage = 7, blockAmount = 12)
            } else {
                MultiAttackIntent(damagePerHit = 5, hitCount = 2)
            }
        } else {
            when (turnNumber % 3) {
                1 -> AttackAndDefendIntent(damage = 10, blockAmount = 8)
                2 -> AttackIntent(16)
                else -> MultiAttackIntent(damagePerHit = 6, hitCount = 2)
            }
        }
    }
}

/**
 * Act 2 Boss (50F): Abyssal Collector.
 * GIMMICK — Soul Flame Harvest: gathers +1 Soul Flame each turn. At 3 stacks unleashes
 * Abyssal Curse (Vulnerable + Weak + multi-hit). Dealing 15+ HP damage in one player turn
 * extinguishes 1 Soul Flame stack to disrupt the ritual!
 */
class CollectorBoss(
    maxHp: Int = 200
) : Enemy(
    name = "심연의 수집가",
    spriteKey = "enemy_boss_act2",
    maxHp = maxHp,
    goldReward = 140,
    isBoss = true
) {
    private var _soulFlames: Int = 0
    private var _damageThisTurn: Int = 0
    private var _disruptedThisTurn: Boolean = false

    val soulFlames: Int get() = _soulFlames

    override val gimmickBadgeText: String
        get() = "영혼 불꽃: $_soulFlames/3 (한 턴 15 피해로 방해)"

    override val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.BOSS_SOUL_FLAME
    override val attackMotion: CardAnimMotion get() = CardAnimMotion.CAST_CHANNEL

    override fun onPlayerTurnStart(context: BattleContext) {
        _damageThisTurn = 0
        _disruptedThisTurn = false
    }

    override fun takeDamage(rawDamage: Int, attacker: Combatant?): Int {
        val hpLost = super.takeDamage(rawDamage, attacker)
        if (hpLost > 0) {
            _damageThisTurn += hpLost
            if (!_disruptedThisTurn && _damageThisTurn >= 15 && _soulFlames > 0) {
                _soulFlames -= 1
                _disruptedThisTurn = true
            }
        }
        return hpLost
    }

    override fun onTurnEnd() {
        super.onTurnEnd()
        if (_soulFlames >= 3) {
            _soulFlames = 0
        } else {
            _soulFlames += 1
        }
    }

    override fun decideNextIntent(turnNumber: Int): EnemyIntent {
        return if (_soulFlames >= 3) {
            // Soul Flame unleashes devastating ritual attack + curse
            object : EnemyIntent {
                override val category = com.example.afinal.domain.intent.IntentCategory.ATTACK
                override val spriteKey = "ic_intent_attack"
                override val displayValue = "7x3"
                override val description = "심연의 대저주! (7×3 + 취약/약화)"
                override fun execute(enemy: Enemy, context: BattleContext) {
                    repeat(3) {
                        if (context.player.isAlive) {
                            context.dealAttackDamage(enemy, context.player, 7)
                        }
                    }
                    context.applyStatus(context.player, VulnerableEffect(2))
                    context.applyStatus(context.player, WeakEffect(2))
                }
            }
        } else {
            when (turnNumber % 3) {
                1 -> DebuffIntent(statusFactory = { VulnerableEffect(2) }, label = "심연의 저주 (취약 2)")
                2 -> MultiAttackIntent(damagePerHit = 6, hitCount = 2)
                else -> BuffIntent(
                    statusFactory = { StrengthEffect(2) },
                    blockBonus = 14,
                    label = "영혼 흡수: 힘 +2, 방어도 +14"
                )
            }
        }
    }
}

/**
 * Act 3 Boss (50F): Time Eater.
 * GIMMICK — Time Warp (12-card clock): every card the player plays ticks the clock (+1).
 * At 12 cards, Time Warp triggers immediately: forces the player's turn to end and grants
 * Time Eater +2 Strength and +12 Block!
 */
class TimeEaterBoss(
    maxHp: Int = 260
) : Enemy(
    name = "시간의 포식자",
    spriteKey = "enemy_boss_act3",
    maxHp = maxHp,
    goldReward = 180,
    isBoss = true
) {
    private var _cardClock: Int = 0
    private val clockLimit: Int = 12

    val cardClock: Int get() = _cardClock

    override val gimmickBadgeText: String
        get() = "시간 왜곡 시계: $_cardClock/$clockLimit 장"

    override val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.BOSS_TIME_WARP
    override val attackMotion: CardAnimMotion get() = CardAnimMotion.CAST_CHANNEL

    override fun onPlayerCardPlayed(card: Card, context: BattleContext): Boolean {
        _cardClock += 1
        if (_cardClock >= clockLimit) {
            _cardClock = 0
            context.applyStatus(this, StrengthEffect(2))
            context.grantBlock(this, 12)
            context.log("시간 왜곡 발동! 플레이어 턴이 강제 종료됩니다!")
            return true
        }
        return false
    }

    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 4) {
        1 -> AttackAndDefendIntent(damage = 14, blockAmount = 12)
        2 -> DebuffIntent(statusFactory = { WeakEffect(2) }, label = "시간 왜곡 (약화 2)")
        3 -> MultiAttackIntent(damagePerHit = 5, hitCount = 3)
        else -> BuffIntent(
            statusFactory = { StrengthEffect(2) },
            blockBonus = 16,
            label = "시간 역행: 힘 +2, 방어도 +16"
        )
    }
}

/**
 * Hidden Act 4 Boss (50F): The Spire Heart.
 * GIMMICKS:
 * 1. Beat of Death: every card played deals 1 damage (2 from turn 4+) to the player (blockable).
 * 2. Invincible: caps total HP damage taken per player turn to 40!
 */
class SpireHeartBoss(
    maxHp: Int = 320
) : Enemy(
    name = "첨탑의 심장",
    spriteKey = "enemy_boss_act4",
    maxHp = maxHp,
    goldReward = 300,
    isBoss = true
) {
    private var _turnCount: Int = 0
    private var _hpLostThisTurn: Int = 0
    private val maxHpLossPerTurn: Int = 40

    val beatOfDeathDamage: Int get() = if (_turnCount >= 4) 2 else 1
    val remainingDamageCap: Int get() = (maxHpLossPerTurn - _hpLostThisTurn).coerceAtLeast(0)

    override val gimmickBadgeText: String
        get() = "죽음의 고동 $beatOfDeathDamage · 무적 장벽 잔여 $remainingDamageCap/$maxHpLossPerTurn"

    override val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.BOSS_HEART_PULSE
    override val attackMotion: CardAnimMotion get() = CardAnimMotion.METEOR_DROP

    override fun onPlayerTurnStart(context: BattleContext) {
        _turnCount += 1
        _hpLostThisTurn = 0
    }

    override fun takeDamage(rawDamage: Int, attacker: Combatant?): Int {
        val allowed = remainingDamageCap
        if (allowed <= 0) return 0
        val cappedRaw = minOf(rawDamage, block + allowed)
        val hpLost = super.takeDamage(cappedRaw, attacker)
        _hpLostThisTurn += hpLost
        return hpLost
    }

    override fun onPlayerCardPlayed(card: Card, context: BattleContext): Boolean {
        if (isAlive && context.player.isAlive) {
            val dmg = beatOfDeathDamage
            context.player.takeDamage(dmg, attacker = null)
            context.log("죽음의 고동! 플레이어 피해 $dmg")
        }
        return false
    }

    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 4) {
        1 -> DebuffIntent(statusFactory = { VulnerableEffect(2) }, label = "심장의 고동 (취약 2)")
        2 -> MultiAttackIntent(damagePerHit = 5, hitCount = 3)
        3 -> BuffIntent(
            statusFactory = { StrengthEffect(2) },
            blockBonus = 18,
            label = "혈맥 각성: 힘 +2, 방어도 +18"
        )
        else -> AttackIntent(24)
    }
}

// ==================== ACT-SPECIFIC MONSTERS (6 NEW) ====================

class CultistEnemy(
    maxHp: Int = 44,
    private val atkBonus: Int = 0
) : Enemy(
    name = "광신도",
    spriteKey = "enemy_cultist",
    maxHp = maxHp,
    goldReward = 18
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber) {
        1 -> BuffIntent(
            statusFactory = { StrengthEffect(2) },
            blockBonus = 0,
            label = "어둠의 의식 (힘 +2)"
        )
        else -> if (turnNumber % 3 == 0) {
            BuffIntent(statusFactory = { StrengthEffect(2) }, blockBonus = 4, label = "광신 의식 (힘 +2)")
        } else {
            AttackIntent(6 + atkBonus)
        }
    }
}

class JawWormEnemy(
    maxHp: Int = 42,
    private val atkBonus: Int = 0
) : Enemy(
    name = "턱벌레",
    spriteKey = "enemy_jaw_worm",
    maxHp = maxHp,
    goldReward = 18
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> AttackIntent(10 + atkBonus)
        2 -> BuffIntent(
            statusFactory = { StrengthEffect(2) },
            blockBonus = 6 + atkBonus,
            label = "포효 (힘 +2, 방어 +${6 + atkBonus})"
        )
        else -> AttackAndDefendIntent(damage = 7 + atkBonus, blockAmount = 5 + atkBonus)
    }
}

class CenturionEnemy(
    maxHp: Int = 72,
    private val atkBonus: Int = 0
) : Enemy(
    name = "심연 백부장",
    spriteKey = "enemy_centurion",
    maxHp = maxHp,
    goldReward = 22
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> AttackAndDefendIntent(damage = 10 + atkBonus, blockAmount = 10 + atkBonus)
        2 -> MultiAttackIntent(damagePerHit = 5 + (atkBonus / 2), hitCount = 3)
        else -> DefendIntent(14 + atkBonus)
    }
}

class ShadowAssassinElite(
    maxHp: Int = 92,
    private val atkBonus: Int = 0
) : Enemy(
    name = "어둠의 암살자",
    spriteKey = "enemy_shadow_assassin",
    maxHp = maxHp,
    goldReward = 40,
    isElite = true
) {
    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> MultiAttackIntent(damagePerHit = 6 + (atkBonus / 2), hitCount = 2)
        2 -> DebuffIntent(statusFactory = { PoisonEffect(3) }, label = "맹독 단검 (중독 3)")
        else -> AttackIntent(16 + atkBonus)
    }
}

class OrbWalkerEnemy(
    maxHp: Int = 96,
    private val atkBonus: Int = 0
) : Enemy(
    name = "비전 파수꾼",
    spriteKey = "enemy_orb_walker",
    maxHp = maxHp,
    goldReward = 25
) {
    override val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.HYPERBEAM

    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 2) {
        1 -> object : EnemyIntent {
            override val category = com.example.afinal.domain.intent.IntentCategory.ATTACK
            override val spriteKey = "ic_intent_attack"
            override val displayValue = "${12 + atkBonus}"
            override val description = "화염 광선 (${12 + atkBonus} + 화상 1)"
            override fun execute(enemy: Enemy, context: BattleContext) {
                context.dealAttackDamage(enemy, context.player, 12 + atkBonus)
                context.addCardToDiscard(BurnStatusCard())
            }
        }
        else -> AttackAndDefendIntent(damage = 14 + atkBonus, blockAmount = 8 + atkBonus)
    }
}

class DarkKnightElite(
    maxHp: Int = 130,
    private val atkBonus: Int = 0
) : Enemy(
    name = "공허의 기사",
    spriteKey = "enemy_dark_knight",
    maxHp = maxHp,
    goldReward = 45,
    isElite = true
) {
    override val attackVfxStyle: CardVfxStyle get() = CardVfxStyle.BLUDGEON_CRUSH

    override fun decideNextIntent(turnNumber: Int): EnemyIntent = when (turnNumber % 3) {
        1 -> DebuffIntent(statusFactory = { VulnerableEffect(2) }, label = "공허의 낙인 (취약 2)")
        2 -> AttackIntent(20 + atkBonus)
        else -> BuffIntent(
            statusFactory = { StrengthEffect(2) },
            blockBonus = 14 + atkBonus,
            label = "타락 각성 (힘 +2, 방어 +${14 + atkBonus})"
        )
    }
}

object EnemyFactory {
    fun createNormalEnemy(
        act: Int = 1,
        floor: Int = 1,
        random: Random = Random.Default,
        ascensionLevel: Int = 0
    ): Enemy {
        val actOffset = (act - 1).coerceAtLeast(0)
        val floorScale = (floor - 1).coerceAtLeast(0) / 3
        val hpBonus = actOffset * 26 + floorScale * 4
        val ascAtk = if (ascensionLevel >= 2) 1 else 0
        val atkBonus = actOffset * 3 + (floor / 8) + ascAtk

        return when (act) {
            1 -> {
                if (floor == 1) {
                    SlimeEnemy(maxHp = 30 + hpBonus, atkBonus = atkBonus)
                } else {
                    when (random.nextInt(4)) {
                        0 -> SlimeEnemy(maxHp = 30 + hpBonus, atkBonus = atkBonus)
                        1 -> GoblinEnemy(maxHp = 35 + hpBonus, atkBonus = atkBonus)
                        2 -> CultistEnemy(maxHp = 40 + hpBonus, atkBonus = atkBonus)
                        else -> JawWormEnemy(maxHp = 38 + hpBonus, atkBonus = atkBonus)
                    }
                }
            }
            2 -> when (random.nextInt(3)) {
                0 -> CenturionEnemy(maxHp = 64 + floorScale * 4, atkBonus = atkBonus)
                1 -> CultistEnemy(maxHp = 44 + hpBonus, atkBonus = atkBonus)
                else -> GoblinEnemy(maxHp = 38 + hpBonus, atkBonus = atkBonus)
            }
            else -> when (random.nextInt(3)) {
                0 -> OrbWalkerEnemy(maxHp = 88 + floorScale * 5, atkBonus = atkBonus)
                1 -> CenturionEnemy(maxHp = 78 + floorScale * 5, atkBonus = atkBonus)
                else -> JawWormEnemy(maxHp = 46 + hpBonus, atkBonus = atkBonus)
            }
        }
    }

    fun createEliteEnemy(
        act: Int = 1,
        floor: Int = 1,
        ascensionLevel: Int = 0
    ): Enemy {
        val actOffset = (act - 1).coerceAtLeast(0)
        val ascHpMult = if (ascensionLevel >= 1) 1.15 else 1.0
        val ascAtk = if (ascensionLevel >= 2) 1 else 0
        val atkBonus = actOffset * 3 + (floor / 9) + ascAtk

        return when (act) {
            1 -> SkeletonKnightElite(
                maxHp = ((56 + floor) * ascHpMult).roundToInt(),
                atkBonus = atkBonus
            )
            2 -> ShadowAssassinElite(
                maxHp = ((88 + floor) * ascHpMult).roundToInt(),
                atkBonus = atkBonus
            )
            else -> DarkKnightElite(
                maxHp = ((122 + floor) * ascHpMult).roundToInt(),
                atkBonus = atkBonus
            )
        }
    }

    fun createBossEnemy(act: Int = 1, ascensionLevel: Int = 0): Enemy {
        val hpMult = if (ascensionLevel >= 3) 1.20 else 1.0
        return when (act) {
            1 -> GuardianBoss(maxHp = (140 * hpMult).roundToInt())
            2 -> CollectorBoss(maxHp = (200 * hpMult).roundToInt())
            3 -> TimeEaterBoss(maxHp = (260 * hpMult).roundToInt())
            else -> SpireHeartBoss(maxHp = (320 * hpMult).roundToInt())
        }
    }
}
