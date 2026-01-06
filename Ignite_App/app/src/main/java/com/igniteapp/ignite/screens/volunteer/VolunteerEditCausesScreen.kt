package com.igniteapp.ignite.screens.volunteer

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.repository.VolunteerRepository
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import kotlinx.coroutines.launch

@Composable
fun VolunteerEditCausesScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: VolunteerViewModel = remember { VolunteerViewModel(appState) }
) {
    val context = LocalContext.current

    val selectedCauses by viewModel.selectedCauses.collectAsState()
    val isLoading by viewModel.isLoadingCauses.collectAsState()
    val searchQuery by viewModel.searchQueryCauses.collectAsState()
    val filteredCauses by viewModel.filteredCauses.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val volunteerRepository = remember { VolunteerRepository(appState) }

    LaunchedEffect(Unit) {
        viewModel.fetchCauses()
        viewModel.loadExistingVolunteerCauses()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Update Your Causes",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQueryCauses(it) },
            placeholder = { Text("Search causes") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            singleLine = true
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                filteredCauses.forEach { cause ->
                    val causeNameLower = cause.name.lowercase()
                    val isSelected = causeNameLower in selectedCauses.map { it.lowercase() }
                    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background
                    val contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
                    val borderStroke = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable { viewModel.toggleCause(causeNameLower) },
                        shape = RoundedCornerShape(8.dp),
                        color = backgroundColor,
                        border = borderStroke
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = cause.name.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.updateVolunteerCauses(
                    onSuccess = {
                        // Clear recommendation cache
                        coroutineScope.launch {
                            appState.currentUserInfo?.id?.let { userId ->
                                volunteerRepository.clearRecommendationCache(userId)
                            }
                        }
                        Toast.makeText(context, "Causes updated!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    },
                    onFailure = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            enabled = selectedCauses.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save", style = MaterialTheme.typography.titleMedium)
        }
    }
}