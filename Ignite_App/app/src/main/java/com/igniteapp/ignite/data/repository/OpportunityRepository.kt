package com.igniteapp.ignite.data.repository

import androidx.compose.ui.autofill.ContentType
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.ExperienceRating
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.model.OpportunityPayload
import com.igniteapp.ignite.data.model.OpportunitySession
import com.igniteapp.ignite.data.model.OrgMeta
import com.igniteapp.ignite.data.model.Participation
import com.igniteapp.ignite.data.model.SavedOpportunityWrapper
import com.igniteapp.ignite.data.model.OpportunityWrapper
import com.igniteapp.ignite.data.model.RatingPayload
import com.igniteapp.ignite.data.model.RatingWithOrg
import com.igniteapp.ignite.data.model.VolunteerFilterState
import com.igniteapp.ignite.data.model.VolunteerInteraction
import com.igniteapp.ignite.data.model.VolunteerParticipation
import com.igniteapp.ignite.data.model.VolunteerRequest
import com.igniteapp.ignite.state.AppState
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.contentType
import io.ktor.client.*
import io.ktor.http.*

import kotlinx.datetime.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import java.time.LocalDate as JavaLocalDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

class OpportunityRepository(private val appState: AppState) {
    private val httpClient = appState.httpClient
    private val json = Json {
        ignoreUnknownKeys = true
    }
    val token = appState.accessToken

    suspend fun getOpportunitiesByOrganisation(orgId: String): List<Opportunity> {
        return try {
            // Fetch organisation metadata
            val orgResponse: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
                url {
                    parameters.append("select", "organisation_name,logo_url")
                    parameters.append("id", "eq.$orgId")
                    parameters.append("limit", "1")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val orgJson = orgResponse.bodyAsText()
            val orgMeta = json.decodeFromString<List<OrgMeta>>(orgJson).firstOrNull()

            if (orgMeta == null) {
                println("Organisation metadata not found for ID: $orgId")
                return emptyList()
            }

            // Fetch opportunities
            val oppResponse: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "*")
                    parameters.append("organisation_id", "eq.$orgId")
                    parameters.append("order", "start_date.asc")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val oppJson = oppResponse.bodyAsText()
            val rawOpportunities = json.decodeFromString<List<Opportunity>>(oppJson)

            // Step 3: Inject organisation name and logo into each opportunity
            rawOpportunities.map { it.copy(
                organisationName = orgMeta.orgName,
                logoUrl = orgMeta.orgLogoUrl
            ) }

        } catch (e: Exception) {
            println("Opportunity fetch error: ${e.message}")
            emptyList()
        }
    }

    suspend fun getSavedOpportunities(volunteerId: String): List<Opportunity> {
        println(" Fetching saved opportunities for volunteerId=$volunteerId")

        return try {
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/saved_opportunities") {
                url {
                    parameters.append("select", "opportunity:opportunity_id(*)")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                }
                headers {
                    append(HttpHeaders.Authorization, "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append(HttpHeaders.Accept, "application/json")
                }
            }

            val rawJson = response.bodyAsText()

            val wrappers = json.decodeFromString<List<SavedOpportunityWrapper>>(rawJson)

            val rawOpportunities = wrappers.mapNotNull { it.opportunity }

            // Inject organisation metadata
            val orgIds = rawOpportunities.map { it.organisationId }.distinct()

            val orgMap = mutableMapOf<String, OrgMeta>()
            for (orgId in orgIds) {
                val orgResponse: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
                    url {
                        parameters.append("select", "organisation_name,logo_url")
                        parameters.append("id", "eq.$orgId")
                        parameters.append("limit", "1")
                    }
                    headers {
                        append(HttpHeaders.Authorization, "Bearer $token")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append(HttpHeaders.Accept, "application/json")
                    }
                }

                val orgJson = orgResponse.bodyAsText()
                println(" Org metadata for $orgId:\n$orgJson")

                val orgMeta = json.decodeFromString<List<OrgMeta>>(orgJson).firstOrNull()
                if (orgMeta != null) {
                    orgMap[orgId] = orgMeta
                }
            }

            val enriched = rawOpportunities.map { opp ->
                val meta = orgMap[opp.organisationId]
                opp.copy(
                    organisationName = meta?.orgName,
                    logoUrl = meta?.orgLogoUrl
                )
            }

            println(" Final enriched opportunities: ${enriched.size}")
            enriched

        } catch (e: Exception) {
            println(" Failed to fetch saved opportunities: ${e.message}")
            emptyList()
        }
    }

    suspend fun getOpportunityById(opportunityId: String): Opportunity? {
        return try {
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "*,organisations:organisations(organisation_name,logo_url)")
                    parameters.append("id", "eq.$opportunityId")
                    parameters.append("limit", "1")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            json.decodeFromString<List<Opportunity>>(rawJson).firstOrNull()
        } catch (e: Exception) {
            println(" Failed to fetch opportunity by ID: ${e.message}")
            null
        }
    }

    suspend fun getOpportunityByIdOrg(opportunityId: String): Opportunity? {
        return try {
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "*,organisations:organisations(organisation_name,logo_url)")
                    parameters.append("id", "eq.$opportunityId")
                    parameters.append("limit", "1")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            json.decodeFromString<List<Opportunity>>(rawJson).firstOrNull()
        } catch (e: Exception) {
            println(" Failed to fetch opportunity by ID: ${e.message}")
            null
        }
    }

    suspend fun getOpportunityByIdforTask(opportunityId: String): Opportunity? {
        return try {
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "*") // No join
                    parameters.append("id", "eq.$opportunityId")
                    parameters.append("limit", "1")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            val opportunity = json.decodeFromString<List<Opportunity>>(rawJson).firstOrNull()

            // Inject organisation metadata
            if (opportunity != null) {
                val orgResponse: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
                    url {
                        parameters.append("select", "organisation_name,logo_url")
                        parameters.append("id", "eq.${opportunity.organisationId}")
                        parameters.append("limit", "1")
                    }
                    headers {
                        append("Authorization", "Bearer $token")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Accept", "application/json")
                    }
                }

                val orgJson = orgResponse.bodyAsText()
                val orgMeta = json.decodeFromString<List<OrgMeta>>(orgJson).firstOrNull()

                return opportunity.copy(
                    organisationName = orgMeta?.orgName,
                    logoUrl = orgMeta?.orgLogoUrl
                )
            }

            null
        } catch (e: Exception) {
            println(" Failed to fetch opportunity by ID: ${e.message}")
            null
        }
    }




    suspend fun getParticipationsForVolunteer(volunteerId: String): List<Participation> {
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_participations") {
                url {
                    parameters.append("select", "id,volunteer_id,opportunity_id,status")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            json.decodeFromString<List<Participation>>(rawJson)
        } catch (e: Exception) {
            println(" Failed to fetch participations: ${e.message}")
            emptyList()
        }
    }

    suspend fun getRatingsForVolunteer(volunteerId: String): List<ExperienceRating> {
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_experience_ratings") {
                url {
                    parameters.append("select", "participation_id,rating")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            json.decodeFromString<List<ExperienceRating>>(rawJson)
        } catch (e: Exception) {
            println(" Failed to fetch ratings: ${e.message}")
            emptyList()
        }
    }

    suspend fun submitRating(
        participationId: String,
        volunteerId: String,
        opportunityId: String,
        rating: Int
    ): Boolean {
        return try {
            val payload = RatingPayload(
                participation_id = participationId,
                volunteer_id = volunteerId,
                opportunity_id = opportunityId,
                rating = rating
            )

            val response: HttpResponse = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_experience_ratings") {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append(HttpHeaders.ContentType, "application/json")
                    append(HttpHeaders.Prefer, "return=minimal")
                }
                setBody(payload) // RatingPayload
            }


            response.status.value in 200..299
        } catch (e: Exception) {
            println(" Failed to submit rating: ${e.message}")
            false
        }
    }

    suspend fun updateOrganisationAverageRating(organisationId: String): Boolean {
        return try {
            // Step 1: Fetch all ratings for this organisation's opportunities
            val ratingsResponse: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_experience_ratings") {
                url {
                    parameters.append(
                        "select",
                        "rating,opportunity:opportunity_id(organisation_id)"
                    )
                    parameters.append("opportunity.organisation_id", "eq.$organisationId")
                }
                headers {
                    append(HttpHeaders.Authorization, "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append(HttpHeaders.Accept, "application/json")
                }
            }

            val rawJson = ratingsResponse.bodyAsText()
            println("Ratings response: $rawJson")

            val ratings = json.decodeFromString<List<RatingWithOrg>>(rawJson)
            val ratingValues = ratings.map { it.rating }

            if (ratingValues.isEmpty()) {
                println("No ratings found for organisation: $organisationId")
                return false
            }

            val average = ratingValues.average()
            val rounded = "%.2f".format(average).toDouble()

            println("Calculated average rating: $rounded from ${ratingValues.size} ratings")

            // Step 2: Update organisation's average_rating
            val updateResponse = httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
                url {
                    parameters.append("id", "eq.$organisationId")
                }
                headers {
                    append(HttpHeaders.Authorization, "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append(HttpHeaders.ContentType, "application/json")
                    append(HttpHeaders.Prefer, "return=minimal")
                }
                setBody("""{"average_rating": $rounded}""")
            }

            val success = updateResponse.status.value in 200..299
            if (success) {
                println("✅ Updated organisation $organisationId average rating to $rounded")
            } else {
                println("❌ Failed to update organisation rating: ${updateResponse.status}")
            }

            success
        } catch (e: Exception) {
            println("❌ Failed to update organisation rating: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    suspend fun getSessionsForOpportunity(opportunityId: String): List<OpportunitySession> {
        return try {
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunity_sessions") {
                url {
                    parameters.append("select", "id,opportunity_id,session_date,start_time,end_time,current_volunteers,is_cancelled")
                    parameters.append("opportunity_id", "eq.$opportunityId")
                    parameters.append("order", "session_date.asc")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            json.decodeFromString<List<OpportunitySession>>(rawJson)
        } catch (e: Exception) {
            println(" Failed to fetch sessions: ${e.message}")
            emptyList()
        }
    }

    suspend fun isOpportunitySaved(volunteerId: String, opportunityId: String): Boolean {
        return try {
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/saved_opportunities") {
                url {
                    parameters.append("select", "id")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                    parameters.append("opportunity_id", "eq.$opportunityId")
                    parameters.append("limit", "1")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val body = response.bodyAsText()
            println("🔍 Saved opportunity check response: $body")
            val parsed = json.decodeFromString<List<Map<String, String>>>(body)
            return parsed.isNotEmpty()
        } catch (e: Exception) {
            println(" Failed to check saved status: ${e.message}")
            false
        }
    }

    suspend fun saveOpportunity(volunteerId: String, opportunityId: String): Boolean {
        return try {
            val savedResponse = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/saved_opportunities") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=minimal")
                }
                setBody(
                    mapOf(
                        "volunteer_id" to volunteerId,
                        "opportunity_id" to opportunityId
                    )
                )
            }

            val interactionResponse = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_interactions") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=minimal")
                }
                setBody(
                    mapOf(
                        "volunteer_id" to volunteerId,
                        "opportunity_id" to opportunityId,
                        "interaction_type" to "saved"
                    )
                )
            }

            savedResponse.status.value in 200..299 && interactionResponse.status.value in 200..299
        } catch (e: Exception) {
            println(" Failed to save opportunity: ${e.message}")
            false
        }
    }

    suspend fun unsaveOpportunity(volunteerId: String, opportunityId: String): Boolean {
        return try {
            val deleteSaved = httpClient.delete("${BuildConfig.SUPABASE_URL}/rest/v1/saved_opportunities") {
                url {
                    parameters.append("volunteer_id", "eq.$volunteerId")
                    parameters.append("opportunity_id", "eq.$opportunityId")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Prefer", "return=minimal")
                }
            }

            val deleteInteraction = httpClient.delete("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_interactions") {
                url {
                    parameters.append("volunteer_id", "eq.$volunteerId")
                    parameters.append("opportunity_id", "eq.$opportunityId")
                    parameters.append("interaction_type", "eq.saved")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Prefer", "return=minimal")
                }
            }

            deleteSaved.status.value in 200..299 && deleteInteraction.status.value in 200..299
        } catch (e: Exception) {
            println(" Failed to unsave opportunity: ${e.message}")
            false
        }
    }

    suspend fun hasAlreadyApplied(volunteerId: String, opportunityId: String): Boolean {
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests") {
                url {
                    parameters.append("select", "id")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                    parameters.append("opportunity_id", "eq.$opportunityId")
                    parameters.append("status", "in.(pending,approved,rejected)")
                    parameters.append("limit", "1")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val body = response.bodyAsText()
            json.parseToJsonElement(body).jsonArray.isNotEmpty()
        } catch (e: Exception) {
            println(" Failed to check application status: ${e.message}")
            false
        }
    }
    suspend fun submitApplication(volunteerId: String, opportunityId: String): Boolean {
        return try {
            val requestResponse = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=minimal")
                }
                setBody(
                    mapOf(
                        "volunteer_id" to volunteerId,
                        "opportunity_id" to opportunityId,
                        "status" to "pending"
                    )
                )
            }

            val interactionResponse = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_interactions") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=minimal")
                }
                setBody(
                    mapOf(
                        "volunteer_id" to volunteerId,
                        "opportunity_id" to opportunityId,
                        "interaction_type" to "applied"
                    )
                )
            }

            requestResponse.status.value in 200..299 && interactionResponse.status.value in 200..299
        } catch (e: Exception) {
            println(" Failed to submit application: ${e.message}")
            false
        }
    }

    suspend fun getVolunteerRequest(volunteerId: String, opportunityId: String): VolunteerRequest? {
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests") {
            url {
                parameters.append("select", "id,volunteer_id,opportunity_id,status,created_at,updated_at")
                parameters.append("volunteer_id", "eq.$volunteerId")
                parameters.append("opportunity_id", "eq.$opportunityId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }
        val body = response.bodyAsText()
        return json.decodeFromString<List<VolunteerRequest>>(body).firstOrNull()
    }

    suspend fun getVolunteerInteraction(volunteerId: String, opportunityId: String): VolunteerInteraction? {
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_interactions") {
            url {
                parameters.append("select", "id,volunteer_id,opportunity_id,interaction_type,created_at")
                parameters.append("volunteer_id", "eq.$volunteerId")
                parameters.append("opportunity_id", "eq.$opportunityId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }
        val body = response.bodyAsText()
        return json.decodeFromString<List<VolunteerInteraction>>(body).firstOrNull()
    }

    suspend fun getVolunteerRequestById(requestId: String): VolunteerRequest? {
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests") {
            url {
                parameters.append("select", "id,volunteer_id,opportunity_id,status,created_at,updated_at")
                parameters.append("id", "eq.$requestId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }

        val rawJson = response.bodyAsText()
        return json.decodeFromString<List<VolunteerRequest>>(rawJson).firstOrNull()
    }
    suspend fun updateVolunteerRequestStatus(requestId: String, newStatus: String) {
        val response = httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests?id=eq.$requestId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody("""{ "status": "$newStatus" }""")
        }

        val statusCode = response.status.value
        val responseBody = response.bodyAsText()
    }
    suspend fun createParticipation(volunteerId: String, opportunityId: String, requestId: String) {
        val response = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_participations") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody(
                """
            {
                "volunteer_id": "$volunteerId",
                "opportunity_id": "$opportunityId",
                "request_id": "$requestId",
                "status": "active"
            }
            """.trimIndent()
            )
        }

        val statusCode = response.status.value
        val responseBody = response.bodyAsText()

    }

    suspend fun markParticipationCompleted(requestId: String, volunteerId: String) {
        val today = JavaLocalDate.now().toString()

        // Step 1: Update participation
        httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_participations?request_id=eq.$requestId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody("""{ "status": "completed", "completion_date": "$today" }""")
        }

        // Step 2: Update volunteer's completed count
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers") {
            url {
                parameters.append("select", "total_opportunities_completed")
                parameters.append("id", "eq.$volunteerId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }

        val raw = response.bodyAsText()
        val currentCompleted = Json.decodeFromString<List<JsonObject>>(raw)
            .firstOrNull()?.get("total_opportunities_completed")?.jsonPrimitive?.intOrNull ?: 0

        val newCompleted = currentCompleted + 1

        httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?id=eq.$volunteerId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody("""{ "total_opportunities_completed": $newCompleted }""")
        }
    }
    suspend fun logVolunteerInteraction(volunteerId: String, opportunityId: String) {
        httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_interactions") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody(
                """
            {
                "volunteer_id": "$volunteerId",
                "opportunity_id": "$opportunityId",
                "interaction_type": "volunteered"
            }
            """.trimIndent()
            )
        }
    }

    suspend fun addVolunteerHours(requestId: String, volunteerId: String, hours: Int) {
        println("Starting addVolunteerHours for requestId=$requestId, volunteerId=$volunteerId, hours=$hours")

        //  Get current hours from participation
        val participationResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_participations") {
            url {
                parameters.append("select", "hours_contributed")
                parameters.append("request_id", "eq.$requestId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }

        val participationJson = participationResponse.bodyAsText()
        val status1 = participationResponse.status.value

        val currentParticipationHours = Json.decodeFromString<List<JsonObject>>(participationJson)
            .firstOrNull()?.get("hours_contributed")?.jsonPrimitive?.intOrNull ?: 0

        val newParticipationHours = currentParticipationHours + hours
        println(" Updating participation hours: $currentParticipationHours → $newParticipationHours")

        // Update participation
        val patchParticipation = httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_participations?request_id=eq.$requestId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody("""{ "hours_contributed": $newParticipationHours }""")
        }

        val status2 = patchParticipation.status.value
        val body2 = patchParticipation.bodyAsText()
        println(" PATCH participation status=$status2")
        println(" PATCH response: $body2")

        // Get current total hours from volunteer
        val volunteerResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers") {
            url {
                parameters.append("select", "total_hours_volunteered")
                parameters.append("id", "eq.$volunteerId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }

        val volunteerJson = volunteerResponse.bodyAsText()
        val status3 = volunteerResponse.status.value
        println(" Volunteer GET status=$status3")
        println(" Volunteer JSON: $volunteerJson")

        val currentVolunteerHours = Json.decodeFromString<List<JsonObject>>(volunteerJson)
            .firstOrNull()?.get("total_hours_volunteered")?.jsonPrimitive?.intOrNull ?: 0

        val newVolunteerHours = currentVolunteerHours + hours
        println(" Updating volunteer hours: $currentVolunteerHours → $newVolunteerHours")

        // Step 4: Update volunteer
        val patchVolunteer = httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?id=eq.$volunteerId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
            }
            setBody("""{ "total_hours_volunteered": $newVolunteerHours }""")
        }

        val status4 = patchVolunteer.status.value
        val body4 = patchVolunteer.bodyAsText()
        println("PATCH volunteer status=$status4")
        println("PATCH response: $body4")

        println("addVolunteerHours completed")
    }

    suspend fun getVolunteerParticipation(volunteerId: String, opportunityId: String): VolunteerParticipation? {
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_participations") {
            url {
                parameters.append("select", "status,completion_date,hours_contributed")
                parameters.append("volunteer_id", "eq.$volunteerId")
                parameters.append("opportunity_id", "eq.$opportunityId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }

        val rawJson = response.bodyAsText()
        return Json.decodeFromString<List<VolunteerParticipation>>(rawJson).firstOrNull()
    }

    suspend fun createOpportunity(
        organisationId: String,
        title: String,
        description: String,
        cause: String,
        commitmentType: String,
        requiredSkills: List<String>,
        startDate: String,
        endDate: String?,
        modality: List<String>,
        specialRequirements: String?,
        isRecurring: Boolean,
        recurrenceRule: String?,
        defaultStartTime: String?,
        defaultEndTime: String?,
        defaultDuration: String?
    ): String? {
        val payload = OpportunityPayload(
            organisation_id = organisationId,
            title = title,
            description = description,
            cause = cause.lowercase(),  // ✅ Lowercase cause
            commitment_type = commitmentType,
            required_skills = requiredSkills,
            start_date = startDate,
            end_date = endDate,
            modality = modality,
            special_requirements = specialRequirements,
            is_recurring = isRecurring,
            recurrence_rule = recurrenceRule,
            default_start_time = defaultStartTime,
            default_end_time = defaultEndTime,
            default_duration = defaultDuration,
            status = "published"
        )

        val response = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Content-Type", "application/json")
                append("Prefer", "return=representation")
            }
            setBody(payload)
        }

        val body = response.bodyAsText()
        println(" Raw response body: $body")
        println(" HTTP status: ${response.status}")

        return if (response.status.value in 200..299) {
            try {
                val inserted = Json.decodeFromString<List<JsonObject>>(body).firstOrNull()
                val opportunityId = inserted?.get("id")?.jsonPrimitive?.contentOrNull

                // ✅ Explicitly update status to 'published'
                if (opportunityId != null) {
                    httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities?id=eq.$opportunityId") {
                        headers {
                            append("Authorization", "Bearer $token")
                            append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                            append("Content-Type", "application/json")
                        }
                        setBody("""{ "status": "published" }""")
                    }
                }

                opportunityId
            } catch (e: Exception) {
                println(" JSON parsing failed: ${e.message}")
                null
            }
        } else {
            println(" Supabase rejected insert: $body")
            null
        }
    }

    suspend fun generateSessionsFromRule(
        opportunityId: String,
        recurrenceRule: String,
        startDate: String,
        defaultStartTime: String,
        defaultEndTime: String
    ) {
        val ruleParts = recurrenceRule.split(";").associate {
            val (key, value) = it.split("=")
            key to value
        }

        val freq = ruleParts["FREQ"]
        val byDay = ruleParts["BYDAY"]?.split(",") ?: emptyList()
        val count = ruleParts["COUNT"]?.toIntOrNull() ?: 0

        if (freq != "WEEKLY" || byDay.isEmpty() || count == 0) return

        val startLocalDate = LocalDate.parse(startDate)
        val dayMap = mapOf(
            "MO" to DayOfWeek.MONDAY,
            "TU" to DayOfWeek.TUESDAY,
            "WE" to DayOfWeek.WEDNESDAY,
            "TH" to DayOfWeek.THURSDAY,
            "FR" to DayOfWeek.FRIDAY,
            "SA" to DayOfWeek.SATURDAY,
            "SU" to DayOfWeek.SUNDAY
        )

        val targetDays: List<DayOfWeek> = byDay.mapNotNull { dayMap[it] }
        val sessions = mutableListOf<LocalDate>()

        var currentDate = startLocalDate
        while (sessions.size < count) {
            if (currentDate.dayOfWeek in targetDays) {
                sessions.add(currentDate)
            }
            currentDate = currentDate.plus(1, DateTimeUnit.DAY)
        }

        sessions.forEach { date ->
            httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/opportunity_sessions") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                }
                setBody("""
            {
                "opportunity_id": "$opportunityId",
                "session_date": "${date.toString()}",
                "start_time": "$defaultStartTime",
                "end_time": "$defaultEndTime",
                "generated_from_rule": true
            }
        """.trimIndent())
            }
        }
    }

    suspend fun getFilteredOpportunities(
        volunteerId: String,
        filters: VolunteerFilterState
    ): List<Opportunity> {
        return try {
            //  Fetch raw opportunities
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "*") // No join here
                    // Apply filters as before...
                    if (filters.skills.isNotEmpty()) {
                        val skillSet = filters.skills.joinToString(",") { it }
                        parameters.append("required_skills", "cs.{$skillSet}")
                    }
                    if (filters.causes.isNotEmpty()) {
                        val causeSet = filters.causes.joinToString(",") { it }
                        parameters.append("cause", "in.(${causeSet})")
                    }
                    if (filters.commitment.lowercase() != "any") {
                        parameters.append("commitment_type", "eq.${filters.commitment.lowercase()}")
                    }
                    if (filters.mode.lowercase() != "any") {
                        val modality = when (filters.mode.lowercase()) {
                            "remote" -> "remote"
                            "physical" -> "in-person"
                            else -> null
                        }
                        modality?.let {
                            parameters.append("modality", "cs.{$it}")
                        }
                    }
                    parameters.append("status", "eq.published")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            val rawOpportunities = json.decodeFromString<List<Opportunity>>(rawJson)

            // Fetch organisation metadata for each unique org ID
            val orgIds = rawOpportunities.map { it.organisationId }.distinct()
            val orgMap = mutableMapOf<String, OrgMeta>()

            for (orgId in orgIds) {
                val orgResponse: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
                    url {
                        parameters.append("select", "organisation_name,logo_url")
                        parameters.append("id", "eq.$orgId")
                        parameters.append("limit", "1")
                    }
                    headers {
                        append("Authorization", "Bearer $token")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Accept", "application/json")
                    }
                }

                val orgJson = orgResponse.bodyAsText()
                val orgMeta = json.decodeFromString<List<OrgMeta>>(orgJson).firstOrNull()
                if (orgMeta != null) {
                    orgMap[orgId] = orgMeta
                }
            }

            //  Inject organisationName and logoUrl into each opportunity
            rawOpportunities.map { opp ->
                val meta = orgMap[opp.organisationId]
                opp.copy(
                    organisationName = meta?.orgName,
                    logoUrl = meta?.orgLogoUrl
                )
            }

        } catch (e: Exception) {
            println(" Failed to fetch filtered opportunities: ${e.message}")
            emptyList()
        }
    }

    suspend fun createSingleSession(
        opportunityId: String,
        sessionDate: String,
        startTime: String,
        endTime: String
    ) {
        try {
            httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/opportunity_sessions") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                }
                setBody("""
                {
                    "opportunity_id": "$opportunityId",
                    "session_date": "$sessionDate",
                    "start_time": "$startTime",
                    "end_time": "$endTime",
                    "generated_from_rule": false
                }
            """.trimIndent())
            }
        } catch (e: Exception) {
            println("❌ Failed to create session: ${e.message}")
        }
    }

    suspend fun updateOpportunityStatus(opportunityId: String, newStatus: String): Boolean {
        return try {
            val response = httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities?id=eq.$opportunityId") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                }
                setBody("""{ "status": "$newStatus" }""")
            }

            val success = response.status.value in 200..299
            if (success) {
                println("✅ Updated opportunity $opportunityId status to $newStatus")
            } else {
                println("❌ Failed to update status: ${response.status}")
            }
            success
        } catch (e: Exception) {
            println("❌ Failed to update opportunity status: ${e.message}")
            false
        }
    }
}

