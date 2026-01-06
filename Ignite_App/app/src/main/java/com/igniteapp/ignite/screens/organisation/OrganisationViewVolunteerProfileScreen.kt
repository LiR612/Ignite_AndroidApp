package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Volunteer
import com.igniteapp.ignite.data.repository.VolunteerRepository
import com.igniteapp.ignite.state.AppState
import androidx.compose.foundation.layout.FlowRow
import com.igniteapp.ignite.data.model.AvailabilitySlot
import com.igniteapp.ignite.screens.volunteer.InfoRow
import com.igniteapp.ignite.screens.volunteer.StatItem
import com.igniteapp.ignite.data.model.UserInfo
import com.igniteapp.ignite.navigation.organisation.OrganisationViewOpportunityApplicationRoute


@Composable
fun OrganisationViewVolunteerProfileScreen(
    navController: NavHostController,
    volunteerId: String,
    requestId: String,
    appState: AppState
){
    val context = LocalContext.current
    val volunteerRepository = remember { VolunteerRepository(appState) }
    val coroutineScope = rememberCoroutineScope()
    val dayOrder = remember {
        mapOf(
            "monday" to 0,
            "tuesday" to 1,
            "wednesday" to 2,
            "thursday" to 3,
            "friday" to 4,
            "saturday" to 5,
            "sunday" to 6
        )
    }

    val volunteerRaw by produceState<Volunteer?>(initialValue = null, volunteerId) {
        value = volunteerRepository.getVolunteerDetails(volunteerId)
    }

    val userInfo by produceState<UserInfo?>(initialValue = null, volunteerId) {
        value = volunteerRepository.getUserInfoById(volunteerId)
    }

    val availabilitySlots by produceState<List<AvailabilitySlot>>(initialValue = emptyList(), volunteerId) {
        value = volunteerRepository.getAvailabilitySlots(volunteerId) ?: emptyList()
    }

    if (volunteerRaw == null || userInfo == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val volunteer = volunteerRaw!!
    val user = userInfo!!


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.size(100.dp)) {
                    AsyncImage(
                        model = user.profilePictureUrl,
                        contentDescription = user.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "Total Hours: ${volunteer.totalHours}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("Completed", "${volunteer.completed}")
                StatItem("Skills", "${volunteer.skills.size}")
                StatItem("Causes", "${volunteer.causes.size}")
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        }

        item {
            Text("Bio", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = volunteer.bio ?: "No bio available.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        }

        item {
            Text("Causes", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                volunteer.causes.forEach { cause ->
                    AssistChip(
                        onClick = {},
                        label = { Text(cause, color = MaterialTheme.colorScheme.onSecondary) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondary)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        }

        item {
            Text("Skills", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(4.dp))
            if (volunteer.skills.isEmpty()) {
                Text("No skills listed.", style = MaterialTheme.typography.bodySmall)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    volunteer.skills.forEach { skill ->
                        AssistChip(
                            onClick = {},
                            label = { Text(skill, color = MaterialTheme.colorScheme.onPrimary) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        }

        item {
            Text("Contact Info", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow("Email", user.email)
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("Phone", user.phone ?: "N/A")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("Emergency Contact", volunteer.emergencyPhone ?: "N/A")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("Location", user.locationAddress ?: "Unknown")
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        }

        item {
            Text("Preferences", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(12.dp))

            Text("Commitment", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                volunteer.commitmentPreferences.forEach {
                    AssistChip(
                        onClick = {},
                        label = { Text(it, color = MaterialTheme.colorScheme.onPrimaryContainer) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Modality", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                volunteer.modalityPreferences.forEach {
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
            Text("Availability", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(12.dp))

            if (availabilitySlots.isEmpty()) {
                Text("No availability set.", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availabilitySlots
                        .sortedBy { dayOrder[it.day_of_week.lowercase()] ?: 7 }
                        .forEach { slot ->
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
                                        text = slot.day_of_week.replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                    Text(
                                        text = "${slot.start_time} - ${slot.end_time}",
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
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    navController.navigate("$OrganisationViewOpportunityApplicationRoute/$requestId")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = "View Application",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

}