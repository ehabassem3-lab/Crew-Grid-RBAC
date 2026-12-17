package com.example.taskmanger.features.tasks.data.models

import com.example.taskmanger.features.tasks.domain.entities.CompletionRequestStatus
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

    // Completion request
    val completionRequestStatus: String = "NONE",
    val completionRequestedAt: Long? = null,

    // Manager review
    val reviewedAt: Long? = null,
    val reviewedBy: String? = null,
    val managerComment: String? = null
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
            managerComment = managerComment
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
            "completionRequestedAt" to completionRequestedAt?.toTimestampOrNull(),

            "reviewedAt" to reviewedAt?.toTimestampOrNull(),
            "reviewedBy" to reviewedBy,
            "managerComment" to managerComment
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
                managerComment = map["managerComment"] as? String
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
