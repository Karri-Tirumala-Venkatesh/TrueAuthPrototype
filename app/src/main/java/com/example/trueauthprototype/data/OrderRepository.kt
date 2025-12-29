package com.example.trueauthprototype.data

import com.example.trueauthprototype.models.Order
import com.example.trueauthprototype.models.VerificationLog
import com.google.firebase.database.*

class OrderRepository {
    private val db = FirebaseDatabase.getInstance().getReference("orders")
    private val logDb = FirebaseDatabase.getInstance().getReference("logs")

    // 1. Modified: Initial order creation no longer generates the OTP
    fun createOrder(customerPhone: String, item: String) {
        val agents = listOf("9059011220", "9848350950")
        val assignedAgent = agents.random()
        val orderId = db.push().key ?: ""

        val newOrder = Order(
            orderId = orderId,
            itemName = item,
            customerPhone = customerPhone,
            agentPhone = assignedAgent,
            otp = "", // EMPTY initially
            timestamp = 0L // ZERO initially
        )
        db.child(orderId).setValue(newOrder)
    }

    // 2. NEW: Function for Agent to push the 14-digit security record
    fun activateSecurityHandshake(orderId: String, onComplete: (String) -> Unit) {
        // Generate 14-digit unique OTP
        val secureOtp = (1..14).map { (0..9).random() }.joinToString("")
        val currentTime = System.currentTimeMillis()

        val updates = mapOf(
            "otp" to secureOtp,
            "timestamp" to currentTime,
            "status" to "ACTIVE"
        )

        db.child(orderId).updateChildren(updates).addOnSuccessListener {
            onComplete(secureOtp)
        }
    }

    // 3. NEW: Function for Customer to validate against the 5-minute rule
    fun validateScan(scannedData: String, activeOrder: Order, onResult: (Boolean) -> Unit) {
        // Expected scannedData format: "OTP|CompanyName"
        val parts = scannedData.split("|")
        if (parts.size < 2) {
            onResult(false)
            return
        }

        val otpFromQR = parts[0]
        val companyFromQR = parts[1]

        val currentTime = System.currentTimeMillis()
        val timeElapsed = currentTime - activeOrder.timestamp
        val fiveMinutesInMillis = 5 * 60 * 1000

        // VALIDATION LOGIC
        val isCompanyValid = companyFromQR == "TrueAuthCorp"
        val isOtpMatch = otpFromQR == activeOrder.otp
        val isNotExpired = timeElapsed < fiveMinutesInMillis

        onResult(isCompanyValid && isOtpMatch && isNotExpired)
    }

    // Existing helper functions
    fun getCustomerOrders(phone: String, onResult: (List<Order>) -> Unit) {
        db.orderByChild("customerPhone").equalTo(phone).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Order::class.java) }
                onResult(list)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun getAgentOrders(phone: String, onResult: (List<Order>) -> Unit) {
        db.orderByChild("agentPhone").equalTo(phone).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Order::class.java) }
                onResult(list)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // Replaces completeOrder to handle both Green Ticks and Red Crosses
    fun logVerification(order: Order, isSuccess: Boolean, onComplete: () -> Unit) {
        val logEntry = VerificationLog(
            itemName = order.itemName,
            agentPhone = order.agentPhone,
            customerPhone = order.customerPhone,
            status = if (isSuccess) "SUCCESS" else "FAILED", // Differentiates the log
            timestamp = java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        )

        // 1. Always create a log in the 'logs' node
        logDb.push().setValue(logEntry).addOnSuccessListener {
            // 2. If it was a success, remove the order from active list
            if (isSuccess) {
                db.child(order.orderId).removeValue().addOnSuccessListener {
                    onComplete()
                }
            } else {
                // If it was a failure, keep the order active so they can try again
                onComplete()
            }
        }
    }

    // Add this inside your OrderRepository class
    fun getLogs(phone: String, onResult: (List<VerificationLog>) -> Unit) {
        logDb.orderByChild("customerPhone").equalTo(phone).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // This fetches all records from the "logs" node for this customer
                val list = snapshot.children.mapNotNull { it.getValue(VerificationLog::class.java) }
                onResult(list)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}