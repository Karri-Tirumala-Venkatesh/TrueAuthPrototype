package com.example.trueauthprototype.data

import com.google.firebase.database.FirebaseDatabase
import java.util.UUID

class TrueAuthRepository {
    // Reference to your Firebase Realtime Database
    private val database = FirebaseDatabase.getInstance().getReference("active_sessions")

    /**
     * This function generates the 14-digit OTP, creates the record,
     * and saves it to Firebase with a 5-minute expiry.
     */
    fun generateAgentSession(customerPhone: String, onComplete: (String) -> Unit) {
        // 1. Generate a random 14-digit OTP
        val randomOTP = (10000000000000..99999999999999).random().toString()

        // 2. Set expiry time (Current time in milliseconds + 5 minutes)
        val expiryTime = System.currentTimeMillis() + (5 * 60 * 1000)

        // 3. Create the data object
        val newRecord = TrueAuthRecord(
            otp = randomOTP,
            customerMobile = customerPhone,
            expiryTimestamp = expiryTime,
            agentName = "John Doe (Agent)", // Dummy Data
            agentMobile = "9999988888"     // Dummy Data
        )

        // 4. Push to Firebase using the OTP as the unique key
        database.child(randomOTP).setValue(newRecord).addOnSuccessListener {
            // Return the OTP so we can turn it into a QR code
            onComplete(randomOTP)
        }
    }

    /**
     * This function checks if the scanned OTP exists and matches the customer
     */
    fun verifyScannedOTP(scannedOTP: String, loggedInCustomerPhone: String, onResult: (TrueAuthRecord?) -> Unit) {
        database.child(scannedOTP).get().addOnSuccessListener { snapshot ->
            val record = snapshot.getValue(TrueAuthRecord::class.java)

            // Check if record exists, hasn't expired, and matches the phone number
            if (record != null &&
                record.customerMobile == loggedInCustomerPhone &&
                System.currentTimeMillis() < record.expiryTimestamp) {
                onResult(record)
            } else {
                onResult(null) // Invalid or Expired
            }
        }
    }
}