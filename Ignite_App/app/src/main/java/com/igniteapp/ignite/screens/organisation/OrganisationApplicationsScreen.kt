package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.VolunteerApplicationPreview
import com.igniteapp.ignite.data.repository.ApplicationRepository
import com.igniteapp.ignite.navigation.organisation.OrganisationViewVolunteerProfileRoute
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.ui.components.VolunteerCard
import com.igniteapp.ignite.ui.components.VolunteerCardOpp
import kotlinx.coroutines.launch

@Composable
fun OrganisationApplicationsScreen(
    navController: NavHostController,
    appState: AppState,
    repository: ApplicationRepository,
    organisationId: String
) {
    var selectedStatus by remember { mutableStateOf("pending") }
    var applications by remember { mutableStateOf<List<VolunteerApplicationPreview>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedStatus) {
        isLoading = true
        coroutineScope.launch {
            applications = repository.getVolunteerApplicationsByStatus(organisationId, selectedStatus)
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Applications", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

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
            StatusTab("Rejected", selectedStatus == "rejected", Modifier.weight(1f)) {
                selectedStatus = "rejected"
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            applications.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No applications found.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(applications) { app ->
                        VolunteerCard(app) {
                            navController.navigate("$OrganisationViewVolunteerProfileRoute/${app.volunteerId}/${app.requestId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
        )
    }
}

