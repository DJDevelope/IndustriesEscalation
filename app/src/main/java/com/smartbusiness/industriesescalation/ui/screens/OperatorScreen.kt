package com.smartbusiness.industriesescalation.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.viewmodel.OperatorViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun OperatorScreen(
    navController: NavController,
    db: AppDatabase,
    userId: String,
    designation: String,
    onLogout: () -> Unit
) {


    val viewModel: OperatorViewModel = viewModel { OperatorViewModel(db, userId, designation) }
    val context = LocalContext.current

    // Observe the list of Shift Engineers from Room DB (now filtered)
    val shiftEngineersList by viewModel.shiftEngineers.collectAsState(initial = emptyList())
    // Form State
    var machineName by remember { mutableStateOf("") }
    var lineNumber by remember { mutableStateOf("") }
    var issueDescription by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var priority by remember { mutableStateOf("Low") }

    // Default to empty; user must select one, or default to first available if needed
    var reportingTo by remember { mutableStateOf("") }
    var reportingToId by remember { mutableStateOf("") }

    // Helper to set default if list loads and selection is empty
    LaunchedEffect(shiftEngineersList) {
        if (reportingTo.isEmpty() && shiftEngineersList.isNotEmpty()) {
            reportingTo = shiftEngineersList.first().fullName
            reportingToId = shiftEngineersList.first().userId  // Added: Set ID too
        }
    }

    var message by remember { mutableStateOf("") }

    // Permission & Camera State
    var pendingCameraLaunch by remember { mutableStateOf(false) }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA) { isGranted ->
        if (isGranted && pendingCameraLaunch) {
            pendingCameraLaunch = false
        }
    }

    // Gallery Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = uri.toString()
            message = "Photo selected from gallery"
        }
    }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap == null) {
            message = "Camera capture failed"
            return@rememberLauncherForActivityResult
        }

        try {
            val file = File(context.cacheDir, "breakdown_image_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "com.smartbusiness.signetindustriesltd.fileprovider",
                file
            )
            photoUri = uri.toString()
            message = "Photo captured successfully"
        } catch (e: Exception) {
            Log.e("CameraSave", "Error saving image", e)
            message = "Error saving photo: ${e.localizedMessage}"
        }
    }

    LaunchedEffect(cameraPermissionState.status.isGranted, pendingCameraLaunch) {
        if (cameraPermissionState.status.isGranted && pendingCameraLaunch) {
            pendingCameraLaunch = false
            cameraLauncher.launch(null)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Operator Dashboard ") },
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
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Report Breakdown", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = machineName,
                onValueChange = { machineName = it },
                label = { Text("Machine Name") },
                modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = lineNumber,
                onValueChange = { lineNumber = it },
                label = { Text("Line Number") },
                modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = issueDescription,
                onValueChange = { issueDescription = it },
                label = { Text("Issue Description") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,  keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Photo Upload Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { photoPickerLauncher.launch("image/*") }) {
                    Text("Gallery")
                }

                Button(onClick = {
                    if (cameraPermissionState.status.isGranted) {
                        cameraLauncher.launch(null)
                    } else {
                        pendingCameraLaunch = true
                        cameraPermissionState.launchPermissionRequest()
                    }
                }) {
                    Text("Camera")
                }
            }

            if (!cameraPermissionState.status.isGranted && cameraPermissionState.status.shouldShowRationale) {
                Text(
                    "Camera permission is needed to take photos.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (photoUri != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Selected Image:", style = MaterialTheme.typography.bodyMedium)
                Card(
                    modifier = Modifier
                        .size(200.dp)
                        .padding(8.dp)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(model = photoUri),
                        contentDescription = "Breakdown Photo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Priority Dropdown
            var priorityExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = priorityExpanded,
                onExpandedChange = { priorityExpanded = !priorityExpanded }
            ) {
                OutlinedTextField(
                    value = priority,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Priority Level") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )
                ExposedDropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    listOf("Low", "Medium", "High").forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = { priority = item; priorityExpanded = false }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Reporting To Dropdown (now properly sets both name and ID)
            var reportingExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = reportingExpanded,
                onExpandedChange = { reportingExpanded = !reportingExpanded }
            ) {
                OutlinedTextField(
                    value = reportingTo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Assign Shift Engineer") },
                    placeholder = { Text("Select Engineer") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reportingExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )
                ExposedDropdownMenu(
                    expanded = reportingExpanded,
                    onDismissRequest = { reportingExpanded = false }
                ) {
                    if (shiftEngineersList.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No Shift Engineers Found") },
                            onClick = { reportingExpanded = false }
                        )
                    } else {
                        shiftEngineersList.forEach { engineer ->
                            DropdownMenuItem(
                                text = { Text(engineer.fullName) },
                                onClick = {
                                    reportingTo = engineer.fullName
                                    reportingToId = engineer.userId  // Added: Set the ID here
                                    reportingExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (machineName.isBlank() || lineNumber.isBlank()) {
                        message = "Please fill in Machine Name and Line Number"
                    } else if (reportingTo.isBlank()) {
                        message = "Please select a Shift Engineer"
                    } else {
                        // Submit report
                        viewModel.submitBreakdownReport(
                            machineName,
                            lineNumber,
                            issueDescription,
                            photoUri,
                            priority,
                            reportingTo,
                            reportingToId,
                            onSuccess = {
                                Toast.makeText(context, "Report submitted to $reportingTo!", Toast.LENGTH_LONG).show()

                                // Clear all fields after success
                                machineName = ""
                                lineNumber = ""
                                issueDescription = ""
                                photoUri = null
                                priority = "Low"
                                // Reset to first available
                                reportingTo = if (shiftEngineersList.isNotEmpty()) shiftEngineersList.first().fullName else ""
                                reportingToId = if (shiftEngineersList.isNotEmpty()) shiftEngineersList.first().userId else ""
                                message = "Report submitted successfully"
                            },
                            onError = { error -> message = error }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Report Breakdown")
            }

            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    message,
                    color = if (message.contains("successfully") || message.contains("submitted"))
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


