package com.smartbusiness.industriesescalation.viewmodel



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlantHeadViewModel(
    private val db: AppDatabase,
    private val plantHeadId: String,
    private val currentUserFullName: String
) : ViewModel() {

    private val _reports = MutableStateFlow<List<BreakdownReport>>(emptyList())
    val reports: StateFlow<List<BreakdownReport>> = _reports

    init {
        fetchAssignedReports()
    }

    private fun fetchAssignedReports() {
        viewModelScope.launch {
            // Collect all reports in real-time
            db.breakdownReportDao().getAllReport().collect { allReports ->
                println("allReports:: "+allReports)
                // Filter logic:
                // 1. Status is "Escalated to Management" OR "Critical Failure"
                // 2. AND specifically assigned to this user (via reportingTo) OR generally escalated to Plant Head role
                val filtered = allReports.filter { report ->
                    (report.status == "Escalated to Management" || report.status == "Critical Failure") &&
                            (report.reportingTo == currentUserFullName || report.reportingTo == "Plant Head")
                }.sortedByDescending { it.timestamp }

                _reports.value = allReports
            }
        }
    }

    fun closeTask(report: BreakdownReport, note: String) {
        viewModelScope.launch {
            val updatedReport = report.copy(
                status = "Closed by Management",
                isEscalated = false,
                issueDescription = "${report.issueDescription}\n\n[Closed by Plant Head]: $note"
            )
            db.breakdownReportDao().update(updatedReport)

            deleteTask(report,note)
        }
    }

    fun deleteTask(report: BreakdownReport, note: String) {
        viewModelScope.launch {
            // DELETE the report from the database
            db.breakdownReportDao().deleteReport(report)
        }
    }


    fun provideInstructions(report: BreakdownReport, instructions: String) {
        viewModelScope.launch {
            // Update the description with instructions but keep status active so HOD/Engineer sees it
            // Optionally, you could change status back to "In Progress" if you want them to work on it
            val updatedReport = report.copy(
                issueDescription = "${report.issueDescription}\n\n[Plant Head Instruction]: $instructions"
            )
            db.breakdownReportDao().update(updatedReport)
        }
    }
}
