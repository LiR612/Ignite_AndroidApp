package com.igniteapp.ignite.navigation.volunteer

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.igniteapp.ignite.data.repository.*
import com.igniteapp.ignite.screens.volunteer.*
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel

fun NavGraphBuilder.volunteerMainNavGraph(
    navController: NavHostController, // tabNavController
    parentNavController: NavHostController, // root NavController
    appState: AppState,
    volunteerViewModel: VolunteerViewModel
) {
    composable(VolunteerTab.Home.route) {
        VolunteerHomeTabScreen(navController = navController, viewModel = volunteerViewModel, appState = appState
        )
    }

    composable(VolunteerFilterRoute) {
        VolunteerFilterScreen(
            causeRepository = CauseRepository(appState.httpClient),
            skillRepository = SkillRepository(appState.httpClient),
            onSearch = { filterState ->
                volunteerViewModel.setFilterState(filterState)
                navController.popBackStack()
            }
        )
    }

    composable(VolunteerViewOrganisationsRoute) {
        val organisationRepository = OrganisationRepository(appState)
        VolunteerViewOrganisationsScreen(navController, organisationRepository)
    }

    composable("$OrganisationDetailRoute/{orgId}") { backStackEntry ->
        val orgId = backStackEntry.arguments?.getString("orgId")

        val organisationRepository = OrganisationRepository(appState)
        val opportunityRepository = OpportunityRepository(appState)
        val conversationRepository = ConversationRepository(appState)

        OrganisationDetailScreen(
            orgId = orgId,
            navController = navController,
            organisationRepository = organisationRepository,
            opportunityRepository = opportunityRepository,
            conversationRepository = conversationRepository,
            appState = appState,
            viewModel = volunteerViewModel
        )
    }

    composable("$VolunteerChatRoute/{conversationId}") { backStackEntry ->
        val conversationId = backStackEntry.arguments?.getString("conversationId")
        if (conversationId != null) {
            VolunteerChatScreen(
                navController = navController,
                conversationId = conversationId,
                appState = appState
            )
        }
    }

    composable(VolunteerTab.Messages.route) {
        VolunteerChatListScreen(
            navController = navController,
            conversationRepository = ConversationRepository(appState),
            currentUserId = appState.currentUserInfo?.id ?: ""
        )
    }

    composable(VolunteerTab.Saved.route) {
        VolunteerSavedScreen(
            navController = navController,
            appState = appState,
            viewModel = volunteerViewModel
        )
    }

    composable(VolunteerTab.Profile.route) {
        VolunteerProfileScreen(
            navController = navController, // tabNavController
            parentNavController = parentNavController, // root NavController
            appState = appState
        )
    }

    composable(VolunteerEditSkills) {
        VolunteerEditSkillsScreen(
            navController = navController,
            appState = appState
        )
    }

    composable(VolunteerEditCauses) {
        VolunteerEditCausesScreen(
            navController = navController,
            appState = appState
        )
    }

    composable(VolunteerEditCommitmentAndModality) {
        VolunteerEditCommitmentAndModalityScreen(
            navController = navController,
            appState = appState
        )
    }

    composable(VolunteerEditPersonalDetails) {
        VolunteerEditPersonalDetailsScreen(
            navController = navController,
            appState = appState
        )
    }

    composable(VolunteerEditLocation) {
        VolunteerEditLocationScreen(
            navController = navController,
            appState = appState
        )
    }
    composable(VolunteerEditAvailability) {
        VolunteerEditAvailabilityScreen(
            navController = navController,
            appState = appState
        )
    }

    composable(VolunteerTab.Tasks.route) {
        VolunteerTasksScreen(
            navController = navController, // tabNavController
            viewModel = volunteerViewModel,
            appState = appState
        )
    }

    composable(VolunteerViewOpportunityRoute) {
        val opportunity = volunteerViewModel.selectedOpportunity.value

        if (opportunity != null) {
            OpportunityDetailScreen(
                navController = navController,
                opportunity = opportunity,
                appState = appState
            )
        }
    }

    composable(VolunteerViewOpportunityApplication) { backStackEntry ->
        val opportunityId = backStackEntry.arguments?.getString("opportunityId") ?: return@composable
        VolunteerApplicationTrackingScreen(
            navController = navController,
            opportunityId = opportunityId,
            appState = appState
        )
    }
}