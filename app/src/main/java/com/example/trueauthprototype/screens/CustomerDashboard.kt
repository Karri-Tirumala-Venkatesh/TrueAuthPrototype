package com.example.trueauthprototype.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trueauthprototype.R
import com.example.trueauthprototype.data.OrderRepository
import com.example.trueauthprototype.models.Order
import com.example.trueauthprototype.models.VerificationLog
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboard(
    customerPhone: String,
    onScanClick: (Order) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current // Add this inside the CustomerDashboard function
    val repository = remember { OrderRepository() }
    var viewMode by remember { mutableStateOf("My Orders") }
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var logs by remember { mutableStateOf<List<VerificationLog>>(emptyList()) } // NEW: For History
    var showCreateDialog by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    // Listen for data changes based on viewMode
    LaunchedEffect(customerPhone, viewMode) {
        if (viewMode == "My Orders") {
            repository.getCustomerOrders(customerPhone) { fetchedOrders ->
                orders = fetchedOrders
            }
        } else {
            repository.getLogs(customerPhone) { fetchedLogs ->
                logs = fetchedLogs
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Background Image
        Image(
            painter = painterResource(id = R.drawable.customer_page),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                if (viewMode == "My Orders") {
                    FloatingActionButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Create Order")
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(220.dp))

                // 2. Dropdown Selector
                Card(
                    modifier = Modifier
                        .width(250.dp)
                        .padding(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .clickable { expanded = true }
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = viewMode, fontWeight = FontWeight.Bold, color = Color.Black)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Black)
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.width(250.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("My Orders") },
                                onClick = { viewMode = "My Orders"; expanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("My Logs") },
                                onClick = { viewMode = "My Logs"; expanded = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Main List Content
                Box(modifier = Modifier.weight(1f)) {
                    if (viewMode == "My Orders") {
                        if (orders.isEmpty()) {
                            Text("No active orders", modifier = Modifier.align(Alignment.Center), color = Color.White)
                        } else {
                            LazyColumn {
                                items(orders) { order -> OrderItemRow(order, onScanClick) }
                            }
                        }
                    } else {
                        // NEW: Show History Logs
                        if (logs.isEmpty()) {
                            Text("No verification history", modifier = Modifier.align(Alignment.Center), color = Color.White)
                        } else {
                            LazyColumn {
                                items(logs) { log -> LogItemRow(log) }
                            }
                        }
                    }
                }

                // 4. Logout Button
                TextButton(
                    onClick = onLogout,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Text("Logout", color = Color.Blue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        if (showCreateDialog) {
            CreateOrderDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { itemName ->
                    repository.createOrder(customerPhone, itemName)
                    // ADD THE TOAST HERE:
                    android.widget.Toast.makeText(context, "Order Placed !", android.widget.Toast.LENGTH_SHORT).show()
                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
fun OrderItemRow(order: Order, onScanClick: (Order) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = order.itemName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Black)
                Text(text = "ID: ${order.orderId.takeLast(6).uppercase()}", fontSize = 14.sp, color = Color.DarkGray)
                if (order.otp.isNotEmpty()) {
                    Text("Agent is Ready", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = { onScanClick(order) },
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("SCAN", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LogItemRow(log: VerificationLog) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = log.itemName, fontWeight = FontWeight.Bold)
                Text(text = log.timestamp, fontSize = 12.sp)
            }

            // Show Tick for Success, Cross for Failure
            if (log.status == "SUCCESS") {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Green)
            } else {
                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red)
            }
        }
    }
}

@Composable
fun CreateOrderDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    val items = listOf("Laptop", "Mobile", "Camera")
    var selectedItem by remember { mutableStateOf(items[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Service Request", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Select an item for verification:", modifier = Modifier.padding(bottom = 4.dp))
                items.forEach { item ->
                    Row(
                        Modifier.fillMaxWidth().clickable { selectedItem = item }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = (selectedItem == item), onClick = { selectedItem = item })
                        Text(item, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onCreate(selectedItem) }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}