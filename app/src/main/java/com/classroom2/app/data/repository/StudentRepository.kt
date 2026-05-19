package com.classroom2.app.data.repository

import com.classroom2.app.data.local.dao.StudentDao
import com.classroom2.app.data.local.entity.Student
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {

    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()
    val leaderboard: Flow<List<Student>> = studentDao.getLeaderboard()
    val studentCount: Flow<Int> = studentDao.getStudentCount()

    suspend fun insert(student: Student): Long = studentDao.insert(student)

    suspend fun insertAll(students: List<Student>) = studentDao.insertAll(students)

    suspend fun update(student: Student) = studentDao.update(student)

    suspend fun delete(student: Student) = studentDao.delete(student)

    suspend fun getById(id: Long): Student? = studentDao.getStudentById(id)

    suspend fun getByIndex(indexNumber: String): Student? = studentDao.getStudentByIndex(indexNumber)

    suspend fun addPoints(studentId: Long, points: Int) = studentDao.addPoints(studentId, points)

    suspend fun incrementAttendance(studentId: Long) = studentDao.incrementAttendance(studentId)

    suspend fun incrementQuizCount(studentId: Long) = studentDao.incrementQuizCount(studentId)

    suspend fun getRandomStudent(): Student? = studentDao.getRandomStudent()

    suspend fun getRandomStudents(count: Int): List<Student> = studentDao.getRandomStudents(count)
}
