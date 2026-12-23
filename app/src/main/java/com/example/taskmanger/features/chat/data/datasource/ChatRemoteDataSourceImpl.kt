package com.example.taskmanger.features.chat.data.datasource

import com.example.taskmanger.features.chat.data.models.ChatModel
import com.example.taskmanger.features.chat.data.models.MessageModel
import com.example.taskmanger.features.chat.data.models.PublicProfileModel
import com.example.taskmanger.features.chat.data.models.TypingModel
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatRemoteDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ChatRemoteDataSource {

    private val chatsCollection =
        firestore.collection("chats")

    private val publicProfilesCollection =
        firestore.collection("publicProfiles")

    // =========================================
    // CREATE PRIVATE CHAT
    // =========================================

    override suspend fun createPrivateChat(
        currentUserId: String,
        otherUserId: String
    ): Resources<ChatModel> {
        return try {
            require(currentUserId.isNotBlank()) {
                "Current user ID cannot be empty."
            }

            require(otherUserId.isNotBlank()) {
                "Other user ID cannot be empty."
            }

            require(currentUserId != otherUserId) {
                "You cannot create a conversation with yourself."
            }

            // Both users generate the same ID for their conversation.
            val chatId = listOf(currentUserId, otherUserId)
                .sorted()
                .joinToString("_")

            val chatRef = chatsCollection.document(chatId)

            val chat = firestore.runTransaction { transaction ->

                val snapshot = transaction.get(chatRef)

                if (snapshot.exists()) {
                    ChatModel.fromMap(
                        map = snapshot.data ?: emptyMap(),
                        documentId = snapshot.id
                    )
                } else {
                    val otherUserSnapshot = transaction.get(
                        publicProfilesCollection.document(otherUserId)
                    )

                    require(otherUserSnapshot.exists()) {
                        "The selected user does not exist."
                    }

                    val newChat = ChatModel(
                        chatId = chatId,
                        type = "PRIVATE",
                        participants = listOf(
                            currentUserId,
                            otherUserId
                        ),
                        admins = emptyList(),
                        createdBy = currentUserId,
                        createdAt = System.currentTimeMillis()
                    )

                    transaction.set(
                        chatRef,
                        newChat.toMap()
                    )

                    newChat
                }
            }.await()

            Resources.Success(chat)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to create private chat."
            )
        }
    }

    // =========================================
    // CREATE GROUP CHAT
    // =========================================

    override suspend fun createGroupChat(
        chat: ChatModel
    ): Resources<ChatModel> {
        return try {
            require(chat.createdBy.isNotBlank()) {
                "Group creator cannot be empty."
            }

            require(chat.groupName?.isNotBlank() == true) {
                "Group name cannot be empty."
            }

            require(chat.participants.contains(chat.createdBy)) {
                "Group creator must be a participant."
            }

            require(chat.participants.isNotEmpty()) {
                "Group must have at least one participant."
            }

            val chatRef = if (chat.chatId.isBlank()) {
                chatsCollection.document()
            } else {
                chatsCollection.document(chat.chatId)
            }

            val newChat = chat.copy(
                chatId = chatRef.id,
                type = "GROUP",
                admins = (chat.admins + chat.createdBy).distinct(),
                createdAt = if (chat.createdAt == 0L) {
                    System.currentTimeMillis()
                } else {
                    chat.createdAt
                }
            )

            chatRef.set(newChat.toMap()).await()

            Resources.Success(newChat)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to create group chat."
            )
        }
    }

    // =========================================
    // OBSERVE USER CHATS
    // =========================================

    override fun observeChats(
        userId: String
    ): Flow<Resources<List<ChatModel>>> = callbackFlow {

        val listener: ListenerRegistration =
            chatsCollection
                .whereArrayContains("participants", userId)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                exception = error,
                                message = error.message
                                    ?: "Failed to observe chats."
                            )
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val chats = snapshot.documents.map { document ->
                            ChatModel.fromMap(
                                map = document.data ?: emptyMap(),
                                documentId = document.id
                            )
                        }.sortedByDescending {
                            it.lastMessageAt ?: it.createdAt
                        }

                        trySend(Resources.Success(chats))
                    }
                }

        awaitClose {
            listener.remove()
        }
    }

    // =========================================
    // OBSERVE MESSAGES
    // =========================================

    override fun observeMessages(
        chatId: String
    ): Flow<Resources<List<MessageModel>>> = callbackFlow {

        val listener: ListenerRegistration =
            chatsCollection
                .document(chatId)
                .collection("messages")
                .orderBy("sentAt")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                exception = error,
                                message = error.message
                                    ?: "Failed to observe messages."
                            )
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val messages = snapshot.documents.map { document ->
                            MessageModel.fromMap(
                                map = document.data ?: emptyMap(),
                                documentId = document.id
                            )
                        }

                        trySend(Resources.Success(messages))
                    }
                }

        awaitClose {
            listener.remove()
        }
    }

    // =========================================
    // SEND MESSAGE
    // =========================================


    // =========================================
    // SEND MESSAGE
    // =========================================

    override suspend fun sendMessage(
        message: MessageModel
    ): Resources<MessageModel> {
        return try {
            require(message.chatId.isNotBlank()) {
                "Chat ID cannot be empty."
            }

            require(message.senderId.isNotBlank()) {
                "Sender ID cannot be empty."
            }

            require(message.text.isNotBlank()) {
                "Message cannot be empty."
            }

            val chatRef = chatsCollection.document(message.chatId)

            // Verify the chat exists and retrieve its participants.
            val chatSnapshot = chatRef.get().await()

            require(chatSnapshot.exists()) {
                "Chat does not exist."
            }

            val participants = chatSnapshot
                .get("participants") as? List<*>
                ?: emptyList<Any>()

            require(participants.contains(message.senderId)) {
                "Sender is not a participant in this chat."
            }

            // Notify everyone except the sender.
            val recipientIds = participants
                .filterIsInstance<String>()
                .filter { it.isNotBlank() && it != message.senderId }
                .distinct()

            // Firestore batch supports a maximum of 500 writes.
            require(recipientIds.size <= 498) {
                "This group has too many participants to send notifications."
            }

            val messageRef = chatRef
                .collection("messages")
                .document()

            val sentAt = if (message.sentAt == 0L) {
                System.currentTimeMillis()
            } else {
                message.sentAt
            }

            val newMessage = message.copy(
                messageId = messageRef.id,
                sentAt = sentAt,
                deliveredTo = emptyList(),
                readBy = emptyList()
            )

            val batch = firestore.batch()

            // 1. Save the message.
            batch.set(
                messageRef,
                newMessage.toMap()
            )

            // 2. Update the chat's latest message.
            batch.update(
                chatRef,
                mapOf(
                    "lastMessage" to newMessage.text,
                    "lastMessageSenderId" to newMessage.senderId,
                    "lastMessageAt" to FieldValue.serverTimestamp()
                )
            )

            // 3. Create a notification for every other participant.
            recipientIds.forEach { recipientId ->

                val notificationRef = firestore
                    .collection("notifications")
                    .document()

                val notificationData = mapOf(
                    "notificationId" to notificationRef.id,
                    "recipientId" to recipientId,
                    "title" to "New Message",
                    "message" to newMessage.text,
                    "type" to "CHAT_MESSAGE",
                    "chatId" to message.chatId,
                    "isRead" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )

                batch.set(
                    notificationRef,
                    notificationData
                )
            }

            // 4. Commit everything together.
            batch.commit().await()

            Resources.Success(newMessage)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to send message."
            )
        }
    }


    // =========================================
    // MARK MESSAGES AS DELIVERED
    // =========================================

    override suspend fun markMessagesAsDelivered(
        chatId: String,
        userId: String
    ): Resources<Unit> {
        return try {
            val messagesSnapshot = chatsCollection
                .document(chatId)
                .collection("messages")
                .get()
                .await()

            val batch = firestore.batch()

            messagesSnapshot.documents.forEach { document ->

                val senderId = document.getString("senderId")
                val deliveredTo =
                    document.get("deliveredTo") as? List<*>
                        ?: emptyList<Any>()

                if (
                    senderId != userId &&
                    !deliveredTo.contains(userId)
                ) {
                    batch.update(
                        document.reference,
                        "deliveredTo",
                        FieldValue.arrayUnion(userId)
                    )
                }
            }

            batch.commit().await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to update delivery status."
            )
        }
    }

    // =========================================
    // MARK MESSAGES AS READ
    // =========================================

    override suspend fun markMessagesAsRead(
        chatId: String,
        userId: String
    ): Resources<Unit> {
        return try {
            val messagesSnapshot = chatsCollection
                .document(chatId)
                .collection("messages")
                .get()
                .await()

            val batch = firestore.batch()

            messagesSnapshot.documents.forEach { document ->

                val senderId = document.getString("senderId")
                val readBy =
                    document.get("readBy") as? List<*>
                        ?: emptyList<Any>()

                if (
                    senderId != userId &&
                    !readBy.contains(userId)
                ) {
                    batch.update(
                        document.reference,
                        mapOf(
                            "deliveredTo" to FieldValue.arrayUnion(userId),
                            "readBy" to FieldValue.arrayUnion(userId)
                        )
                    )
                }
            }

            batch.commit().await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to update read status."
            )
        }
    }

    // =========================================
    // UPDATE TYPING STATUS
    // =========================================

    override suspend fun updateTypingStatus(
        chatId: String,
        userId: String,
        isTyping: Boolean
    ): Resources<Unit> {
        return try {
            val typingRef = chatsCollection
                .document(chatId)
                .collection("typing")
                .document(userId)

            typingRef.set(
                mapOf(
                    "userId" to userId,
                    "isTyping" to isTyping,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                exception = e,
                message = e.message ?: "Failed to update typing status."
            )
        }
    }

    // =========================================
    // OBSERVE TYPING USERS
    // =========================================

    override fun observeTypingUsers(
        chatId: String
    ): Flow<Resources<List<TypingModel>>> = callbackFlow {

        val listener: ListenerRegistration =
            chatsCollection
                .document(chatId)
                .collection("typing")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                exception = error,
                                message = error.message
                                    ?: "Failed to observe typing status."
                            )
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val typingUsers = snapshot.documents.map { document ->
                            TypingModel.fromMap(
                                map = document.data ?: emptyMap(),
                                documentId = document.id
                            )
                        }.filter { it.isTyping }

                        trySend(Resources.Success(typingUsers))
                    }
                }

        awaitClose {
            listener.remove()
        }
    }

    // =========================================
    // OBSERVE PUBLIC USERS
    // =========================================

    override fun observeUsers():
            Flow<Resources<List<PublicProfileModel>>> = callbackFlow {

        val listener: ListenerRegistration =
            publicProfilesCollection
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                exception = error,
                                message = error.message
                                    ?: "Failed to load users."
                            )
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val users = snapshot.documents.map { document ->
                            PublicProfileModel.fromMap(
                                document.data ?: emptyMap()
                            )
                        }.sortedBy {
                            it.name.lowercase()
                        }

                        trySend(Resources.Success(users))
                    }
                }

        awaitClose {
            listener.remove()
        }
    }
}