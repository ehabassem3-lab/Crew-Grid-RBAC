package com.example.taskmanger.features.tasks.domain.entities

data class TaskEntity(
    val taskId: String = "",
    val title: String = "",
    val description: String = "",
    val assignedTo: String = "",
    val assignedBy: String = "",
    val departmentId: String = "",
    val status: TaskStatus = TaskStatus.PENDING,
    val createdAt: Long = 0L,
    val dueDate: Long? = null
)