package com.classroom2.app.data.local.dao

import androidx.room.*
import com.classroom2.app.data.local.entity.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: Student): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<Student>)

    @Update
    suspend fun update(student: Student)

    @Delete
    suspend fun delete(student: Student)

    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Long): Student?

    @Query("SELECT * FROM students WHERE indexNumber = :indexNumber")
    suspend fun getStudentByIndex(indexNumber: String): Student?

    @Query("SELECT * FROM students ORDER BY totalPoints DESC")
    fun getLeaderboard(): Flow<List<Student>>

    @Query("SELECT COUNT(*) FROM students")
    fun getStudentCount(): Flow<Int>

    @Query("UPDATE students SET totalPoints = totalPoints + :points WHERE id = :studentId")
    suspend fun addPoints(studentId: Long, points: Int)

    @Query("UPDATE students SET attendanceCount = attendanceCount + 1 WHERE id = :studentId")
    suspend fun incrementAttendance(studentId: Long)

    @Query("UPDATE students SET quizzesTaken = quizzesTaken + 1 WHERE id = :studentId")
    suspend fun incrementQuizCount(studentId: Long)

    @Query("SELECT * FROM students ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomStudent(): Student?

    @Query("SELECT * FROM students ORDER BY RANDOM() LIMIT :count")
    suspend fun getRandomStudents(count: Int): List<Student>
}
