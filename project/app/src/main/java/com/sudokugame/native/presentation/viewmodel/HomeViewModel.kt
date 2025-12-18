package com.sudokugame.native.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sudokugame.native.domain.model.GameHistory
import com.sudokugame.native.domain.repository.SudokuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: SudokuRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    val gameHistory = repository.getGameHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    data class HomeUiState(
        val hasCurrentGame: Boolean = false,
        val isLoading: Boolean = false
    )
    
    init {
        checkForCurrentGame()
    }
    
    private fun checkForCurrentGame() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val currentGame = repository.getCurrentGame()
            _uiState.value = _uiState.value.copy(
                hasCurrentGame = currentGame != null && !currentGame.isCompleted,
                isLoading = false
            )
        }
    }
}