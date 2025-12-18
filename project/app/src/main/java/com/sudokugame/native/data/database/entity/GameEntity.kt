package com.sudokugame.native.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sudokugame.native.domain.model.SudokuVariant
import com.sudokugame.native.domain.model.Difficulty

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val variant: SudokuVariant,
    val difficulty: Difficulty,
    val gridValues: List<List<Int>>,
    val originalValues: List<List<Int>>,
    val notesData: List<List<Set<Int>>>,
    val selectedRow: Int? = null,
    val selectedCol: Int? = null,
    val isNotesMode: Boolean = false,
    val elapsedTime: Long = 0,
    val hintsUsed: Int = 0,
    val maxHints: Int = 3,
    val isCompleted: Boolean = false,
    val mistakes: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)