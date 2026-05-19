package com.classroom2.app.ui.screens.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classroom2.app.Classroom2App
import com.classroom2.app.data.local.entity.Student
import com.classroom2.app.data.repository.StudentRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PickerUiState(
    val students: List<Student> = emptyList(),
    val selectedStudent: Student? = null,
    val isSpinning: Boolean = false,
    val spinCandidates: List<Student> = emptyList(), // shown during animation
    val currentSpinIndex: Int = 0
)

class PickerViewModel : ViewModel() {

    private val db = Classroom2App.instance.database
    private val studentRepo = StudentRepository(db.studentDao())

    private val _uiState = MutableStateFlow(PickerUiState())
    val uiState: StateFlow<PickerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            studentRepo.allStudents.collect { students ->
                _uiState.update { it.copy(students = students) }
            }
        }
    }

    /**
     * Spin animation then pick a random student.
     * Shows rapid cycling through names before landing on the chosen one.
     */
    fun pickRandom() {
        val students = _uiState.value.students
        if (students.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSpinning = true, selectedStudent = null) }

            // Simulate spinning through names with decreasing speed
            val totalSteps = 20
            for (i in 0 until totalSteps) {
                val randomIndex = (0 until students.size).random()
                _uiState.update {
                    it.copy(currentSpinIndex = randomIndex)
                }
                // Speed decreases as we approach the end
                val delayMs = 50L + (i * 30L)
                delay(delayMs)
            }

            // Final pick
            val chosen = studentRepo.getRandomStudent()
            _uiState.update {
                it.copy(
                    selectedStudent = chosen,
                    isSpinning = false
                )
            }
        }
    }

    fun reset() {
        _uiState.update { it.copy(selectedStudent = null) }
    }

    /**
     * Seed demo students for testing.
     */
    fun seedDemoStudents() {
        viewModelScope.launch {
            val demoStudents = listOf(
                Student(name = "Ana Petrović", indexNumber = "2021/001"),
                Student(name = "Marko Jovanović", indexNumber = "2021/002"),
                Student(name = "Jelena Nikolić", indexNumber = "2021/003"),
                Student(name = "Stefan Đorđević", indexNumber = "2021/004"),
                Student(name = "Milica Stojanović", indexNumber = "2021/005"),
                Student(name = "Nikola Ilić", indexNumber = "2021/006"),
                Student(name = "Ivana Marković", indexNumber = "2021/007"),
                Student(name = "Luka Popović", indexNumber = "2021/008"),
                Student(name = "Maja Stanković", indexNumber = "2021/009"),
                Student(name = "Filip Pavlović", indexNumber = "2021/010"),
            )
            studentRepo.insertAll(demoStudents)
        }
    }
}
