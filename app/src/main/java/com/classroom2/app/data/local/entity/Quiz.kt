package com.classroom2.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val courseName: String = "",
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: Int, // 0=A, 1=B, 2=C, 3=D
    val timeLimitSeconds: Int = 30,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
