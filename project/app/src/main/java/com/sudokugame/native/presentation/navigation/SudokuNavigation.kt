package com.sudokugame.native.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sudokugame.native.presentation.screen.home.HomeScreen
import com.sudokugame.native.presentation.screen.game.GameScreen
import com.sudokugame.native.presentation.screen.completion.CompletionScreen

@Composable
fun SudokuNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNewGameClick = { variant, difficulty ->
                    navController.navigate("game/${variant.name}/${difficulty.name}")
                },
                onContinueGameClick = {
                    navController.navigate("game/continue")
                }
            )
        }
        
        composable("game/{variant}/{difficulty}") { backStackEntry ->
            val variantName = backStackEntry.arguments?.getString("variant")
            val difficultyName = backStackEntry.arguments?.getString("difficulty")
            
            GameScreen(
                variantName = variantName,
                difficultyName = difficultyName,
                onBackClick = {
                    navController.navigateUp()
                },
                onGameCompleted = { completionTime, mistakes, hintsUsed ->
                    navController.navigate("completion/$completionTime/$mistakes/$hintsUsed") {
                        popUpTo("home")
                    }
                }
            )
        }
        
        composable("game/continue") {
            GameScreen(
                variantName = null,
                difficultyName = null,
                onBackClick = {
                    navController.navigateUp()
                },
                onGameCompleted = { completionTime, mistakes, hintsUsed ->
                    navController.navigate("completion/$completionTime/$mistakes/$hintsUsed") {
                        popUpTo("home")
                    }
                }
            )
        }
        
        composable("completion/{time}/{mistakes}/{hints}") { backStackEntry ->
            val completionTime = backStackEntry.arguments?.getString("time")?.toLongOrNull() ?: 0L
            val mistakes = backStackEntry.arguments?.getString("mistakes")?.toIntOrNull() ?: 0
            val hintsUsed = backStackEntry.arguments?.getString("hints")?.toIntOrNull() ?: 0
            
            CompletionScreen(
                completionTime = completionTime,
                mistakes = mistakes,
                hintsUsed = hintsUsed,
                onNewGameClick = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}