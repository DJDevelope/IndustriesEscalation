package com.smartbusiness.industriesescalation.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_DESIGNATION = "designation"
        const val KEY_USER_NAME = "user_name" // 1. Add this key constant
    }

    /**
     * Save the user session including the ID, Designation, and Full Name.
     */
    fun saveSession(userId: String, designation: String, userName: String) {
        val editor = prefs.edit()
        editor.putString(KEY_USER_ID, userId)
        editor.putString(KEY_DESIGNATION, designation)
        editor.putString(KEY_USER_NAME, userName) // 2. Save the name
        editor.apply()
    }

    /**
     * Returns a pair of (UserId, Designation).
     */
    fun getSession(): Pair<String?, String?> {
        val userId = prefs.getString(KEY_USER_ID, null)
        val designation = prefs.getString(KEY_DESIGNATION, null)
        return Pair(userId, designation)
    }

    /**
     * 3. Add this method to retrieve the user ID.
     */
    fun getUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }

    /**
     * 4. Add this method to retrieve the user name.
     */
    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, null)
    }

    /**
     * Clear the session on logout.
     */
    fun clearSession() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}

/*
package com.smartbusiness.signetindustriesltd.data


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

class SessionManager(private val context: Context) {
    private val USER_ID_KEY = stringPreferencesKey("user_id")
    private val DESIGNATION_KEY = stringPreferencesKey("designation")

    suspend fun saveSession(userId: String, designation: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
            preferences[DESIGNATION_KEY] = designation
        }
    }

    fun getSession(): Pair<String?, String?> {
        return runBlocking {
            val preferences = context.dataStore.data.first()
            Pair(preferences[USER_ID_KEY], preferences[DESIGNATION_KEY])
        }
    }


    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
*/
