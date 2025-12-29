package com.example.trueauthprototype.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trueauthprototype.data.LogsRepository

@Composable
fun LogsScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Verification History", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onBack) { Text("Close") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (LogsRepository.logs.isEmpty()) {
            Text("No verifications yet.", modifier = Modifier.padding(top = 20.dp))
        } else {
            LazyColumn {
                items(LogsRepository.logs) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = log.agentName, style = MaterialTheme.typography.titleMedium)
                            Text(text = "Company: ${log.company}", style = MaterialTheme.typography.bodySmall)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = log.agentPhone, style = MaterialTheme.typography.bodyMedium)
                                Text(text = log.timestamp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}