package com.smartbusiness.industriesescalation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.Report
import com.smartbusiness.industriesescalation.viewmodel.ReportViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(navController: NavController, db: AppDatabase, userId: String, designation: String, reportId: String) {
    val viewModel: ReportViewModel = viewModel { ReportViewModel(db, userId, designation) }
    var report by remember { mutableStateOf<Report?>(null) }
    var isResolving by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableStateOf(120) }
    var notes by remember { mutableStateOf("") }

    val isTimeout by viewModel.timeoutFlow.collectAsState()

    LaunchedEffect(Unit) {
        report = db.reportDao().getReportById(reportId)
    }

    LaunchedEffect(isResolving) {
        if (isResolving) {
            viewModel.startResolve(reportId)
            val startTime = when (report?.currentLevel) {
                2 -> report?.timerStartAtLevel2
                3 -> report?.timerStartAtLevel3
                4 -> report?.timerStartAtLevel4
                else -> System.currentTimeMillis()
            } ?: System.currentTimeMillis()
            val elapsed = System.currentTimeMillis() - startTime
            timeLeft = maxOf(0, (120000 - elapsed) / 1000).toInt()
            while (timeLeft > 0 && !isTimeout) {
                delay(1000)
                timeLeft--
            }
        }
    }

    LaunchedEffect(isTimeout) {
        if (isTimeout) {
            viewModel.escalateReport(reportId, "Auto-escalated due to timeout")
            navController.popBackStack()
        }
    }

    report?.let {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Report Details") }) }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                Text("Title: ${it.title}")
                Text("Description: ${it.description}")
                Text("Severity: ${it.severity}")
                Text("Status: ${it.status}")
                Spacer(modifier = Modifier.height(16.dp))
                Text("Action History", style = MaterialTheme.typography.headlineSmall)
                LazyColumn {
                    items(it.actionHistory) { entry ->
                        Text("${entry.byDesignation}: ${entry.action} at ${entry.timestamp} - ${entry.notes ?: ""}")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (!isResolving) {
                    Button(onClick = { isResolving = true }) { Text("Start Resolve") }
                } else {
                    Text("Resolving... Time left: ${timeLeft}s")
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Resolution Notes") }
                        , singleLine = true, keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ))
                    Row {
                        Button(onClick = {
                            viewModel.resolveReport(reportId, notes)
                            navController.popBackStack()
                        }) { Text("Resolve") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            viewModel.escalateReport(reportId, notes)
                            navController.popBackStack()
                        }) { Text("Escalate") }
                    }
                }
            }
        }
    } ?: Text("Loading...")
}