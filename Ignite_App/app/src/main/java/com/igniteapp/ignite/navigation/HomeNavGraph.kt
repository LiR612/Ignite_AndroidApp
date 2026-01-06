package com.igniteapp.ignite.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.igniteapp.ignite.screens.organisation.OrganisationMainScreen
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.ui.screens.volunteer.VolunteerMainScreen
// import com.igniteapp.ignite.ui.screens.organisation.OrganisationMainScreen

fun NavGraphBuilder.homeNavGraph(
    navController: NavHostController,
    appState: AppState
) {
    composable("volunteerMain") {
        VolunteerMainScreen(
            parentNavController = navController,
            appState = appState
        )
    }

    composable("organisationMain") {
        OrganisationMainScreen(
            parentNavController = navController,
            appState = appState
        )
    }
}