package com.igniteapp.ignite.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Organisation(
    val id: String,

    val description: String? = null,
    @SerialName("primary_cause")
    val primaryCause: String,
    val website: String? = null,
    @SerialName("registration_number")
    val registrationNumber: String? = null,
    @SerialName("average_rating")
    val averageRating: Double = 0.0,
    @SerialName("total_opportunities_posted")
    val totalOpportunitiesPosted: Int = 0,
    @SerialName("logo_url")
    val logoUrl: String,
    @SerialName("organisation_name")
    val organisationName: String = "",
    @SerialName("organisation_phone_no")
    val organisationPhoneNo: String = "",
    @SerialName("org_profile_role")
    val orgProfileRole: String = "",
    @SerialName("location_address")
    val locationAddress: String? = null,
    @SerialName("location_point")
    val locationPoint: String? = null
)

@Serializable
data class OrganisationProfile(
    val userId: String,
    val email: String,
    val name: String,
    val phone: String?,
    val profilePictureUrl: String?,
    val locationAddress: String?,
    val organisation: Organisation
)

@Serializable
data class OrgMeta(
    @SerialName("organisation_name") val orgName: String,
    @SerialName("logo_url") val orgLogoUrl: String
)