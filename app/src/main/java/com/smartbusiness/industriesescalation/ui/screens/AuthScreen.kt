package com.smartbusiness.industriesescalation.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.SessionManager
import com.smartbusiness.industriesescalation.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(onLoginSuccess: (String?) -> Unit, db: AppDatabase, sessionManager: SessionManager) {
    val viewModel: AuthViewModel = viewModel { AuthViewModel(db, sessionManager) }
    var isLogin by remember { mutableStateOf(true) }
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("Operator") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var fullNameError by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf("") }
    var addressError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }
    var generalMessage by remember { mutableStateOf("") }

    BackHandler(enabled = !isLogin) {
        isLogin = true
        fullNameError = ""
        mobileError = ""
        addressError = ""
        passwordError = ""
        confirmPasswordError = ""
        generalMessage = ""
    }

    fun validateFields(): Boolean {
        fullNameError = ""
        mobileError = ""
        addressError = ""
        passwordError = ""
        confirmPasswordError = ""
        var isValid = true

        if (!isLogin && fullName.isBlank()) {
            fullNameError = "Full Name is required"
            isValid = false
        }

        if (mobile.isBlank()) {
            mobileError = "Mobile number is required"
            isValid = false
        } else if (!mobile.matches(Regex("\\d{10}"))) {
            mobileError = "Mobile number must be exactly 10 digits"
            isValid = false
        }

        if (!isLogin && address.isBlank()) {
            addressError = "Address is required"
            isValid = false
        }

        if (password.isBlank()) {
            passwordError = "Password is required"
            isValid = false
        }

        if (!isLogin) {
            if (confirmPassword.isBlank()) {
                confirmPasswordError = "Confirm Password is required"
                isValid = false
            } else if (password != confirmPassword) {
                confirmPasswordError = "Passwords do not match"
                isValid = false
            }
        }

        return isValid
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (isLogin) "Login" else "Signup", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (!isLogin) {
            OutlinedTextField(value = fullName, onValueChange = { fullName = it; fullNameError = "" }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), isError = fullNameError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            if (fullNameError.isNotEmpty()) Text(fullNameError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = mobile, onValueChange = { mobile = it; mobileError = "" }, label = { Text("Mobile") }, modifier = Modifier.fillMaxWidth(), isError = mobileError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            if (mobileError.isNotEmpty()) Text(mobileError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = address, onValueChange = { address = it; addressError = "" }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), isError = addressError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            if (addressError.isNotEmpty()) Text(addressError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(value = designation, onValueChange = {}, readOnly = true, label = { Text("Designation") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth())
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Operator", "Shift Engineer", "HOD", "Plant Head").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = { designation = item; expanded = false })
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = password, onValueChange = { password = it; passwordError = "" }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), isError = passwordError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            if (passwordError.isNotEmpty()) Text(passwordError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it; confirmPasswordError = "" }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), isError = confirmPasswordError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            if (confirmPasswordError.isNotEmpty()) Text(confirmPasswordError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
        } else {
            OutlinedTextField(value = mobile, onValueChange = { mobile = it; mobileError = "" }, label = { Text("Mobile") }, modifier = Modifier.fillMaxWidth(), isError = mobileError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ))
            if (mobileError.isNotEmpty()) Text(mobileError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(value = password, onValueChange = { password = it; passwordError = "" }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), isError = passwordError.isNotEmpty(), singleLine = true, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
            )
            if (passwordError.isNotEmpty()) Text(passwordError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if (validateFields()) {
                if (isLogin) {
                    viewModel.login(mobile, password) { success, msg, loggedInDesignation ->
                        generalMessage = msg
                        if (success) {
                            // Clear errors on success
                            fullNameError = ""; mobileError = ""; addressError = "";
                            passwordError = ""; confirmPasswordError = ""

                            // Pass the designation to the parent (MainActivity)
                            onLoginSuccess(loggedInDesignation)
                        }
                    }
                } else {
                    println("designation::: "+designation)
                    viewModel.signup(fullName, mobile, address, designation, password, confirmPassword) { success, msg ->
                        generalMessage = msg
                        if (success) {
                            // Clear errors on success
                            fullNameError = ""; mobileError = ""; addressError = "";
                            passwordError = ""; confirmPasswordError = ""

                            // Pass the SELECTED designation to the parent
                            onLoginSuccess(designation)
                        }
                    }
                }
            }

        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isLogin) "Login" else "Signup")
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = {
            isLogin = !isLogin
            fullNameError = ""
            mobileError = ""
            addressError = ""
            passwordError = ""
            confirmPasswordError = ""
            generalMessage = ""
        }) {
            Text(if (isLogin) "Don't have an account? Signup" else "Already have an account? Login")
        }

        if (generalMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(generalMessage, color = if (generalMessage == "Success") MaterialTheme.colorScheme.primary else Color.Red)
        }
    }
}