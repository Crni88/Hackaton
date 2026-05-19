package com.classroom2.app.ui.screens.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classroom2.app.Classroom2App
import com.classroom2.app.data.local.entity.Student
import com.classroom2.app.data.repository.StudentRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LeaderboardUiState(
    val students: List<Student> = emptyList(),
    val totalStudents: Int = 0
)

class LeaderboardViewModel : ViewModel() {

    private val db = Classroom2App.instance.database
    private val studentRepo = StudentRepository(db.studentDao())

    private val _uiState = MutableStateFlow(LeaderboardUiState())
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            studentRepo.leaderboard.collect { students ->
                _uiState.update {
                    it.copy(
                        students = students,
                        totalStudents = students.size
                    )
                }
            }
        }
    }
}
