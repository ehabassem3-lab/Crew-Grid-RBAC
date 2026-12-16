package com.example.taskmanger.features.departments.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskmanger.features.auth.domain.entities.UserEntity

@Composable
fun AssignManagerDialog(
    departmentName: String,
    candidates: List<UserEntity>,
    isLoading: Boolean,
    isAssigning: Boolean,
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Select a Manager for $departmentName"
                )

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    candidates.isEmpty() -> {
                        Text("No available Employees found.")
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 300.dp)
                        ) {
                            items(
                                items = candidates,
                                key = { it.uid }
                            ) { candidate ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedManagerId = candidate.uid
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedManagerId == candidate.uid,
                                        onClick = {
                                            selectedManagerId = candidate.uid
                                        }
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(candidate.name)
                                        Text(
                                            candidate.email,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedManagerId != null &&
                        !isLoading &&
                        !isAssigning,
                onClick = {
                    selectedManagerId?.let(onAssign)
                }
            ) {
                if (isAssigning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Assign")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isAssigning,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}
