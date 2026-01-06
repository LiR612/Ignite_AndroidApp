package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.R
import com.igniteapp.ignite.data.model.VolunteerFilterState
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.navigation.organisation.OrganisationAddOpportunity
import com.igniteapp.ignite.navigation.organisation.OrganisationViewOpportunityRoute
import com.igniteapp.ignite.ui.components.OpportunityCard
import kotlinx.coroutines.launch

@Composable
fun OrganisationHomeTabScreen(
    navController: NavHostController? = null,
    appState: AppState
) {
    val opportunityRepository = OpportunityRepository(appState)
    val organisationId = appState.currentUserInfo?.id ?: return
    val coroutineScope = rememberCoroutineScope()

    var postedOpportunities by remember { mutableStateOf<List<com.igniteapp.ignite.data.model.Opportunity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(organisationId) {
        coroutineScope.launch {
            val result = opportunityRepository.getOpportunitiesByOrganisation(organisationId)
            postedOpportunities = result
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Row: Ignite Logo
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                painter = painterResource(id = R.drawable.ignite_long_text_logo),
                contentDescription = "Ignite Logo",
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(54.dp),
                tint = Color.Unspecified
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your Posted Opportunities",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
        } else if (postedOpportunities.isEmpty()) {
            Text(
                text = "You haven't posted any opportunities yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(postedOpportunities) { opportunity ->
                    OpportunityCard(opportunity = opportunity) {
                        navController?.navigate("$OrganisationViewOpportunityRoute/${opportunity.id}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add Opportunity Button
        Button(
            onClick = { navController?.navigate(OrganisationAddOpportunity) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Add Opportunity", style = MaterialTheme.typography.labelLarge)
        }
    }
}