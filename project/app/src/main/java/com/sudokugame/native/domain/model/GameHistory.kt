package com.sudokugame.native.domain.model

/**
 * Represents a completed game record
 */
data class GameHistory(
    val id: Long = 0,
    val variant: SudokuVariant,
    val difficulty: Difficulty,
    val completionTime: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val completedAt: Long = System.currentTimeMillis()
)