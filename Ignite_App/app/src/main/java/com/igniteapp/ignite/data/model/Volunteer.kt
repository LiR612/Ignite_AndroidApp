package com.igniteapp.ignite.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Volunteer(
    val skills: List<String> = emptyList(),
    val causes: List<String> = emptyList(),
    val bio: String? = null,
    @SerialName("total_hours_volunteered") val totalHours: Int = 0,
    @SerialName("total_opportunities_completed") val completed: Int = 0,
    @SerialName("emergency_phone") val emergencyPhone: String? = null,
    @SerialName("commitment_preferences") val commitmentPreferences: List<String> = emptyList(),
    @SerialName("modality_preferences") val modalityPreferences: List<String> = emptyList()
)

