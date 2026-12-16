package com.example.taskmanger.features.navigation.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthState
import com.example.taskmanger.features.departments.presentation.screens.DepartmentsScreen
import com.example.taskmanger.features.departments.presentation.screens.ManagerDashboardScreen
import com.example.taskmanger.features.director.presentation.screens.DirectorDashboardScreen
import com.example.taskmanger.features.navigation.presentation.components.AppBottomBar
import com.example.taskmanger.features.navigation.presentation.screens.EmployeeHomeScreen
import com.example.taskmanger.features.navigation.presentation.screens.HomeScreen
import com.example.taskmanger.features.navigation.presentation.screens.TasksScreen
import com.example.taskmanger.features.navigation.presentation.screens.TeamScreen
import com.example.taskmanger.features.navigation.presentation.screens.NotificationsScreen
import com.example.taskmanger.features.team.presentation.screens.EmployeeManagementScreen
import com.example.taskmanger.features.utilities.Resources

@Composable
fun AppMainScreen(
    state: AuthState,
    onLogout: () -> Unit
) {
    val user = (state.user as? Resources.Success)?.data

    if (user == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (state.user is Resources.Loading) {
                CircularProgressIndicator()
            } else {
                Text("Unable to load your profile.")
            }
        }
        return
    }

    val isManager = user.role == UserRole.MANAGER
    val isDirector = user.role == UserRole.DIRECTOR

    val startRoute = when (user.role) {
        UserRole.DIRECTOR -> "director_dashboard"
        UserRole.MANAGER -> "dashboard"
        UserRole.EMPLOYEE -> "home"
    }

    var selectedRoute by remember(user.uid, user.role) {
        mutableStateOf(startRoute)
    }

    Scaffold(
        bottomBar = {
            AppBottomBar(
                isManager = isManager,
                isDirector = isDirector,
                selectedRoute = selectedRoute,
                onItemSelected = { selectedRoute = it }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedRoute) {

                "director_dashboard" -> {
                    DirectorDashboardScreen(
                        name = user.name,
                        onDepartmentsClick = {
                            selectedRoute = "departments"
                        },
                        onManagersClick = {
                            selectedRoute = "managers"
                        },
                        onTasksClick = {
                            selectedRoute = "organization_tasks"
                        }
                    )
                }

                "departments" -> DepartmentsScreen()

                "managers" -> {
                    Text("Managers screen coming next.")
                }

                "organization_tasks" -> {
                    Text("Organization tasks screen coming soon.")
                }

                "home" -> {
                    EmployeeHomeScreen(name = user.name)
                }

                "dashboard" -> {
                    ManagerDashboardScreen()
                }

                "tasks" -> {
                    TasksScreen(user = user)
                }

                "team" -> {
                    EmployeeManagementScreen()
                }

                "notifications" -> {
                    NotificationsScreen()
                }

                "profile" -> {
                    HomeScreen(
                        state = state,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
