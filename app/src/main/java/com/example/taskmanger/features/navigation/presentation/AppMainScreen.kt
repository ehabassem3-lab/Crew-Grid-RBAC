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
import com.example.taskmanger.features.navigation.presentation.components.AppBottomBar
import com.example.taskmanger.features.navigation.presentation.screens.EmployeeHomeScreen
import com.example.taskmanger.features.navigation.presentation.screens.HomeScreen
import com.example.taskmanger.features.navigation.presentation.screens.ManagerDashboardScreen
import com.example.taskmanger.features.navigation.presentation.screens.TasksScreen
import com.example.taskmanger.features.navigation.presentation.screens.TeamScreen
import com.example.taskmanger.features.navigation.presentation.screens.NotificationsScreen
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

    var selectedRoute by remember(user.uid, isManager) {
        mutableStateOf(
            if (isManager) "dashboard" else "home"
        )
    }

    Scaffold(
        bottomBar = {
            AppBottomBar(
                isManager = isManager,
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

                "home" -> {
                    EmployeeHomeScreen(name = user.name)
                }

                "dashboard" -> {
                    ManagerDashboardScreen(name = user.name)
                }

                "tasks" -> {
                    TasksScreen(user = user)
                }

                "team" -> {
                    TeamScreen()
                }

                "notifications" -> {
                    NotificationsScreen()
                }

                "profile" -> {
                    HomeScreen(
                        state,
                        onLogout
                    )
                }
            }
        }
    }
}
