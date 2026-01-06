package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.R
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.data.repository.RecommendationRepository
import com.igniteapp.ignite.navigation.volunteer.*
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.ui.components.OpportunityCard
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import kotlinx.coroutines.launch


@Composable
fun VolunteerHomeTabScreen(
    appState: AppState,
    navController: NavHostController? = null,
    viewModel: VolunteerViewModel
) {
    val scope = rememberCoroutineScope()
    val recommendationRepository = remember { RecommendationRepository(appState) }
    val opportunityRepository = remember { OpportunityRepository(appState) }

    var opportunities by remember { mutableStateOf<List<Opportunity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val filterState = viewModel.activeFilterState
    val userId = appState.currentUserInfo?.id
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(filterState, userId) {
        if (userId == null) return@LaunchedEffect

        isLoading = true
        scope.launch {
            if (filterState == null) {
                val triggered = recommendationRepository.triggerRecommendation(userId)
                println("Triggered backend: $triggered")
                if (triggered) {
                    val results = recommendationRepository.fetchRecommendedOpportunities(userId)
                    println(" Fetched ${results.size} recommendations")
                    opportunities = results
                }
            } else {
                val results = opportunityRepository.getFilteredOpportunities(userId, filterState)
                println("Fetched ${results.size} filtered opportunities")
                opportunities = results
            }
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = { navController?.navigate(VolunteerViewOrganisationsRoute) },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = "Organisations",
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                )
            }

            Icon(
                painter = painterResource(id = R.drawable.ignite_long_text_logo),
                contentDescription = "Ignite Logo",
                modifier = Modifier.align(Alignment.Center).height(54.dp),
                tint = Color.Unspecified
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    searchQuery = query
                },
                placeholder = {
                    Text("Search Opportunities", style = MaterialTheme.typography.labelLarge)
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .height(56.dp),
                singleLine = true
            )

            Button(
                onClick = { navController?.navigate(VolunteerFilterRoute) },
                shape = RoundedCornerShape(10),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_filter_alt_24),
                    contentDescription = "Filter",
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        if (filterState != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtered Results",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                TextButton(onClick = { viewModel.setFilterState(null) }) {
                    Text("Clear Filter")
                }
            }
        } else {
            Text(
                text = "Recommended For You",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (opportunities.isEmpty()) {
            Text(
                text = "No opportunities available.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            val filteredOpportunities = opportunities.filter { opportunity ->
                val query = searchQuery.trim().lowercase()
                if (query.isEmpty()) return@filter true

                opportunity.title.lowercase().contains(query)
            }

            LazyColumn {
                items(filteredOpportunities) { opportunity ->
                    OpportunityCard(
                        opportunity = opportunity,
                        onClick = {
                            viewModel.selectedOpportunity.value = opportunity
                            navController?.navigate(VolunteerViewOpportunityRoute)
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}