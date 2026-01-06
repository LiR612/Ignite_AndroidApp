package com.igniteapp.ignite.navigation.organisation

import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.igniteapp.ignite.screens.organisation.*
import com.igniteapp.ignite.viewmodel.organisation.OrganisationRegistViewModel
import com.igniteapp.ignite.data.repository.CauseRepository
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun NavGraphBuilder.organisationRegistNavGraph(navController: NavHostController) {
    val httpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    // 🔑 Parent flow
    navigation(
        route = "organisationRegistrationFlow",
        startDestination = "organisationStart"
    ) {
        composable("organisationStart") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("organisationRegistrationFlow")
            }

            val viewModel: OrganisationRegistViewModel = viewModel(parentEntry) {
                OrganisationRegistViewModel(
                    causeRepository = CauseRepository(httpClient)
                )
            }

            OrganisationRegistRepDetailsScreen(
                viewModel = viewModel,
                onLoginClick = {navController.navigate("login")  },
                onNextClick = { navController.navigate("organisationDetails") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("organisationDetails") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("organisationRegistrationFlow")
            }
            val viewModel: OrganisationRegistViewModel = viewModel(parentEntry)

            OrganisationRegistDetailsScreen(
                viewModel = viewModel,
                onNextClick = { navController.navigate("organisationLocation") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("organisationLocation") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("organisationRegistrationFlow")
            }
            val viewModel: OrganisationRegistViewModel = viewModel(parentEntry)

            OrganisationRegistLocationScreen(
                viewModel = viewModel,
                onConfirmLocation = { navController.navigate("organisationRepRole") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("organisationRepRole") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("organisationRegistrationFlow")
            }
            val viewModel: OrganisationRegistViewModel = viewModel(parentEntry)

            OrganisationRegistRepRoleScreen(
                viewModel = viewModel,
                onNextClick = { navController.navigate("organisationCauses") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("organisationCauses") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("organisationRegistrationFlow")
            }
            val viewModel: OrganisationRegistViewModel = viewModel(parentEntry)

            OrganisationRegistCauseScreen(
                viewModel = viewModel,
                httpClient = httpClient,
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }

    }
}