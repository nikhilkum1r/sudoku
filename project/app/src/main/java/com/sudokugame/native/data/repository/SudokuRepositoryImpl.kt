package com.sudokugame.native.data.repository

import com.sudokugame.native.data.database.dao.GameDao
import com.sudokugame.native.data.database.dao.HistoryDao
import com.sudokugame.native.data.database.entity.GameEntity
import com.sudokugame.native.data.database.entity.HistoryEntity
import com.sudokugame.native.domain.model.*
import com.sudokugame.native.domain.repository.SudokuRepository
import com.sudokugame.native.domain.usecase.SudokuGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SudokuRepositoryImpl @Inject constructor(
    private val gameDao: GameDao,
    private val historyDao: HistoryDao,
    private val sudokuGenerator: SudokuGenerator
) : SudokuRepository {
    
    override suspend fun saveGame(game: SudokuGame): Long {
        val entity = game.toEntity()
        return gameDao.insertGame(entity)
    }
    
    override suspend fun getGame(id: Long): SudokuGame? {
        return gameDao.getGame(id)?.toDomain()
    }
    
    override suspend fun getCurrentGame(): SudokuGame? {
        return gameDao.getCurrentGame()?.toDomain()
    }
    
    override suspend fun deleteGame(id: Long) {
        gameDao.deleteGameById(id)
    }
    
    override suspend fun saveGameHistory(history: GameHistory): Long {
        val entity = HistoryEntity(
            variant = history.variant,
            difficulty = history.difficulty,
            completionTime = history.completionTime,
            mistakes = history.mistakes,
            hintsUsed = history.hintsUsed,
            completedAt = history.completedAt
        )
        return historyDao.insertHistory(entity)
    }
    
    override suspend fun getBestTime(variant: SudokuVariant, difficulty: Difficulty): Long? {
        return historyDao.getBestTime(variant, difficulty)
    }
    
    override suspend fun getGameHistory(): Flow<List<GameHistory>> {
        return historyDao.getAllHistory().map { entities ->
            entities.map { entity ->
                GameHistory(
                    id = entity.id,
                    variant = entity.variant,
                    difficulty = entity.difficulty,
                    completionTime = entity.completionTime,
                    mistakes = entity.mistakes,
                    hintsUsed = entity.hintsUsed,
                    completedAt = entity.completedAt
                )
            }
        }
    }
    
    override suspend fun generateNewGame(variant: SudokuVariant, difficulty: Difficulty): SudokuGame {
        return sudokuGenerator.generatePuzzle(variant, difficulty)
    }
    
    // Extension functions for conversion
    private fun SudokuGame.toEntity(): GameEntity {
        return GameEntity(
            id = if (id == 0L) 0 else id,
            variant = variant,
            difficulty = difficulty,
            gridValues = grid.map { row -> row.map { cell -> cell.value } },
            originalValues = grid.map { row -> row.map { cell -> if (cell.isOriginal) cell.value else 0 } },
            notesData = grid.map { row -> row.map { cell -> cell.notes } },
            selectedRow = selectedCell?.first,
            selectedCol = selectedCell?.second,
            isNotesMode = isNotesMode,
            elapsedTime = elapsedTime,
            hintsUsed = hintsUsed,
            maxHints = maxHints,
            isCompleted = isCompleted,
            mistakes = mistakes,
            createdAt = createdAt
        )
    }
    
    private fun GameEntity.toDomain(): SudokuGame {
        val cells = mutableListOf<List<SudokuCell>>()
        
        for (row in 0 until variant.gridSize) {
            val cellRow = mutableListOf<SudokuCell>()
            for (col in 0 until variant.gridSize) {
                val cell = SudokuCell(
                    row = row,
                    col = col,
                    value = gridValues[row][col],
                    isOriginal = originalValues[row][col] != 0,
                    notes = notesData[row][col],
                    isSelected = selectedRow == row && selectedCol == col
                )
                cellRow.add(cell)
            }
            cells.add(cellRow)
        }
        
        return SudokuGame(
            id = id,
            variant = variant,
            difficulty = difficulty,
            grid = cells,
            selectedCell = if (selectedRow != null && selectedCol != null) 
                Pair(selectedRow, selectedCol) else null,
            isNotesMode = isNotesMode,
            elapsedTime = elapsedTime,
            hintsUsed = hintsUsed,
            maxHints = maxHints,
            isCompleted = isCompleted,
            mistakes = mistakes,
            createdAt = createdAt
        )
    }
}