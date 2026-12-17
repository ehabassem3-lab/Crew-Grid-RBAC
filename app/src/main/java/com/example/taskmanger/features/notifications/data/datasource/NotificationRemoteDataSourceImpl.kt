package com.example.taskmanger.features.notifications.data.datasource

import com.example.taskmanger.features.notifications.data.models.NotificationModel
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class NotificationRemoteDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : NotificationRemoteDataSource {

    private val notificationsCollection =
        firestore.collection("notifications")

    override fun observeNotifications(
        recipientId: String
    ): Flow<Resources<List<NotificationModel>>> = callbackFlow {

        trySend(Resources.Loading)

        val listener = notificationsCollection
            .whereEqualTo("recipientId", recipientId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    trySend(
                        Resources.Error(
                            exception = error,
                            message = error.message
                                ?: "Failed to load notifications."
                        )
                    )
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    trySend(
                        Resources.Error(
                            exception = Exception("Notifications snapshot is null.")
                        )
                    )
                    return@addSnapshotListener
                }

                val notifications = snapshot.documents.mapNotNull { document ->
                    document.data?.let { data ->
                        NotificationModel.fromMap(
                            map = data,
                            documentId = document.id
                        )
                    }
                }.sortedByDescending { it.createdAt }

                trySend(Resources.Success(notifications))
            }

        awaitClose {
            listener.remove()
        }
    }

    override suspend fun markAsRead(
        notificationId: String
    ): Resources<Unit> {
        return try {
            notificationsCollection
                .document(notificationId)
                .update("isRead", true)
                .await()

            Resources.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to mark notification as read."
            )
        }
    }

    override suspend fun markAllAsRead(
        recipientId: String
    ): Resources<Unit> {
        return try {
            val unreadNotifications = notificationsCollection
                .whereEqualTo("recipientId", recipientId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            if (unreadNotifications.isEmpty) {
                return Resources.Success(Unit)
            }

            val batch = firestore.batch()

            unreadNotifications.documents.forEach { document ->
                batch.update(document.reference, "isRead", true)
            }

            batch.commit().await()

            Resources.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to mark all notifications as read."
            )
        }
    }
}