package com.sudokugame.native.domain.usecase

import com.sudokugame.native.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Core Sudoku puzzle generation and solving logic
 * Uses backtracking algorithm with constraint propagation
 */
@Singleton
class SudokuGenerator @Inject constructor() {
    
    /**
     * Generate a new Sudoku puzzle
     */
    fun generatePuzzle(variant: SudokuVariant, difficulty: Difficulty): SudokuGame {
        // Generate complete solved grid
        val solvedGrid = generateSolvedGrid(variant)
        
        // Remove cells to create puzzle
        val puzzleGrid = removeCells(solvedGrid, variant, difficulty)
        
        return SudokuGame(
            variant = variant,
            difficulty = difficulty,
            grid = puzzleGrid,
            maxHints = when (difficulty) {
                Difficulty.EASY -> 5
                Difficulty.MEDIUM -> 3
                Difficulty.HARD -> 1
            }
        )
    }
    
    /**
     * Generate a complete solved Sudoku grid using backtracking
     */
    private fun generateSolvedGrid(variant: SudokuVariant): Array<Array<Int>> {
        val grid = Array(variant.gridSize) { Array(variant.gridSize) { 0 } }
        
        // Fill diagonal boxes first (they don't interfere with each other)
        fillDiagonalBoxes(grid, variant)
        
        // Solve the rest using backtracking
        solveSudoku(grid, variant)
        
        return grid
    }
    
    /**
     * Fill diagonal 3x3 boxes (they are independent)
     */
    private fun fillDiagonalBoxes(grid: Array<Array<Int>>, variant: SudokuVariant) {
        val boxSize = variant.boxSize
        for (i in 0 until variant.gridSize step boxSize) {
            fillBox(grid, i, i, variant)
        }
    }
    
    /**
     * Fill a box with random valid numbers
     */
    private fun fillBox(grid: Array<Array<Int>>, row: Int, col: Int, variant: SudokuVariant) {
        val numbers = (1..variant.maxValue).shuffled()
        var numIndex = 0
        
        val boxSize = variant.boxSize
        for (i in 0 until boxSize) {
            for (j in 0 until boxSize) {
                grid[row + i][col + j] = numbers[numIndex++]
            }
        }
    }
    
    /**
     * Solve Sudoku using backtracking algorithm
     */
    fun solveSudoku(grid: Array<Array<Int>>, variant: SudokuVariant): Boolean {
        val emptyCell = findEmptyCell(grid, variant)
        if (emptyCell == null) {
            return true // Puzzle solved
        }
        
        val (row, col) = emptyCell
        val numbers = (1..variant.maxValue).shuffled() // Randomize for variety
        
        for (num in numbers) {
            if (isValidMove(grid, row, col, num, variant)) {
                grid[row][col] = num
                
                if (solveSudoku(grid, variant)) {
                    return true
                }
                
                // Backtrack
                grid[row][col] = 0
            }
        }
        
        return false
    }
    
    /**
     * Find the first empty cell in the grid
     */
    private fun findEmptyCell(grid: Array<Array<Int>>, variant: SudokuVariant): Pair<Int, Int>? {
        for (row in 0 until variant.gridSize) {
            for (col in 0 until variant.gridSize) {
                if (grid[row][col] == 0) {
                    return Pair(row, col)
                }
            }
        }
        return null
    }
    
    /**
     * Check if placing a number at given position is valid
     */
    fun isValidMove(
        grid: Array<Array<Int>>,
        row: Int,
        col: Int,
        num: Int,
        variant: SudokuVariant
    ): Boolean {
        // Check row
        for (c in 0 until variant.gridSize) {
            if (grid[row][c] == num) return false
        }
        
        // Check column
        for (r in 0 until variant.gridSize) {
            if (grid[r][col] == num) return false
        }
        
        // Check box
        val boxSize = variant.boxSize
        val boxRow = (row / boxSize) * boxSize
        val boxCol = (col / boxSize) * boxSize
        
        for (r in boxRow until boxRow + boxSize) {
            for (c in boxCol until boxCol + boxSize) {
                if (grid[r][c] == num) return false
            }
        }
        
        return true
    }
    
    /**
     * Remove cells from solved grid to create puzzle
     * Ensures exactly one solution remains
     */
    private fun removeCells(
        solvedGrid: Array<Array<Int>>,
        variant: SudokuVariant,
        difficulty: Difficulty
    ): List<List<SudokuCell>> {
        val grid = Array(variant.gridSize) { row ->
            Array(variant.gridSize) { col ->
                solvedGrid[row][col]
            }
        }
        
        val clueCount = difficulty.getClueCount(variant)
        val totalCells = variant.gridSize * variant.gridSize
        val cellsToRemove = totalCells - clueCount
        
        val allPositions = mutableListOf<Pair<Int, Int>>()
        for (row in 0 until variant.gridSize) {
            for (col in 0 until variant.gridSize) {
                allPositions.add(Pair(row, col))
            }
        }
        allPositions.shuffle()
        
        var removed = 0
        for ((row, col) in allPositions) {
            if (removed >= cellsToRemove) break
            
            val originalValue = grid[row][col]
            grid[row][col] = 0
            
            // Check if puzzle still has unique solution
            if (hasUniqueSolution(grid, variant)) {
                removed++
            } else {
                // Restore the cell if removing it makes puzzle ambiguous
                grid[row][col] = originalValue
            }
        }
        
        // Convert to SudokuCell format
        return grid.mapIndexed { row, rowArray ->
            rowArray.mapIndexed { col, value ->
                SudokuCell(
                    row = row,
                    col = col,
                    value = value,
                    isOriginal = value != 0
                )
            }
        }
    }
    
    /**
     * Check if puzzle has exactly one solution
     */
    private fun hasUniqueSolution(grid: Array<Array<Int>>, variant: SudokuVariant): Boolean {
        val solutions = countSolutions(grid.map { it.clone() }.toTypedArray(), variant, 2)
        return solutions == 1
    }
    
    /**
     * Count number of solutions (up to maxCount for efficiency)
     */
    private fun countSolutions(
        grid: Array<Array<Int>>,
        variant: SudokuVariant,
        maxCount: Int
    ): Int {
        val emptyCell = findEmptyCell(grid, variant)
        if (emptyCell == null) {
            return 1 // Found a solution
        }
        
        val (row, col) = emptyCell
        var solutionCount = 0
        
        for (num in 1..variant.maxValue) {
            if (isValidMove(grid, row, col, num, variant)) {
                grid[row][col] = num
                
                val count = countSolutions(grid, variant, maxCount - solutionCount)
                solutionCount += count
                
                if (solutionCount >= maxCount) {
                    grid[row][col] = 0
                    return solutionCount
                }
                
                grid[row][col] = 0
            }
        }
        
        return solutionCount
    }
    
    /**
     * Get hint for current game state
     */
    fun getHint(game: SudokuGame): Pair<Int, Int>? {
        val grid = Array(game.variant.gridSize) { row ->
            Array(game.variant.gridSize) { col ->
                game.grid[row][col].value
            }
        }
        
        // Find all empty cells
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (row in 0 until game.variant.gridSize) {
            for (col in 0 until game.variant.gridSize) {
                if (grid[row][col] == 0) {
                    emptyCells.add(Pair(row, col))
                }
            }
        }
        
        if (emptyCells.isEmpty()) return null
        
        // Find a cell with only one possible value (most helpful hint)
        for ((row, col) in emptyCells) {
            val possibleValues = mutableListOf<Int>()
            for (num in 1..game.variant.maxValue) {
                if (isValidMove(grid, row, col, num, game.variant)) {
                    possibleValues.add(num)
                }
            }
            if (possibleValues.size == 1) {
                return Pair(row, col)
            }
        }
        
        // If no single-solution cell found, return a random empty cell
        return emptyCells.randomOrNull()
    }
}