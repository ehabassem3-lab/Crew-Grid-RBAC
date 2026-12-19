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
    val dueDate: Long? = null,

    // Employee → Manager completion request
    val completionRequestStatus: CompletionRequestStatus =
        CompletionRequestStatus.NONE,

    val completionRequestedAt: Long? = null,

    // Manager review of Employee completion
    val reviewedAt: Long? = null,
    val reviewedBy: String? = null,
    val managerComment: String? = null,

    // Manager → Director completion approval
    val directorApprovalStatus: DirectorApprovalStatus =
        DirectorApprovalStatus.NONE,

    val directorApprovalRequestedAt: Long? = null,
    val directorReviewedAt: Long? = null,
    val directorReviewedBy: String? = null,
    val directorComment: String? = null
)