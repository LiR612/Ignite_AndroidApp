package com.igniteapp.ignite.data.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserLocation(
    @SerialName("location_address") val locationAddress: String? = null,
    @SerialName("location_point") val locationPoint: String? = null
)