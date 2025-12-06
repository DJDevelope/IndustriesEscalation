package com.smartbusiness.industriesescalation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import com.smartbusiness.industriesescalation.data.entity.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ShiftEngineerViewModel(
    private val db: AppDatabase,
    private val engineerId: String
) : ViewModel() {

    private val TAG = "ShiftEngineerVM"
    private val _reports = MutableStateFlow<List<BreakdownReport>>(emptyList())
    val reports: StateFlow<List<BreakdownReport>> = _reports.asStateFlow()
    private val escalationTimeout = 15 * 60 * 1000L

    init {
        Log.d(TAG, "ViewModel initialized with Engineer ID: '$engineerId'")
        fetchReports()
        startEscalationMonitor()
    }

    private fun fetchReports() {
        viewModelScope.launch {
            // 1. Validation Check
            if (engineerId.isBlank()) {
                Log.e(TAG, "Error: Engineer ID is empty. Cannot fetch reports.")
                return@launch
            }

            try {
                // 2. Look up the User
                val user = db.userDao().getUserById(engineerId)

                if (user != null) {
                    val nameToSearch = user.fullName.trim()
                    Log.d(TAG, "Found User: ${user.fullName}. Searching reports for: '$nameToSearch'")

                    // 3. Collect Reports
                    db.breakdownReportDao().getReportsForEngineer(engineerId)
                        .distinctUntilChanged()
                        .collect { list ->
                            Log.d(TAG, "Reports fetched: ${list.size}")
                            _reports.value = list
                        }
                } else {
                    Log.e(TAG, "Error: User not found in DB for ID: $engineerId")

                }
            } catch (e: Exception) {
                Log.e(TAG, "Crash while fetching reports", e)
            }
        }
    }

    // ... Rest of your code (updateStatus, startEscalationMonitor) remains the same
    fun updateStatus(report: BreakdownReport, newStatus: String) {
        viewModelScope.launch {
            val updatedReport = report.copy(
                status = newStatus,
                acknowledgedTime = if (newStatus == "Acknowledged" && report.acknowledgedTime == null) System.currentTimeMillis() else report.acknowledgedTime,
                completedTime = if (newStatus == "Completed") System.currentTimeMillis() else report.completedTime
            )
            db.breakdownReportDao().updateReport(updatedReport)
        }
    }

    private fun startEscalationMonitor() {
        viewModelScope.launch {
            while (isActive) {
                val currentTime = System.currentTimeMillis()
                val overdueReports = db.breakdownReportDao().getReportsForEscalation(currentTime, escalationTimeout)
                overdueReports.forEach { report ->
                    val escalatedReport = report.copy(
                        status = "Escalated",
                        reportingTo = "HOD",
                        isEscalated = true
                    )
                    db.breakdownReportDao().updateReport(escalatedReport)
                }
                delay(60 * 1000L)
            }
        }
    }






    // State for HOD list
    private val _hodList = MutableStateFlow<List<User>>(emptyList())
    val hodList: StateFlow<List<User>> = _hodList

    init {
        Log.d(TAG, "ViewModel initialized with Engineer ID: '$engineerId'")
        fetchReports()
        fetchHODs() // Add this here
        startEscalationMonitor()
    }

    private fun fetchHODs() {
        viewModelScope.launch {
            // Fetch all users where designation is exactly "HOD"
            db.userDao().getUsersByDesignationFlow("HOD").collect { users ->
                _hodList.value = users
            }
        }
    }


    fun escalateToHod(report: BreakdownReport, selectedHodName: String, newStatus: String, notes: String) {
        viewModelScope.launch {
            val updatedReport = report.copy(
                status = newStatus,
                isEscalated = true,
                reportingTo = selectedHodName, // Re-assign to HOD
                issueDescription = "${report.issueDescription}\n\n[Escalation Note]: $notes",
                escalatedTimestamp = System.currentTimeMillis()
            )
            db.breakdownReportDao().update(updatedReport)
        }
    }


}
