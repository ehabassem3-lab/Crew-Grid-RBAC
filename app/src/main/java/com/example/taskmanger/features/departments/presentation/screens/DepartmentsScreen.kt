package com.example.taskmanger.features.departments.presentation.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.presentation.viewmodel.ManagerAssignmentEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.ManagerAssignmentViewModel

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.presentation.viewmodel.DepartmentEvent
import com.example.taskmanger.features.departments.presentation.viewmodel.DepartmentViewModel

import com.example.taskmanger.features.utilities.Resources

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentsScreen(
    viewModel: DepartmentViewModel = hiltViewModel(),
    managerViewModel: ManagerAssignmentViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsState()
    val managerState by managerViewModel.state.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedDepartment by remember {
        mutableStateOf<DepartmentEntity?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.doAction(DepartmentEvent.ObserveDepartments)
    }

    LaunchedEffect(managerState.successMessage) {
        if (managerState.successMessage != null) {
            selectedDepartment = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Departments") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create department"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (val result = state.departments) {

                Resources.Idle,
                Resources.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is Resources.Error -> {
                    Text(
                        text = result.message ?: "Failed to load departments",
                        modifier = Modifier.padding(16.dp)
                    )
                }

                is Resources.Success -> {

                    val departments = result.data ?: emptyList()

                    Text(
                        text = "Total departments: ${departments.size}",
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.Bold
                    )

                    if (departments.isEmpty()) {
                        Text(
                            text = "No departments created yet.",
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            items(
                                items = departments,
                                key = { it.id }
                            ) { department ->

                                DepartmentCard(
                                    department = department,
                                    onAssignManager = {
                                        selectedDepartment = department

                                        managerViewModel.doAction(
                                            ManagerAssignmentEvent.ClearMessages
                                        )

                                        managerViewModel.doAction(
                                            ManagerAssignmentEvent.LoadAvailableManagers
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateDepartmentDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, description ->

                viewModel.doAction(
                    DepartmentEvent.CreateDepartment(
                        name = name,
                        description = description
                    )
                )

                showCreateDialog = false
            }
        )
    }

    selectedDepartment?.let { department ->

        val managers = when (val result = managerState.availableManagers) {
            is Resources.Success -> result.data ?: emptyList()
            else -> emptyList()
        }

        AssignManagerDialog(
            departmentName = department.name,
            managers = managers,
            isLoading = managerState.availableManagers is Resources.Loading,
            isAssigning = managerState.assignment is Resources.Loading,
            errorMessage = managerState.errorMessage,
            onDismiss = {
                if (managerState.assignment !is Resources.Loading) {
                    selectedDepartment = null
                }
            },
            onAssign = { managerId ->

                managerViewModel.doAction(
                    ManagerAssignmentEvent.AssignManager(
                        managerId = managerId,
                        departmentId = department.id
                    )
                )
            }
        )
    }
}

// =====================================================
// Department Card
// =====================================================

@Composable
fun DepartmentCard(
    department: DepartmentEntity,
    onAssignManager: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {

                    Text(
                        text = department.name,
                        fontWeight = FontWeight.Bold
                    )

                    if (department.description.isNotBlank()) {
                        Text(
                            text = department.description
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null
                )

                Text(
                    text = if (department.managerId == null) {
                        "No manager assigned"
                    } else {
                        "Manager ID: ${department.managerId}"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
            }

            if (department.managerId == null) {

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onAssignManager,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Assign Manager")
                }
            }
        }
    }
}

// =====================================================
// Create Department Dialog
// =====================================================

@Composable
fun CreateDepartmentDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Create Department")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Department name") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(name.trim(), description.trim())
                },
                enabled = name.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// =====================================================
// Assign Manager Dialog
// =====================================================

@Composable
fun AssignManagerDialog(
    departmentName: String,
    managers: List<UserEntity>,
    isLoading: Boolean,
    isAssigning: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onAssign: (String) -> Unit
) {

    var selectedManagerId by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = {
            if (!isAssigning) onDismiss()
        },
        title = {
            Text("Assign Manager")
        },
        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text("Select a manager for $departmentName")

                when {

                    isLoading -> {
                        CircularProgressIndicator()
                    }

                    managers.isEmpty() -> {
                        Text("No available employees to assign as managers.")
                    }

                    else -> {

                        LazyColumn(
                            modifier = Modifier.height(250.dp)
                        ) {

                            items(
                                items = managers,
                                key = { it.uid }
                            ) { manager ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    RadioButton(
                                        selected = selectedManagerId == manager.uid,
                                        onClick = {
                                            selectedManagerId = manager.uid
                                        },
                                        enabled = !isAssigning
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 8.dp)
                                    ) {

                                        Text(
                                            text = manager.name,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = manager.email
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedManagerId?.let(onAssign)
                },
                enabled = selectedManagerId != null &&
                        !isLoading &&
                        !isAssigning
            ) {
                if (isAssigning) {
                    CircularProgressIndicator()
                } else {
                    Text("Assign")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isAssigning
            ) {
                Text("Cancel")
            }
        }
    )
}
