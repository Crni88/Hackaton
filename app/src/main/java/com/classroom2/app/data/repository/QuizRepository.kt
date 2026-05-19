package com.classroom2.app.data.repository

import com.classroom2.app.data.local.dao.QuizDao
import com.classroom2.app.data.local.entity.Quiz
import com.classroom2.app.data.local.entity.QuizAnswer
import kotlinx.coroutines.flow.Flow

class QuizRepository(private val quizDao: QuizDao) {

    val allQuizzes: Flow<List<Quiz>> = quizDao.getAllQuizzes()
    val activeQuiz: Flow<Quiz?> = quizDao.getActiveQuizFlow()

    suspend fun insertQuiz(quiz: Quiz): Long = quizDao.insertQuiz(quiz)

    suspend fun updateQuiz(quiz: Quiz) = quizDao.updateQuiz(quiz)

    suspend fun deleteQuiz(quiz: Quiz) = quizDao.deleteQuiz(quiz)

    suspend fun getQuizById(id: Long): Quiz? = quizDao.getQuizById(id)

    suspend fun getActiveQuiz(): Quiz? = quizDao.getActiveQuiz()

    suspend fun activateQuiz(quizId: Long) {
        quizDao.deactivateAllQuizzes()
        quizDao.activateQuiz(quizId)
    }

    suspend fun deactivateAll() = quizDao.deactivateAllQuizzes()

    suspend fun submitAnswer(answer: QuizAnswer): Long = quizDao.insertAnswer(answer)

    fun getAnswersForQuiz(quizId: Long): Flow<List<QuizAnswer>> =
        quizDao.getAnswersForQuiz(quizId)

    fun getCorrectAnswerCount(quizId: Long): Flow<Int> =
        quizDao.getCorrectAnswerCount(quizId)

    fun getTotalAnswerCount(quizId: Long): Flow<Int> =
        quizDao.getTotalAnswerCount(quizId)

    suspend fun getQuizAccuracy(quizId: Long): Double = quizDao.getQuizAccuracy(quizId) ?: 0.0

    suspend fun getTotalPointsForStudent(studentId: Long): Int =
        quizDao.getTotalPointsForStudent(studentId) ?: 0
}
