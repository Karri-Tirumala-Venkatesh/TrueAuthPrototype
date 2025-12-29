package com.example.trueauthprototype.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trueauthprototype.R
import com.example.trueauthprototype.data.OrderRepository
import com.example.trueauthprototype.data.QRGenerator
import com.example.trueauthprototype.models.Order

@Composable
fun AgentDashboard(agentPhone: String, onLogout: () -> Unit) {
    val repository = remember { OrderRepository() }
    var assignedOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var selectedOrder by remember { mutableStateOf<Order?>(null) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isGenerating by remember { mutableStateOf(false) } // NEW: Loading state

    LaunchedEffect(agentPhone) {
        repository.getAgentOrders(agentPhone) { list ->
            assignedOrders = list
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.agent_page),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(140.dp))
            Text("Assigned Deliveries", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Text("Agent ID: $agentPhone", fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (assignedOrders.isEmpty()) {
                    Text("No pending deliveries", modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn {
                        items(assignedOrders) { order ->
                            AgentOrderCard(order) {
                                // NEW LOGIC: Push to Firebase FIRST, then show QR
                                isGenerating = true
                                repository.activateSecurityHandshake(order.orderId) { newOtp ->
                                    // Encrypt QR with OTP and Company Name
                                    qrBitmap = QRGenerator.generateQRCode("$newOtp|TrueAuthCorp")
                                    selectedOrder = order
                                    isGenerating = false
                                }
                            }
                        }
                    }
                }
            }

            // Optional: Show a progress bar while the database is updating
            if (isGenerating) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }

            TextButton(onClick = onLogout) {
                Text("Logout", color = Color.Blue, fontWeight = FontWeight.Bold)
            }
        }

        if (selectedOrder != null && qrBitmap != null) {
            AlertDialog(
                onDismissRequest = {
                    selectedOrder = null
                    qrBitmap = null
                },
                confirmButton = {
                    Button(onClick = {
                        selectedOrder = null
                        qrBitmap = null
                    }) { Text("Close") }
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Item: ${selectedOrder?.itemName}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Security session expires in 5 mins", fontSize = 12.sp, color = Color.Red)

                        Spacer(modifier = Modifier.height(16.dp))

                        Card(elevation = CardDefaults.cardElevation(4.dp)) {
                            Image(
                                bitmap = qrBitmap!!.asImageBitmap(),
                                contentDescription = "QR Code",
                                modifier = Modifier.size(220.dp).padding(10.dp)
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun AgentOrderCard(order: Order, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onClick() },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = order.itemName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(text = "To: ${order.customerPhone}", fontSize = 14.sp, color = Color.Gray)
            }
            Text("Generate QR", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
        }
    }
}