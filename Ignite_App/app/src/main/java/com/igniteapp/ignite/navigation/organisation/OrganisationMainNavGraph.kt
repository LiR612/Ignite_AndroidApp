package com.igniteapp.ignite.navigation.organisation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.repository.ApplicationRepository
import com.igniteapp.ignite.data.repository.ConversationRepository
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.organisation.OrganisationViewModel
import com.igniteapp.ignite.screens.organisation.*
import com.igniteapp.ignite.screens.volunteer.OpportunityDetailScreen
import kotlinx.coroutines.launch

fun NavGraphBuilder.organisationMainNavGraph(
    navController: NavHostController, // tabNavController
    parentNavController: NavHostController, // root NavController
    appState: AppState,
    organisationViewModel: OrganisationViewModel
) {
    composable(OrganisationTab.Home.route) {
        OrganisationHomeTabScreen(navController, appState)
    }

    composable(OrganisationTab.Messages.route) {
        OrganisationChatListScreen(
            navController = navController,
            conversationRepository = ConversationRepository(appState),
            currentUserId = appState.currentUserInfo?.id ?: ""
        )
    }

    composable("$OrganisationChatRoute/{conversationId}") { backStackEntry ->
        val conversationId = backStackEntry.arguments?.getString("conversationId")
        if (conversationId != null) {
            OrganisationChatScreen(
                navController = navController,
                conversationId = conversationId,
                appState = appState
            )
        }
    }

    composable(OrganisationTab.Applications.route) {
        val organisationId = appState.currentUserInfo?.id ?: return@composable
        val applicationRepository = ApplicationRepository(appState)

        OrganisationApplicationsScreen(
            navController = navController,
            appState = appState,
            repository = applicationRepository,
            organisationId = organisationId
        )
    }

    composable("$OrganisationViewOpportunityRoute/{opportunityId}") { backStackEntry ->
        val opportunityId = backStackEntry.arguments?.getString("opportunityId") ?: return@composable

        OrganisationViewOpportunityScreen(
            navController = navController,
            opportunityId = opportunityId,
            appState = appState
        )
    }

    composable("$OrganisationViewVolunteerProfileRoute/{volunteerId}/{requestId}") { backStackEntry ->
        val volunteerId = backStackEntry.arguments?.getString("volunteerId") ?: return@composable
        val requestId = backStackEntry.arguments?.getString("requestId") ?: return@composable

        OrganisationViewVolunteerProfileScreen(
            navController = navController,
            volunteerId = volunteerId,
            requestId = requestId,
            appState = appState
        )
    }

    composable("$OrganisationViewOpportunityApplicationRoute/{requestId}") { backStackEntry ->
        val requestId = backStackEntry.arguments?.getString("requestId") ?: return@composable

        OrgViewApplicationScreen(
            navController = navController,
            requestId = requestId,
            appState = appState
        )
    }

    composable(OrganisationTab.Profile.route) {
        OrganisationProfileScreen(
            navController = navController,
            appState = appState,
            parentNavController = parentNavController,
        )
    }

    composable(route = OrganisationAddOpportunity) {
        OrganisationCreateOpportunityScreen(
            navController = navController,
            appState = appState
        )
    }

    composable("organisationEditRepDetails") {
        OrganisationEditRepresentativeDetailsScreen(navController, appState)
    }
    composable("organisationEditOrgDetails") {
        OrganisationEditOrganisationDetailsScreen(navController, appState)
    }
    composable("organisationEditLocation") {
        OrganisationEditLocationScreen(navController, appState)
    }
}