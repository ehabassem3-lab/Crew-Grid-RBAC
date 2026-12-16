package com.example.taskmanger.features.navigation.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun AppBottomBar(
    isManager: Boolean,
    isDirector: Boolean,
    selectedRoute: String,
    onItemSelected: (String) -> Unit
) {
    val items = when {
        isDirector -> listOf(
            BottomNavItem(
                "director_dashboard",
                "Dashboard",
                Icons.Default.Dashboard
            ),
            BottomNavItem(
                "departments",
                "Departments",
                Icons.Default.Business
            ),
            BottomNavItem(
                "managers",
                "Managers",
                Icons.Default.Groups
            ),
            BottomNavItem(
                "organization_tasks",
                "Tasks",
                Icons.Default.Task
            ),
            BottomNavItem(
                "profile",
                "Profile",
                Icons.Default.Person
            )
        )

        isManager -> listOf(
            BottomNavItem("dashboard", "Dashboard", Icons.Default.Dashboard),
            BottomNavItem("team", "My Team", Icons.Default.Groups),
            BottomNavItem("tasks", "Tasks", Icons.Default.Task),
            BottomNavItem("notifications", "Notifications", Icons.Default.Notifications),
            BottomNavItem("profile", "Profile", Icons.Default.Person)
        )

        else -> listOf(
            BottomNavItem("home", "Home", Icons.Default.Home),
            BottomNavItem("tasks", "My Tasks", Icons.Default.Task),
            BottomNavItem("notifications", "Notifications", Icons.Default.Notifications),
            BottomNavItem("profile", "Profile", Icons.Default.Person)
        )
    }

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = selectedRoute == item.route,
                onClick = { onItemSelected(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(item.title)
                }
            )
        }
    }
}
