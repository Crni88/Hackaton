package com.classroom2.app.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classroom2.app.Classroom2App
import com.classroom2.app.data.local.entity.Quiz
import com.classroom2.app.data.local.entity.QuizAnswer
import com.classroom2.app.data.repository.QuizRepository
import com.classroom2.app.data.repository.StudentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class QuizUiState(
    val quizzes: List<Quiz> = emptyList(),
    val activeQuiz: Quiz? = null,
    val selectedOption: Int = -1,
    val hasAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val timeRemaining: Int = 30,
    val isTimerRunning: Boolean = false,
    val totalAnswers: Int = 0,
    val correctAnswers: Int = 0,
    val showCreateDialog: Boolean = false,
    val pointsEarned: Int = 0
)

class QuizViewModel : ViewModel() {

    private val db = Classroom2App.instance.database
    private val quizRepo = QuizRepository(db.quizDao())
    private val studentRepo = StudentRepository(db.studentDao())

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Collect all quizzes
        viewModelScope.launch {
            quizRepo.allQuizzes.collect { quizzes ->
                _uiState.update { it.copy(quizzes = quizzes) }
            }
        }

        // Collect active quiz
        viewModelScope.launch {
            quizRepo.activeQuiz.collect { quiz ->
                _uiState.update { it.copy(activeQuiz = quiz) }
                if (quiz != null && !_uiState.value.isTimerRunning) {
                    startTimer(quiz.timeLimitSeconds)
                    observeQuizResults(quiz.id)
                }
            }
        }
    }

    /**
     * Professor: Create a new quiz question.
     */
    fun createQuiz(
        title: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: Int,
        timeLimitSeconds: Int = 30
    ) {
        viewModelScope.launch {
            val quiz = Quiz(
                title = title,
                question = question,
                optionA = optionA,
                optionB = optionB,
                optionC = optionC,
                optionD = optionD,
                correctOption = correctOption,
                timeLimitSeconds = timeLimitSeconds
            )
            val id = quizRepo.insertQuiz(quiz)
            quizRepo.activateQuiz(id)
        }
    }

    /**
     * Student: Submit an answer to the active quiz.
     */
    fun submitAnswer(studentId: Long, selectedOption: Int) {
        val quiz = _uiState.value.activeQuiz ?: return
        if (_uiState.value.hasAnswered) return

        val isCorrect = selectedOption == quiz.correctOption
        val timeBonus = _uiState.value.timeRemaining
        val basePoints = if (isCorrect) 100 else 0
        val totalPoints = basePoints + (if (isCorrect) timeBonus * 2 else 0)

        viewModelScope.launch {
            val answer = QuizAnswer(
                quizId = quiz.id,
                studentId = studentId,
                selectedOption = selectedOption,
                isCorrect = isCorrect,
                responseTimeMs = ((quiz.timeLimitSeconds - _uiState.value.timeRemaining) * 1000).toLong(),
                pointsEarned = totalPoints
            )
            quizRepo.submitAnswer(answer)

            // Award points to student
            if (totalPoints > 0) {
                studentRepo.addPoints(studentId, totalPoints)
            }
            studentRepo.incrementQuizCount(studentId)

            _uiState.update {
                it.copy(
                    selectedOption = selectedOption,
                    hasAnswered = true,
                    isCorrect = isCorrect,
                    pointsEarned = totalPoints
                )
            }
        }
    }

    /**
     * Professor: Stop the active quiz.
     */
    fun stopQuiz() {
        viewModelScope.launch {
            quizRepo.deactivateAll()
            timerJob?.cancel()
            _uiState.update {
                it.copy(
                    isTimerRunning = false,
                    hasAnswered = false,
                    selectedOption = -1
                )
            }
        }
    }

    fun toggleCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = !it.showCreateDialog) }
    }

    fun resetForNewQuiz() {
        _uiState.update {
            it.copy(
                hasAnswered = false,
                selectedOption = -1,
                isCorrect = false,
                pointsEarned = 0
            )
        }
    }

    private fun startTimer(seconds: Int) {
        timerJob?.cancel()
        _uiState.update { it.copy(timeRemaining = seconds, isTimerRunning = true) }
        timerJob = viewModelScope.launch {
            for (t in seconds downTo 0) {
                _uiState.update { it.copy(timeRemaining = t) }
                if (t > 0) delay(1000)
            }
            _uiState.update { it.copy(isTimerRunning = false) }
        }
    }

    private fun observeQuizResults(quizId: Long) {
        viewModelScope.launch {
            quizRepo.getTotalAnswerCount(quizId).collect { total ->
                _uiState.update { it.copy(totalAnswers = total) }
            }
        }
        viewModelScope.launch {
            quizRepo.getCorrectAnswerCount(quizId).collect { correct ->
                _uiState.update { it.copy(correctAnswers = correct) }
            }
        }
    }
}
