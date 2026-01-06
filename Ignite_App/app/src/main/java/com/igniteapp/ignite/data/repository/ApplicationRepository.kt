package com.igniteapp.ignite.data.repository

import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.OrgVolunteerApplicationPreview
import com.igniteapp.ignite.data.model.VolunteerApplicationPreview
import com.igniteapp.ignite.state.AppState
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.json.*

class ApplicationRepository(private val appState: AppState) {
    private val httpClient = appState.httpClient
    private val json = Json { ignoreUnknownKeys = true }
    private val token = appState.accessToken

    suspend fun getVolunteerApplicationsByStatus(
        organisationId: String,
        status: String
    ): List<VolunteerApplicationPreview> {
        return try {
            // Step 1: Fetch volunteer_requests
            val requestResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests") {
                url {
                    parameters.append("select", "id,volunteer_id,opportunity_id,status")
                    parameters.append("status", "eq.$status")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawRequests = requestResponse.bodyAsText()
            println("📦 volunteer_requests raw JSON:\n$rawRequests")
            val requestArray = json.parseToJsonElement(rawRequests).jsonArray

            val volunteerIds = requestArray.mapNotNull { it.jsonObject["volunteer_id"]?.jsonPrimitive?.content }.distinct()
            val opportunityIds = requestArray.mapNotNull { it.jsonObject["opportunity_id"]?.jsonPrimitive?.content }.distinct()

            // Step 2: Fetch users
            val userResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users") {
                url {
                    parameters.append("select", "id,name,profile_picture_url")
                    parameters.append("id", "in.(${volunteerIds.joinToString(",")})")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawUsers = userResponse.bodyAsText()
            println("👤 users raw JSON:\n$rawUsers")
            val userArray = json.parseToJsonElement(rawUsers).jsonArray
            val userMap = userArray.associateBy { it.jsonObject["id"]?.jsonPrimitive?.content ?: "" }

            // Step 3: Fetch opportunities
            val oppResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "id,title")
                    parameters.append("id", "in.(${opportunityIds.joinToString(",")})")
                    parameters.append("organisation_id", "eq.$organisationId")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawOpps = oppResponse.bodyAsText()
            println("📌 opportunities raw JSON:\n$rawOpps")
            val oppArray = json.parseToJsonElement(rawOpps).jsonArray
            val oppMap = oppArray.associateBy { it.jsonObject["id"]?.jsonPrimitive?.content ?: "" }

            // Step 4: Combine all into VolunteerApplicationPreview
            requestArray.mapNotNull { item ->
                val obj = item.jsonObject
                val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val volunteerId = obj["volunteer_id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val opportunityId = obj["opportunity_id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val statusValue = obj["status"]?.jsonPrimitive?.content ?: "pending"

                val userObj = userMap[volunteerId]?.jsonObject
                val name = userObj?.get("name")?.jsonPrimitive?.content ?: "Unknown"
                val pic = userObj?.get("profile_picture_url")?.jsonPrimitive?.contentOrNull

                val oppObj = oppMap[opportunityId]?.jsonObject
                val title = oppObj?.get("title")?.jsonPrimitive?.content ?: "Untitled"

                VolunteerApplicationPreview(
                    requestId = id,
                    volunteerId = volunteerId,
                    volunteerName = name,
                    profilePictureUrl = pic,
                    opportunityTitle = title,
                    status = statusValue
                )
            }
        } catch (e: Exception) {
            println("❌ Error fetching volunteer applications: ${e.message}")
            emptyList()
        }
    }

    suspend fun getOrgVolunteerApplicationsByStatus(
        organisationId: String,
        status: String
    ): List<OrgVolunteerApplicationPreview> {
        return try {
            val requestResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_requests") {
                url {
                    parameters.append("select", "id,volunteer_id,opportunity_id,status")
                    parameters.append("status", "eq.$status")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawRequests = requestResponse.bodyAsText()
            val requestArray = json.parseToJsonElement(rawRequests).jsonArray

            val volunteerIds = requestArray.mapNotNull { it.jsonObject["volunteer_id"]?.jsonPrimitive?.content }.distinct()
            val opportunityIds = requestArray.mapNotNull { it.jsonObject["opportunity_id"]?.jsonPrimitive?.content }.distinct()

            val userResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users") {
                url {
                    parameters.append("select", "id,name,profile_picture_url")
                    parameters.append("id", "in.(${volunteerIds.joinToString(",")})")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val userArray = json.parseToJsonElement(userResponse.bodyAsText()).jsonArray
            val userMap = userArray.associateBy { it.jsonObject["id"]?.jsonPrimitive?.content ?: "" }

            val oppResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/opportunities") {
                url {
                    parameters.append("select", "id,title")
                    parameters.append("id", "in.(${opportunityIds.joinToString(",")})")
                    parameters.append("organisation_id", "eq.$organisationId")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val oppArray = json.parseToJsonElement(oppResponse.bodyAsText()).jsonArray
            val oppMap = oppArray.associateBy { it.jsonObject["id"]?.jsonPrimitive?.content ?: "" }

            requestArray.mapNotNull { item ->
                val obj = item.jsonObject
                val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val volunteerId = obj["volunteer_id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val opportunityId = obj["opportunity_id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val statusValue = obj["status"]?.jsonPrimitive?.content ?: "pending"

                val userObj = userMap[volunteerId]?.jsonObject
                val name = userObj?.get("name")?.jsonPrimitive?.content ?: "Unknown"
                val pic = userObj?.get("profile_picture_url")?.jsonPrimitive?.contentOrNull

                val oppObj = oppMap[opportunityId]?.jsonObject
                val title = oppObj?.get("title")?.jsonPrimitive?.content ?: "Untitled"

                OrgVolunteerApplicationPreview(
                    requestId = id,
                    volunteerId = volunteerId,
                    volunteerName = name,
                    profilePictureUrl = pic,
                    opportunityTitle = title,
                    opportunityId = opportunityId,
                    status = statusValue
                )
            }
        } catch (e: Exception) {
            println("❌ Error fetching org volunteer applications: ${e.message}")
            emptyList()
        }
    }
}