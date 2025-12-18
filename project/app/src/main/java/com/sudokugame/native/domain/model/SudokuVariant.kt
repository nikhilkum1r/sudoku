package com.sudokugame.native.domain.model

/**
 * Represents different Sudoku variants with their grid properties
 */
enum class SudokuVariant(
    val displayName: String,
    val gridSize: Int,
    val boxSize: Int,
    val maxValue: Int
) {
    VARIANT_2X2("2×2 Sudoku", 4, 2, 4),
    VARIANT_3X3("3×3 Sudoku", 9, 3, 9),
    VARIANT_4X4("4×4 Sudoku", 16, 4, 16),
    VARIANT_5X5("5×5 Sudoku", 25, 5, 25);
    
    /**
     * Get symbol representation for a given number
     * For variants > 9, we use letters A-P for 10-25
     */
    fun getSymbol(number: Int): String {
        return when {
            number == 0 -> ""
            number <= 9 -> number.toString()
            else -> ('A' + (number - 10)).toString()
        }
    }
    
    /**
     * Get all possible symbols for this variant
     */
    fun getAllSymbols(): List<String> {
        return (1..maxValue).map { getSymbol(it) }
    }
    
    /**
     * Parse symbol back to number
     */
    fun parseSymbol(symbol: String): Int {
        return when {
            symbol.isEmpty() -> 0
            symbol.first().isDigit() -> symbol.toIntOrNull() ?: 0
            else -> symbol.first() - 'A' + 10
        }
    }
}