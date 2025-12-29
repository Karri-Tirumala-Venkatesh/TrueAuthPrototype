package com.example.trueauthprototype.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.trueauthprototype.R

@Composable
fun ValidScreen(onPayNow: () -> Unit, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.validated_page), // Ensure you added login_bg to res/drawable
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(350.dp))

            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onPayNow) { Text("Proceed to Pay") }
        }
    }
}

@Composable
fun InvalidScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.invalid_page), // Ensure you added login_bg to res/drawable
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(350.dp))

            Spacer(modifier = Modifier.height(32.dp))
            Text("Invalid or Expired QR", color = Color.Red)
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onBack) { Text("Go Back") }
        }
    }
}

@Composable
fun PaymentScreen(onDone: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.payment_page), // Ensure you added login_bg to res/drawable
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(350.dp))

            Spacer(modifier = Modifier.height(32.dp))
            // Simulate a payment button
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("Return Home")
            }
        }
    }
}