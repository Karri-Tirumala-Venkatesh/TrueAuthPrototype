package com.example.trueauthprototype.data

import androidx.compose.runtime.mutableStateListOf

object LogsRepository {
    // A thread-safe list to hold our verification history
    private val _logs = mutableStateListOf<VerificationLog>()
    val logs: List<VerificationLog> get() = _logs

    fun addLog(log: VerificationLog) {
        _logs.add(0, log) // Adds new logs to the top of the list
    }
}