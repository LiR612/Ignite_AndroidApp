package com.igniteapp.ignite.data.model

@kotlinx.serialization.Serializable
data class VolunteerRegistrationPayload(
    val email: String,
    val password: String,
    val name: String,
    val phone: String,
    val user_type: String,
    val location_lat: Double?,
    val location_lng: Double?,
    val location_address: String?,
    val skills: List<String>,
    val causes: List<String>,
    val commitment_preference: String,
    val modality_preference: String,
    val bio: String? = null,
    val emergency_phone: String? = null,
    val availability: List<AvailabilitySlot>
)
