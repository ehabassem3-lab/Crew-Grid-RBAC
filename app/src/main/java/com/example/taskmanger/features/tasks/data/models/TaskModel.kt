package com.example.taskmanger.features.tasks.data.models

import com.example.taskmanger.features.tasks.domain.entities.CompletionRequestStatus
import com.example.taskmanger.features.tasks.domain.entities.DirectorApprovalStatus
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.google.firebase.Timestamp

data class TaskModel(
    val taskId: String = "",
    val title: String = "",
    val description: String = "",
    val assignedTo: String = "",
    val assignedBy: String = "",
    val departmentId: String = "",
    val status: String = "PENDING",
    val createdAt: Long = 0L,
    val dueDate: Long? = null,

    // Employee → Manager completion request
    val completionRequestStatus: String = "NONE",
    val completionRequestedAt: Long? = null,

    // Manager review
    val reviewedAt: Long? = null,
    val reviewedBy: String? = null,
    val managerComment: String? = null,

    // Manager → Director completion approval
    val directorApprovalStatus: String = "NONE",
    val directorApprovalRequestedAt: Long? = null,
    val directorReviewedAt: Long? = null,
    val directorReviewedBy: String? = null,
    val directorComment: String? = null
) {

    fun toEntity(): TaskEntity {
        return TaskEntity(
            taskId = taskId,
            title = title,
            description = description,
            assignedTo = assignedTo,
            assignedBy = assignedBy,
            departmentId = departmentId,

            status = runCatching {
                TaskStatus.valueOf(status)
            }.getOrDefault(TaskStatus.PENDING),

            createdAt = createdAt,
            dueDate = dueDate,

            completionRequestStatus = runCatching {
                CompletionRequestStatus.valueOf(completionRequestStatus)
            }.getOrDefault(CompletionRequestStatus.NONE),

            completionRequestedAt = completionRequestedAt,
            reviewedAt = reviewedAt,
            reviewedBy = reviewedBy,
            managerComment = managerComment,

            directorApprovalStatus = runCatching {
                DirectorApprovalStatus.valueOf(directorApprovalStatus)
            }.getOrDefault(DirectorApprovalStatus.NONE),

            directorApprovalRequestedAt = directorApprovalRequestedAt,
            directorReviewedAt = directorReviewedAt,
            directorReviewedBy = directorReviewedBy,
            directorComment = directorComment
        )
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "taskId" to taskId,
            "title" to title,
            "description" to description,
            "assignedTo" to assignedTo,
            "assignedBy" to assignedBy,
            "departmentId" to departmentId,
            "status" to status,

            "createdAt" to createdAt.toTimestampOrNull(),
            "dueDate" to dueDate?.toTimestampOrNull(),

            "completionRequestStatus" to completionRequestStatus,
            "completionRequestedAt" to
                    completionRequestedAt?.toTimestampOrNull(),

            "reviewedAt" to reviewedAt?.toTimestampOrNull(),
            "reviewedBy" to reviewedBy,
            "managerComment" to managerComment,

            "directorApprovalStatus" to directorApprovalStatus,
            "directorApprovalRequestedAt" to
                    directorApprovalRequestedAt?.toTimestampOrNull(),
            "directorReviewedAt" to directorReviewedAt?.toTimestampOrNull(),
            "directorReviewedBy" to directorReviewedBy,
            "directorComment" to directorComment
        )
    }

    companion object {

        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): TaskModel {

            return TaskModel(
                taskId = documentId,
                title = map["title"] as? String ?: "",
                description = map["description"] as? String ?: "",
                assignedTo = map["assignedTo"] as? String ?: "",
                assignedBy = map["assignedBy"] as? String ?: "",
                departmentId = map["departmentId"] as? String ?: "",
                status = map["status"] as? String ?: "PENDING",

                createdAt = (map["createdAt"] as? Timestamp)
                    ?.toDate()?.time ?: 0L,

                dueDate = (map["dueDate"] as? Timestamp)
                    ?.toDate()?.time,

                completionRequestStatus =
                    map["completionRequestStatus"] as? String ?: "NONE",

                completionRequestedAt =
                    (map["completionRequestedAt"] as? Timestamp)
                        ?.toDate()?.time,

                reviewedAt =
                    (map["reviewedAt"] as? Timestamp)
                        ?.toDate()?.time,

                reviewedBy = map["reviewedBy"] as? String,
                managerComment = map["managerComment"] as? String,

                directorApprovalStatus =
                    map["directorApprovalStatus"] as? String ?: "NONE",

                directorApprovalRequestedAt =
                    (map["directorApprovalRequestedAt"] as? Timestamp)
                        ?.toDate()?.time,

                directorReviewedAt =
                    (map["directorReviewedAt"] as? Timestamp)
                        ?.toDate()?.time,

                directorReviewedBy =
                    map["directorReviewedBy"] as? String,

                directorComment =
                    map["directorComment"] as? String
            )
        }
    }
}

private fun Long.toTimestampOrNull(): Timestamp? {
    if (this <= 0L) return null

    return Timestamp(
        this / 1000,
        ((this % 1000) * 1_000_000).toInt()
    )
}