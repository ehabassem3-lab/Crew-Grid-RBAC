package com.example.taskmanger.features.navigation.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ManagerDashboardScreen(name: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Welcome, $name!",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Manager Dashboard",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Team statistics will appear here.")
        Text("Pending tasks will appear here.")
        Text("Department progress will appear here.")
    }
}
