package com.smartbusiness.industriesescalation.ui.screens

import ShiftEngineerViewModelFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.smartbusiness.industriesescalation.viewmodel.ShiftEngineerViewModel
import android.text.format.DateUtils
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.smartbusiness.industriesescalation.data.entity.User
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftEngineerScreen(
    navController: NavController,
    db: AppDatabase,
    shiftEngineerId: String,
    currentUserFullName: String,
    onLogout: () -> Unit
) {
    val viewModel: ShiftEngineerViewModel = viewModel(
        factory = ShiftEngineerViewModelFactory(db, shiftEngineerId)
    )

    val reports by viewModel.reports.collectAsState()
    val hodList by viewModel.hodList.collectAsState() // Get HOD list

    // State for controlling the Escalation Dialog
    var showEscalationDialog by remember { mutableStateOf(false) }
    var reportToEscalate by remember { mutableStateOf<BreakdownReport?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard: $currentUserFullName") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { onLogout() }) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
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
            // ... (Empty state check remains the same) ...
            if (reports.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No active breakdowns found.", style = MaterialTheme.typography.headlineSmall)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(reports) { report ->
                        BreakdownCard(
                            report = report,
                            onStatusUpdate = { status ->
                                viewModel.updateStatus(report, status)
                            },
                            onReportIssue = {
                                // Open the dialog instead of immediately updating status
                                reportToEscalate = report
                                showEscalationDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Render the Dialog if state is true
        if (showEscalationDialog && reportToEscalate != null) {
            EscalateToHodDialog(
                hodList = hodList,
                onDismiss = {
                    showEscalationDialog = false
                    reportToEscalate = null
                },
                onConfirm = { selectedHod, status, note ->
                    viewModel.escalateToHod(reportToEscalate!!, selectedHod, status, note)
                    showEscalationDialog = false
                    reportToEscalate = null
                }
            )
        }
    }
}



@Composable
fun BreakdownCard(
    report: BreakdownReport,
    onStatusUpdate: (String) -> Unit,
    onReportIssue: () -> Unit
) {
    val isEscalated = report.isEscalated || report.status == "Escalated"

    // State for Acknowledge Confirmation Dialog
    var showAckDialog by remember { mutableStateOf(false) }

    // Visual feedback for different statuses
    val cardBackgroundColor = when {
        isEscalated -> Color(0xFFFFEBEE)
        report.status == "Incomplete" -> Color(0xFFFFEBEE) // Same alert color for overdue
        report.status == "Completed" -> Color(0xFFE8F5E9)
        report.status == "In Progress" -> Color(0xFFFFF3E0)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    // --- TIMER LOGIC ---
    var timeRemaining by remember { mutableStateOf(0L) }
    var isTimerRunning by remember { mutableStateOf(false) }
    val timeoutDuration = 2 * 60 * 1000L // 5 minutes

    LaunchedEffect(report.id, report.timestamp, report.status) {
        // Only run timer if Pending and not Escalated
        if (report.status == "Pending" && !isEscalated) {
            val currentTime = System.currentTimeMillis()
            val timePassed = currentTime - report.timestamp

            if (timePassed < timeoutDuration) {
                timeRemaining = timeoutDuration - timePassed
                isTimerRunning = true
                while (timeRemaining > 0) {
                    delay(1000L)
                    timeRemaining -= 1000L
                }
                // Timer finished naturally
                isTimerRunning = false
                // AUTOMATICALLY UPDATE DB TO INCOMPLETE
                onStatusUpdate("Incomplete")
            } else {
                // Already overdue when loaded
                isTimerRunning = false
                timeRemaining = 0
                // AUTOMATICALLY UPDATE DB TO INCOMPLETE
                onStatusUpdate("Incomplete")
            }
        } else {
            isTimerRunning = false
        }
    }
    // -------------------

    // --- ACKNOWLEDGE DIALOG ---
    if (showAckDialog) {
        AlertDialog(
            onDismissRequest = { showAckDialog = false },
            title = { Text("Confirm Acknowledgment") },
            text = { Text("Are you sure you want to acknowledge this breakdown? This will stop the timer.") },
            confirmButton = {
                Button(
                    onClick = {
                        onStatusUpdate("Acknowledged")
                        showAckDialog = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAckDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: ID and Time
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
                    DateUtils.getRelativeTimeSpanString(report.timestamp).toString()
                } catch (e: Exception) { "Unknown time" }

                Text(text = timeString, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Line: ${report.lineNumber}")
            Text("Issue: ${report.issueDescription}")

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Priority: ", fontWeight = FontWeight.Bold)
                Text(
                    text = report.priority,
                    color = if (report.priority == "High") Color.Red else Color.Unspecified,
                    fontWeight = FontWeight.Bold
                )
            }

            // Status / Timer Display
            if (isEscalated) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = "Escalated", tint = Color.Red)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ESCALATED TO HOD", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            } else if (isTimerRunning && report.status == "Pending") {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(timeRemaining)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(timeRemaining) % 60
                Text(
                    text = String.format("Time to respond: %02d:%02d", minutes, seconds),
                    color = Color.Blue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else if (report.status == "Incomplete" || (timeRemaining <= 0 && report.status == "Pending")) {
                Text("Response Overdue", color = Color.Red, fontWeight = FontWeight.Bold)
            } else {
                Text("Status: ${report.status}", color = MaterialTheme.colorScheme.primary)
            }

            // Image Preview
            if (report.photoUri != null) {
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = report.photoUri,
                    contentDescription = "Breakdown Image",
                    modifier = Modifier
                        .height(150.dp)
                        .fillMaxWidth()
                        .background(Color.Transparent)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            if (report.status != "Completed") {
                Column(modifier = Modifier.fillMaxWidth()) {

                    // HIDE standard buttons if status is "Incomplete" (Overdue)
                    if (report.status != "Incomplete") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (report.status == "Pending" || report.status == "Escalated") {
                                Button(
                                    onClick = { showAckDialog = true }, // Open Dialog instead of updating directly
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Acknowledge")
                                }
                            }

                            if (report.status == "Acknowledged") {
                                Button(
                                    onClick = { onStatusUpdate("In Progress") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000))
                                ) {
                                    Text("In Progress")
                                }
                            }

                            if (report.status == "In Progress" || report.status == "Acknowledged") {
                                Button(
                                    onClick = { onStatusUpdate("Completed") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                ) {
                                    Text("Complete")
                                }
                            }
                        }
                    }

                    // SHOW "Report Issue" button ONLY if Incomplete/Overdue
                    val isOverdue = report.status == "Incomplete" || (!isTimerRunning && report.status == "Pending" && !isEscalated)

                    if (isOverdue) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onReportIssue() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Report Issue (Timeout)")
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscalateToHodDialog(
    hodList: List<User>, // Pass User entity
    onDismiss: () -> Unit,
    onConfirm: (selectedHod: String, status: String, note: String) -> Unit
) {
    var selectedHod by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Escalated") }
    var escalationNote by remember { mutableStateOf("") }
    var isHodExpanded by remember { mutableStateOf(false) }
    var isStatusExpanded by remember { mutableStateOf(false) }

    val statusOptions = listOf("Escalated", "Critical Failure", "Parts Required")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Escalate to HOD") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Select an HOD to assign this breakdown:")

                // --- HOD Dropdown ---
                ExposedDropdownMenuBox(
                    expanded = isHodExpanded,
                    onExpandedChange = { isHodExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedHod,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select HOD") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isHodExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                        , singleLine = true, keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = isHodExpanded,
                        onDismissRequest = { isHodExpanded = false }
                    ) {
                        if (hodList.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No HODs found") },
                                onClick = { isHodExpanded = false }
                            )
                        } else {
                            hodList.forEach { hod ->
                                DropdownMenuItem(
                                    text = { Text(hod.fullName) },
                                    onClick = {
                                        selectedHod = hod.fullName
                                        isHodExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // --- Status Dropdown ---
                ExposedDropdownMenuBox(
                    expanded = isStatusExpanded,
                    onExpandedChange = { isStatusExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedStatus,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Report Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isStatusExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = isStatusExpanded,
                        onDismissRequest = { isStatusExpanded = false }
                    ) {
                        statusOptions.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    selectedStatus = status
                                    isStatusExpanded = false
                                }
                            )
                        }
                    }
                }

                // --- Note Field ---
                OutlinedTextField(
                    value = escalationNote,
                    onValueChange = { escalationNote = it },
                    label = { Text("Escalation Note") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3, singleLine = true, keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedHod, selectedStatus, escalationNote) },
                enabled = selectedHod.isNotBlank()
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
