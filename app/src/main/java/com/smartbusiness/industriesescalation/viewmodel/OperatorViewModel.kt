package com.smartbusiness.industriesescalation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import com.smartbusiness.industriesescalation.data.entity.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class OperatorViewModel(
    private val db: AppDatabase,
    private val userId: String,
    private val designation: String
) : ViewModel() {

    // CORRECTED LINE: passing the specific designation string
    val shiftEngineers: Flow<List<User>> = db.userDao().getUsersByDesignationFlow("Shift Engineer")

    init {
        viewModelScope.launch {
            shiftEngineers.collect { list ->
                Log.d("ShiftEngineers", "Fetched ${list.size} engineers: ${list.map { it.fullName }}")
            }
        }
    }

    fun submitBreakdownReport(
        machineName: String,
        lineNumber: String,
        issueDescription: String,
        photoUri: String?,
        priority: String,
        reportingTo: String,
        reportingToId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (machineName.isBlank() || lineNumber.isBlank()) {
            onError("Machine Name and Line Number are required")
            return
        }

        viewModelScope.launch {
            try {
                val report = BreakdownReport(
                    userId = userId,
                    userDesignation = designation,
                    machineName = machineName,
                    lineNumber = lineNumber,
                    issueDescription = issueDescription,
                    photoUri = photoUri,
                    priority = priority,
                    reportingTo = reportingTo,
                    reportingToId = reportingToId
                )

                db.breakdownReportDao().insertReport(report)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onError("Database Error: ${e.localizedMessage}")
            }
        }
    }
}

/*
package com.smartbusiness.signetindustriesltd.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.signetindustriesltd.data.AppDatabase
import com.smartbusiness.signetindustriesltd.data.entity.BreakdownReport
import com.smartbusiness.signetindustriesltd.data.entity.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OperatorViewModel(
    private val db: AppDatabase,
    private val userId: String,
    private val designation: String
) : ViewModel() {

    // 1. Fetch Shift Engineers from DB as a StateFlow
    val shiftEngineers: StateFlow<List<User>> = db.userDao()
        .getUsersByDesignationFlow("Shift Engineer")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun submitBreakdownReport(
        machineName: String,
        lineNumber: String,
        issueDescription: String,
        photoUri: String?,
        priority: String,
        reportingTo: String, // <--- Add this parameter
        reportingToId: String, // <--- Add this parameter
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Validate inputs
        if (machineName.isBlank() || lineNumber.isBlank()) {
            onError("Machine Name and Line Number are required")
            return
        }

        viewModelScope.launch {
            try {
                val report = BreakdownReport(
                    userId = userId,
                    userDesignation = designation,
                    machineName = machineName,
                    lineNumber = lineNumber,
                    issueDescription = issueDescription,
                    photoUri = photoUri,
                    priority = priority,
                    reportingTo = reportingTo,
                    reportingToId = reportingToId// <--- Use the passed parameter
                )

                // THE SAVE OPERATION
                db.breakdownReportDao().insertReport(report)

                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace() // Check Logcat if this fails
                onError("Database Error: ${e.localizedMessage}")
            }
        }
    }
}
*/
