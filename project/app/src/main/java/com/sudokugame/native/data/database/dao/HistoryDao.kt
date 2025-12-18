package com.sudokugame.native.data.database.dao

import androidx.room.*
import com.sudokugame.native.data.database.entity.HistoryEntity
import com.sudokugame.native.domain.model.SudokuVariant
import com.sudokugame.native.domain.model.Difficulty
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    
    @Insert
    suspend fun insertHistory(history: HistoryEntity): Long
    
    @Query("SELECT * FROM game_history ORDER BY completedAt DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>
    
    @Query("SELECT MIN(completionTime) FROM game_history WHERE variant = :variant AND difficulty = :difficulty")
    suspend fun getBestTime(variant: SudokuVariant, difficulty: Difficulty): Long?
    
    @Query("DELETE FROM game_history")
    suspend fun clearHistory()
}