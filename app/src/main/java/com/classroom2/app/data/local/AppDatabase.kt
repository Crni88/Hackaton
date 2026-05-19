package com.classroom2.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.classroom2.app.data.local.dao.AttendanceDao
import com.classroom2.app.data.local.dao.QuizDao
import com.classroom2.app.data.local.dao.StudentDao
import com.classroom2.app.data.local.entity.AttendanceRecord
import com.classroom2.app.data.local.entity.Quiz
import com.classroom2.app.data.local.entity.QuizAnswer
import com.classroom2.app.data.local.entity.Student

@Database(
    entities = [
        Student::class,
        AttendanceRecord::class,
        Quiz::class,
        QuizAnswer::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun quizDao(): QuizDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "classroom2_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
