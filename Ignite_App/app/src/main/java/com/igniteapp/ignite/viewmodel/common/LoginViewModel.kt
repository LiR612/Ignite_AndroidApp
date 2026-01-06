package com.igniteapp.ignite.viewmodel.common

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.UserInfo
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.util.dataStore
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey

class LoginViewModel(
    private val httpClient: HttpClient,
    private val context: Context,
    private val appState: AppState
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginResult?>(null)
    val loginState: StateFlow<LoginResult?> = _loginState

    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val userTypeKey = stringPreferencesKey("user_type")

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                val response: HttpResponse = httpClient.post(
                    "https://dpbqgqbjxdigkgtjjdyl.supabase.co/functions/v1/auth-login"
                ) {
                    contentType(ContentType.Application.Json)
                    header("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
                    setBody(LoginPayload(email, password))
                }

                val body = response.bodyAsText()
                println("Login response body: $body")

                val json = Json.parseToJsonElement(body).jsonObject

                if (response.status == HttpStatusCode.OK) {
                    val userJson = json["user"]?.jsonObject
                    val sessionJson = json["session"]?.jsonObject

                    val userId = userJson?.get("id")?.jsonPrimitive?.contentOrNull
                    val emailFromJson = userJson?.get("email")?.jsonPrimitive?.contentOrNull
                    val userType = json["user_type"]?.jsonPrimitive?.contentOrNull
                    val name = emailFromJson // fallback to email as name
                    val profilePictureUrl = null // not present in response

                    val accessToken = sessionJson?.get("access_token")?.jsonPrimitive?.contentOrNull
                    val refreshToken = sessionJson?.get("refresh_token")?.jsonPrimitive?.contentOrNull

                    if (userId != null && emailFromJson != null && userType != null && accessToken != null && refreshToken != null) {
                        // ✅ Persist tokens
                        context.dataStore.edit { prefs ->
                            prefs[accessTokenKey] = accessToken
                            prefs[refreshTokenKey] = refreshToken
                            prefs[userTypeKey] = userType
                        }

                        // ✅ Update AppState immediately
                        appState.accessToken = accessToken
                        appState.refreshToken = refreshToken
//                        appState.currentUserInfo = UserInfo(
//                            id = userId,
//                            email = emailFromJson,
//                            userType = userType,
//                            name = name ?: "Unknown",
//                            phone = null,
//                            profilePictureUrl = profilePictureUrl,
//                            isActive = true,
//                            locationAddress = null,
//                            locationPoint = null
//                        )

                        _loginState.value = LoginResult.Success(
                            userId = userId,
                            email = emailFromJson,
                            userType = userType,
                            name = name ?: "Unknown",
                            profilePictureUrl = profilePictureUrl
                        )
                    } else {
                        _loginState.value = LoginResult.Error("Missing session data in response")
                    }
                } else {
                    val errorMsg = json["error"]?.jsonPrimitive?.content ?: "Login failed"
                    _loginState.value = LoginResult.Error(errorMsg)
                }
            } catch (e: Exception) {
                _loginState.value = LoginResult.Error("Network error: ${e.message}")
            }
        }
    }

    @Serializable
    data class LoginPayload(val email: String, val password: String)
}

fun LoginResult.Success.toUserInfo(): UserInfo {
    return UserInfo(
        id = userId,
        email = email,
        userType = userType,
        name = name,
        phone = null,
        profilePictureUrl = profilePictureUrl,
        isActive = true,
        locationAddress = null,
        locationPoint = null
    )
}


sealed class LoginResult {
    data class Success(
        val userId: String,
        val email: String,
        val userType: String,
        val name: String,
        val profilePictureUrl: String?
    ) : LoginResult()

    data class Error(val message: String) : LoginResult()
}