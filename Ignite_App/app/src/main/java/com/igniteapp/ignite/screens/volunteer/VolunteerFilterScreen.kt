package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.data.model.VolunteerFilterState
import com.igniteapp.ignite.data.repository.*
import com.igniteapp.ignite.util.toggle
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.FlowRow

@Composable
fun VolunteerFilterScreen(
    causeRepository: CauseRepository,
    skillRepository: SkillRepository,
    onSearch: (VolunteerFilterState) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var selectedSkills by remember { mutableStateOf(setOf<String>()) }
    var selectedCauses by remember { mutableStateOf(setOf<String>()) }
    var selectedCommitment by remember { mutableStateOf("Any") }
    var selectedMode by remember { mutableStateOf("Any") }
    var selectedLocation by remember { mutableStateOf("Any") }

    var skills by remember { mutableStateOf<List<String>>(emptyList()) }
    var causes by remember { mutableStateOf<List<String>>(emptyList()) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            skills = skillRepository.getSkills().map { it.name }
            causes = causeRepository.getCauses().map { it.name }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header + Clear Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Filter", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = {
                selectedSkills = emptySet()
                selectedCauses = emptySet()
                selectedCommitment = "Any"
                selectedMode = "Any"
            }) {
                Text("Clear Filters")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Skills
        Text("Select Skills", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            skills.forEach { skill ->
                FilterChip(
                    selected = selectedSkills.contains(skill),
                    onClick = { selectedSkills = selectedSkills.toggle(skill) },
                    label = {
                        Text(
                            text = skill,
                            color = if (selectedSkills.contains(skill))
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.background,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        labelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Causes
        Text("Select Causes", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            causes.forEach { cause ->
                FilterChip(
                    selected = selectedCauses.contains(cause),
                    onClick = { selectedCauses = selectedCauses.toggle(cause) },
                    label = {
                        Text(
                            text = cause,
                            color = if (selectedCauses.contains(cause))
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.background,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        labelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Commitment
        Text("Commitment", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Any", "One Time", "Ongoing").forEach { option ->
                FilterChip(
                    selected = selectedCommitment == option,
                    onClick = { selectedCommitment = option },
                    label = {
                        Text(
                            text = option,
                            color = if (selectedCommitment == option)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.background,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        labelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mode
        Text("Mode", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Any", "Physical", "Remote").forEach { option ->
                FilterChip(
                    selected = selectedMode == option,
                    onClick = { selectedMode = option },
                    label = {
                        Text(
                            text = option,
                            color = if (selectedMode == option)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.background,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        labelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Save Button
        Button(
            onClick = {
                onSearch(
                    VolunteerFilterState(
                        skills = selectedSkills.toList(),
                        causes = selectedCauses.toList(),
                        commitment = selectedCommitment,
                        mode = selectedMode,
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Search")
        }
    }
}