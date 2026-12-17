package com.example.taskmanger.features.tasks.data.datasource

import com.example.taskmanger.features.tasks.data.models.TaskModel
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TaskRemoteDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : TaskRemoteDataSource {

    private val tasksCollection
        get() = firestore.collection("tasks")

    override suspend fun createTask(
        task: TaskModel
    ): Resources<TaskModel> {
        return try {
            val taskDocument = tasksCollection.document()
            val notificationDocument =
                firestore.collection("notifications").document()

            val taskId = taskDocument.id

            val taskData = task.toMap().toMutableMap().apply {
                put("taskId", taskId)
                put("createdAt", FieldValue.serverTimestamp())
            }

            val notificationData = mapOf(
                "notificationId" to notificationDocument.id,
                "recipientId" to task.assignedTo,
                "title" to "New Task Assigned",
                "message" to "You have been assigned a new task: ${task.title}",
                "type" to "TASK_ASSIGNED",
                "taskId" to taskId,
                "isRead" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val batch = firestore.batch()

            batch.set(taskDocument, taskData)
            batch.set(notificationDocument, notificationData)

            batch.commit().await()

            Resources.Success(
                task.copy(taskId = taskId)
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to create task"
            )
        }
    }

    override fun observeMyTasks(
        userId: String
    ): Flow<Resources<List<TaskModel>>> = callbackFlow {

        val listener: ListenerRegistration =
            tasksCollection
                .whereEqualTo("assignedTo", userId)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                exception = error,
                                message = error.message
                                    ?: "Failed to load your tasks"
                            )
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val tasks = snapshot.documents.map { document ->
                            TaskModel.fromMap(
                                map = document.data ?: emptyMap(),
                                documentId = document.id
                            )
                        }

                        trySend(Resources.Success(tasks))
                    }
                }

        awaitClose {
            listener.remove()
        }
    }

    override fun observeDepartmentTasks(
        departmentId: String
    ): Flow<Resources<List<TaskModel>>> = callbackFlow {

        val listener: ListenerRegistration =
            tasksCollection
                .whereEqualTo("departmentId", departmentId)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                exception = error,
                                message = error.message
                                    ?: "Failed to load department tasks"
                            )
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val tasks = snapshot.documents.map { document ->
                            TaskModel.fromMap(
                                map = document.data ?: emptyMap(),
                                documentId = document.id
                            )
                        }

                        trySend(Resources.Success(tasks))
                    }
                }

        awaitClose {
            listener.remove()
        }
    }

    override suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus
    ): Resources<Unit> {
        return try {
            tasksCollection
                .document(taskId)
                .update("status", status.name)
                .await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to update task status"
            )
        }
    }

    // =========================================
    // EMPLOYEE COMPLETION REQUEST
    // =========================================


    override suspend fun requestTaskCompletion(
        taskId: String
    ): Resources<Unit> {
        return try {
            val taskDocument = tasksCollection.document(taskId)

            // Get the task to identify its assigned manager.
            val taskSnapshot = taskDocument.get().await()

            if (!taskSnapshot.exists()) {
                return Resources.Error(
                    exception = Exception("Task not found."),
                    message = "The requested task could not be found."
                )
            }

            val managerId = taskSnapshot.getString("assignedBy")

            if (managerId.isNullOrBlank()) {
                return Resources.Error(
                    exception = Exception("Manager ID is missing."),
                    message = "Could not identify the manager responsible for this task."
                )
            }

            val taskTitle = taskSnapshot.getString("title")
                ?: "Untitled task"

            // Create a notification for the manager.
            val notificationDocument =
                firestore.collection("notifications").document()

            val notificationData = mapOf(
                "notificationId" to notificationDocument.id,
                "recipientId" to managerId,
                "title" to "Task Completion Requested",
                "message" to "An employee has requested completion approval for: $taskTitle",
                "type" to "COMPLETION_REQUESTED",
                "taskId" to taskId,
                "isRead" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )

            // Update task and create notification atomically.
            val batch = firestore.batch()

            batch.update(
                taskDocument,
                mapOf(
                    "completionRequestStatus" to "PENDING",
                    "completionRequestedAt" to FieldValue.serverTimestamp(),
                    "reviewedAt" to null,
                    "reviewedBy" to null,
                    "managerComment" to null
                )
            )

            batch.set(notificationDocument, notificationData)

            batch.commit().await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message
                    ?: "Failed to submit completion request"
            )
        }
    }


    // =========================================
    // MANAGER REVIEWS COMPLETION REQUEST
    // =========================================

    override suspend fun reviewTaskCompletion(
        taskId: String,
        approved: Boolean,
        managerId: String,
        comment: String?
    ): Resources<Unit> {
        return try {

            if (!approved && comment.isNullOrBlank()) {
                return Resources.Error(
                    exception = IllegalArgumentException(
                        "A rejection comment is required."
                    ),
                    message = "Please enter a reason for rejecting this request."
                )
            }

            val updates = mapOf(
                "completionRequestStatus" to
                        if (approved) "APPROVED" else "REJECTED",

                "status" to
                        if (approved) "COMPLETED" else "IN_PROGRESS",

                "reviewedAt" to FieldValue.serverTimestamp(),

                "reviewedBy" to managerId,

                "managerComment" to comment?.trim()?.takeIf {
                    it.isNotEmpty()
                }
            )

            tasksCollection
                .document(taskId)
                .update(updates)
                .await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message
                    ?: "Failed to review completion request"
            )
        }
    }
}
