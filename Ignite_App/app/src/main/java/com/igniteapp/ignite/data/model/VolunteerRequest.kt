package com.igniteapp.ignite.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VolunteerRequest(
    val id: String,
    @SerialName("volunteer_id") val volunteerId: String,
    @SerialName("opportunity_id") val opportunityId: String,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)