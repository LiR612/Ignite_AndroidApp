package com.igniteapp.ignite.data.model
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ConversationPreview(
    val id: String,

    @SerialName("organisation_name")
    val organisationName: String,

    @SerialName("profile_picture_url")
    val profilePictureUrl: String? = null,

    @SerialName("name")
    val name: String,

    @SerialName("last_message_at")
    val lastMessageAt: String? = null,

    val unreadCount: Int = 0
) {
    val timestamp: String
        get() = lastMessageAt?.substring(11, 16) ?: "--:--"
}
