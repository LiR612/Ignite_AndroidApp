package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.model.ApplicationCheckpoint
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.navigation.volunteer.VolunteerTab
import com.igniteapp.ignite.state.AppState

@Composable
fun VolunteerApplicationTrackingScreen(
    navController: NavHostController,
    opportunityId: String,
    appState: AppState
) {
    val volunteerId = appState.currentUserInfo?.id ?: return
    val opportunityRepo = remember { OpportunityRepository(appState) }

    var checkpoints by remember { mutableStateOf<List<ApplicationCheckpoint>>(emptyList()) }
    var opportunity by remember { mutableStateOf<Opportunity?>(null) }

    LaunchedEffect(opportunityId) {
        opportunity = opportunityRepo.getOpportunityById(opportunityId)

        val request = opportunityRepo.getVolunteerRequest(volunteerId, opportunityId)
        val interaction = opportunityRepo.getVolunteerInteraction(volunteerId, opportunityId)

        val applied = request?.createdAt != null
        val approved = request?.status == "approved"
        val rejected = request?.status == "rejected"
        val volunteered = interaction?.interactionType == "volunteered"

        checkpoints = listOf(
            ApplicationCheckpoint("Applied", "", applied),
            ApplicationCheckpoint(
                label = when {
                    approved -> "Approved"
                    rejected -> "Rejected"
                    else -> "Pending Review"
                },
                timestamp = "",
                status = approved || rejected
            ),
            ApplicationCheckpoint("Volunteered", "", volunteered)
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(
            text = opportunity?.title ?: "Opportunity",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = opportunity?.organisationName ?: "",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(32.dp))
        Text("Track Application", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            checkpoints.forEach { checkpoint ->
                val icon = when {
                    checkpoint.label == "Volunteered" && !checkpoint.status -> Icons.Default.EmojiEvents
                    checkpoint.status -> Icons.Default.CheckCircle
                    else -> Icons.Default.RadioButtonUnchecked
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = checkpoint.label,
                        tint = if (checkpoint.status) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = checkpoint.label,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (checkpoint.status) FontWeight.Bold else FontWeight.Normal,
                            color = if (checkpoint.status) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { navController.navigate(VolunteerTab.Home.route) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Return Home", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
    }
}
