package com.classroom2.app.data.repository

import com.classroom2.app.data.local.dao.AttendanceDao
import com.classroom2.app.data.local.entity.AttendanceRecord
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val attendanceDao: AttendanceDao) {

    val allRecords: Flow<List<AttendanceRecord>> = attendanceDao.getAllRecords()

    suspend fun insert(record: AttendanceRecord): Long = attendanceDao.insert(record)

    fun getRecordsBySession(code: String): Flow<List<AttendanceRecord>> =
        attendanceDao.getRecordsBySession(code)

    fun getRecordsByStudent(studentId: Long): Flow<List<AttendanceRecord>> =
        attendanceDao.getRecordsByStudent(studentId)

    fun getAttendanceCountForSession(code: String): Flow<Int> =
        attendanceDao.getAttendanceCountForSession(code)

    suspend fun hasStudentAttended(studentId: Long, code: String): Boolean =
        attendanceDao.hasStudentAttended(studentId, code)

    fun getAllSessionCodes(): Flow<List<String>> = attendanceDao.getAllSessionCodes()
}
