package com.classroom2.app.ui.screens.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classroom2.app.Classroom2App
import com.classroom2.app.data.local.entity.AttendanceRecord
import com.classroom2.app.data.repository.AttendanceRepository
import com.classroom2.app.data.repository.StudentRepository
import com.classroom2.app.util.QrGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AttendanceUiState(
    val sessionCode: String = "",
    val courseName: String = "Lecture",
    val qrBitmapGenerated: Boolean = false,
    val attendanceCount: Int = 0,
    val scanResult: ScanResult = ScanResult.Idle,
    val isLoading: Boolean = false
)

sealed class ScanResult {
    object Idle : ScanResult()
    object Success : ScanResult()
    data class AlreadyMarked(val message: String) : ScanResult()
    data class Error(val message: String) : ScanResult()
}

class AttendanceViewModel : ViewModel() {

    private val db = Classroom2App.instance.database
    private val attendanceRepo = AttendanceRepository(db.attendanceDao())
    private val studentRepo = StudentRepository(db.studentDao())

    private val _uiState = MutableStateFlow(AttendanceUiState())
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    /**
     * Professor: Generate a new QR session code for attendance.
     */
    fun generateSession(courseName: String) {
        val code = QrGenerator.generateSessionCode(courseName)
        _uiState.update {
            it.copy(
                sessionCode = code,
                courseName = courseName,
                qrBitmapGenerated = true
            )
        }

        // Observe attendance count for this session
        viewModelScope.launch {
            attendanceRepo.getAttendanceCountForSession(code).collect { count ->
                _uiState.update { it.copy(attendanceCount = count) }
            }
        }
    }

    /**
     * Student: Process a scanned QR code to log attendance.
     */
    fun processScannedCode(scannedCode: String, studentId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val courseName = QrGenerator.parseSessionCode(scannedCode)
            if (courseName == null) {
                _uiState.update {
                    it.copy(
                        scanResult = ScanResult.Error("Invalid QR code"),
                        isLoading = false
                    )
                }
                return@launch
            }

            // Check for duplicate attendance
            val alreadyAttended = attendanceRepo.hasStudentAttended(studentId, scannedCode)
            if (alreadyAttended) {
                _uiState.update {
                    it.copy(
                        scanResult = ScanResult.AlreadyMarked("Already marked present!"),
                        isLoading = false
                    )
                }
                return@launch
            }

            // Record attendance
            val record = AttendanceRecord(
                studentId = studentId,
                sessionCode = scannedCode,
                courseName = courseName
            )
            attendanceRepo.insert(record)

            // Award points and increment attendance
            studentRepo.addPoints(studentId, 10) // 10 pts per attendance
            studentRepo.incrementAttendance(studentId)

            _uiState.update {
                it.copy(
                    scanResult = ScanResult.Success,
                    isLoading = false
                )
            }
        }
    }

    fun resetScanResult() {
        _uiState.update { it.copy(scanResult = ScanResult.Idle) }
    }
}
