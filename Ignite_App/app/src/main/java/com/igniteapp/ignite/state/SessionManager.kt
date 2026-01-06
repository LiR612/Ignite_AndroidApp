package com.igniteapp.ignite.state

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.navigation.NavHostController
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.UserInfo
import com.igniteapp.ignite.util.dataStore
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.json.JSONObject

class SessionManager(
    private val context: Context,
    private val appState: AppState
) {
    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun restoreSession(): Boolean {
        val prefs = context.dataStore.data.first()
        val accessToken = prefs[accessTokenKey]
        val refreshToken = prefs[refreshTokenKey]

        if (accessToken != null && !isTokenExpired(accessToken)) {
            appState.accessToken = accessToken
            appState.refreshToken = refreshToken
            appState.currentUserInfo = fetchUserInfo(accessToken)
            return true
        }

        if (refreshToken != null) {
            val newTokens = refreshAccessToken(refreshToken)
            if (newTokens != null) {
                appState.accessToken = newTokens.first
                appState.refreshToken = newTokens.second
                context.dataStore.edit { prefs ->
                    prefs[accessTokenKey] = newTokens.first
                    prefs[refreshTokenKey] = newTokens.second
                }
                appState.currentUserInfo = fetchUserInfo(newTokens.first)
                return true
            }
        }

        return false
    }

    private fun isTokenExpired(token: String): Boolean {
        val parts = token.split(".")
        if (parts.size != 3) return true
        val payload = android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE)
        val json = JSONObject(String(payload))
        val exp = json.optLong("exp", 0)
        val now = System.currentTimeMillis() / 1000
        return exp < now
    }

    private suspend fun refreshAccessToken(refreshToken: String): Pair<String, String>? {
        return try {
            val client = HttpClient {
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }
            val response: HttpResponse = client.post("${BuildConfig.SUPABASE_URL}/auth/v1/token?grant_type=refresh_token") {
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                }
                setBody("""{ "refresh_token": "$refreshToken" }""")
            }

            val body = response.bodyAsText()
            val json = JSONObject(body)
            val newAccess = json.getString("access_token")
            val newRefresh = json.getString("refresh_token")
            Pair(newAccess, newRefresh)
        } catch (e: Exception) {
            println("🔁 Token refresh failed: ${e.message}")
            null
        }
    }

    private fun decodeUserIdFromToken(token: String): String? {
        val parts = token.split(".")
        if (parts.size != 3) return null
        val payload = android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE)
        val json = JSONObject(String(payload))
        return json.optString("sub", null)
    }

    suspend fun fetchUserInfo(token: String): UserInfo? {
        val userId = decodeUserIdFromToken(token) ?: return null
        return try {
            val response = appState.httpClient.get(
                "${BuildConfig.SUPABASE_URL}/rest/v1/users?" +
                        "select=id,email,user_type,name,phone,profile_picture_url,is_active,location_address,location_point" +
                        "&id=eq.$userId"
            ) {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawJson = response.bodyAsText()
            println("✅ Raw user JSON: $rawJson")
            json.decodeFromString<List<UserInfo>>(rawJson).firstOrNull()
        } catch (e: Exception) {
            println("❌ Failed to fetch user info: ${e.message}")
            null
        }
    }

    suspend fun logout(navController: NavHostController) {
        // Clear persisted tokens
        context.dataStore.edit { prefs ->
            prefs.remove(accessTokenKey)
            prefs.remove(refreshTokenKey)
        }

        // Clear in-memory session
        appState.accessToken = null
        appState.refreshToken = null
        appState.currentUserInfo = null

        // Navigate to session check or welcome screen
        navController.navigate("welcome") {
            popUpTo(0) { inclusive = true } // Clears entire back stack
        }
    }
}