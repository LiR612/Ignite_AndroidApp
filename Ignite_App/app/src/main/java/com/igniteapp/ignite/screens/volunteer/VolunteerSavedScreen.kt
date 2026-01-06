package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.navigation.volunteer.VolunteerViewOpportunityRoute
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.ui.components.OpportunityCard
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel

@Composable
fun VolunteerSavedScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: VolunteerViewModel
) {
    val volunteerId = appState.currentUserInfo?.id
    val opportunityRepository = remember { OpportunityRepository(appState) }

    var isLoading by remember { mutableStateOf(true) }
    var savedOpportunities by remember { mutableStateOf<List<Opportunity>>(emptyList()) }

    LaunchedEffect(volunteerId) {
        if (volunteerId != null) {
            savedOpportunities = opportunityRepository.getSavedOpportunities(volunteerId)
        }
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Saved Opportunities",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            savedOpportunities.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "You haven’t saved any opportunities yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(savedOpportunities) { opportunity ->
                        OpportunityCard(
                            opportunity = opportunity,
                            onClick = {
                                viewModel.selectedOpportunity.value = opportunity
                                navController?.navigate(VolunteerViewOpportunityRoute)
                            }
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun SavedOpportunityCard(
    opportunity: Opportunity,
    navController: NavHostController
) {
    val statusColor = when (opportunity.status) {
        "published" -> MaterialTheme.colorScheme.primary
        "closed" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.secondary
    }

    val statusLabel = when (opportunity.status) {
        "published" -> "Available"
        "closed" -> "Closed"
        else -> "Unknown"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = opportunity.logoUrl,
                contentDescription = opportunity.title,
                modifier = Modifier
                    .size(48.dp)
                    .padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = opportunity.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = opportunity.commitmentType,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = opportunity.modality.joinToString(", ").replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
            }
            Text(
                text = statusLabel,
                color = statusColor,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.align(Alignment.Top)
            )
        }
    }
}