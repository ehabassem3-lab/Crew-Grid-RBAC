package com.example.taskmanger.features.navigation.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EmployeeHomeScreen(name: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Hello, $name!",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Welcome back to Task Manager.",
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = "Your tasks and daily progress will appear here."
        )
    }
}
