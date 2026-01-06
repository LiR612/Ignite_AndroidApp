package com.igniteapp.ignite.data.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
@Serializable
data class VolunteerInteraction(
    val id: String,
    @SerialName("volunteer_id") val volunteerId: String,
    @SerialName("opportunity_id") val opportunityId: String,
    @SerialName("interaction_type") val interactionType: String,
    @SerialName("created_at") val createdAt: String
)