package com.igniteapp.ignite.data.repository
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.ConversationPreview
import com.igniteapp.ignite.data.model.Message
import com.igniteapp.ignite.data.model.OrgConversationPreview
import com.igniteapp.ignite.state.AppState
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive


class ConversationRepository(private val appState: AppState) {
    private val httpClient = appState.httpClient

    private val json = Json { ignoreUnknownKeys = true }
    val token = appState.accessToken


    suspend fun getConversationsForUser(userId: String, userType: String): List<ConversationPreview> {
        val roleKey = when (userType.lowercase()) {
            "volunteer" -> "volunteer_id"
            "organisation" -> "organisation_id"
            else -> return emptyList()
        }

        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/conversations") {
            url {
                parameters.append("select", "id,last_message_at,volunteer_id,organisation_id")
                parameters.append(roleKey, "eq.$userId")
            }
            if (!token.isNullOrBlank()) {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            } else {
                println("Access token is missing or invalid")
            }

        }

        val rawJson = response.bodyAsText()
        val jsonElement = json.parseToJsonElement(rawJson)

        if (jsonElement !is JsonArray) {
            println("Unexpected response from Supabase: $rawJson")
            return emptyList()
        }

        val baseArray = jsonElement.jsonArray
        val previews = mutableListOf<ConversationPreview>()

        for (item in baseArray) {
            val obj = item.jsonObject
            val convoId = obj["id"]?.jsonPrimitive?.content ?: continue
            val lastMessageAt = obj["last_message_at"]?.jsonPrimitive?.content
            val organisationId = obj["organisation_id"]?.jsonPrimitive?.content
            val volunteerId = obj["volunteer_id"]?.jsonPrimitive?.content

            val (name, profilePictureUrl, organisationName) = when (userType.lowercase()) {
                "volunteer" -> {
                    val orgInfo = getOrganisationInfo(organisationId)
                    val repInfo = getRepresentativeInfo(organisationId)
                    Triple(repInfo.name, repInfo.profilePictureUrl, orgInfo.name)
                }
                "organisation" -> {
                    val volunteerInfo = getVolunteerInfo(volunteerId)
                    Triple(volunteerInfo.name, volunteerInfo.profilePictureUrl, "")
                }
                else -> Triple("Unknown", null, "")
            }

            val unreadCount = getUnreadCount(convoId, userId)

            previews += ConversationPreview(
                id = convoId,
                organisationName = organisationName,
                profilePictureUrl = profilePictureUrl,
                name = name,
                lastMessageAt = lastMessageAt,
                unreadCount = unreadCount
            )
        }

        return previews
    }

    suspend fun getConversationsForOrganisation(orgId: String): List<OrgConversationPreview> {
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/conversations") {
            url {
                parameters.append("select", "id,last_message_at,volunteer_id")
                parameters.append("organisation_id", "eq.$orgId")
            }
            if (!token.isNullOrBlank()) {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            } else {
                println("Access token is missing or invalid")
            }
        }

        val rawJson = response.bodyAsText()
        val jsonElement = json.parseToJsonElement(rawJson)

        if (jsonElement !is JsonArray) {
            println("Unexpected response from Supabase: $rawJson")
            return emptyList()
        }

        val baseArray = jsonElement.jsonArray
        val previews = mutableListOf<OrgConversationPreview>()

        for (item in baseArray) {
            val obj = item.jsonObject
            val convoId = obj["id"]?.jsonPrimitive?.content ?: continue
            val lastMessageAt = obj["last_message_at"]?.jsonPrimitive?.content
            val volunteerId = obj["volunteer_id"]?.jsonPrimitive?.content

            val volunteerInfo = getVolunteerInfo(volunteerId)
            val unreadCount = getUnreadCount(convoId, orgId)

            previews += OrgConversationPreview(
                id = convoId,
                name = volunteerInfo.name,
                profilePictureUrl = volunteerInfo.profilePictureUrl,
                lastMessageAt = lastMessageAt,
                unreadCount = unreadCount
            )
        }

        return previews
    }

    private suspend fun getOrganisationInfo(orgId: String?): OrganisationInfo {
        if (orgId == null) return OrganisationInfo("Unknown")
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations?select=organisation_name&id=eq.$orgId") {
//                val token = appState.accessToken
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            val jsonArray = json.parseToJsonElement(rawJson).jsonArray
            val name = jsonArray.firstOrNull()?.jsonObject?.get("organisation_name")?.jsonPrimitive?.content ?: "Unknown"
            OrganisationInfo(name)
        } catch (e: Exception) {
            println("Organisation fetch error: ${e.message}")
            OrganisationInfo("Unknown")
        }
    }

    private suspend fun getVolunteerInfo(volunteerId: String?): VolunteerInfo {
        if (volunteerId == null) return VolunteerInfo("Unknown", null)
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users?select=name,profile_picture_url&id=eq.$volunteerId") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            val jsonArray = json.parseToJsonElement(rawJson).jsonArray
            val obj = jsonArray.firstOrNull()?.jsonObject
            val name = obj?.get("name")?.jsonPrimitive?.content ?: "Unknown"
            val pic = obj?.get("profile_picture_url")?.jsonPrimitive?.contentOrNull
            println("🔍 volunteerId: $volunteerId")
            println("📦 rawJson: $rawJson")
            VolunteerInfo(name, pic)
        } catch (e: Exception) {
            println("Volunteer fetch error: ${e.message}")
            VolunteerInfo("Unknown", null)
        }
    }

    data class OrganisationInfo(val name: String)
    data class VolunteerInfo(val name: String, val profilePictureUrl: String?)

    private suspend fun getUnreadCount(conversationId: String, volunteerId: String): Int {
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/messages?select=id&conversation_id=eq.$conversationId&is_read=eq.false&sender_id=neq.$volunteerId") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            val unreadMessages = json.parseToJsonElement(rawJson).jsonArray
            unreadMessages.size
        } catch (e: Exception) {
            println("Unread count fetch error: ${e.message}")
            0
        }
    }

    suspend fun getOrCreateConversation(volunteerId: String, organisationId: String): String {
        try {
            val token = appState.accessToken
            println("🔐 Access token used in getOrCreateConversation: $token")

            // 🔍 Check for existing conversation
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/conversations") {
                url {
                    parameters.append("select", "id")
                    parameters.append("volunteer_id", "eq.$volunteerId")
                    parameters.append("organisation_id", "eq.$organisationId")
                    parameters.append("status", "eq.active")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }

            val rawJson = response.bodyAsText()
            val parsed = json.parseToJsonElement(rawJson)

            if (parsed is JsonArray && parsed.isNotEmpty()) {
                val existing = parsed.first().jsonObject
                return existing["id"]?.jsonPrimitive?.content ?: throw IllegalStateException("Missing ID in existing conversation")
            }

            if (parsed is JsonObject && parsed.containsKey("code")) {
                println("Supabase error during lookup: ${parsed["message"]}")
            }

            // 🆕 Create new conversation
            val createResponse = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/conversations") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                    append("Accept", "application/json")
                }
                setBody(
                    """{
                    "volunteer_id": "$volunteerId",
                    "organisation_id": "$organisationId"
                }"""
                )
            }

            val createdJson = createResponse.bodyAsText()
            val createdParsed = json.parseToJsonElement(createdJson)

            if (createdParsed is JsonArray && createdParsed.isNotEmpty()) {
                val created = createdParsed.first().jsonObject
                return created["id"]?.jsonPrimitive?.content ?: throw IllegalStateException("Missing ID in created conversation")
            }

            println("Unexpected response during creation: $createdJson")
            throw IllegalStateException("Failed to create conversation")

        } catch (e: Exception) {
            println("Conversation lookup/create failed: ${e.message}")
            throw e
        }
    }

    private suspend fun getRepresentativeInfo(orgId: String?): VolunteerInfo {
        if (orgId == null) return VolunteerInfo("Unknown", null)
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users?select=name,profile_picture_url&id=eq.$orgId") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            val jsonArray = json.parseToJsonElement(rawJson).jsonArray
            val obj = jsonArray.firstOrNull()?.jsonObject
            val name = obj?.get("name")?.jsonPrimitive?.content ?: "Unknown"
            val pic = obj?.get("profile_picture_url")?.jsonPrimitive?.contentOrNull
            VolunteerInfo(name, pic)
        } catch (e: Exception) {
            println("Representative fetch error: ${e.message}")
            VolunteerInfo("Unknown", null)
        }
    }
}