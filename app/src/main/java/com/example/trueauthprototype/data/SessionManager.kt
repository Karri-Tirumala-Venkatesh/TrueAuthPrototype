package com.example.trueauthprototype.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveSession(phone: String, role: String) {
        prefs.edit().apply {
            putString("user_phone", phone)
            putString("user_role", role)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun getRole(): String? = prefs.getString("user_role", null)
    fun getPhone(): String? = prefs.getString("user_phone", "")
    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}