package com.igniteapp.ignite.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Opportunity(
    val id: String,

    @SerialName("organisation_id")
    val organisationId: String,

    @SerialName("title")
    val title: String,

    @SerialName("description")
    val description: String,

    @SerialName("cause")
    val cause: String,

    @SerialName("commitment_type")
    val commitmentType: String,

    @SerialName("required_skills")
    val requiredSkills: List<String> = emptyList(),

    @SerialName("start_date")
    val startDate: String,

    @SerialName("end_date")
    val endDate: String? = null,

    @SerialName("current_volunteers")
    val currentVolunteers: Int = 0,

    @SerialName("status")
    val status: String,

    @SerialName("special_requirements")
    val specialRequirements: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("is_recurring")
    val isRecurring: Boolean = false,

    @SerialName("recurrence_rule")
    val recurrenceRule: String? = null,

    @SerialName("default_start_time")
    val defaultStartTime: String? = null,

    @SerialName("default_end_time")
    val defaultEndTime: String? = null,

    @SerialName("default_duration")
    val defaultDuration: String? = null,

    @SerialName("modality")
    val modality: List<String> = emptyList(),

    @SerialName("logo_url")
    val logoUrl: String? = null,

    @SerialName("organisation_name")
    val organisationName: String? = null
)
@Serializable
data class OpportunityWrapper(
    @SerialName("opportunities") val opportunity: Opportunity? = null
)
@Serializable
data class SavedOpportunityWrapper(
    @SerialName("opportunity") val opportunity: Opportunity? = null
)
data class RatedOpportunity(
    val participationId: String,
    val opportunity: Opportunity,
    val status: String, // "active" or "completed"
    val rating: Int? // null if not rated
)

@Serializable
data class Participation(
    val id: String,
    @SerialName("volunteer_id") val volunteerId: String,
    @SerialName("opportunity_id") val opportunityId: String,
    val status: String // "active" or "completed"
)

@Serializable
data class ExperienceRating(
    @SerialName("participation_id") val participationId: String,
    val rating: Int
)

@Serializable
data class OpportunitySession(
    val id: String,
    @SerialName("opportunity_id") val opportunityId: String,
    @SerialName("session_date") val sessionDate: String,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String,
    @SerialName("current_volunteers") val currentVolunteers: Int = 0,
    @SerialName("is_cancelled") val isCancelled: Boolean = false
)

