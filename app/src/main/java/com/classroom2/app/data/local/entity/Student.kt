package com.classroom2.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val indexNumber: String,
    val email: String = "",
    val totalPoints: Int = 0,
    val attendanceCount: Int = 0,
    val quizzesTaken: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
