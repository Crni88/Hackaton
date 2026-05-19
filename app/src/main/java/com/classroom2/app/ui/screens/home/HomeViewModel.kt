package com.classroom2.app.ui.screens.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeUiState(
    val isProfessor: Boolean = true,
    val studentName: String = "Student",
    val professorName: String = "Professor",
    val totalStudents: Int = 32,
    val presentToday: Int = 28,
    val quizzesCreated: Int = 5,
    val averageScore: Int = 78
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun toggleRole() {
        _uiState.value = _uiState.value.copy(
            isProfessor = !_uiState.value.isProfessor
        )
    }
}
