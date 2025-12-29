package com.example.trueauthprototype.models

data class Order(
    val orderId: String = "",
    val itemName: String = "",
    val customerPhone: String = "",
    val agentPhone: String = "",
    val status: String = "PENDING",
    val otp: String = "",             // This will now hold the 14-digit OTP
    val timestamp: Long = 0L,         // The exact time the Agent pushed the QR
    val companyName: String = "TrueAuthCorp",
    val companyLicense: String = "TA-LIC-99210"
)