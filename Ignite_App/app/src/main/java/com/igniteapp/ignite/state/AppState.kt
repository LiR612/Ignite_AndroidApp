package com.igniteapp.ignite.state

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.igniteapp.ignite.data.model.UserInfo
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class AppState(
    val httpClient: HttpClient,
    val appContext: Context
) {
    var accessToken by mutableStateOf<String?>(null)
    var refreshToken by mutableStateOf<String?>(null)
    var currentUserInfo by mutableStateOf<UserInfo?>(null)

    suspend fun refreshCurrentUserInfo() {
        val token = accessToken ?: return
        val sessionManager = SessionManager(appContext, this)
        val updatedUser = sessionManager.fetchUserInfo(token)
        if (updatedUser != null) {
            currentUserInfo = updatedUser
        }
    }
}

@Composable
fun rememberAppState(): AppState {
    val context = LocalContext.current
    val httpClient = remember {
        HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        explicitNulls = false
                    }
                )
            }
        }
    }

    return remember { AppState(httpClient, context) }
}