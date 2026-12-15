package com.example.taskmanger.features.navigation.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

private val employeeItems = listOf(
    BottomNavItem("home", "Home", Icons.Default.Home),
    BottomNavItem("tasks", "My Tasks", Icons.Default.AssignmentInd),
    BottomNavItem("notifications", "Notifications", Icons.Default.Notifications),
    BottomNavItem("profile", "Profile", Icons.Default.Person)
)

private val managerItems = listOf(
    BottomNavItem("dashboard", "Dashboard", Icons.Default.Dashboard),
    BottomNavItem("team", "My Team", Icons.Default.Group),
    BottomNavItem("tasks", "Tasks", Icons.Default.AssignmentInd),
    BottomNavItem("notifications", "Notifications", Icons.Default.Notifications),
    BottomNavItem("profile", "Profile", Icons.Default.Person)
)

@Composable
fun AppBottomBar(
    isManager: Boolean,
    selectedRoute: String,
    onItemSelected: (String) -> Unit
) {
    val items = if (isManager) managerItems else employeeItems

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = selectedRoute == item.route,
                onClick = {
                    onItemSelected(item.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(item.title)
                },
                alwaysShowLabel = true
            )
        }
    }
}
