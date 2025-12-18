package com.sudokugame.native.domain.repository

import com.sudokugame.native.domain.model.SudokuGame
import com.sudokugame.native.domain.model.GameHistory
import com.sudokugame.native.domain.model.SudokuVariant
import com.sudokugame.native.domain.model.Difficulty
import kotlinx.coroutines.flow.Flow

interface SudokuRepository {
    suspend fun saveGame(game: SudokuGame): Long
    suspend fun getGame(id: Long): SudokuGame?
    suspend fun getCurrentGame(): SudokuGame?
    suspend fun deleteGame(id: Long)
    
    suspend fun saveGameHistory(history: GameHistory): Long
    suspend fun getBestTime(variant: SudokuVariant, difficulty: Difficulty): Long?
    suspend fun getGameHistory(): Flow<List<GameHistory>>
    
    suspend fun generateNewGame(variant: SudokuVariant, difficulty: Difficulty): SudokuGame
}