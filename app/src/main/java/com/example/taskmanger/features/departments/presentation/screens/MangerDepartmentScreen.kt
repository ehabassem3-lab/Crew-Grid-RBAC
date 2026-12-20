package com.example.taskmanger.features.departments.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.departments.presentation.viewmodel.DepartmentViewModel

@Composable
fun DepartmentScreen(
    user: UserEntity?,
    viewModel: DepartmentViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value


}