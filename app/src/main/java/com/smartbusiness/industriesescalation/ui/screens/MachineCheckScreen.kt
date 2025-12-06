package com.smartbusiness.industriesescalation.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.Machine
import com.smartbusiness.industriesescalation.viewmodel.MachineCheckViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineCheckScreen(navController: NavController, db: AppDatabase, userId: String, designation: String, machines: List<Machine>) {
    val viewModel: MachineCheckViewModel = viewModel { MachineCheckViewModel(db, userId, designation) }
    var selectedMachine by remember { mutableStateOf<Machine?>(null) }
    var isChecking by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf("Low") }
    var showReportForm by remember { mutableStateOf(false) }

    if (designation != "FieldWorker") {
        // For non-FieldWorkers, show a message or redirect
        Text("This screen is for Field Workers only.", modifier = Modifier.fillMaxSize().wrapContentSize())
        return
    }

    if (showReportForm) {
        // Report generation form
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
            Text("Generate Issue/Report for ${selectedMachine?.name}", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            Spacer(modifier = Modifier.height(8.dp))
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(value = severity, onValueChange = {}, readOnly = true, label = { Text("Severity") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ))
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Low", "Medium", "High").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = { severity = item; expanded = false })
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = {
                    viewModel.createReport(selectedMachine!!.machineId, title, description, severity, emptyList())
                    navController.popBackStack()
                }) { Text("Submit Report") }
                Button(onClick = { showReportForm = false }) { Text("Cancel") }
            }
        }
    } else if (isChecking) {
        // Health check options
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Health Check for ${selectedMachine?.name}", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.weight(1f))  // Push buttons to bottom
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = {
                    viewModel.resolveIssue(selectedMachine!!.machineId, "Machine is OK - Resolved by Field Worker")
                    navController.popBackStack()
                }) { Text("Machine is OK") }
                Button(onClick = { showReportForm = true }) { Text("Generate Issue/Report") }
            }
        }
    } else {
        // Machine selection
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Select Machine for Health Check", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            machines.forEach { machine ->
                Button(onClick = { selectedMachine = machine }, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Text(machine.name)
                }
            }
            if (selectedMachine != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { isChecking = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Start Health Check for ${selectedMachine!!.name}")
                }
            }
        }
    }
}
