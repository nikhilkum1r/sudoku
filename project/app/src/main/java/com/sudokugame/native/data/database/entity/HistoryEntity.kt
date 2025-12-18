package com.sudokugame.native.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sudokugame.native.domain.model.SudokuVariant
import com.sudokugame.native.domain.model.Difficulty

@Entity(tableName = "game_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val variant: SudokuVariant,
    val difficulty: Difficulty,
    val completionTime: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val completedAt: Long = System.currentTimeMillis()
)