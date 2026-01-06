package com.igniteapp.ignite.screens.organisation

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
import com.igniteapp.ignite.data.model.VolunteerInteraction
import com.igniteapp.ignite.data.model.VolunteerParticipation
import com.igniteapp.ignite.data.model.VolunteerRequest
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.state.AppState
import kotlinx.coroutines.launch
import java.util.UUID


@Composable
fun OrgViewApplicationScreen(
    navController: NavHostController,
    requestId: String,
    appState: AppState
) {
    val context = LocalContext.current
    val opportunityRepo = remember { OpportunityRepository(appState) }
    val coroutineScope = rememberCoroutineScope()

    var opportunity by remember { mutableStateOf<Opportunity?>(null) }
    var checkpoints by remember { mutableStateOf<List<ApplicationCheckpoint>>(emptyList()) }
    var request by remember { mutableStateOf<VolunteerRequest?>(null) }
    var interaction by remember { mutableStateOf<VolunteerInteraction?>(null) }
    var refreshKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

    var showDecisionDialog by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }
    var showAddHoursDialog by remember { mutableStateOf(false) }
    var inputHours by remember { mutableStateOf("") }
    var participation by remember { mutableStateOf<VolunteerParticipation?>(null) }

    LaunchedEffect(requestId, refreshKey) {
        val req = opportunityRepo.getVolunteerRequestById(requestId)
        request = req
        opportunity = req?.opportunityId?.let { opportunityRepo.getOpportunityById(it) }
        interaction = req?.volunteerId?.let { vid ->
            req.opportunityId?.let { oid ->
                opportunityRepo.getVolunteerInteraction(vid, oid)
            }
        }
        participation = req?.volunteerId?.let { vid ->
            req.opportunityId?.let { oid ->
                opportunityRepo.getVolunteerParticipation(vid, oid)
            }
        }


        val applied = req?.createdAt != null
        val approved = req?.status == "approved"
        val rejected = req?.status == "rejected"
        val volunteered = participation?.status == "completed"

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
            onClick = {
                when (request?.status) {
                    "pending" -> showDecisionDialog = true
                    "approved" -> showCompletionDialog = true
                    else -> {} // rejected or null — no action
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Manage Application", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
    }

    // Decision Dialog (Accept / Reject)
    if (showDecisionDialog) {
        AlertDialog(
            onDismissRequest = { showDecisionDialog = false },
            title = { Text("Review Application") },
            text = { Text("Would you like to approve or reject this application?") },
            confirmButton = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        opportunityRepo.updateVolunteerRequestStatus(requestId, "approved")
                        opportunityRepo.createParticipation(
                            volunteerId = request!!.volunteerId,
                            opportunityId = request!!.opportunityId,
                            requestId = requestId
                        )
                        refreshKey = UUID.randomUUID().toString()
                        showDecisionDialog = false
                    }
                }) {
                    Text("Approve")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        opportunityRepo.updateVolunteerRequestStatus(requestId, "rejected")
                        refreshKey = UUID.randomUUID().toString()
                        showDecisionDialog = false
                    }
                }) {
                    Text("Reject")
                }
            }
        )
    }

    // Completion Dialog (Complete / Add Hours)
    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = { showCompletionDialog = false },
            title = { Text("Manage Participation") },
            text = { Text("Would you like to mark this as completed or add hours?") },
            confirmButton = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        opportunityRepo.markParticipationCompleted(
                            requestId = requestId,
                            volunteerId = request!!.volunteerId
                        )
                        opportunityRepo.logVolunteerInteraction(
                            volunteerId = request!!.volunteerId,
                            opportunityId = request!!.opportunityId
                        )
                        refreshKey = UUID.randomUUID().toString()
                        showCompletionDialog = false
                    }
                }) {
                    Text("Complete")
                }

            },
            dismissButton = {
                TextButton(onClick = {
                    showCompletionDialog = false
                    showAddHoursDialog = true
                }) {
                    Text("Add Hours")
                }
            }
        )
    }

    if (showAddHoursDialog) {
        AlertDialog(
            onDismissRequest = { showAddHoursDialog = false },
            title = { Text("Add Volunteer Hours") },
            text = {
                Column {
                    Text("Enter number of hours contributed:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputHours,
                        onValueChange = { inputHours = it },
                        label = { Text("Hours") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val hours = inputHours.toIntOrNull()
                    if (hours != null && hours > 0) {
                        coroutineScope.launch {
                            opportunityRepo.addVolunteerHours(
                                requestId = requestId,
                                volunteerId = request!!.volunteerId,
                                hours = hours
                            )
                            refreshKey = UUID.randomUUID().toString()
                            showAddHoursDialog = false
                            inputHours = ""
                        }
                    }
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddHoursDialog = false
                    inputHours = ""
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}