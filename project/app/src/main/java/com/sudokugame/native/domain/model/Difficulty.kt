package com.sudokugame.native.domain.model

/**
 * Sudoku difficulty levels with clue count configuration
 */
enum class Difficulty(
    val displayName: String,
    val description: String
) {
    EASY("Easy", "More clues, basic logic"),
    MEDIUM("Medium", "Moderate clues, some deduction"),
    HARD("Hard", "Minimal clues, advanced logic");
    
    /**
     * Calculate number of clues to provide based on variant and difficulty
     */
    fun getClueCount(variant: SudokuVariant): Int {
        val totalCells = variant.gridSize * variant.gridSize
        return when (this) {
            EASY -> (totalCells * 0.6).toInt()
            MEDIUM -> (totalCells * 0.4).toInt()
            HARD -> (totalCells * 0.25).toInt()
        }
    }
}