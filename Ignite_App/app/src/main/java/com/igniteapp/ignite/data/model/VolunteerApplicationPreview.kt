package com.igniteapp.ignite.data.model

data class VolunteerApplicationPreview(
    val requestId: String,
    val volunteerId: String,
    val volunteerName: String,
    val profilePictureUrl: String?,
    val opportunityTitle: String,
    val status: String
)

data class OrgVolunteerApplicationPreview(
    val requestId: String,
    val volunteerId: String,
    val volunteerName: String,
    val profilePictureUrl: String?,
    val opportunityTitle: String,
    val opportunityId: String,
    val status: String
)