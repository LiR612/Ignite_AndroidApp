package com.igniteapp.ignite.screens.volunteer

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.state.AppState
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder

import androidx.compose.ui.text.style.TextAlign
import com.igniteapp.ignite.data.repository.OpportunityRepository
import java.util.UUID
import com.igniteapp.ignite.data.model.*
import com.igniteapp.ignite.navigation.volunteer.VolunteerViewOpportunityApplication
import kotlinx.coroutines.launch

@Composable
fun OpportunityDetailScreen(
    navController: NavHostController,
    opportunity: Opportunity,
    appState: AppState
) {
    val context = LocalContext.current
    val opportunityRepo = remember { OpportunityRepository(appState) }
    var refreshKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

    val sessions by produceState<List<OpportunitySession>>(initialValue = emptyList(), opportunity.id, refreshKey) {
        value = opportunityRepo.getSessionsForOpportunity(opportunity.id)
    }

    val coroutineScope = rememberCoroutineScope()
    val volunteerId = appState.currentUserInfo?.id ?: ""

    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(opportunity.id, refreshKey) {
        isSaved = opportunityRepo.isOpportunitySaved(volunteerId, opportunity.id)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            val success = if (isSaved) {
                                opportunityRepo.unsaveOpportunity(volunteerId, opportunity.id)
                            } else {
                                opportunityRepo.saveOpportunity(volunteerId, opportunity.id)
                            }

                            if (success) {
                                isSaved = !isSaved
                                val message = if (isSaved) "Saved ${opportunity.title}" else "Removed from saved"
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Failed to update saved status", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isSaved) "Unsave" else "Save",
                        tint =MaterialTheme.colorScheme.secondary
                    )

                }
            }
            var showDialog by remember { mutableStateOf(false) }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    confirmButton = {
                        TextButton(onClick = {
                            coroutineScope.launch {
                                val success = opportunityRepo.submitApplication(volunteerId, opportunity.id)
                                if (success) {
                                    Toast.makeText(context, "Application submitted", Toast.LENGTH_SHORT).show()
                                    navController.navigate("applicationTracking/${opportunity.id}")
                                } else {
                                    Toast.makeText(context, "Failed to apply", Toast.LENGTH_SHORT).show()
                                }
                                showDialog = false
                            }
                        }) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("Cancel")
                        }
                    },
                    title = { Text("Confirm Application") },
                    text = {
                        Text("The organisation will receive your application to volunteer for this opportunity. " +
                                "They will be able to view your profile.")
                    }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.size(100.dp)) {
                            AsyncImage(
                                model = opportunity.logoUrl,
                                contentDescription = opportunity.organisationName,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = opportunity.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .clickable {
                                    navController.navigate("organisationDetail/${opportunity.organisationId}")
                                }
                        ) {
                            Text(
                                text = "By ${opportunity.organisationName}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                item {
                    Text("Description", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(opportunity.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
                item {
                    Text("Cause", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = {},
                            label = { Text(opportunity.cause.replaceFirstChar { it.uppercase() }, color = MaterialTheme.colorScheme.onPrimary) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondary)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Skills Required", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        opportunity.requiredSkills.forEach {
                            AssistChip(
                                onClick = {},
                                label = { Text(it, color = MaterialTheme.colorScheme.onPrimary) },
                                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondary)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Commitment Type", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = {},
                            label = { Text(opportunity.commitmentType, color = MaterialTheme.colorScheme.onPrimaryContainer) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Modality", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        opportunity.modality.forEach {
                            AssistChip(
                                onClick = {},
                                label = { Text(it, color = MaterialTheme.colorScheme.onPrimaryContainer) },
                                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Time Commitment", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Start Date: ${opportunity.startDate}", style = MaterialTheme.typography.bodySmall)
                    opportunity.endDate?.let {
                        Text("End Date: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    opportunity.defaultStartTime?.let {
                        Text("Start Time: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    opportunity.defaultEndTime?.let {
                        Text("End Time: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    opportunity.defaultDuration?.let {
                        Text("Duration: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Upcoming Sessions", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(8.dp))
                    if (sessions.isEmpty()) {
                        Text("No upcoming sessions.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            sessions
                                .filterNot { it.isCancelled }
                                .sortedBy { it.sessionDate }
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
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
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
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Special Requirements", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(opportunity.specialRequirements ?: "None", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val alreadyApplied = opportunityRepo.hasAlreadyApplied(volunteerId, opportunity.id)
                                if (alreadyApplied) {
                                    navController.navigate("applicationTracking/${opportunity.id}")
                                } else {
                                    showDialog = true
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Apply", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}