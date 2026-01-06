package com.igniteapp.ignite.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserInfo(
    val id: String,
    val email: String,
    @SerialName("user_type") val userType: String,
    val name: String,
    val phone: String? = null,
    @SerialName("profile_picture_url") val profilePictureUrl: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("location_address") val locationAddress: String? = null,
    @SerialName("location_point") val locationPoint: String? = null
)