package com.example.afinal.domain.model

/**
 * Immutable snapshot of a completed run for local persistence and history display.
 */
data class RunRecord(
    val id: String,
    val timestampMillis: Long,
    val isVictory: Boolean,
    val floorReached: Int,
    val enemiesDefeated: Int,
    val deckSize: Int,
    val relicCount: Int,
    val heroName: String = "아이언나이트",
    val actReached: Int = 1,
    val isTrueVictory: Boolean = false,
    val ascensionLevel: Int = 0
)
