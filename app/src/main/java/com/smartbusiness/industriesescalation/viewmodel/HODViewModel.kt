package com.smartbusiness.industriesescalation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import com.smartbusiness.industriesescalation.data.entity.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HODViewModel(
    private val db: AppDatabase,
    private val hodId: String
) : ViewModel() {

    private val _reports = MutableStateFlow<List<BreakdownReport>>(emptyList())
    val reports: StateFlow<List<BreakdownReport>> = _reports

    init {
        fetchEscalatedReports()
    }

    /*private fun fetchEscalatedReports() {
        viewModelScope.launch {
            // Listen to real-time updates from Room
            db.breakdownReportDao().getAllReport().collect { allReports ->
                println("HODAllReports:: "+allReports)
                _reports.value = allReports
            }
        }
    }*/

    private fun fetchEscalatedReports() {
        viewModelScope.launch {
           val user =  db.userDao().getUserById(hodId)
            println("HODStatus user:: ${user?.fullName}")

            // Listen to real-time updates from Room
            db.breakdownReportDao().getAllReport().collect { allReports ->
                println("HODStatus Raw Count:: ${allReports.size}")

                val filtered = allReports.filter { report ->
                    // 1. STATUS CHECK:
                    val validStatus = report.status == "Escalated" ||
                            report.status == "Critical Failure" ||
                            report.status == "Parts Required" ||
                            report.status == "Pending" ||
                            report.status == "Critical Overdue" ||
                            report.status == "Incomplete"
                    println("HODStatus validStatus:: ${validStatus}")
                    println("HODStatus reportingTo:: ${report.reportingTo}")

                    // 2. ASSIGNMENT CHECK (The likely fix):
                    // If the status is explicitly "Escalated", it implies it's FOR the HOD level.
                    // We check if:
                    // a) explicitly assigned to "HOD" role string
                    // b) explicitly assigned to this user's ID
                    // c) OR simply has the status "Escalated" (which targets the HOD group generally)
                    val isAssignedToHod = report.reportingTo == user?.fullName ||
                            report.reportingToId == hodId ||
                            report.status == "Escalated"
                    println("HODStatus isAssignedToHod:: ${isAssignedToHod}")

                    // 3. REMOVAL CHECK:
                    // Must NOT be assigned to Plant Head
                    val isNotEscalatedAway = report.reportingTo != "Plant Head" &&
                            report.status != "Escalated to Management"
                    println("HODStatus isNotEscalatedAway:: ${isNotEscalatedAway}")

                    // 4. RESOLVED CHECK:
                    val isNotResolved = report.status != "Resolved by HOD" &&
                            report.status != "Resolved" &&
                            report.status != "Closed by Management"
                    println("HODStatus isNotResolved:: ${isNotResolved}")

                    val result = validStatus && isAssignedToHod && isNotEscalatedAway && isNotResolved
                    println("HODStatus result:: ${result}")

                    // Debug print to see which items fail which check
                    if (!result) {
                        println("Filtered Out ID: ${report.id} | Status: ${report.status} | To: ${report.reportingTo}")
                    }

                    result
                }.sortedByDescending { it.timestamp }

                _reports.value = filtered
            }
        }
    }



    fun resolveReport(report: BreakdownReport) {
        viewModelScope.launch {
            val updatedReport = report.copy(
                status = "Resolved by HOD",
                isEscalated = false
            )
            db.breakdownReportDao().update(updatedReport)
        }
    }

    fun markReportOverdue(report: BreakdownReport) {
        viewModelScope.launch {
            // Only update if not already marked to avoid infinite loops
            if (report.status != "Critical Overdue") {
                val updatedReport = report.copy(status = "Critical Overdue")
                db.breakdownReportDao().update(updatedReport)
            }
        }
    }




    // 1. State for Management List
    private val _managementList = MutableStateFlow<List<User>>(emptyList())
    val managementList: StateFlow<List<User>> = _managementList

    init {
        fetchEscalatedReports()
        fetchManagementUsers() // Initialize list
    }

    // 2. Fetch logic (Modify query as per your Database/DAO logic)
   /* private fun fetchManagementUsers() {
        viewModelScope.launch {
            // Assuming you have a method to fetch specific designations or all users
            // Example: Fetch "Plant Head" or "Operation Head"
            db.userDao().getUsersByDesignationFlow("Plant Head").collect { users ->
                _managementList.value = users
            }
            // Note: You might need to combine flows if fetching multiple designations
        }
    }*/
    private fun fetchManagementUsers() {
        viewModelScope.launch {
            db.userDao().getUsersByDesignationFlow("Plant Head").collect { users ->
                _managementList.value = users
            }
        }
    }



    fun escalateToManagement(report: BreakdownReport, managerUser: User, note: String) {
        viewModelScope.launch {
            val updatedReport = report.copy(
                status = "Escalated to Management", // Update Status
                reportingTo = "Plant Head",         // THIS IS KEY: Changes assignment away from HOD
                reportingToId = managerUser.userId, // Assigns to the specific Plant Head
                issueDescription = "${report.issueDescription}\n[HOD Note]: $note",
                isEscalated = true,
                escalatedTimestamp = System.currentTimeMillis() // Reset timer for next level
            )

            db.breakdownReportDao().updateReport(updatedReport)

            fetchEscalatedReports()
        }
    }




}
