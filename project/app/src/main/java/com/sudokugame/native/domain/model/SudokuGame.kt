package com.sudokugame.native.domain.model

/**
 * Complete Sudoku game state
 */
data class SudokuGame(
    val id: Long = 0,
    val variant: SudokuVariant,
    val difficulty: Difficulty,
    val grid: List<List<SudokuCell>>,
    val selectedCell: Pair<Int, Int>? = null,
    val isNotesMode: Boolean = false,
    val elapsedTime: Long = 0,
    val hintsUsed: Int = 0,
    val maxHints: Int = 3,
    val isCompleted: Boolean = false,
    val mistakes: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val canUseHint: Boolean get() = hintsUsed < maxHints && !isCompleted
    val hasSelectedCell: Boolean get() = selectedCell != null
    
    /**
     * Get cell at specific position
     */
    fun getCell(row: Int, col: Int): SudokuCell? {
        return if (row in 0 until variant.gridSize && col in 0 until variant.gridSize) {
            grid[row][col]
        } else null
    }
    
    /**
     * Check if the puzzle is solved correctly
     */
    fun isSolved(): Boolean {
        // Check if all cells are filled
        if (grid.any { row -> row.any { cell -> cell.isEmpty } }) {
            return false
        }
        
        // Check rows, columns, and boxes for duplicates
        return isValidSolution()
    }
    
    /**
     * Validate current grid state
     */
    fun isValidSolution(): Boolean {
        val size = variant.gridSize
        val boxSize = variant.boxSize
        
        // Check rows
        for (row in 0 until size) {
            val values = grid[row].map { it.value }.filter { it != 0 }
            if (values.size != values.toSet().size) return false
        }
        
        // Check columns
        for (col in 0 until size) {
            val values = (0 until size).map { grid[it][col].value }.filter { it != 0 }
            if (values.size != values.toSet().size) return false
        }
        
        // Check boxes
        for (boxRow in 0 until boxSize) {
            for (boxCol in 0 until boxSize) {
                val values = mutableListOf<Int>()
                for (row in boxRow * boxSize until (boxRow + 1) * boxSize) {
                    for (col in boxCol * boxSize until (boxCol + 1) * boxSize) {
                        val value = grid[row][col].value
                        if (value != 0) values.add(value)
                    }
                }
                if (values.size != values.toSet().size) return false
            }
        }
        
        return true
    }
}