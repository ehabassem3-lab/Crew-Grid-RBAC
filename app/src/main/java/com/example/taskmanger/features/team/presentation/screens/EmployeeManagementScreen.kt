package com.example.taskmanger.features.team.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.team.presentation.events.EmployeeManagementEvent
import com.example.taskmanger.features.team.presentation.viewmodel.EmployeeManagementViewModel
import com.example.taskmanger.features.utilities.Resources

@Composable
fun EmployeeManagementScreen(
    viewModel: EmployeeManagementViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val departmentId = state.departmentId

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Column {
                Text(
                    text = "My Team",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Manage employees in your department.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // =========================
        // Department Team
        // =========================

        item {
            Text(
                text = "Department Employees",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        when (val result = state.departmentEmployees) {

            Resources.Idle,
            Resources.Loading -> {
                item {
                    LoadingContent()
                }
            }

            is Resources.Success -> {
                val employees = result.data.orEmpty()

                if (employees.isEmpty()) {
                    item {
                        EmptyContent(
                            message = "No employees assigned to your department yet."
                        )
                    }
                } else {
                    items(
                        items = employees,
                        key = { it.uid }
                    ) { employee ->
                        EmployeeCard(employee = employee)
                    }
                }
            }

            is Resources.Error -> {
                item {
                    ErrorContent(
                        message = result.message
                            ?: "Failed to load department employees.",
                        onRetry = {
                            departmentId?.let {
                                viewModel.doAction(
                                    EmployeeManagementEvent.LoadDepartmentEmployees(it)
                                )
                            }
                        }
                    )
                }
            }
        }

        item {
            HorizontalDivider()

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Available Employees",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Assign unassigned employees to your department.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // =========================
        // Available Employees
        // =========================

        when (val result = state.availableEmployees) {

            Resources.Idle,
            Resources.Loading -> {
                item {
                    LoadingContent()
                }
            }

            is Resources.Success -> {
                val employees = result.data.orEmpty()

                if (employees.isEmpty()) {
                    item {
                        EmptyContent(
                            message = "There are no unassigned employees available."
                        )
                    }
                } else {
                    items(
                        items = employees,
                        key = { it.uid }
                    ) { employee ->

                        AvailableEmployeeCard(
                            employee = employee,
                            isAssigning = state.assigningEmployeeId == employee.uid, onAssign = {
                                departmentId?.let {
                                    viewModel.doAction(
                                        EmployeeManagementEvent.AssignEmployee(
                                            employeeId = employee.uid,
                                            departmentId = it
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
            }

            is Resources.Error -> {
                item {
                    ErrorContent(
                        message = result.message
                            ?: "Failed to load available employees.",
                        onRetry = {
                            departmentId?.let {
                                viewModel.doAction(
                                    EmployeeManagementEvent.LoadAvailableEmployees(it)
                                )
                            }
                        }
                    )
                }
            }
        }

        // =========================
        // Assignment Result
        // =========================

        when (val result = state.assignEmployee) {

            is Resources.Success -> {
                item {
                    Text(
                        text = "Employee assigned successfully!",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            is Resources.Error -> {
                item {
                    Text(
                        text = result.message
                            ?: "Failed to assign employee.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Resources.Idle,
            Resources.Loading -> Unit
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// =================================
// Employee Card
// =================================

@Composable
private fun EmployeeCard(
    employee: UserEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = employee.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = employee.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Employee",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// =================================
// Available Employee Card
// =================================

@Composable
private fun AvailableEmployeeCard(
    employee: UserEntity,
    isAssigning: Boolean,
    onAssign: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = employee.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = employee.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onAssign,
                enabled = !isAssigning
            ) {
                if (isAssigning) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Assign")
                }
            }
        }
    }
}

// =================================
// Loading
// =================================

@Composable
private fun LoadingContent() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator()
    }
}

// =================================
// Empty Content
// =================================

@Composable
private fun EmptyContent(
    message: String
) {
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}

// =================================
// Error Content
// =================================

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = onRetry) {
            Text("Retry")
        }
    }
}
