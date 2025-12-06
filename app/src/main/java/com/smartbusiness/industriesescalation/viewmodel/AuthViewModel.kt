package com.smartbusiness.industriesescalation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.data.SessionManager
import com.smartbusiness.industriesescalation.data.entity.Hierarchy
import com.smartbusiness.industriesescalation.data.entity.User

import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.*

class AuthViewModel(private val db: AppDatabase, private val sessionManager: SessionManager) : ViewModel() {

    fun signup(fullName: String, mobile: String, address: String, designation: String, password: String, confirmPassword: String, onResult: (Boolean, String) -> Unit) {

        if (fullName.isBlank() || mobile.isBlank() || address.isBlank() || password.length < 6 || password != confirmPassword || !mobile.matches(Regex("\\d{10}"))) {
            onResult(false, "Validation failed")
            return
        }

        val hashedPassword = hashPassword(password)
        val user = User(
            UUID.randomUUID().toString(),
            fullName,
            mobile,
            address,
            designation,
            hashedPassword
        )

        viewModelScope.launch {
            try {
                // 1. Check if mobile number already exists in DB
                val mobileCount = db.userDao().checkMobileExists(mobile)

                if (mobileCount > 0) {
                    // 2. Return error if duplicate found
                    onResult(false, "Mobile number already registered")
                    return@launch
                }

                // 3. Proceed with insertion if unique
                db.userDao().insertUser(user)

                // 4. Hierarchy Logic
                val superiorDesignation = getSuperiorDesignation(designation)

                // Only attempt to fetch superiors if a designation is returned
                if (superiorDesignation.isNotEmpty()) {
                    val superiors = db.userDao().getUsersByDesignation(superiorDesignation)

                    // Use firstOrNull() -> let to safely handle the list and creation
                    superiors.firstOrNull()?.let { superior ->
                        val hierarchy = Hierarchy(
                            hierarchyId = UUID.randomUUID().toString(),
                            subordinateId = user.userId,
                            superiorId = user.userId,
                        )
                        db.hierarchyDao().insertHierarchy(hierarchy)
                    }
                }

                sessionManager.saveSession(user.userId, user.designation, user.fullName)
                onResult(true, "Success")

            } catch (e: Exception) {
                // Handle generic database errors (like Unique Constraint violation)
                e.printStackTrace()
                onResult(false, "Registration failed: ${e.message}")
            }
        }
    }


    fun login(mobile: String, password: String, onResult: (Boolean, String, String?) -> Unit) {
        val hashedPassword = hashPassword(password)
        viewModelScope.launch {
            val user = db.userDao().getUser(mobile, hashedPassword)

            println("Designation:: user_designation: "+user?.designation)

            if (user != null) {
                sessionManager.saveSession(user.userId, user.designation, user.fullName)
                onResult(true, "Success", user.designation)
            } else {
                onResult(false, "Invalid credentials", null)
            }
        }
    }

    private fun getSuperiorDesignation(designation: String): String {
        return when (designation) {
            "Operator" -> "Shift Engineer"
            "Shift Engineer" -> "HOD"
            "HOD" -> "Plant Head"
            "Plant Head" -> "Plant Head" // Or "" if Plant Head has no superior
            else -> ""
        }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}


/*
package com.smartbusiness.signetindustriesltd.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbusiness.signetindustriesltd.data.AppDatabase
import com.smartbusiness.signetindustriesltd.data.SessionManager
import com.smartbusiness.signetindustriesltd.data.entity.Hierarchy
import com.smartbusiness.signetindustriesltd.data.entity.User

import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.*

class AuthViewModel(private val db: AppDatabase, private val sessionManager: SessionManager) : ViewModel() {

   fun signup(fullName: String, mobile: String, address: String, designation: String, password: String, confirmPassword: String, onResult: (Boolean, String) -> Unit) {

       if (fullName.isBlank() || mobile.isBlank() || address.isBlank() || password.length < 6 || password != confirmPassword || !mobile.matches(Regex("\\d{10}"))) {
           onResult(false, "Validation failed")
           return
       }

       val hashedPassword = hashPassword(password)
       val user = User(
           UUID.randomUUID().toString(),
           fullName,
           mobile,
           address,
           designation,
           hashedPassword
       )

       viewModelScope.launch {
           try {
               // 1. Check if mobile number already exists in DB
               val mobileCount = db.userDao().checkMobileExists(mobile)

               if (mobileCount > 0) {
                   // 2. Return error if duplicate found
                   onResult(false, "Mobile number already registered")
                   return@launch
               }

               // 3. Proceed with insertion if unique
               db.userDao().insertUser(user)

               val superiors = db.userDao().getUsersByDesignation(getSuperiorDesignation(designation))
               if (superiors.isNotEmpty()) {
                   val hierarchy =
                       Hierarchy(UUID.randomUUID().toString(), user.userId, superiors.first().userId)
                   db.hierarchyDao().insertHierarchy(hierarchy)
               }
               sessionManager.saveSession(user.userId, user.designation, user.fullName)
               onResult(true, "Success")

           } catch (e: Exception) {
               // Handle generic database errors (like Unique Constraint violation)
               e.printStackTrace()
               onResult(false, "Registration failed: ${e.message}")
           }
       }
   }


    fun login(mobile: String, password: String, onResult: (Boolean, String, String?) -> Unit) {
        val hashedPassword = hashPassword(password)
        viewModelScope.launch {
            val user = db.userDao().getUser(mobile, hashedPassword)

            println("Designation:: user_designation: "+user?.designation)

            if (user != null) {
                sessionManager.saveSession(user.userId, user.designation, user.fullName)
                onResult(true, "Success", user.designation)
            } else {
                onResult(false, "Invalid credentials", null)
            }
        }
    }

    private fun getSuperiorDesignation(designation: String): String {
        return when (designation) {
            "Operator" -> "Shift Engineer"
            "Shift Engineer" -> "HOD"
            "HOD" -> "Plant Head"
            "Plant Head" -> "Plant Head"
            else -> ""
        }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}*/
