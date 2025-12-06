package com.smartbusiness.industriesescalation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.ActionEntry
import com.smartbusiness.industriesescalation.data.entity.Report
import com.smartbusiness.industriesescalation.utils.TimerUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch



class ReportViewModel(private val db: AppDatabase, private val userId: String, private val designation: String) : ViewModel() {
    private val _timeoutFlow = MutableStateFlow(false)
    val timeoutFlow: StateFlow<Boolean> = _timeoutFlow

    private val timer = TimerUtils(onTimeout = ::onTimeout)

    // Starts the resolve process: sets timer in DB and begins countdown
    fun startResolve(reportId: String) {
        _timeoutFlow.value = false
        viewModelScope.launch {
            val report = db.reportDao().getReportById(reportId) ?: return@launch
            val updatedReport = when (report.currentLevel) {
                2 -> report.copy(timerStartAtLevel2 = System.currentTimeMillis())
                3 -> report.copy(timerStartAtLevel3 = System.currentTimeMillis())
                4 -> report.copy(timerStartAtLevel4 = System.currentTimeMillis())
                else -> report
            }
            db.reportDao().updateReport(updatedReport)
        }
        timer.startTimer()
    }

    // Resolves the report: marks as RESOLVED and adds action history
    fun resolveReport(reportId: String, notes: String) {
        timer.cancelTimer()
        viewModelScope.launch {
            val report = db.reportDao().getReportById(reportId) ?: return@launch
            val updatedReport = report.copy(
                status = "RESOLVED",
                actionHistory = report.actionHistory + ActionEntry(
                    userId,
                    designation,
                    "RESOLVED",
                    notes
                )
            )
            db.reportDao().updateReport(updatedReport)
        }
    }

    // Escalates the report: moves to next level or closes if HOD
    fun escalateReport(reportId: String, notes: String) {
        timer.cancelTimer()
        viewModelScope.launch {
            val report = db.reportDao().getReportById(reportId) ?: return@launch
            val nextLevel = report.currentLevel + 1
            val nextStatus = if (nextLevel <= 4) "PENDING_LEVEL_${nextLevel}" else "CLOSED"
            val updatedReport = report.copy(
                currentLevel = nextLevel,
                status = nextStatus,
                actionHistory = report.actionHistory + ActionEntry(userId, designation, "ESCALATED", notes)
            )
            db.reportDao().updateReport(updatedReport)
        }
    }

    // Calculates remaining time for the current level (for UI display)
    fun getRemainingTime(report: Report): Long {
        val startTime = when (report.currentLevel) {
            2 -> report.timerStartAtLevel2
            3 -> report.timerStartAtLevel3
            4 -> report.timerStartAtLevel4
            else -> null
        } ?: return 120000L // Default 2 minutes if not set
        val elapsed = System.currentTimeMillis() - startTime
        return maxOf(0L, 120000L - elapsed)
    }

    // Called when timer expires: emits timeout and auto-escalates
    private fun onTimeout() {
        _timeoutFlow.value = true
        // Note: UI should call escalateReport on timeout
    }

    // Cleanup on ViewModel destruction
    override fun onCleared() {
        super.onCleared()
        timer.cancelTimer()
    }
}
