package com.smartbusiness.industriesescalation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.entity.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, db: AppDatabase, userId: String) {
    var user by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(Unit) {
        user = db.userDao().getUserById(userId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            user?.let {
                Text("Name: ${it.fullName}")
                Text("Mobile: ${it.mobile}")
                Text("Address: ${it.address}")
                Text("Designation: ${it.designation}")
            } ?: Text("Loading...")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.popBackStack() }) { Text("Back") }
        }
    }
}