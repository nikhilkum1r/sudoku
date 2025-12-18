package com.sudokugame.native.domain.model

/**
 * Represents a move in the game for undo/redo functionality
 */
sealed class GameMove {
    data class SetValue(
        val row: Int,
        val col: Int,
        val newValue: Int,
        val oldValue: Int
    ) : GameMove()
    
    data class SetNotes(
        val row: Int,
        val col: Int,
        val newNotes: Set<Int>,
        val oldNotes: Set<Int>
    ) : GameMove()
    
    data class ClearCell(
        val row: Int,
        val col: Int,
        val oldValue: Int,
        val oldNotes: Set<Int>
    ) : GameMove()
}