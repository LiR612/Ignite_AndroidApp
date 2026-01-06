package com.igniteapp.ignite.data.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VolunteerParticipation(
    val status: String,
    @SerialName("completion_date") val completionDate: String? = null,
    @SerialName("hours_contributed") val hoursContributed: Int = 0
)