package com.igniteapp.ignite.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.igniteapp.ignite.navigation.organisation.organisationRegistNavGraph
import com.igniteapp.ignite.navigation.volunteer.volunteerRegistNavGraph
import com.igniteapp.ignite.screens.common.*
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.state.rememberAppState
import com.igniteapp.ignite.viewmodel.common.LoginViewModel
import com.igniteapp.ignite.viewmodel.common.toUserInfo
import com.igniteapp.ignite.viewmodel.common.*

@Composable
fun MainNavGraph(navController: NavHostController) {
    val appState = rememberAppState()

    NavHost(
        navController = navController,
        startDestination = "sessionCheck"
    ) {
        composable("sessionCheck") {
            SessionCheckScreen(navController, appState)
        }

        composable("welcome") {
            WelcomeScreen(
                onGetStartedClick = { navController.navigate("accountType") },
                onLoginClick = { navController.navigate("login") }
            )
        }

        composable("login") {
            val context = LocalContext.current
            val viewModel: LoginViewModel = viewModel {
                LoginViewModel(
                    httpClient = appState.httpClient,
                    context = context,
                    appState = appState
                )
            }
            val loginState by viewModel.loginState.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }

            Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                LoginScreen(
                    modifier = Modifier.padding(padding),
                    onLoginClick = { email, password ->
                        viewModel.login(email, password)
                    },
                    onCreateAccountClick = {
                        navController.navigate("accountType")
                    }
                )
            }

//            LaunchedEffect(loginState) {
//                when (val result = loginState) {
//                    is LoginResult.Error -> {
//                        snackbarHostState.showSnackbar(result.message)
//                    }
//                    is LoginResult.Success -> {
//                        appState.currentUserInfo = result.toUserInfo()
//
//                        when (result.userType) {
//                            "volunteer" -> navController.navigate("volunteerMain")
//                            "organisation" -> navController.navigate("organisationMain")
//                            else -> navController.navigate("welcome")
//                        }
//                    }
//                    else -> Unit
//                }
//            }
            LaunchedEffect(loginState) {
                when (val result = loginState) {
                    is LoginResult.Error -> {
                        snackbarHostState.showSnackbar(result.message)
                    }
                    is LoginResult.Success -> {
                        appState.refreshCurrentUserInfo()

                        when (result.userType) {
                            "volunteer" -> navController.navigate("volunteerMain") {
                                popUpTo(0) { inclusive = true }
                            }
                            "organisation" -> navController.navigate("organisationMain") {
                                popUpTo(0) { inclusive = true }
                            }
                            else -> navController.navigate("welcome")
                        }
                    }
                    else -> Unit
                }
            }
        }

        composable("accountType") {
            AccountTypeSelectionScreen(
                onContinueClick = { selectedType ->
                    if (selectedType == "volunteer") {
                        navController.navigate("volunteerRegistrationFlow")
                    } else {
                        navController.navigate("organisationRegistrationFlow")
                    }
                }
            )
        }

        volunteerRegistNavGraph(navController)
        organisationRegistNavGraph(navController)
        homeNavGraph(navController, appState)
    }
}