package com.example.taskmanger.features.navigation.presentation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.chat.presentation.screens.ChatRoomScreen
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthState
import com.example.taskmanger.features.chat.presentation.screens.ChatUsersScreen
import com.example.taskmanger.features.chat.presentation.screens.ChatsScreen
import com.example.taskmanger.features.chat.presentation.screens.CreateGroupScreen
import com.example.taskmanger.features.departments.presentation.screens.DepartmentsScreen
import com.example.taskmanger.features.departments.presentation.screens.ManagerDashboardScreen
import com.example.taskmanger.features.director.presentation.screens.DirectorDashboardScreen
import com.example.taskmanger.features.director.presentation.screens.OrganizationTasksScreen
import com.example.taskmanger.features.navigation.presentation.components.AppBottomBar
import com.example.taskmanger.features.navigation.presentation.screens.EmployeeHomeScreen
import com.example.taskmanger.features.navigation.presentation.screens.ProfileScreen
import com.example.taskmanger.features.notifications.presentation.screens.NotificationsScreen
import com.example.taskmanger.features.tasks.presentation.screens.TasksScreen
import com.example.taskmanger.features.team.presentation.screens.EmployeeManagementScreen
import com.example.taskmanger.features.team.presentation.screens.ManagersScreen
import com.example.taskmanger.features.utilities.Resources

/** Which way the next screen should travel in. */
private enum class NavDirection { Forward, Backward }

/** Left-to-right order of top-level tabs, used to decide slide direction. */
private val TabOrder = listOf(
    "director_dashboard", "dashboard", "home",
    "departments", "managers", "organization_tasks",
    "tasks", "team", "notifications", "profile",
    "chats", "chat_users", "chat_room", "create_group"
)

private val KnownRoutes = TabOrder.toSet()

private const val EnterMs = 340
private const val ExitMs = 220

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppMainScreen(
    state: AuthState,
    onLogout: () -> Unit,
    onRetry: (() -> Unit)? = null,
) {
    // Navigation state is declared BEFORE the loading/error early return below. If it lived after
    // it, any moment where the profile reads as Loading (which can happen when the activity is
    // recreated by rotation or a dark-mode switch) would drop it and send you back to the first tab.
    var savedStack by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var stackOwner by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var direction by remember { mutableStateOf(NavDirection.Forward) }
    var showChatSheet by rememberSaveable {
        mutableStateOf(false)
    }

    val user = (state.user as? Resources.Success)?.data

    if (user == null) {
        ProfileGate(
            isLoading = state.user is Resources.Loading,
            onRetry = onRetry,
            onLogout = onLogout
        )
        return
    }
    val chatViewModel: ChatViewModel = hiltViewModel()
    val chatState by chatViewModel.state.collectAsState()

    val isManager = user.role == UserRole.MANAGER
    val isDirector = user.role == UserRole.DIRECTOR

    val startRoute = when (user.role) {
        UserRole.DIRECTOR -> "director_dashboard"
        UserRole.MANAGER -> "dashboard"
        UserRole.EMPLOYEE -> "home"
    }

    // A different user (login or logout) starts at their home screen. A recreated activity
    // for the same user keeps its place.
    LaunchedEffect(user.uid) {
        if (stackOwner != user.uid) {
            stackOwner = user.uid
            savedStack = arrayListOf(startRoute)
            pendingTaskId = null
        }
    }

    fun currentStack(): List<String> = savedStack.ifEmpty { listOf(startRoute) }

    val backStack = currentStack()
    val selectedRoute = backStack.last()
    val haptics = LocalHapticFeedback.current

    // Switching tabs replaces the stack.
    fun selectTab(route: String) {
        // Read the live stack here; a captured value can be stale by the time a tap arrives.
        val stack = currentStack()
        val current = stack.last()
        if (route == current && stack.size == 1) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        direction = if (TabOrder.indexOf(route) >= TabOrder.indexOf(current))
            NavDirection.Forward else NavDirection.Backward
        savedStack = arrayListOf(route)
    }

    // Drilling into a detail screen pushes onto the stack.
    fun push(route: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        direction = NavDirection.Forward
        savedStack = ArrayList(currentStack() + route)
    }

    fun pop() {
        direction = NavDirection.Backward
        val stack = currentStack()
        savedStack = if (stack.size > 1) ArrayList(stack.dropLast(1)) else arrayListOf(startRoute)
    }

    // Back from any screen goes up one level, then to the home tab, then leaves the app.
    BackHandler(enabled = backStack.size > 1 || selectedRoute != startRoute) { pop() }

    // The whole shell eases in once, when the profile first loads.
    val shellVisible = remember { MutableTransitionState(false).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = shellVisible,
        enter = fadeIn(tween(420)) + scaleIn(
            tween(420, easing = FastOutSlowInEasing),
            initialScale = 0.97f
        )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
                            MaterialTheme.colorScheme.background
                        ),
                        endY = 900f
                    )
                ),
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showChatSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Open chats"
                    )
                }
            },
            bottomBar = {
                AppBottomBar(
                    isManager = isManager,
                    isDirector = isDirector,
                    selectedRoute = selectedRoute,
                    onItemSelected = { route -> selectTab(route) }
                )
            }
        ) { innerPadding ->

            AnimatedContent(
                targetState = selectedRoute,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                transitionSpec = {
                    val sign = if (direction == NavDirection.Forward) 1 else -1
                    val enter = slideInHorizontally(
                        tween(EnterMs, easing = FastOutSlowInEasing)
                    ) { full -> sign * full / 5 } + fadeIn(tween(EnterMs, delayMillis = 60))
                    val exit = slideOutHorizontally(
                        tween(ExitMs, easing = FastOutSlowInEasing)
                    ) { full -> -sign * full / 8 } + fadeOut(tween(ExitMs))
                    (enter togetherWith exit).using(SizeTransform(clip = false))
                },
                label = "screen_transition"
            ) { requestedRoute ->
                // Unknown routes fall back to this role's start screen instead of going blank.
                val route = if (requestedRoute in KnownRoutes) requestedRoute else startRoute
                when (route) {
                    "director_dashboard" -> DirectorDashboardScreen(
                        name = user.name,
                        onDepartmentsClick = { push("departments") },
                        onManagersClick = { push("managers") },
                        onTasksClick = { push("organization_tasks") }
                    )

                    "departments" -> DepartmentsScreen()

                    "managers" -> ManagersScreen()

                    "organization_tasks" -> OrganizationTasksScreen(
                        director = user,
                        onBack = ::pop
                    )

                    "home" -> EmployeeHomeScreen(name = user.name)
                    "dashboard" -> ManagerDashboardScreen(
                        onEmployeesClick = { selectTab("team") },
                        onTasksClick = { selectTab("tasks") }
                    )

                    "tasks" -> TasksScreen(
                        user = user,
                        targetTaskId = pendingTaskId,
                        onTargetTaskHandled = { pendingTaskId = null }
                    )

                    "team" -> EmployeeManagementScreen()
                    "notifications" -> NotificationsScreen(
                        onTaskClick = { taskId ->
                            pendingTaskId = taskId
                            selectTab("tasks")
                        }
                    )

                    "profile" -> ProfileScreen()
                    "chats" -> ChatsScreen(
                        currentUserId = user.uid,
                        onChatClick = { chat ->
                            chatViewModel.doAction(ChatEvent.SelectChat(chat))
                            push("chat_room")
                        },
                        onBack = ::pop,
                        viewModel = chatViewModel
                    )

                    "chat_users" -> ChatUsersScreen(
                        currentUserId = user.uid,
                        onBack = ::pop,
                        onChatCreated = {
                            push("chat_room")
                        },
                        viewModel = chatViewModel
                    )

                    "chat_room" -> {
                        val selectedChat = chatState.selectedChat

                        if (selectedChat != null) {
                            ChatRoomScreen(
                                chat = selectedChat,
                                currentUserId = user.uid,
                                currentUserRole = user.role.name,
                                onBack = ::pop,
                                viewModel = chatViewModel
                            )
                        } else {
                            ComingSoonScreen(
                                title = "No Conversation",
                                message = "Select a conversation to start messaging.",
                                onBack = ::pop
                            )
                        }
                    }

                    "create_group" -> CreateGroupScreen(
                        currentUserId = user.uid,
                        currentUserRole = user.role.name,
                        onBack = ::pop,
                        onGroupCreated = {
                            push("chat_room")
                        },
                        viewModel = chatViewModel
                    )
                }
            }
        }
        if (showChatSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showChatSheet = false
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Messages",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 20.dp,
                            vertical = 12.dp
                        )
                    )

                    ListItem(
                        headlineContent = {
                            Text("My Conversations")
                        },
                        supportingContent = {
                            Text("Continue your existing conversations")
                        },
                        leadingContent = {
                            Icon(Icons.Default.Chat, contentDescription = null)
                        },
                        modifier = Modifier.clickable {
                            showChatSheet = false
                            push("chats")
                        }
                    )

                    ListItem(
                        headlineContent = {
                            Text("New Private Chat")
                        },
                        supportingContent = {
                            Text("Find and message another user")
                        },
                        leadingContent = {
                            Icon(Icons.Default.PersonSearch, contentDescription = null)
                        },
                        modifier = Modifier.clickable {
                            showChatSheet = false
                            push("chat_users")
                        }
                    )

                    ListItem(
                        headlineContent = {
                            Text("Create Group")
                        },
                        supportingContent = {
                            Text("Start a group conversation")
                        },
                        leadingContent = {
                            Icon(Icons.Default.GroupAdd, contentDescription = null)
                        },
                        modifier = Modifier.clickable {
                            showChatSheet = false
                            push("create_group")
                        }
                    )
                }
            }
        }
    }
}

/** Loading and failure states shown before the profile is available. */
@Composable
private fun ProfileGate(
    isLoading: Boolean,
    onRetry: (() -> Unit)?,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = isLoading,
            animationSpec = tween(300),
            label = "gate_crossfade"
        ) { loading ->
            if (loading) LoadingPulse() else ProfileError(onRetry, onLogout)
        }
    }
}

@Composable
private fun LoadingPulse() {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val glow by pulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(96.dp)
                    .scale(scale)
                    .alpha(glow * 2)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
            CircularProgressIndicator(strokeWidth = 3.dp)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Getting your workspace ready",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ProfileError(onRetry: (() -> Unit)?, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Couldn't load your profile",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Text(
            "Check your connection and try again. If it keeps happening, sign out and back in.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        if (onRetry != null) {
            Button(onClick = onRetry) { Text("Try again") }
            TextButton(onClick = onLogout) { Text("Sign out") }
        } else {
            OutlinedButton(onClick = onLogout) { Text("Sign out") }
        }
    }
}

/** Friendly placeholder for screens that aren't built yet, with a gentle floating badge. */
@Composable
private fun ComingSoonScreen(
    title: String,
    message: String,
    onBack: () -> Unit
) {
    val float = rememberInfiniteTransition(label = "float")
    val dy by float.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "float_y"
    )

    val entered = remember { MutableTransitionState(false).apply { targetState = true } }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visibleState = entered,
            enter = fadeIn(tween(400)) + slideInVertically(
                tween(
                    450,
                    easing = FastOutSlowInEasing
                )
            ) { it / 8 }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = dy.dp)
                        .size(88.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        title.take(1),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onBack) { Text("Go back") }
            }
        }
    }
}
