package com.igniteapp.ignite.screens.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.igniteapp.ignite.util.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.stringPreferencesKey
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.state.SessionManager

@Composable
fun SessionCheckScreen(navController: NavHostController, appState: AppState) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            val sessionManager = SessionManager(context, appState)
            val restored = sessionManager.restoreSession()

            if (restored) {
                val userType = appState.currentUserInfo?.userType ?: "volunteer" // fallback
                when (userType) {
                    "volunteer" -> navController.navigate("volunteerMain") {
                        popUpTo("sessionCheck") { inclusive = true }
                    }
                    "organisation" -> navController.navigate("organisationMain") {
                        popUpTo("sessionCheck") { inclusive = true }
                    }
                    else -> navController.navigate("welcome") {
                        popUpTo("sessionCheck") { inclusive = true }
                    }
                }
            } else {
                navController.navigate("welcome") {
                    popUpTo("sessionCheck") { inclusive = true }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}