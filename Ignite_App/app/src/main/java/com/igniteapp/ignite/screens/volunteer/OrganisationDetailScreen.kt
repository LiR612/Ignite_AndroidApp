package com.igniteapp.ignite.screens.volunteer

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Organisation
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.repository.OrganisationRepository
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.R
import com.igniteapp.ignite.data.repository.ConversationRepository
import com.igniteapp.ignite.navigation.volunteer.VolunteerViewOpportunityRoute
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.ui.components.OpportunityCard
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun OrganisationDetailScreen(
    orgId: String?,
    navController: NavHostController,
    organisationRepository: OrganisationRepository,
    opportunityRepository: OpportunityRepository,
    conversationRepository: ConversationRepository,
    appState: AppState,
    viewModel: VolunteerViewModel
) {
    val organisation by produceState<Organisation?>(initialValue = null, orgId) {
        value = orgId?.let { organisationRepository.getOrganisationById(it) }
    }

    val opportunities by produceState<List<Opportunity>>(initialValue = emptyList(), orgId) {
        value = orgId?.let { opportunityRepository.getOpportunitiesByOrganisation(it) } ?: emptyList()
    }

    val totalVolunteers = opportunities.sumOf { it.currentVolunteers }

    if (organisation == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            //  Back Button
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        painter = painterResource(id = com.igniteapp.ignite.R.drawable.arrow_back_icon),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            //  Scrollable Content
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // 🔹 Logo + Name
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.size(100.dp)) {
                            AsyncImage(
                                model = organisation!!.logoUrl,
                                contentDescription = organisation!!.organisationName,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = organisation!!.organisationName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))


                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "⭐ Rating: ${organisation!!.averageRating}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                    }
                }


                item {
                    //  Rating + Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem("Opportunities", "${organisation!!.totalOpportunitiesPosted}")
                        StatItem("Volunteers", "$totalVolunteers")
                    }
                }

                item {
                    //  Bio
                    Text(
                        text = organisation!!.description ?: "No description available.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    //  Info Rows
                    InfoRow("Location", organisation!!.locationAddress ?: "Unknown")
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow("Website", organisation!!.website ?: "N/A")
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow("Registration No.", organisation!!.registrationNumber ?: "N/A")
                }

                item {
                    //  Causes
                    Text("Cause", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(8.dp))
                    AssistChip(
                        onClick = {},
                        label = { Text(organisation!!.primaryCause, color = MaterialTheme.colorScheme.onPrimary) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primary)
                    )
                }

                item {
                    Text("Active Opportunities", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                }

                items(opportunities) { opportunity ->
                    OpportunityCard(
                        opportunity = opportunity,
                        onClick = {
                            viewModel.selectedOpportunity.value = opportunity
                            navController.navigate(VolunteerViewOpportunityRoute)
                        }
                    )

                }
            }
        }
        val coroutineScope = rememberCoroutineScope()

        FloatingActionButton(
            onClick = {
                coroutineScope.launch {
                    val volunteerId = appState.currentUserInfo?.id
                    val organisationId = organisation?.id
                    println(" Current user info: ${appState.currentUserInfo}")
                    println(" Organisation ID: ${organisation?.id}")

                    if (volunteerId != null && organisationId != null) {
                        try {
                            val conversationId = conversationRepository.getOrCreateConversation(volunteerId, organisationId)
                            navController.navigate("chat/$conversationId")
                        } catch (e: Exception) {
                            Toast.makeText(context, "Unable to start chat: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Missing user or organisation info", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.baseline_message_24),
                contentDescription = "Chat",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}