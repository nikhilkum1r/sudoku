package com.sudokugame.native.domain.model

/**
 * Represents a single cell in the Sudoku grid
 */
data class SudokuCell(
    val row: Int,
    val col: Int,
    val value: Int = 0,
    val isOriginal: Boolean = false,
    val notes: Set<Int> = emptySet(),
    val isSelected: Boolean = false,
    val isHighlighted: Boolean = false,
    val hasError: Boolean = false
) {
    val isEmpty: Boolean get() = value == 0
    val isUserFilled: Boolean get() = !isEmpty && !isOriginal
}