package com.igniteapp.ignite.data.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RatingPayload(
    val participation_id: String,
    val volunteer_id: String,
    val opportunity_id: String,
    val rating: Int
)

@Serializable
data class RatingWithOrg(
    val rating: Int,
    val opportunity: OpportunityOrgId? = null
)

@Serializable
data class OpportunityOrgId(
    val organisation_id: String
)