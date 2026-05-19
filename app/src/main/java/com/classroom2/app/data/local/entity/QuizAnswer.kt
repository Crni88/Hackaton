package com.classroom2.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quiz_answers",
    foreignKeys = [
        ForeignKey(
            entity = Quiz::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("quizId"), Index("studentId")]
)
data class QuizAnswer(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val quizId: Long,
    val studentId: Long,
    val selectedOption: Int, // 0=A, 1=B, 2=C, 3=D
    val isCorrect: Boolean,
    val responseTimeMs: Long = 0,
    val pointsEarned: Int = 0,
    val answeredAt: Long = System.currentTimeMillis()
)
