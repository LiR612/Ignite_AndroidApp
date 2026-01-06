package com.igniteapp.ignite.navigation.volunteer

import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.igniteapp.ignite.screens.volunteer.*
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerRegistViewModel
import com.igniteapp.ignite.data.repository.*
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun NavGraphBuilder.volunteerRegistNavGraph(navController: NavHostController) {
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
        route = "volunteerRegistrationFlow",
        startDestination = "volunteerStart"
    ) {
        composable("volunteerStart") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry) {
                VolunteerRegistViewModel(
                    skillRepository = SkillRepository(httpClient),
                    causeRepository = CauseRepository(httpClient)
                )
            }

            VolunteerRegistDetailsScreen(
                viewModel = viewModel,
                onNext = { navController.navigate("volunteerLocation") },
                onLoginClick = { navController.navigate("login") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("volunteerLocation") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry)

            VolunteerRegistLocationScreen(
                viewModel = viewModel,
                onConfirmLocation = { navController.navigate("volunteerSkills") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("volunteerSkills") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry)

            VolunteerRegistSkillsScreen(
                viewModel = viewModel,
                onNextClick = { navController.navigate("volunteerCauses") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("volunteerCauses") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry)

            VolunteerRegistCausesScreen(
                viewModel = viewModel,
                onNextClick = { navController.navigate("volunteerCommitment") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("volunteerCommitment") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry)

            VolunteerRegistCommitmentScreen(
                viewModel = viewModel,
                onNextClick = { navController.navigate("volunteerModality") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("volunteerModality") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry)

            VolunteerRegistModalityScreen(
                viewModel = viewModel,
                onNextClick = { navController.navigate("volunteerAvailability") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("volunteerAvailability") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("volunteerRegistrationFlow")
            }
            val viewModel: VolunteerRegistViewModel = viewModel(parentEntry)

            VolunteerRegistAvailabilityScreen(
                viewModel = viewModel,
                httpClient = httpClient,
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
