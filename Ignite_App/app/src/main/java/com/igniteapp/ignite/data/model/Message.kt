package com.igniteapp.ignite.data.model
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Message(
    val id: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    val content: String,
    @SerialName("message_type") val messageType: String = "text",
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    val senderName: String = "",
    val profilePictureUrl: String? = null
)

@Serializable
data class SenderInfo(
    val id: String,
    val name: String,
    @SerialName("profile_picture_url") val profilePictureUrl: String? = null
)