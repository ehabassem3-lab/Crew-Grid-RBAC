package com.example.taskmanger.features.departments.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthViewModel
import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.presentation.viewmodel.ManagerDashboardEvent
import com.example.taskmanger.features.departments.presentation.viewmodel.ManagerDashboardViewModel
import com.example.taskmanger.features.utilities.Resources

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerDashboardScreen(
    viewModel: ManagerDashboardViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),

    onEmployeesClick: () -> Unit = {},
    onTasksClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val authState = authViewModel.state.collectAsStateWithLifecycle().value
    val user = (authState.user as? Resources.Success)?.data

    LaunchedEffect(user?.departmentId) {
        user?.departmentId?.let { departmentId ->
            viewModel.doAction(
                ManagerDashboardEvent.LoadDepartmentById(departmentId)
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Manager Dashboard")
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.doAction(
                                ManagerDashboardEvent.LoadDepartmentById(
                                    user?.departmentId ?: ""
                                )
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Welcome, Manager!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            when (val result = state.department) {

                Resources.Idle,
                Resources.Loading -> {
                    LoadingDepartment()
                }

                is Resources.Error -> {
                    ErrorDepartment(
                        message = result.message ?: "Failed to load department",
                        onRetry = {
                            viewModel.doAction(ManagerDashboardEvent.Refresh)
                        }
                    )
                }

                is Resources.Success -> {
                    result.data?.let { department ->
                        ManagerDepartmentCard(
                            department = department
                        )
                    } ?: ErrorDepartment(
                        message = "Department information is unavailable",
                        onRetry = {
                            viewModel.doAction(ManagerDashboardEvent.Refresh)
                        }
                    )
                }
            }

            DashboardActionCard(
                title = "Employees",
                description = "View and manage employees in your department",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null
                    )
                },
                onClick = onEmployeesClick
            )

            DashboardActionCard(
                title = "Task Management",
                description = "Create tasks and assign them to employees",
                icon = {
                    Icon(
                        imageVector = Icons.Default.TaskAlt,
                        contentDescription = null
                    )
                },
                onClick = onTasksClick
            )
        }
    }
}

// =====================================================
// Department Card
// =====================================================

@Composable
private fun ManagerDepartmentCard(
    department: DepartmentEntity
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "My Department",
                    modifier = Modifier.padding(start = 10.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = department.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (department.description.isNotBlank()) {
                Text(
                    text = department.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Department ID: ${department.id}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =====================================================
// Dashboard Action Card
// =====================================================

@Composable
private fun DashboardActionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick = onClick
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            icon()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {

                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// =====================================================
// Loading
// =====================================================

@Composable
private fun LoadingDepartment() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        CircularProgressIndicator()

        Spacer(modifier = Modifier.height(12.dp))

        Text("Loading your department...")
    }
}

// =====================================================
// Error
// =====================================================

@Composable
private fun ErrorDepartment(
    message: String,
    onRetry: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}
