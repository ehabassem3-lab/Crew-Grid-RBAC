package com.example.taskmanger.features.director.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DirectorDashboardScreen(
    name: String,
    onDepartmentsClick: () -> Unit,
    onManagersClick: () -> Unit,
    onTasksClick: () -> Unit
) {
    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Text(
                text = "Director Dashboard",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Welcome, $name",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Organization Management",
                style = MaterialTheme.typography.titleLarge
            )

            DirectorActionCard(
                title = "Departments",
                description = "Create and manage organization departments.",
                icon = {
                    Icon(Icons.Default.Business, contentDescription = null)
                },
                onClick = onDepartmentsClick
            )

            DirectorActionCard(
                title = "Managers",
                description = "Assign managers to departments.",
                icon = {
                    Icon(Icons.Default.Groups, contentDescription = null)
                },
                onClick = onManagersClick
            )

            DirectorActionCard(
                title = "All Tasks",
                description = "Monitor tasks across the organization.",
                icon = {
                    Icon(Icons.Default.Task, contentDescription = null)
                },
                onClick = onTasksClick
            )
        }
    }
}

@Composable
private fun DirectorActionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            icon()

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
