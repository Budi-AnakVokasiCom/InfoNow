package com.example.infonow.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private var prefs: SharedPreferences = context.getSharedPreferences("InfoNowPrefs", Context.MODE_PRIVATE)

    companion object {
        const val USER_FULL_NAME = "user_full_name"
        const val USER_USERNAME = "user_username"
        const val USER_PASSWORD = "user_password"
        const val IS_LOGGED_IN = "is_logged_in"
    }

    fun registerUser(fullName: String, username: String, password: String) {
        val editor = prefs.edit()
        editor.putString(USER_FULL_NAME, fullName)
        editor.putString(USER_USERNAME, username)
        editor.putString(USER_PASSWORD, password)
        editor.apply()
    }

    fun loginUser(username: String, password: String): Boolean {
        if (username.isBlank() || password.isBlank()) {
            return false
        }

        val savedUsername = prefs.getString(USER_USERNAME, null)
        val savedPassword = prefs.getString(USER_PASSWORD, null)

        val isValid = username.equals(savedUsername, ignoreCase = true) && password == savedPassword
        
        if (isValid) {
            val editor = prefs.edit()
            editor.putBoolean(IS_LOGGED_IN, true)
            editor.apply()
        }
        return isValid
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGGED_IN, false)
    }

    fun logoutUser() {
        val editor = prefs.edit()
        editor.putBoolean(IS_LOGGED_IN, false)
        editor.apply()
    }
}
