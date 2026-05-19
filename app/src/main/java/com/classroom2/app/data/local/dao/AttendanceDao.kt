package com.classroom2.app.data.local.dao

import androidx.room.*
import com.classroom2.app.data.local.entity.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AttendanceRecord): Long

    @Query("SELECT * FROM attendance_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE sessionCode = :code ORDER BY timestamp DESC")
    fun getRecordsBySession(code: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId ORDER BY timestamp DESC")
    fun getRecordsByStudent(studentId: Long): Flow<List<AttendanceRecord>>

    @Query("SELECT COUNT(*) FROM attendance_records WHERE sessionCode = :code")
    fun getAttendanceCountForSession(code: String): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM attendance_records WHERE studentId = :studentId AND sessionCode = :code)")
    suspend fun hasStudentAttended(studentId: Long, code: String): Boolean

    @Query("SELECT DISTINCT sessionCode FROM attendance_records ORDER BY timestamp DESC")
    fun getAllSessionCodes(): Flow<List<String>>
}
