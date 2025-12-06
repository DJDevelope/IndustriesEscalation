package com.smartbusiness.industriesescalation

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.SessionManager
import com.smartbusiness.industriesescalation.data.entity.Machine
import com.smartbusiness.industriesescalation.ui.screens.*
import com.smartbusiness.industriesescalation.ui.theme.MachineCheckTheme
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : ComponentActivity() {
    private lateinit var db: AppDatabase
    private lateinit var sessionManager: SessionManager

    private val machines = listOf(
        Machine(UUID.randomUUID().toString(), "Machine A", "Location 1", "Details A"),
        Machine(UUID.randomUUID().toString(), "Machine B", "Location 2", "Details B")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase.getDatabase(this)
        sessionManager = SessionManager(this)

        setContent {
            MachineCheckTheme {
                // --- CHANGE STATUS BAR COLOR HERE ---
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as Activity).window
                        // Set your desired color here (e.g., Color.White, Color(0xFF6200EE), or MaterialTheme.colorScheme.primary)
                        window.statusBarColor = Color.White.toArgb()

                        // Set to true for dark icons (on light background), false for light icons (on dark background)
                        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                    }
                }
                // ------------------------------------

                var showSplash by remember { mutableStateOf(true) }
                val navController = rememberNavController()
                val composeScope = rememberCoroutineScope()

                // 1. Read session into MutableState so Compose can react to changes
                var currentUserId by remember { mutableStateOf(sessionManager.getSession().first) }
                var currentDesignation by remember { mutableStateOf(sessionManager.getSession().second) }

                // 2. Refresh function to update state manually after login/logout
                fun refreshSession() {
                    val (id, role) = sessionManager.getSession()
                    currentUserId = id
                    currentDesignation = role
                }

                if (showSplash) {
                    SplashScreen {
                        // Refresh session right after splash in case it changed or loaded late
                        refreshSession()
                        showSplash = false
                    }
                } else {

                    println("Designation:: designation: $currentDesignation userId: $currentUserId")

                    NavHost(
                        navController = navController,
                        // Use the State variables here
                        startDestination = if (currentUserId != null) {
                            if (currentDesignation == "Operator") "operator_screen" else "dashboard"
                        } else "auth"
                    ) {
                        composable("auth") {
                            AuthScreen(
                                onLoginSuccess = { loggedInDesignation ->
                                    println("Designation:: loggedInDesignation: $loggedInDesignation")

                                    // 3. Update the State variables immediately after login
                                    refreshSession()

                                    composeScope.launch {
                                        val destination =
                                            if (loggedInDesignation == "Operator") "operator_screen" else "dashboard"

                                        navController.navigate(destination) {
                                            popUpTo("auth") { inclusive = true } // Clear auth from backstack
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                db = db,
                                sessionManager = sessionManager
                            )
                        }
                        composable("dashboard") {
                            // Use currentUserId / currentDesignation
                            if (currentUserId != null && currentDesignation != null) {
                                DashboardScreen(navController, db, currentUserId!!, currentDesignation!!, machines) {
                                    lifecycleScope.launch {
                                        sessionManager.clearSession()
                                        refreshSession() // Update state on logout
                                        navController.navigate("auth") { popUpTo(0) }
                                    }
                                }
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.navigate("auth") { popUpTo(0) }
                                }
                            }
                        }

                        composable("machine_check") {
                            if (currentUserId != null && currentDesignation != null) {
                                MachineCheckScreen(navController, db, currentUserId!!, currentDesignation!!, machines)
                            }
                        }
                        composable("report_detail/{reportId}") { backStackEntry ->
                            val reportId = backStackEntry.arguments?.getString("reportId")
                            if (currentUserId != null && currentDesignation != null && reportId != null) {
                                ReportDetailScreen(navController, db, currentUserId!!, currentDesignation!!, reportId)
                            }
                        }
                        composable("profile") {
                            if (currentUserId != null) {
                                ProfileScreen(navController, db, currentUserId!!)
                            }
                        }
                        /*composable("operator_screen") {
                            println("Designation:: operator_screen: $currentDesignation")
                            if (currentUserId != null && currentDesignation != null) {
                                OperatorScreen(navController, db, currentUserId!!, currentDesignation!!)
                            }
                        }*/
                        composable("operator_screen") {
                            OperatorScreen(
                                navController = navController,
                                db = db,
                                userId = "Logged_In_User_ID", // Replace with actual ID from session/prefs
                                designation = "Shift Engineer",     // Replace with actual designation if dynamic
                                onLogout = {
                                    lifecycleScope.launch {
                                        sessionManager.clearSession()
                                        navController.navigate("auth") {
                                            popUpTo(0) // Clear backstack
                                        }
                                    }
                                }
                            )
                        }



                        composable("shift_engineer_screen") {
                            // 1. Get ID and Name from Session
                            val userId = sessionManager.getUserId() ?: ""
                            val userName = sessionManager.getUserName() ?: ""

                            ShiftEngineerScreen(
                                navController = navController,
                                db = db,
                                shiftEngineerId = userId,  // <--- Pass the ID here
                                currentUserFullName = userName,
                                onLogout = {
                                    lifecycleScope.launch {
                                        sessionManager.clearSession()
                                        navController.navigate("auth") {
                                            popUpTo(0) // Clear backstack
                                        }
                                    }
                                }
                            )
                        }

                        composable("hod_screen") {
                            val hodId = sessionManager.getUserId() ?: ""
                            val hodName = sessionManager.getUserName() ?: ""

                            HODScreen(
                                navController = navController,
                                db = db,
                                hodId = hodId,
                                currentUserFullName = hodName,
                                onLogout = {
                                    sessionManager.clearSession()
                                    navController.navigate("auth") {
                                        popUpTo("hod_screen") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // In MainActivity.kt inside NavHost
                        composable("plant_head_screen") {
                            val userId = sessionManager.getUserId() ?: ""
                            val userFullName = sessionManager.getUserName() ?: ""

                            PlantHeadScreen(
                                navController = navController,
                                db = db,
                                plantHeadId = userId,
                                currentUserFullName = userFullName, // Ensure you pass the name
                                onLogout = {
                                    sessionManager.clearSession()
                                    navController.navigate("auth") {
                                        popUpTo("plant_head_screen") { inclusive = true }
                                    }
                                }
                            )
                        }


                    }
                }
            }
        }
    }
}
