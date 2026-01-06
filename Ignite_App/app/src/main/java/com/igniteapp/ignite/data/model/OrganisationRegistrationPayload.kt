package com.igniteapp.ignite.data.model

@kotlinx.serialization.Serializable
data class OrganisationRegistrationPayload(
    val email: String,
    val password: String,
    val name: String,
    val phone: String,
    val user_type: String,
    val location_lat: Double?,
    val location_lng: Double?,
    val location_address: String?,
    val organisation_name: String,
    val organisation_phone_no: String,
    val registration_number: String,
    val website: String?,
    val description: String?,
    val logo_url: String?,
    val org_profile_role: String,
    val primary_cause: String
)
