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
import java.util.*

class MachineCheckViewModel(private val db: AppDatabase, private val userId: String, private val designation: String) : ViewModel() {
    private val _timeoutFlow = MutableStateFlow(false)
    val timeoutFlow: StateFlow<Boolean> = _timeoutFlow

    private val timer = TimerUtils(onTimeout = ::onTimeout)

    fun startCheck(machineId: String) {
        _timeoutFlow.value = false
        timer.startTimer()
    }

    fun resolveIssue(machineId: String, notes: String) {
        timer.cancelTimer()
        val report = Report(
            UUID.randomUUID().toString(),
            machineId,
            userId,
            1,
            "RESOLVED",
            "Low",
            "Resolved Issue",
            notes,
            actionHistory = listOf(ActionEntry(userId, designation, "RESOLVED", notes))
        )
        viewModelScope.launch {
            db.reportDao().insertReport(report)
        }
    }

    fun createReport(machineId: String, title: String, description: String, severity: String, attachments: List<String>) {
        timer.cancelTimer()
        val report = Report(
            UUID.randomUUID().toString(),
            machineId,
            userId,
            1,
            "PENDING_LEVEL_2",
            severity,
            title,
            description,
            attachments,
            actionHistory = listOf(ActionEntry(userId, designation, "CREATED"))
        )
        viewModelScope.launch {
            db.reportDao().insertReport(report)
        }
    }

    private fun onTimeout() {
        _timeoutFlow.value = true
    }

    override fun onCleared() {
        super.onCleared()
        timer.cancelTimer()
    }
}
