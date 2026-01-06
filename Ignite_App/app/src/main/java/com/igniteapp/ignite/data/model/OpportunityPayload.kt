package com.igniteapp.ignite.data.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpportunityPayload(
    val organisation_id: String,
    val title: String,
    val description: String,
    val cause: String,
    val commitment_type: String,
    val required_skills: List<String>,
    val start_date: String,
    val end_date: String? = null,
    val modality: List<String>,
    val special_requirements: String? = null,
    val is_recurring: Boolean,
    val recurrence_rule: String? = null,
    val default_start_time: String? = null,
    val default_end_time: String? = null,
    val default_duration: String? = null,
    val status: String = "published"
)