package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.model.RatedOpportunity
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.navigation.volunteer.VolunteerViewOpportunityRoute
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.ui.components.OpportunityCard
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import kotlinx.coroutines.launch

@Composable
fun VolunteerTasksScreen(
    navController: NavHostController,
    viewModel: VolunteerViewModel,
    appState: AppState
) {
    val userId = appState.currentUserInfo?.id
    val opportunityRepo = remember { OpportunityRepository(appState) }
    var selectedTab by remember { mutableStateOf("Active") }
    var showRatingDialog by remember { mutableStateOf(false) }
    var selectedRating by remember { mutableStateOf(0) }
    var ratingTargetParticipationId by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var ratedOpportunities by remember { mutableStateOf<List<RatedOpportunity>>(emptyList()) }

    val coroutineScope = rememberCoroutineScope()

    fun refreshTasks() {
        coroutineScope.launch {
            isLoading = true
            if (userId != null) {
                val participations = opportunityRepo.getParticipationsForVolunteer(userId)
                val ratings = opportunityRepo.getRatingsForVolunteer(userId)

                ratedOpportunities = participations.mapNotNull { participation ->
                    val opportunity = opportunityRepo.getOpportunityByIdforTask(participation.opportunityId)
                    opportunity?.let {
                        val rating = ratings.find { it.participationId == participation.id }?.rating
                        RatedOpportunity(
                            participationId = participation.id,
                            opportunity = it,
                            status = participation.status,
                            rating = rating
                        )
                    }
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(userId) {
        if (userId != null) {
            refreshTasks()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Your Tasks",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Tab Selector
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Active", "Completed").forEach { tab ->
                val isSelected = tab == selectedTab
                Text(
                    text = tab,
                    modifier = Modifier
                        .clickable { selectedTab = tab }
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else Color.Transparent,
                            shape = MaterialTheme.shapes.small
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val filtered = ratedOpportunities.filter {
            it.status.equals(selectedTab.lowercase(), ignoreCase = true)
        }
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Loading your tasks...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            ratedOpportunities.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "You haven’t joined any opportunities yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            filtered.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No ${selectedTab.lowercase()} tasks found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtered) { task ->
                        TaskCard(
                            task = task,
                            onRateClick = { participationId ->
                                selectedRating = 0
                                ratingTargetParticipationId = participationId
                                showRatingDialog = true
                            },
                            onCardClick = {
                                viewModel.selectedOpportunity.value = task.opportunity
                                navController?.navigate(VolunteerViewOpportunityRoute)
                            }
                        )
                    }
                }
            }
        }
    }
    if (showRatingDialog && ratingTargetParticipationId != null) {
        Dialog(onDismissRequest = { showRatingDialog = false }) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 4.dp,
                modifier = Modifier.padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Rate your experience", style = MaterialTheme.typography.titleMedium)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            IconToggleButton(
                                checked = selectedRating >= star,
                                onCheckedChange = { selectedRating = star },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (selectedRating >= star) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star Star",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }


                    Spacer(modifier = Modifier.height(16.dp))

                    if (selectedRating > 0) {
                        Text(
                            "$selectedRating Star(s)\nThank you for making a positive impact!",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Button(onClick = {
                        val opportunity = ratedOpportunities.find { it.participationId == ratingTargetParticipationId }?.opportunity
                        val volunteerId = appState.currentUserInfo?.id

                        if (opportunity != null && volunteerId != null && ratingTargetParticipationId != null) {
                            coroutineScope.launch {
                                val success = opportunityRepo.submitRating(
                                    participationId = ratingTargetParticipationId!!,
                                    volunteerId = volunteerId,
                                    opportunityId = opportunity.id,
                                    rating = selectedRating
                                )
                                if (success) {
                                    showRatingDialog = false
                                    val ratingUpdateSuccess = opportunityRepo.updateOrganisationAverageRating(opportunity.organisationId)
                                    if (!ratingUpdateSuccess) {
                                        println("⚠️ Failed to update organization average rating")
                                    }
                                    refreshTasks()
                                }
                            }
                        }
                    }) {
                        Text("Rate")
                    }
                }
            }
        }
    }
}

@Composable
fun TaskCard(
    task: RatedOpportunity,
    onRateClick: (String) -> Unit,
    onCardClick: () -> Unit
) {
    val opp = task.opportunity

    val cardColor = MaterialTheme.colorScheme.secondary
    val textColor = MaterialTheme.colorScheme.onSecondary
    val chipColor = MaterialTheme.colorScheme.background.copy(alpha = 0.2f)
    val chipTextColor = MaterialTheme.colorScheme.background

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Organisation logo
                AsyncImage(
                    model = opp.logoUrl ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/organisation-logos/default/org_default.png",
                    contentDescription = "${opp.organisationId} logo",
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(48.dp)
                        .clip(RoundedCornerShape(20))
                )

                // Title and Organisation name
                Column {
                    Text(
                        text = opp.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor
                    )
                    Text(
                        text = "By ${opp.organisationName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Skills:", style = MaterialTheme.typography.bodySmall, color = textColor)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                opp.requiredSkills.forEach { skill ->
                    AssistChip(
                        onClick = {},
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = chipColor,
                            labelColor = chipTextColor
                        ),
                        label = { Text(skill) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Mode:", style = MaterialTheme.typography.bodySmall, color = textColor)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                opp.modality.forEach { mode ->
                    AssistChip(
                        onClick = {},
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = chipColor,
                            labelColor = chipTextColor
                        ),
                        label = { Text(mode) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Start: ${opp.startDate}", style = MaterialTheme.typography.bodySmall, color = textColor)
            opp.defaultDuration?.let {
                Text("Duration: $it", style = MaterialTheme.typography.bodySmall, color = textColor)
            }

            if (task.status == "completed") {
                Spacer(modifier = Modifier.height(16.dp))
                if (task.rating != null) {
                    Text("Rated: ${task.rating} ⭐", style = MaterialTheme.typography.bodyMedium, color = textColor)
                } else {
                    Button(onClick = { onRateClick(task.participationId) }) {
                        Text("Rate")
                    }
                }
            }
        }
    }
}
