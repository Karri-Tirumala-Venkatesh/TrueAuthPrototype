package com.example.trueauthprototype.models

data class VerificationLog(
    val itemName: String = "",
    val agentPhone: String = "",
    val customerPhone: String = "",
    val timestamp: String = "",
    val status: String = "SUCCESS" // "SUCCESS" or "FAILED"
)