package com.example.trueauthprototype

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.trueauthprototype.data.LoginRepository
import com.example.trueauthprototype.screens.AgentDashboard
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.trueauthprototype.screens.CustomerDashboard
import androidx.activity.result.contract.ActivityResultContracts
import com.example.trueauthprototype.screens.LogsScreen
import com.example.trueauthprototype.screens.LoginScreen
import com.example.trueauthprototype.screens.ValidScreen
import com.example.trueauthprototype.screens.InvalidScreen
import com.example.trueauthprototype.screens.PaymentScreen
import com.example.trueauthprototype.data.SessionManager
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf


import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

// 2. Your Custom Packages (Adjust these if your package name is different)
import com.example.trueauthprototype.data.OrderRepository
import com.example.trueauthprototype.models.Order
import com.example.trueauthprototype.screens.QRScannerScreen // If you moved it to its own file

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Camera permission is required for TrueAuth", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager(this)

        val savedRole = sessionManager.getRole()
        val isLoggedIn = sessionManager.isLoggedIn()
        val initialScreen = if (isLoggedIn && savedRole != null) savedRole else "LOGIN"
        val initialPhone = sessionManager.getPhone() ?: ""

        requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)

        setContent {
            var activeOrder by remember { mutableStateOf<Order?>(null) }
            val repository = remember { OrderRepository() }
            var currentScreen by remember { mutableStateOf(initialScreen) }
            var loggedInUserPhone by remember { mutableStateOf(initialPhone) }

            Surface(color = MaterialTheme.colorScheme.background) {
                when (currentScreen) {
                    "LOGIN" -> {
                        LoginScreen(onLoginSuccess = { role, phone ->
                            loggedInUserPhone = phone
                            currentScreen = role
                        })
                    }
                    "AGENT" -> {
                        AgentDashboard(agentPhone = loggedInUserPhone, onLogout = {
                            sessionManager.clearSession()
                            currentScreen = "LOGIN"
                        })
                    }
                    "CUSTOMER" -> {
                        CustomerDashboard(
                            customerPhone = loggedInUserPhone,
                            onScanClick = { selectedOrder ->
                                activeOrder = selectedOrder
                                currentScreen = "SCANNER"
                            },
                            onLogout = {
                                sessionManager.clearSession()
                                currentScreen = "LOGIN"
                            }
                        )
                    }
                    "SCANNER" -> {
                        val context = LocalContext.current // Get context for Toasts
                        QRScannerScreen(onResult = { result ->
                            if (activeOrder != null) {
                                // Check if it's a "Fake/Irrelevant" QR first
                                if (!result.contains("|") || !result.contains("TrueAuthCorp")) {
                                    Toast.makeText(this, "Irrelevant QR Code", Toast.LENGTH_SHORT).show()
                                    // Do nothing else - no log created
                                } else {
                                    repository.validateScan(result, activeOrder!!) { isValid ->
                                        if (isValid) {
                                            repository.logVerification(activeOrder!!, true) {
                                                Toast.makeText(context, "Successfully Verified !", Toast.LENGTH_SHORT).show()
                                                currentScreen = "VALID"
                                            }
                                        } else {
                                            // Create a FAILED log because it was a TrueAuth QR, but expired/wrong OTP
                                            repository.logVerification(activeOrder!!, false) {
                                                Toast.makeText(context, "Failed to Verify !", Toast.LENGTH_SHORT).show()
                                                currentScreen = "INVALID"
                                            }
                                        }
                                    }
                                }
                            }
                        })
                    }
                    "VALID" -> {
                        val context = LocalContext.current
                        ValidScreen(

                            onPayNow = {
                                Toast.makeText(context, "Payment Successful !", Toast.LENGTH_SHORT).show()
                                currentScreen = "PAYMENT" },
                            onBack = {
                                activeOrder = null // CLEAR STATE
                                currentScreen = "CUSTOMER"
                            }
                        )
                    }
                    "INVALID" -> {
                        InvalidScreen(onBack = {
                            activeOrder = null // CLEAR STATE
                            currentScreen = "CUSTOMER"
                        })
                    }
                    "PAYMENT" -> {
                        val context = LocalContext.current
                        // Toast.makeText(context, "Payment Successful !", Toast.LENGTH_LONG).show()
                        PaymentScreen(onDone = {
                            activeOrder = null
                            currentScreen = "CUSTOMER"
                        })
                    }
                    "LOGS" -> {
                        LogsScreen(onBack = { currentScreen = "CUSTOMER" })
                    }
                }
            }
        }
    }
}



@Composable
fun CustomerPlaceholder(onLogout: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Customer Dashboard (Scanner coming next)")
        Button(onClick = onLogout) { Text("Logout") }
    }
}