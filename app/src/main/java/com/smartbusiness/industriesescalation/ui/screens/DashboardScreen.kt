package com.smartbusiness.industriesescalation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.Machine
import com.smartbusiness.industriesescalation.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, db: AppDatabase, userId: String, designation: String, machines: List<Machine>, onLogout: () -> Unit) {
    val viewModel: DashboardViewModel = viewModel { DashboardViewModel(db, userId, designation) }
    val reports by viewModel.reports.collectAsState()
    var selectedMachine by remember { mutableStateOf<Machine?>(null) }

    // Automatically navigate to OperatorScreen if designation is "Operator"
 /*   LaunchedEffect(designation) {
        if (designation == "Operator") {
            navController.navigate("operator_screen/$userId/$designation")
        } else if (designation == "Shift Engineer") {
            navController.navigate("shift_engineer_screen")
        }else if (designation == "HOD") {
        navController.navigate("hod_screen")
    }
    }*/
    LaunchedEffect(designation) {
        when (designation) {
            "Operator" -> navController.navigate("operator_screen/$userId/$designation")
            "Shift Engineer" -> navController.navigate("shift_engineer_screen")
            "HOD" -> navController.navigate("hod_screen")
            "Plant Head" -> navController.navigate("plant_head_screen") // Added this line
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard - $designation") },
                actions = {
                    IconButton(onClick = { navController.navigate("profile") }) { Icon(Icons.Default.Person, contentDescription = "Profile") }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.ExitToApp, contentDescription = "Logout") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            when (designation) {
                "FieldWorker" -> {
                    Text("Select a Machine for Health Check", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn {
                        items(machines) { machine ->
                            val isSelected = selectedMachine == machine
                            Card(modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { selectedMachine = if (isSelected) null else machine }) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${machine.name} - ${machine.location}", modifier = Modifier.weight(1f))
                                    if (isSelected) Icon(Icons.Default.Check, contentDescription = "Selected")
                                }
                            }
                        }
                    }
                    if (selectedMachine != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { navController.navigate("machine_check") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Start Health Check for ${selectedMachine!!.name}")
                        }
                    }
                }
                "Operator" -> {
                    // Navigation happens via LaunchedEffect; show a brief message
                    Text("Redirecting to Operator Screen...", style = MaterialTheme.typography.bodyLarge)
                }

                "Shift Engineer" -> {
                    Text("Pending Reports: ${reports.size}", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn {
                        items(reports) { reportWithDetails ->
                            Card(modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { navController.navigate("report_detail/${reportWithDetails.report.reportId}") }) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Title: ${reportWithDetails.report.title}")
                                    Text("Severity: ${reportWithDetails.report.severity}")
                                    Text("Status: ${reportWithDetails.report.status}")
                                    Text("Machine: ${reportWithDetails.machine.name}")
                                    Text("Created By: ${reportWithDetails.creator.fullName}")
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Default for other roles (e.g., Shift Engineer): Show reports
                    Text("Pending Reports: ${reports.size}", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn {
                        items(reports) { reportWithDetails ->
                            Card(modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { navController.navigate("report_detail/${reportWithDetails.report.reportId}") }) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Title: ${reportWithDetails.report.title}")
                                    Text("Severity: ${reportWithDetails.report.severity}")
                                    Text("Status: ${reportWithDetails.report.status}")
                                    Text("Machine: ${reportWithDetails.machine.name}")
                                    Text("Created By: ${reportWithDetails.creator.fullName}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

