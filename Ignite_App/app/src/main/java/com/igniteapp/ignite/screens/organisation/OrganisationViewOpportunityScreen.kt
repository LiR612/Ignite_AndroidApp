package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.model.OpportunitySession
import com.igniteapp.ignite.data.repository.ApplicationRepository
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.state.AppState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.res.painterResource
import com.igniteapp.ignite.data.model.OrgVolunteerApplicationPreview
import com.igniteapp.ignite.navigation.organisation.OrganisationViewVolunteerProfileRoute
import com.igniteapp.ignite.ui.components.VolunteerCard
import com.igniteapp.ignite.ui.components.VolunteerCardOpp

@Composable
fun OrganisationViewOpportunityScreen(
    navController: NavHostController,
    opportunityId: String,
    appState: AppState
) {
    val opportunityRepo = remember { OpportunityRepository(appState) }
    val applicationRepo = remember { ApplicationRepository(appState) }
    val coroutineScope = rememberCoroutineScope()
    var opportunity by remember { mutableStateOf<Opportunity?>(null) }
    var selectedStatus by remember { mutableStateOf("pending") }

    val sessions by produceState<List<OpportunitySession>>(initialValue = emptyList(), opportunityId) {
        value = opportunityRepo.getSessionsForOpportunity(opportunityId)
    }
    var applications by remember { mutableStateOf<List<OrgVolunteerApplicationPreview>>(emptyList()) }

    LaunchedEffect(opportunityId) {
        coroutineScope.launch {
            opportunity = opportunityRepo.getOpportunityByIdOrg(opportunityId)
        }
    }

    LaunchedEffect(selectedStatus, opportunity) {
        val opp = opportunity
        if (opp != null) {
            coroutineScope.launch {
                applications = applicationRepo.getOrgVolunteerApplicationsByStatus(
                    organisationId = opp.organisationId,
                    status = selectedStatus
                ).filter { it.opportunityId == opp.id }
            }
        }
    }

    if (opportunity == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val opp = opportunity!!

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = opp.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    var showStatusDialog by remember { mutableStateOf(false) }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (opp.status == "published")
                            Color(0xFF4CAF50) // Green for active
                        else
                            Color(0xFFEF5350), // Red for closed
                        modifier = Modifier
                            .clickable { showStatusDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (opp.status == "published") "Active" else "Closed",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    if (showStatusDialog) {
                        var selectedStatusDialog by remember { mutableStateOf(opp.status) }

                        AlertDialog(
                            onDismissRequest = { showStatusDialog = false },
                            title = { Text("Change Opportunity Status") },
                            text = {
                                Column {
                                    Text(
                                        "Update the status of this opportunity:",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = selectedStatusDialog == "published",
                                            onClick = { selectedStatusDialog = "published" },
                                            label = { Text("Active") },
                                            modifier = Modifier.weight(1f),
                                            leadingIcon = {
                                                if (selectedStatusDialog == "published") {
                                                    Icon(
                                                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        )

                                        FilterChip(
                                            selected = selectedStatusDialog == "closed",
                                            onClick = { selectedStatusDialog = "closed" },
                                            label = { Text("Closed") },
                                            modifier = Modifier.weight(1f),
                                            leadingIcon = {
                                                if (selectedStatusDialog == "closed") {
                                                    Icon(
                                                        imageVector = androidx.compose.material.icons.Icons.Default.Cancel,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            val success = opportunityRepo.updateOpportunityStatus(
                                                opportunityId,
                                                selectedStatusDialog
                                            )
                                            if (success) {
                                                // ✅ Refresh the outer var
                                                opportunity = opportunityRepo.getOpportunityByIdOrg(opportunityId)
                                                showStatusDialog = false
                                            }
                                        }
                                    }
                                ) {
                                    Text("Update Status")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showStatusDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }

            item {
                Text(
                    "Description",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(opp.description, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text(
                    "Skills Required",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    opp.requiredSkills.forEach {
                        AssistChip(
                            onClick = {},
                            label = { Text(it, color = MaterialTheme.colorScheme.onPrimary) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text(
                    "Commitment",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                opp.commitmentType,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text(
                    "Modality",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    opp.modality.forEach {
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    it,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text(
                    "Time Commitment",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Start Date: ${opp.startDate}",
                    style = MaterialTheme.typography.bodySmall
                )
                opp.endDate?.let {
                    Text(
                        "End Date: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                opp.defaultStartTime?.let {
                    Text(
                        "Start Time: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                opp.defaultEndTime?.let {
                    Text(
                        "End Time: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                opp.defaultDuration?.let {
                    Text(
                        "Duration: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text(
                    "Upcoming Sessions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (sessions.isEmpty()) {
                    Text("No upcoming sessions.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sessions.filterNot { it.isCancelled }.sortedBy { it.sessionDate }
                            .forEach { session ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = session.sessionDate.toString(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                        Text(
                                            text = "${session.startTime} - ${session.endTime}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text(
                    "Special Requirements",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    opp.specialRequirements ?: "None",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }

            item {
                Text("Volunteers", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatusTab("Pending", selectedStatus == "pending", Modifier.weight(1f)) {
                        selectedStatus = "pending"
                    }
                    StatusTab("Approved", selectedStatus == "approved", Modifier.weight(1f)) {
                        selectedStatus = "approved"
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (applications.isEmpty()) {
                    Text("No volunteers found.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        applications.forEach { app ->
                            VolunteerCardOpp(app) {
                                navController.navigate("$OrganisationViewVolunteerProfileRoute/${app.volunteerId}/${app.requestId}")
                            }
                        }
                    }
                }
            }
        }
    }
}