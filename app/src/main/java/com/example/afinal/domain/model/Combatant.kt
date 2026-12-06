package com.example.afinal.domain.model

import com.example.afinal.domain.status.StatusEffect

/**
 * 플레이어([Player])와 모든 적([com.example.afinal.domain.enemy.Enemy])의 공통 추상 기반 클래스.
 * - HP, 최대 HP, 방어도(Block), 상태이상 목록([statusEffects])을 캡슐화하고 검증된 메서드로만 변경합니다.
 * - [calculateOutgoingDamage] / [calculateIncomingDamage]는 보유한 모든 [StatusEffect]의 피해 보정(힘·약화·취약·망령화 등)을 다형적으로 합산합니다.
 * - [takeDamage]는 방어도 차감 → 마력 완충(Buffer) 무효화 → HP 손실 → 피격 반격(가시·화염 장벽) 순서로 처리합니다.
 */
abstract class Combatant(
    val name: String,
    val spriteKey: String,
    maxHp: Int
) {
    private var _maxHp: Int = maxHp.coerceAtLeast(1)
    private var _hp: Int = _maxHp
    private var _block: Int = 0
    private val _statusEffects: MutableList<StatusEffect> = mutableListOf()

    val maxHp: Int get() = _maxHp
    val hp: Int get() = _hp
    val block: Int get() = _block
    val isAlive: Boolean get() = _hp > 0
    val statusEffects: List<StatusEffect> get() = _statusEffects.toList()

    fun calculateOutgoingDamage(baseDamage: Int): Int {
        var result = baseDamage.coerceAtLeast(0)
        for (effect in _statusEffects) {
            result = effect.modifyOutgoingDamage(result)
        }
        return result.coerceAtLeast(0)
    }

    fun calculateIncomingDamage(baseDamage: Int): Int {
        var result = baseDamage.coerceAtLeast(0)
        for (effect in _statusEffects) {
            result = effect.modifyIncomingDamage(result)
        }
        return result.coerceAtLeast(0)
    }

    open fun takeDamage(rawDamage: Int, attacker: Combatant? = null): Int {
        val modifiedDamage = calculateIncomingDamage(rawDamage)
        val absorbed = minOf(_block, modifiedDamage)
        _block -= absorbed
        var hpLoss = (modifiedDamage - absorbed).coerceAtLeast(0)
        if (hpLoss > 0 && getStatusStacks("buffer") > 0) {
            consumeStatusStacks("buffer", 1)
            hpLoss = 0
        }
        _hp = (_hp - hpLoss).coerceAtLeast(0)

        if (attacker != null && modifiedDamage > 0) {
            _statusEffects.toList().forEach { it.onAttacked(this, attacker) }
            pruneExpiredStatuses()
        }
        return hpLoss
    }

    fun takeDirectDamage(amount: Int): Int {
        if (amount <= 0) return 0
        val hpLoss = minOf(_hp, amount)
        _hp = (_hp - hpLoss).coerceAtLeast(0)
        return hpLoss
    }

    fun gainBlock(amount: Int, ignoreNoBlock: Boolean = false) {
        if (amount <= 0) return
        if (!ignoreNoBlock && getStatusStacks("no_block") > 0) return
        _block += amount
    }

    fun resetBlock() {
        _block = 0
    }

    fun heal(amount: Int): Int {
        if (amount <= 0 || !isAlive) return 0
        val before = _hp
        _hp = (_hp + amount).coerceAtMost(_maxHp)
        return _hp - before
    }

    fun reduceMaxHp(amount: Int) {
        if (amount <= 0) return
        _maxHp = (_maxHp - amount).coerceAtLeast(1)
        _hp = _hp.coerceAtMost(_maxHp)
    }

    fun increaseMaxHp(amount: Int) {
        if (amount <= 0) return
        _maxHp += amount
        _hp = (_hp + amount).coerceAtMost(_maxHp)
    }

    fun restoreVitality(savedHp: Int, savedMaxHp: Int) {
        _maxHp = savedMaxHp.coerceAtLeast(1)
        _hp = savedHp.coerceIn(1, _maxHp)
    }

    fun consumeStatusStacks(statusId: String, amount: Int = 1) {
        val effect = _statusEffects.find { it.id == statusId } ?: return
        effect.consumeStacks(amount)
        pruneExpiredStatuses()
    }

    fun reduceStrength(amount: Int) {
        if (amount <= 0) return
        val existing = _statusEffects.find { it.id == "strength" }
        if (existing != null) {
            existing.consumeStacks(amount)
            pruneExpiredStatuses()
        }
    }

    /**
     * Applies [effect]. If it is a debuff and this combatant has Artifact stacks,
     * consumes 1 Artifact and returns false (negated).
     */
    fun addStatus(effect: StatusEffect): Boolean {
        if (effect.stacks <= 0) return false
        if (effect.isDebuff) {
            val artifact = _statusEffects.find { it.id == "artifact" && it.stacks > 0 }
            if (artifact != null) {
                artifact.consumeStacks(1)
                pruneExpiredStatuses()
                return false
            }
        }
        val existing = _statusEffects.find { it.id == effect.id }
        if (existing != null) {
            existing.addStacks(effect.stacks)
        } else {
            _statusEffects.add(effect)
        }
        return true
    }

    fun getStatusStacks(statusId: String): Int =
        _statusEffects.find { it.id == statusId }?.stacks ?: 0

    fun clearAllStatuses() {
        _statusEffects.clear()
    }

    open fun onTurnStart() {
        if (getStatusStacks("barricade") <= 0 && getStatusStacks("blur") <= 0) {
            resetBlock()
        }
        _statusEffects.toList().forEach { it.onTurnStart(this) }
        pruneExpiredStatuses()
    }

    open fun onTurnEnd() {
        _statusEffects.toList().forEach { it.onTurnEnd(this) }
        pruneExpiredStatuses()
    }

    fun pruneExpiredStatuses() {
        _statusEffects.removeAll { it.isExpired() }
    }
}
