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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
fun VolunteerEditSkillsScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: VolunteerViewModel = remember { VolunteerViewModel(appState) }
) {
    val selectedSkills by viewModel.selectedSkills.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredSkills by viewModel.filteredSkills.collectAsState()
    val context = LocalContext.current

    val coroutineScope = rememberCoroutineScope()
    val volunteerRepository = remember { VolunteerRepository(appState) }

    LaunchedEffect(Unit) {
        viewModel.fetchSkills()
        viewModel.loadExistingVolunteerSkills()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Update Your Skills",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuerySkills(it) },
            placeholder = { Text("Search skills") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            singleLine = true
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                filteredSkills.forEach { skill ->
                    val isSelected = skill.name in selectedSkills
                    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background
                    val contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
                    val borderStroke = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable { viewModel.toggleSkill(skill.name) },
                        shape = RoundedCornerShape(8.dp),
                        color = backgroundColor,
                        border = borderStroke
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = skill.name, style = MaterialTheme.typography.bodyMedium, color = contentColor)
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
                viewModel.updateVolunteerSkills(
                    onSuccess = {
                        // Clear recommendation cache
                        coroutineScope.launch {
                            appState.currentUserInfo?.id?.let { userId ->
                                volunteerRepository.clearRecommendationCache(userId)
                            }
                        }
                        Toast.makeText(context, "Skills updated!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    },
                    onFailure = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            enabled = selectedSkills.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save", style = MaterialTheme.typography.titleMedium)
        }
    }
}