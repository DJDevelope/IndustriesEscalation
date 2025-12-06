package com.smartbusiness.industriesescalation.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.BreakdownReport
import com.smartbusiness.industriesescalation.data.entity.User
import com.smartbusiness.industriesescalation.viewmodel.HODViewModel
import com.smartbusiness.industriesescalation.viewmodel.HODViewModelFactory
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HODScreen(
    navController: NavController,
    db: AppDatabase,
    hodId: String,
    currentUserFullName: String,
    onLogout: () -> Unit
) {
    // Initialize ViewModel using the Factory
    val viewModel: HODViewModel = viewModel(
        factory = HODViewModelFactory(db, hodId)
    )

    // Observe state from ViewModel
    val reports by viewModel.reports.collectAsState()
    // Observe Management List (Plant Heads / Operation Heads)
    val managementList by viewModel.managementList.collectAsState()

    // State for Dialogs
    var showEscalateDialog by remember { mutableStateOf(false) }
    var reportToEscalate by remember { mutableStateOf<BreakdownReport?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HOD Dashboard: $currentUserFullName") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                actions = {
                    IconButton(onClick = { onLogout() }) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (reports.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No escalated breakdowns pending.", style = MaterialTheme.typography.headlineSmall)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(reports) { report ->
                        HODBreakdownCard(
                            report = report,
                            onResolve = {
                                viewModel.resolveReport(report)
                            },
                            onOverdue = {
                                viewModel.markReportOverdue(report)
                            },
                            onEscalateClick = {
                                // Trigger the dialog
                                reportToEscalate = report
                                showEscalateDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Render the Dialog if state is true
        /*if (showEscalateDialog && reportToEscalate != null) {
            EscalateToManagementDialog(
                managementList = managementList,
                onDismiss = {
                    showEscalateDialog = false
                    reportToEscalate = null
                },
                onConfirm = { selectedUser, note ->
                    // Call logic to update DB to Senior Management
                    viewModel.escalateToManagement(reportToEscalate!!, selectedUser, note)
                    showEscalateDialog = false
                    reportToEscalate = null
                }
            )
        }*/
        // Render the Dialog if state is true
        if (showEscalateDialog && reportToEscalate != null) {
            EscalateToManagementDialog(
                managementList = managementList,
                onDismiss = {
                    showEscalateDialog = false
                    reportToEscalate = null
                },
                // Update the lambda parameters
                onConfirm = { selectedUserName, priority, note ->

                    // FIX: Find the actual User object from the list based on the name string
                    val selectedUserObj = managementList.find { it.fullName == selectedUserName }
                    // Note: Ensure 'fullName' matches the property name in your User entity class

                    if (selectedUserObj != null) {
                        val fullNote = "[Priority: $priority] $note"

                        // Now pass the User object (selectedUserObj), not the String
                        viewModel.escalateToManagement(reportToEscalate!!, selectedUserObj, fullNote)

                        showEscalateDialog = false
                        reportToEscalate = null
                    } else {
                        // Optional: Handle the edge case where the user isn't found
                    }
                }
            )
        }


    }
}


@Composable
fun HODBreakdownCard(
    report: BreakdownReport,
    onResolve: () -> Unit,
    onOverdue: () -> Unit,
    onEscalateClick: () -> Unit
) {
    // HOD Visual Logic
    val cardBackgroundColor = when (report.status) {
        "Resolved by HOD" -> Color(0xFFE8F5E9) // Green
        "Critical Overdue" -> Color(0xFFFFCDD2) // Red
        else -> Color(0xFFFFF3E0) // Orange (Escalated/Pending for HOD)
    }

    // --- TIMER LOGIC (2 MINUTES) ---
    val timeoutDuration = 2 * 60 * 1000L

    // Use escalatedTimestamp (when it reached HOD). If null, fallback to creation time.
    val startTime = report.escalatedTimestamp ?: report.timestamp

    val initialTimePassed = System.currentTimeMillis() - startTime
    val initialTimeRemaining = (timeoutDuration - initialTimePassed).coerceAtLeast(0L)

    // Use remember(report.id) to reset if the item recycles
    var timeRemaining by remember(report.id) { mutableLongStateOf(initialTimeRemaining) }
    var isTimerRunning by remember { mutableStateOf(false) }

    // Timer runs if: Time is left AND Status is "Escalated" or "Pending"
    // (HOD usually sees "Escalated" status from Shift Engineer)
    val isTimerActiveCondition = timeRemaining > 0


    LaunchedEffect(report.id, report.status) {
        if (isTimerActiveCondition) {
            val timerEndTime = System.currentTimeMillis() + timeRemaining
            isTimerRunning = true

            while (System.currentTimeMillis() < timerEndTime) {
                timeRemaining = timerEndTime - System.currentTimeMillis()
                delay(1000L)
            }

            // Timer Finished
            timeRemaining = 0
            isTimerRunning = false
            onOverdue() // Trigger automatic status update to "Critical Overdue"
        } else if (initialTimeRemaining <= 0 && (report.status == "Escalated" || report.status == "Pending")) {
            // Loaded into view but already expired
            isTimerRunning = false
            onOverdue()
        }
    }
    // ---------------------------

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: ID and Machine
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "#${report.id} - ${report.machineName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val timeString = try {
//                    DateUtils.getRelativeTimeSpanString(report.timestamp).toString()
                    DateUtils.getRelativeTimeSpanString(report.escalatedTimestamp!!).toString()
                } catch (e: Exception) { "Unknown time" }

                Text(text = timeString, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Details
            Text("Line: ${report.lineNumber}")
            Text("Issue: ${report.issueDescription}")
            Text("Reporting To: ${report.reportingTo}")

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Priority: ", fontWeight = FontWeight.Bold)
                Text(
                    text = report.priority,
                    color = if (report.priority == "High") Color.Red else Color.Unspecified,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.padding(vertical = 8.dp))

            // Status & Timer Display
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isTimerRunning) {
                    val minutes = TimeUnit.MILLISECONDS.toMinutes(timeRemaining)
                    val seconds = TimeUnit.MILLISECONDS.toSeconds(timeRemaining) % 60

                    // Warning color (Red) if less than 30 seconds
                    val timerColor = if (timeRemaining < 30000) Color.Red else Color(0xFFEF6C00)

                    Icon(Icons.Default.Warning, "Timer", tint = timerColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format("Time to respond: %02d:%02d", minutes, seconds),
                        color = timerColor,
                        fontWeight = FontWeight.Bold
                    )
                } else if (report.status == "Critical Overdue" || (!isTimerRunning && isTimerActiveCondition == false && report.status != "Resolved by HOD")) {
                    Text("TIMEOUT (Escalate Now)", color = Color.Red, fontWeight = FontWeight.Black)
                } else {
                    Text("Status: ${report.status}", fontWeight = FontWeight.Bold)
                }
            }

            // Image Preview
            if (report.photoUri != null) {
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = report.photoUri,
                    contentDescription = "Breakdown Image",
                    modifier = Modifier
                        .height(120.dp)
                        .fillMaxWidth()
                        .background(Color.Transparent)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            if (report.status != "Resolved by HOD") {
                Column(modifier = Modifier.fillMaxWidth()) {

                    // 1. Resolve Button (Happy Path)
                    Button(
                        onClick = onResolve,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)), // Green
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Resolve Issue")
                    }

                    // 2. Escalate Button (Only shows if Overdue/Timeout)
                    val isOverdue = report.status == "Critical Overdue" || timeRemaining <= 0

                    if (isOverdue) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onEscalateClick,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Escalate to Management")
                        }
                    }
                }
            }
        }
    }
}


/*@Composable
fun HODBreakdownCard(
    report: BreakdownReport,
    onResolve: () -> Unit,
    onOverdue: () -> Unit,
    onEscalateClick: () -> Unit
) {
    // --- MODIFIED TIMER LOGIC ---
    val timeoutDuration = 2 * 60 * 1000L // 2 Minutes

    // Use escalatedTimestamp. If null (legacy data), fallback to creation timestamp.
    val startTime = report.escalatedTimestamp ?: report.timestamp

    val initialTimePassed = System.currentTimeMillis() - startTime
    val initialTimeRemaining = (timeoutDuration - initialTimePassed).coerceAtLeast(0L)

    var timeRemaining by remember { mutableLongStateOf(initialTimeRemaining) }

    // Timer runs if time > 0 AND status is active
    val isTimerActive = timeRemaining > 0 &&
            (report.status == "Escalated" || report.status == "Pending")

    // Color Logic
    val cardBackgroundColor = when (report.status) {
        "Resolved by HOD" -> Color(0xFFE8F5E9)
        "Critical Overdue" -> Color(0xFFFFCDD2)
        else -> if (timeRemaining < 30000 && isTimerActive) Color(0xFFFFF9C4) else Color(0xFFFFF3E0)
    }

    LaunchedEffect(report.id, isTimerActive) {
        if (isTimerActive) {
            val timerEndTime = System.currentTimeMillis() + timeRemaining

            while (System.currentTimeMillis() < timerEndTime) {
                timeRemaining = timerEndTime - System.currentTimeMillis()
                delay(1000L)
            }

            // Time is up
            timeRemaining = 0
            onOverdue()
        } else if (initialTimeRemaining <= 0 && (report.status == "Escalated" || report.status == "Pending")) {
            // Immediately mark overdue if loaded after time expired
            onOverdue()
        }
    }

    // ... Rest of your UI Card code (Text, Buttons, etc.) ...
}*/


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscalateToManagementDialog(
    managementList: List<User>,
    onDismiss: () -> Unit,
    // Updated callback to include priority
    onConfirm: (selectedUser: String, priority: String, note: String) -> Unit
) {
    var escalationNote by remember { mutableStateOf("") }

    // Plant Head Dropdown State
    var isUserExpanded by remember { mutableStateOf(false) }
    var selectedUserName by remember { mutableStateOf("") }

    // Priority Dropdown State
    var isPriorityExpanded by remember { mutableStateOf(false) }
    var selectedPriority by remember { mutableStateOf("High") } // Default to High
    val priorityOptions = listOf("High", "Medium", "Low")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Escalate to Management") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("SLA has been breached. Select Plant Head, set priority, and provide instructions.")

                // --- Plant Head Dropdown ---
                ExposedDropdownMenuBox(
                    expanded = isUserExpanded,
                    onExpandedChange = { isUserExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedUserName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Plant Head") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isUserExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isUserExpanded,
                        onDismissRequest = { isUserExpanded = false }
                    ) {
                        if (managementList.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No users found") },
                                onClick = { isUserExpanded = false }
                            )
                        } else {
                            managementList.forEach { user ->
                                DropdownMenuItem(
                                    text = { Text(user.fullName) },
                                    onClick = {
                                        selectedUserName = user.fullName
                                        isUserExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // --- Priority Dropdown ---
                ExposedDropdownMenuBox(
                    expanded = isPriorityExpanded,
                    onExpandedChange = { isPriorityExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedPriority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isPriorityExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (selectedPriority == "High") Color.Red else Color.Unspecified,
                            unfocusedTextColor = if (selectedPriority == "High") Color.Red else Color.Unspecified
                        ),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isPriorityExpanded,
                        onDismissRequest = { isPriorityExpanded = false }
                    ) {
                        priorityOptions.forEach { priority ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = priority,
                                        color = if (priority == "High") Color.Red else Color.Unspecified,
                                        fontWeight = if (priority == "High") FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedPriority = priority
                                    isPriorityExpanded = false
                                }
                            )
                        }
                    }
                }

                // --- Note Field ---
                OutlinedTextField(
                    value = escalationNote,
                    onValueChange = { escalationNote = it },
                    label = { Text("Instructions / Reason") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                // Pass the selected priority back
                onClick = { onConfirm(selectedUserName, selectedPriority, escalationNote) },
                enabled = selectedUserName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Escalate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
