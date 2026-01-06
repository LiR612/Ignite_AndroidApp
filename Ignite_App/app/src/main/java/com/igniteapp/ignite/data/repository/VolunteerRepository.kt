package com.igniteapp.ignite.data.repository

import com.igniteapp.ignite.data.model.Volunteer
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.AvailabilitySlot
import com.igniteapp.ignite.data.model.UserInfo
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json


class VolunteerRepository(private val appState: AppState) {
    private val client = appState.httpClient
    private val token = appState.accessToken

    suspend fun getVolunteerDetails(volunteerId: String): Volunteer? {
        val response = client.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?select=skills,causes,bio," +
                "total_hours_volunteered,total_opportunities_completed,emergency_phone,commitment_preferences,modality_preferences&id=eq.$volunteerId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }
        val rawJson = response.bodyAsText()
        return Json.decodeFromString<List<Volunteer>>(rawJson).firstOrNull()
    }

    suspend fun getAvailabilitySlots(volunteerId: String): List<AvailabilitySlot> {
        val response = client.get("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_availability?select=day_of_week,start_time,end_time&volunteer_id=eq.$volunteerId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }
        val rawJson = response.bodyAsText()
        return Json.decodeFromString(rawJson)
    }

    suspend fun getUserInfoById(userId: String): UserInfo? {
        val response = client.get("${BuildConfig.SUPABASE_URL}/rest/v1/users?select=id,email,user_type,name,phone,profile_picture_url,is_active,location_address,location_point&id=eq.$userId") {
            headers {
                append("Authorization", "Bearer $token")
                append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                append("Accept", "application/json")
            }
        }
        val rawJson = response.bodyAsText()
        return Json.decodeFromString<List<UserInfo>>(rawJson).firstOrNull()
    }
    suspend fun clearRecommendationCache(volunteerId: String): Result<Unit> {
        return try {
            client.delete("${BuildConfig.SUPABASE_URL}/rest/v1/recommendation_cache?volunteer_id=eq.$volunteerId") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Prefer", "return=minimal") // Don't need response body
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}