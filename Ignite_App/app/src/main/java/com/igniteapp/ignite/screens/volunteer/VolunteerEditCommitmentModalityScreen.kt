package com.igniteapp.ignite.screens.volunteer

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.repository.VolunteerRepository
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import com.igniteapp.ignite.R
import kotlinx.coroutines.launch


@Composable
fun VolunteerEditCommitmentAndModalityScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: VolunteerViewModel = remember { VolunteerViewModel(appState) }
) {
    val context = LocalContext.current

    val selectedCommitments by viewModel.selectedCommitmentTypes.collectAsState()
    val selectedModalities by viewModel.selectedModalityTypes.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val volunteerRepository = remember { VolunteerRepository(appState) }

    LaunchedEffect(Unit) {
        viewModel.loadExistingVolunteerCommitmentandModality()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Update Your Preferences",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Commitment Type", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CommitmentTypeOption(
                    title = "One-Time",
                    subtitle = "I prefer one-time opportunities (Events etc)",
                    iconRes = R.drawable.lightning_icon,
                    isSelected = selectedCommitments.contains("one-time"),
                    onClick = { viewModel.toggleCommitmentType("one-time") },
                    modifier = Modifier.weight(1f).heightIn(min = 250.dp)
                )
                CommitmentTypeOption(
                    title = "Ongoing",
                    subtitle = "I prefer long-term opportunities (Full-time, part-time etc)",
                    iconRes = R.drawable.calendar_icon,
                    isSelected = selectedCommitments.contains("ongoing"),
                    onClick = { viewModel.toggleCommitmentType("ongoing") },
                    modifier = Modifier.weight(1f).heightIn(min = 250.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Modality", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ModalityTypeOption(
                    title = "In-person",
                    subtitle = "I prefer in-person face-to-face opportunities",
                    iconRes = R.drawable.person_icon,
                    isSelected = selectedModalities.contains("in-person"),
                    onClick = { viewModel.toggleModalityType("in-person") },
                    modifier = Modifier.weight(1f).heightIn(min = 250.dp)
                )
                ModalityTypeOption(
                    title = "Remote",
                    subtitle = "I prefer online remote opportunities",
                    iconRes = R.drawable.computer_icon,
                    isSelected = selectedModalities.contains("remote"),
                    onClick = { viewModel.toggleModalityType("remote") },
                    modifier = Modifier.weight(1f).heightIn(min = 250.dp)
                )
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        // Fixed-position Save button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Button(
                onClick = {
                    viewModel.updateVolunteerPreferences(
                        onSuccess = {
                            coroutineScope.launch {
                                appState.currentUserInfo?.id?.let { userId ->
                                    volunteerRepository.clearRecommendationCache(userId)
                                }
                            }
                            Toast.makeText(context, "Preferences updated!", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onFailure = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                enabled = selectedCommitments.isNotEmpty() && selectedModalities.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}