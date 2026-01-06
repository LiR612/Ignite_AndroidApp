package com.igniteapp.ignite.data.repository

import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.Organisation
import com.igniteapp.ignite.data.model.OrganisationProfile
import com.igniteapp.ignite.data.model.UserLocation
import com.igniteapp.ignite.state.AppState
//import com.igniteapp.ignite.data.model.User
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.call.*
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class OrganisationRepository(private val appState: AppState) {
    private val httpClient = appState.httpClient
    private val json = Json {
        ignoreUnknownKeys = true
    }
    val token = appState.accessToken

    suspend fun getOrganisations(): List<Organisation> {
        println(" Using token in OrganisationRepository: $token")
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations?select=*&order=organisation_name.asc") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            json.decodeFromString<List<Organisation>>(rawJson)
        } catch (e: Exception) {
            println("Organisation fetch error: ${e.message}")
            emptyList()
        }
    }

    suspend fun getOrganisationById(id: String): Organisation? {
        return try {
            //  Fetch organisation
            val orgResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations?select=*&id=eq.$id") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val orgJson = orgResponse.bodyAsText()
            val organisation = json.decodeFromString<List<Organisation>>(orgJson).firstOrNull()

            //  Fetch user data (location lives here)
            val userResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users?select=location_address,location_point&id=eq.$id") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val userJson = userResponse.bodyAsText()
            val user = json.decodeFromString<List<UserLocation>>(userJson).firstOrNull()

            //  Log for debugging
            println("Organisation JSON:\n$orgJson")
            println("User JSON:\n$userJson")
            println("Parsed Organisation: ${organisation?.organisationName}")
            println("Location Address: ${user?.locationAddress}")
            println("Location Point: ${user?.locationPoint}")

            //  Merge location into organisation
            return organisation?.copy(
                locationAddress = user?.locationAddress,
                locationPoint = user?.locationPoint
            )
        } catch (e: Exception) {
            println("Organisation fetch error: ${e.message}")
            null
        }
    }

    suspend fun getOrganisationProfile(userId: String): OrganisationProfile? {
        val userResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users") {
            url {
                parameters.append("select", "id,email,name,phone,profile_picture_url,location_address")
                parameters.append("id", "eq.$userId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
            }
        }

        val orgResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
            url {
                parameters.append("select", "*")
                parameters.append("id", "eq.$userId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
            }
        }

        val userJson = userResponse.bodyAsText()
        val orgJson = orgResponse.bodyAsText()

        val user = Json.decodeFromString<List<JsonObject>>(userJson).firstOrNull()
        val org = Json.decodeFromString<List<Organisation>>(orgJson).firstOrNull()

        return if (user != null && org != null) {
            OrganisationProfile(
                userId = user["id"]!!.jsonPrimitive.content,
                email = user["email"]!!.jsonPrimitive.content,
                name = user["name"]!!.jsonPrimitive.content,
                phone = user["phone"]?.jsonPrimitive?.contentOrNull,
                profilePictureUrl = user["profile_picture_url"]?.jsonPrimitive?.contentOrNull,
                locationAddress = user["location_address"]?.jsonPrimitive?.contentOrNull,
                organisation = org
            )
        } else null
    }

    suspend fun getOrganisationCause(userId: String): String? {
        val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/organisations") {
            url {
                parameters.append("select", "primary_cause")
                parameters.append("id", "eq.$userId")
                parameters.append("limit", "1")
            }
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
            }
        }

        val body = response.bodyAsText()
        val json = Json.decodeFromString<List<JsonObject>>(body).firstOrNull()
        return json?.get("primary_cause")?.jsonPrimitive?.contentOrNull
    }
}