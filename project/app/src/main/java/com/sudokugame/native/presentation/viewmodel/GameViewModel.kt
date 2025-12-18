package com.sudokugame.native.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sudokugame.native.domain.model.*
import com.sudokugame.native.domain.repository.SudokuRepository
import com.sudokugame.native.domain.usecase.SudokuGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repository: SudokuRepository,
    private val sudokuGenerator: SudokuGenerator
) : ViewModel() {
    
    private val _gameState = MutableStateFlow<SudokuGame?>(null)
    val gameState: StateFlow<SudokuGame?> = _gameState.asStateFlow()
    
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    
    private val moveHistory = mutableListOf<GameMove>()
    private val redoHistory = mutableListOf<GameMove>()
    
    private var timerJob: Job? = null
    
    data class GameUiState(
        val isLoading: Boolean = false,
        val error: String? = null,
        val showHint: Pair<Int, Int>? = null,
        val showCompletion: Boolean = false
    )
    
    fun startNewGame(variant: SudokuVariant, difficulty: Difficulty) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val game = repository.generateNewGame(variant, difficulty)
                _gameState.value = game
                repository.saveGame(game)
                startTimer()
                
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to generate game: ${e.message}"
                )
            }
        }
    }
    
    fun continueGame() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val game = repository.getCurrentGame()
                if (game != null && !game.isCompleted) {
                    _gameState.value = game
                    if (!game.isCompleted) startTimer()
                } else {
                    _uiState.value = _uiState.value.copy(error = "No saved game found")
                }
                
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load game: ${e.message}"
                )
            }
        }
    }
    
    fun selectCell(row: Int, col: Int) {
        val currentGame = _gameState.value ?: return
        
        val updatedGrid = currentGame.grid.mapIndexed { r, rowCells ->
            rowCells.mapIndexed { c, cell ->
                cell.copy(
                    isSelected = r == row && c == col,
                    isHighlighted = shouldHighlight(r, c, row, col, currentGame)
                )
            }
        }
        
        val updatedGame = currentGame.copy(
            grid = updatedGrid,
            selectedCell = Pair(row, col)
        )
        
        _gameState.value = updatedGame
        saveGame(updatedGame)
    }
    
    private fun shouldHighlight(r: Int, c: Int, selectedRow: Int, selectedCol: Int, game: SudokuGame): Boolean {
        if (r == selectedRow || c == selectedCol) return true
        
        // Highlight same box
        val boxSize = game.variant.boxSize
        val selectedBoxRow = selectedRow / boxSize
        val selectedBoxCol = selectedCol / boxSize
        val cellBoxRow = r / boxSize
        val cellBoxCol = c / boxSize
        
        if (selectedBoxRow == cellBoxRow && selectedBoxCol == cellBoxCol) return true
        
        // Highlight same value
        val selectedValue = game.grid[selectedRow][selectedCol].value
        if (selectedValue != 0 && game.grid[r][c].value == selectedValue) return true
        
        return false
    }
    
    fun inputNumber(number: Int) {
        val currentGame = _gameState.value ?: return
        val selectedCell = currentGame.selectedCell ?: return
        val (row, col) = selectedCell
        
        val currentCell = currentGame.grid[row][col]
        if (currentCell.isOriginal) return
        
        val updatedGrid = if (currentGame.isNotesMode) {
            updateCellNotes(currentGame.grid, row, col, number)
        } else {
            updateCellValue(currentGame.grid, row, col, number, currentGame)
        }
        
        val updatedGame = currentGame.copy(grid = updatedGrid)
        
        // Record move for undo
        if (!currentGame.isNotesMode) {
            val move = GameMove.SetValue(row, col, number, currentCell.value)
            addMove(move)
        }
        
        _gameState.value = updatedGame
        saveGame(updatedGame)
        
        // Check if puzzle is solved
        if (updatedGame.isSolved()) {
            onPuzzleSolved(updatedGame)
        }
    }
    
    private fun updateCellValue(
        grid: List<List<SudokuCell>>,
        row: Int,
        col: Int,
        value: Int,
        game: SudokuGame
    ): List<List<SudokuCell>> {
        val hasError = value != 0 && !isValidMove(grid, row, col, value, game.variant)
        
        return grid.mapIndexed { r, rowCells ->
            rowCells.mapIndexed { c, cell ->
                if (r == row && c == col) {
                    cell.copy(value = value, notes = emptySet(), hasError = hasError)
                } else {
                    cell
                }
            }
        }
    }
    
    private fun updateCellNotes(
        grid: List<List<SudokuCell>>,
        row: Int,
        col: Int,
        number: Int
    ): List<List<SudokuCell>> {
        return grid.mapIndexed { r, rowCells ->
            rowCells.mapIndexed { c, cell ->
                if (r == row && c == col) {
                    val newNotes = if (cell.notes.contains(number)) {
                        cell.notes - number
                    } else {
                        cell.notes + number
                    }
                    cell.copy(notes = newNotes)
                } else {
                    cell
                }
            }
        }
    }
    
    private fun isValidMove(
        grid: List<List<SudokuCell>>,
        row: Int,
        col: Int,
        value: Int,
        variant: SudokuVariant
    ): Boolean {
        val gridArray = Array(variant.gridSize) { r ->
            Array(variant.gridSize) { c ->
                if (r == row && c == col) value else grid[r][c].value
            }
        }
        
        return sudokuGenerator.isValidMove(gridArray, row, col, value, variant)
    }
    
    fun clearCell() {
        val currentGame = _gameState.value ?: return
        val selectedCell = currentGame.selectedCell ?: return
        val (row, col) = selectedCell
        
        val currentCell = currentGame.grid[row][col]
        if (currentCell.isOriginal) return
        
        val move = GameMove.ClearCell(row, col, currentCell.value, currentCell.notes)
        addMove(move)
        
        val updatedGrid = currentGame.grid.mapIndexed { r, rowCells ->
            rowCells.mapIndexed { c, cell ->
                if (r == row && c == col) {
                    cell.copy(value = 0, notes = emptySet(), hasError = false)
                } else {
                    cell
                }
            }
        }
        
        val updatedGame = currentGame.copy(grid = updatedGrid)
        _gameState.value = updatedGame
        saveGame(updatedGame)
    }
    
    fun toggleNotesMode() {
        val currentGame = _gameState.value ?: return
        val updatedGame = currentGame.copy(isNotesMode = !currentGame.isNotesMode)
        _gameState.value = updatedGame
        saveGame(updatedGame)
    }
    
    fun useHint() {
        val currentGame = _gameState.value ?: return
        if (!currentGame.canUseHint) return
        
        val hintPosition = sudokuGenerator.getHint(currentGame)
        if (hintPosition != null) {
            _uiState.value = _uiState.value.copy(showHint = hintPosition)
            
            // Auto-hide hint after 3 seconds
            viewModelScope.launch {
                delay(3000)
                _uiState.value = _uiState.value.copy(showHint = null)
            }
            
            val updatedGame = currentGame.copy(hintsUsed = currentGame.hintsUsed + 1)
            _gameState.value = updatedGame
            saveGame(updatedGame)
        }
    }
    
    fun undo() {
        if (moveHistory.isEmpty()) return
        
        val lastMove = moveHistory.removeLastOrNull() ?: return
        redoHistory.add(lastMove)
        
        val currentGame = _gameState.value ?: return
        val updatedGrid = when (lastMove) {
            is GameMove.SetValue -> {
                currentGame.grid.mapIndexed { r, rowCells ->
                    rowCells.mapIndexed { c, cell ->
                        if (r == lastMove.row && c == lastMove.col) {
                            cell.copy(value = lastMove.oldValue, hasError = false)
                        } else {
                            cell
                        }
                    }
                }
            }
            is GameMove.SetNotes -> {
                currentGame.grid.mapIndexed { r, rowCells ->
                    rowCells.mapIndexed { c, cell ->
                        if (r == lastMove.row && c == lastMove.col) {
                            cell.copy(notes = lastMove.oldNotes)
                        } else {
                            cell
                        }
                    }
                }
            }
            is GameMove.ClearCell -> {
                currentGame.grid.mapIndexed { r, rowCells ->
                    rowCells.mapIndexed { c, cell ->
                        if (r == lastMove.row && c == lastMove.col) {
                            cell.copy(value = lastMove.oldValue, notes = lastMove.oldNotes)
                        } else {
                            cell
                        }
                    }
                }
            }
        }
        
        val updatedGame = currentGame.copy(grid = updatedGrid)
        _gameState.value = updatedGame
        saveGame(updatedGame)
    }
    
    fun redo() {
        if (redoHistory.isEmpty()) return
        
        val redoMove = redoHistory.removeLastOrNull() ?: return
        moveHistory.add(redoMove)
        
        val currentGame = _gameState.value ?: return
        val updatedGrid = when (redoMove) {
            is GameMove.SetValue -> {
                currentGame.grid.mapIndexed { r, rowCells ->
                    rowCells.mapIndexed { c, cell ->
                        if (r == redoMove.row && c == redoMove.col) {
                            cell.copy(value = redoMove.newValue)
                        } else {
                            cell
                        }
                    }
                }
            }
            is GameMove.SetNotes -> {
                currentGame.grid.mapIndexed { r, rowCells ->
                    rowCells.mapIndexed { c, cell ->
                        if (r == redoMove.row && c == redoMove.col) {
                            cell.copy(notes = redoMove.newNotes)
                        } else {
                            cell
                        }
                    }
                }
            }
            is GameMove.ClearCell -> {
                currentGame.grid.mapIndexed { r, rowCells ->
                    rowCells.mapIndexed { c, cell ->
                        if (r == redoMove.row && c == redoMove.col) {
                            cell.copy(value = 0, notes = emptySet())
                        } else {
                            cell
                        }
                    }
                }
            }
        }
        
        val updatedGame = currentGame.copy(grid = updatedGrid)
        _gameState.value = updatedGame
        saveGame(updatedGame)
    }
    
    private fun addMove(move: GameMove) {
        moveHistory.add(move)
        redoHistory.clear()
        
        // Limit history size
        if (moveHistory.size > 50) {
            moveHistory.removeAt(0)
        }
    }
    
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentGame = _gameState.value
                if (currentGame != null && !currentGame.isCompleted) {
                    val updatedGame = currentGame.copy(elapsedTime = currentGame.elapsedTime + 1000)
                    _gameState.value = updatedGame
                }
            }
        }
    }
    
    private fun stopTimer() {
        timerJob?.cancel()
    }
    
    private fun onPuzzleSolved(game: SudokuGame) {
        stopTimer()
        
        viewModelScope.launch {
            val completedGame = game.copy(isCompleted = true)
            _gameState.value = completedGame
            repository.saveGame(completedGame)
            
            // Save to history
            val history = GameHistory(
                variant = game.variant,
                difficulty = game.difficulty,
                completionTime = game.elapsedTime,
                mistakes = game.mistakes,
                hintsUsed = game.hintsUsed
            )
            repository.saveGameHistory(history)
            
            _uiState.value = _uiState.value.copy(showCompletion = true)
        }
    }
    
    private fun saveGame(game: SudokuGame) {
        viewModelScope.launch {
            repository.saveGame(game)
        }
    }
    
    fun pauseGame() {
        stopTimer()
    }
    
    fun resumeGame() {
        val currentGame = _gameState.value
        if (currentGame != null && !currentGame.isCompleted) {
            startTimer()
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}