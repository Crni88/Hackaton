package com.classroom2.app.data.local.dao

import androidx.room.*
import com.classroom2.app.data.local.entity.Quiz
import com.classroom2.app.data.local.entity.QuizAnswer
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: Quiz): Long

    @Update
    suspend fun updateQuiz(quiz: Quiz)

    @Delete
    suspend fun deleteQuiz(quiz: Quiz)

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun getAllQuizzes(): Flow<List<Quiz>>

    @Query("SELECT * FROM quizzes WHERE id = :id")
    suspend fun getQuizById(id: Long): Quiz?

    @Query("SELECT * FROM quizzes WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveQuiz(): Quiz?

    @Query("SELECT * FROM quizzes WHERE isActive = 1 LIMIT 1")
    fun getActiveQuizFlow(): Flow<Quiz?>

    @Query("UPDATE quizzes SET isActive = 0")
    suspend fun deactivateAllQuizzes()

    @Query("UPDATE quizzes SET isActive = 1 WHERE id = :quizId")
    suspend fun activateQuiz(quizId: Long)

    // Quiz Answers
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswer(answer: QuizAnswer): Long

    @Query("SELECT * FROM quiz_answers WHERE quizId = :quizId ORDER BY answeredAt ASC")
    fun getAnswersForQuiz(quizId: Long): Flow<List<QuizAnswer>>

    @Query("SELECT COUNT(*) FROM quiz_answers WHERE quizId = :quizId AND isCorrect = 1")
    fun getCorrectAnswerCount(quizId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_answers WHERE quizId = :quizId")
    fun getTotalAnswerCount(quizId: Long): Flow<Int>

    @Query("SELECT AVG(CASE WHEN isCorrect THEN 100.0 ELSE 0.0 END) FROM quiz_answers WHERE quizId = :quizId")
    suspend fun getQuizAccuracy(quizId: Long): Double?

    @Query("SELECT SUM(pointsEarned) FROM quiz_answers WHERE studentId = :studentId")
    suspend fun getTotalPointsForStudent(studentId: Long): Int?
}
