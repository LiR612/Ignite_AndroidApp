package com.igniteapp.ignite.data.repository

import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.model.OpportunityWrapper
import com.igniteapp.ignite.state.AppState
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.OrgMeta

class RecommendationRepository(private val appState: AppState) {
    private val httpClient: HttpClient = appState.httpClient
    private val json = Json { ignoreUnknownKeys = true }
    private val token = appState.accessToken

    suspend fun triggerRecommendation(volunteerId: String): Boolean {
        println("Triggering recommendation for volunteerId=$volunteerId")

        return try {
            val response: HttpResponse = httpClient.post("https://generate-recommendations-704298409058.asia-southeast1.run.app/generate") {
                contentType(ContentType.Application.Json)
                setBody("""{ "volunteer_id": "$volunteerId" }""")
            }

            val status = response.status
            val body = response.bodyAsText()

            println("Cloud Run response: status=$status")
            println("Response body: $body")

            status == HttpStatusCode.OK
        } catch (e: Exception) {
            println("Failed to trigger recommendation: ${e.message}")
            false
        }
    }

    suspend fun fetchRecommendedOpportunities(volunteerId: String): List<Opportunity> {
        return try {
            // Step 1: Fetch raw opportunities from recommendation_cache
            val response: HttpResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/recommendation_cache") {
                url {
                    parameters.append("select", "opportunities:opportunity_id(*)")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                    parameters.append("status", "eq.active")
                    parameters.append("expires_at", "gt.now()")
                    parameters.append("order", "score.desc")
                }
                headers {
                    append(HttpHeaders.Authorization, "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append(HttpHeaders.Accept, "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            val wrappers = json.decodeFromString<List<OpportunityWrapper>>(rawJson)
            val rawOpportunities = wrappers.mapNotNull { it.opportunity }

            // Step 2: Fetch organisation metadata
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

            // Step 3: Inject organisationName and logoUrl
            rawOpportunities.map { opp ->
                val meta = orgMap[opp.organisationId]
                opp.copy(
                    organisationName = meta?.orgName,
                    logoUrl = meta?.orgLogoUrl
                )
            }

        } catch (e: Exception) {
            println("❌ Failed to fetch recommended opportunities: ${e.message}")
            emptyList()
        }
    }
}