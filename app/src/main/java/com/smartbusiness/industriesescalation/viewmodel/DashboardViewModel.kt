
package com.smartbusiness.industriesescalation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.ReportWithDetails

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class DashboardViewModel(private val db: AppDatabase, private val userId: String, private val designation: String) : ViewModel() {
    private val _reports = MutableStateFlow<List<ReportWithDetails>>(emptyList())
    val reports: StateFlow<List<ReportWithDetails>> = _reports

    init {
        loadReports()
    }

    private fun loadReports() {
        val level = when (designation) {
            "Supervisor" -> 2
            "Manager" -> 3
            "HOD" -> 4
            else -> 1
        }
        val statuses = listOf("PENDING_LEVEL_$level")
        viewModelScope.launch {
            _reports.value = db.reportDao().getReportsWithDetailsByStatusAndLevel(statuses, level)
        }
    }
}
