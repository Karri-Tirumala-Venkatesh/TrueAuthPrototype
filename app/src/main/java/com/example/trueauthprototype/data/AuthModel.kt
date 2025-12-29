package com.example.trueauthprototype.data // Ensure this matches your folder name

data class TrueAuthRecord(
    val otp: String = "",
    val companyUser: String = "TrueAuth_Corp",
    val licenseNo: String = "LIC-998877",
    val agentName: String = "Dummy Agent",
    val agentAadhar: String = "XXXX-XXXX-5566",
    val agentMobile: String = "9999988888",
    val customerMobile: String = "1234567890",
    val expiryTimestamp: Long = 0L
)