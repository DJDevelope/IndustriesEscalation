package com.smartbusiness.industriesescalation.ui.screens


import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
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
import com.smartbusiness.industriesescalation.viewmodel.PlantHeadViewModel
import com.smartbusiness.industriesescalation.viewmodel.PlantHeadViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantHeadScreen(
    navController: NavController,
    db: AppDatabase,
    plantHeadId: String,
    currentUserFullName: String,
    onLogout: () -> Unit
) {
    val viewModel: PlantHeadViewModel = viewModel(
        factory = PlantHeadViewModelFactory(db, plantHeadId, currentUserFullName)
    )

    val reports by viewModel.reports.collectAsState()

    // Dialog State
    var showActionDialog by remember { mutableStateOf(false) }
    var selectedReport by remember { mutableStateOf<BreakdownReport?>(null) }
    var actionType by remember { mutableStateOf("") } // "CLOSE" or "INSTRUCT"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plant Head Dashboard") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                actions = {
                    IconButton(onClick = { onLogout() }) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = MaterialTheme.colorScheme.onSecondaryContainer)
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
                    Text("No critical escalations pending.", style = MaterialTheme.typography.headlineSmall)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(reports) { report ->
                        PlantHeadBreakdownCard(
                            report = report,
                            onCloseTask = {
                                selectedReport = report
                                actionType = "CLOSE"
                                showActionDialog = true
                            },
                            onProvideInstruction = {
                                selectedReport = report
                                actionType = "INSTRUCT"
                                showActionDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Action Dialog
        if (showActionDialog && selectedReport != null) {
            PlantHeadActionDialog(
                title = if (actionType == "CLOSE") "Close Task" else "Provide Instructions",
                actionLabel = if (actionType == "CLOSE") "Close & Archive" else "Send Instructions",
                onDismiss = {
                    showActionDialog = false
                    selectedReport = null
                },
                onConfirm = { note ->
                    if (actionType == "CLOSE") {
                        viewModel.closeTask(selectedReport!!, note)
                    } else {
                        viewModel.provideInstructions(selectedReport!!, note)
                    }
                    showActionDialog = false
                    selectedReport = null
                }
            )
        }
    }
}

@Composable
fun PlantHeadBreakdownCard(
    report: BreakdownReport,
    onCloseTask: () -> Unit,
    onProvideInstruction: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)), // Red tint for high alert
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "#${report.id} - ${report.machineName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = DateUtils.getRelativeTimeSpanString(report.timestamp).toString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Line: ${report.lineNumber}", style = MaterialTheme.typography.bodyMedium)

            Row {
                Text("Priority: ", fontWeight = FontWeight.Bold)
                Text(
                    text = report.priority,
                    color = if (report.priority == "High") Color.Red else Color.Unspecified,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Issue Description:", fontWeight = FontWeight.Bold)
            Text(report.issueDescription, maxLines = 5)

            // Image Preview
            if (report.photoUri != null) {
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = report.photoUri,
                    contentDescription = "Evidence",
                    modifier = Modifier
                        .height(150.dp)
                        .fillMaxWidth()
                        .background(Color.Transparent)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onProvideInstruction,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Instruct")
                }

                Button(
                    onClick = onCloseTask,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Close Task")
                }
            }
        }
    }
}

@Composable
fun PlantHeadActionDialog(
    title: String,
    actionLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (note: String) -> Unit
) {
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Please add your comments or instructions:")
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note) },
                enabled = note.isNotBlank()
            ) {
                Text(actionLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
