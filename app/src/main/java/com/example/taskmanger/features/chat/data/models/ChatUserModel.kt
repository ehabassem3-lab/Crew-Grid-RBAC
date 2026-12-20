package com.example.taskmanger.features.chat.data.models

import com.example.taskmanger.features.chat.domain.entities.ChatUserEntity

data class ChatUserModel(
    val uid: String = "",
    val name: String = "",
    val role: String = "",
    val profileImageUrl: String? = null
) {

    fun toEntity(): ChatUserEntity {
        return ChatUserEntity(
            uid = uid,
            name = name,
            role = role,
            profileImageUrl = profileImageUrl
        )
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "role" to role,
            "profileImageUrl" to profileImageUrl
        )
    }

    fun copyWith(
        uid: String = this.uid,
        name: String = this.name,
        role: String = this.role,
        profileImageUrl: String? = this.profileImageUrl
    ) = ChatUserModel(
        uid = uid,
        name = name,
        role = role,
        profileImageUrl = profileImageUrl
    )

    companion object {
        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): ChatUserModel {
            return ChatUserModel(
                uid = documentId,
                name = map["name"] as? String ?: "",
                role = map["role"] as? String ?: "",
                profileImageUrl = map["profileImageUrl"] as? String
            )
        }
    }
}
