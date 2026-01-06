package com.igniteapp.ignite.screens.organisation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.data.repository.OrganisationRepository
import com.igniteapp.ignite.data.repository.SkillRepository
import com.igniteapp.ignite.data.model.Skill
import com.igniteapp.ignite.navigation.organisation.OrganisationTab
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.Duration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganisationCreateOpportunityScreen(
    navController: NavHostController,
    appState: AppState
) {
    val context = LocalContext.current
    val organisationId = appState.currentUserInfo?.id ?: return
    val opportunityRepo = remember { OpportunityRepository(appState) }
    val organisationRepo = remember { OrganisationRepository(appState) }
    val skillRepo = remember { SkillRepository(appState.httpClient) }
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var cause by remember { mutableStateOf("") }
    var commitmentType by remember { mutableStateOf("one-time") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var modalityInput by remember { mutableStateOf("") }
    var specialRequirements by remember { mutableStateOf("") }

    var isRecurring by remember { mutableStateOf(false) }
    var recurrenceRule by remember { mutableStateOf("") }
    var defaultStartTime by remember { mutableStateOf("") }
    var defaultEndTime by remember { mutableStateOf("") }

    var allSkills by remember { mutableStateOf<List<Skill>>(emptyList()) }
    var selectedSkills by remember { mutableStateOf<List<Skill>>(emptyList()) }

    val defaultDuration by remember(defaultStartTime, defaultEndTime) {
        derivedStateOf {
            try {
                val formatter = DateTimeFormatter.ofPattern("HH:mm")
                val start = LocalTime.parse(defaultStartTime, formatter)
                val end = LocalTime.parse(defaultEndTime, formatter)
                val duration = Duration.between(start, end)
                val hours = duration.toHours()
                val minutes = duration.toMinutes() % 60
                String.format("%02d:%02d:00", hours, minutes)
            } catch (e: Exception) {
                ""
            }
        }
    }


    val commitmentOptions = listOf("one-time", "ongoing")
    val modalityOptions = listOf("in-person", "remote")
    var selectedModality by remember { mutableStateOf<List<String>>(emptyList()) }

    var expandedCommitment by remember { mutableStateOf(false) }
    var expandedModality by remember { mutableStateOf(false) }

    var selectedDays by remember { mutableStateOf<List<String>>(emptyList()) }
    var sessionCount by remember { mutableStateOf("12") }

    LaunchedEffect(organisationId) {
        cause = organisationRepo.getOrganisationCause(organisationId) ?: ""
        allSkills = skillRepo.getSkills()
    }

    fun showDatePicker(onDateSelected: (String) -> Unit) {
        val today = LocalDate.now()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selected = LocalDate.of(year, month + 1, dayOfMonth)
                onDateSelected(selected.toString())
            },
            today.year, today.monthValue - 1, today.dayOfMonth
        ).show()
    }

    fun showTimePicker(onTimeSelected: (String) -> Unit) {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onTimeSelected(String.format("%02d:%02d", hour, minute))
            },
            9, 0, true
        ).show()
    }

    Scaffold(
        bottomBar = {
            val context = LocalContext.current

            Button(
                onClick = {
                    coroutineScope.launch {
                        val opportunityId = opportunityRepo.createOpportunity(
                            organisationId = organisationId,
                            title = title,
                            description = description,
                            cause = cause,
                            commitmentType = commitmentType,
                            requiredSkills = selectedSkills.map { it.name },
                            startDate = startDate,
                            endDate = endDate.ifBlank { null },
                            modality = selectedModality,
                            specialRequirements = specialRequirements,
                            isRecurring = isRecurring,
                            recurrenceRule = recurrenceRule.ifBlank { null },
                            defaultStartTime = defaultStartTime.ifBlank { "09:00:00" },  // ✅ Keep fallback
                            defaultEndTime = defaultEndTime.ifBlank { "17:00:00" },  // ✅ Keep fallback
                            defaultDuration = if (defaultDuration.isNotBlank()) defaultDuration else null
                        )

                        if (opportunityId != null) {
                            if (isRecurring) {
                                opportunityRepo.generateSessionsFromRule(
                                    opportunityId = opportunityId,
                                    recurrenceRule = recurrenceRule,
                                    startDate = startDate,
                                    defaultStartTime = defaultStartTime.ifBlank { "09:00:00" },
                                    defaultEndTime = defaultEndTime.ifBlank { "17:00:00" }
                                )
                            } else {
                                opportunityRepo.createSingleSession(
                                    opportunityId = opportunityId,
                                    sessionDate = startDate,
                                    startTime = defaultStartTime.ifBlank { "09:00:00" },
                                    endTime = defaultEndTime.ifBlank { "17:00:00" }
                                )
                            }

                            Toast.makeText(context, "Opportunity published successfully!", Toast.LENGTH_SHORT).show()
                            navController.navigate(OrganisationTab.Home.route) {
                                popUpTo("organisation_create_opportunity") { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Failed to publish opportunity.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publish Opportunity", style = MaterialTheme.typography.labelLarge)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Create Opportunity", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) }

            item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth()) }

            item { OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth()) }

            item { OutlinedTextField(value = cause, onValueChange = {}, label = { Text("Cause") }, enabled = false, modifier = Modifier.fillMaxWidth()) }

            item {
                if (isRecurring) {
                    commitmentType = "ongoing"
                    OutlinedTextField(value = "ongoing", onValueChange = {}, label = { Text("Commitment Type") }, enabled = false, modifier = Modifier.fillMaxWidth())
                } else {
                    ExposedDropdownMenuBox(expanded = expandedCommitment, onExpandedChange = { expandedCommitment = !expandedCommitment }) {
                        OutlinedTextField(
                            value = commitmentType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Commitment Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCommitment) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = expandedCommitment, onDismissRequest = { expandedCommitment = false }) {
                            commitmentOptions.forEach {
                                DropdownMenuItem(text = { Text(it) }, onClick = {
                                    commitmentType = it
                                    expandedCommitment = false
                                })
                            }
                        }
                    }
                }
            }

            item {
                Text("Select Required Skills", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allSkills.forEach { skill ->
                        val isSelected = selectedSkills.contains(skill)
                        AssistChip(
                            onClick = {
                                selectedSkills = if (isSelected) selectedSkills - skill else selectedSkills + skill
                            },
                            label = { Text(skill.name) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                labelColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            item {
                val startDateInteractionSource = remember { MutableInteractionSource() }
                LaunchedEffect(startDateInteractionSource) {
                    startDateInteractionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Release) {
                            showDatePicker { startDate = it }
                        }
                    }
                }

                OutlinedTextField(
                    value = startDate,
                    onValueChange = {},
                    label = { Text("Start Date") },
                    readOnly = true,
                    interactionSource = startDateInteractionSource,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                val endDateInteractionSource = remember { MutableInteractionSource() }
                LaunchedEffect(endDateInteractionSource) {
                    endDateInteractionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Release) {
                            showDatePicker { endDate = it }
                        }
                    }
                }

                OutlinedTextField(
                    value = endDate,
                    onValueChange = {},
                    label = { Text("End Date") },
                    readOnly = true,
                    interactionSource = endDateInteractionSource,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Select Modality", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modalityOptions.forEach { option ->
                        val isSelected = selectedModality.contains(option)
                        AssistChip(
                            onClick = {
                                selectedModality = if (isSelected) {
                                    selectedModality - option
                                } else {
                                    selectedModality + option
                                }
                            },
                            label = { Text(option) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                labelColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = specialRequirements,
                    onValueChange = { specialRequirements = it },
                    label = { Text("Special Requirements") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                val startTimeInteractionSource = remember { MutableInteractionSource() }
                LaunchedEffect(startTimeInteractionSource) {
                    startTimeInteractionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Release) {
                            showTimePicker { defaultStartTime = it }
                        }
                    }
                }

                OutlinedTextField(
                    value = defaultStartTime,
                    onValueChange = {},
                    label = { Text("Start Time") },
                    readOnly = true,
                    interactionSource = startTimeInteractionSource,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                val endTimeInteractionSource = remember { MutableInteractionSource() }
                LaunchedEffect(endTimeInteractionSource) {
                    endTimeInteractionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Release) {
                            showTimePicker { defaultEndTime = it }
                        }
                    }
                }

                OutlinedTextField(
                    value = defaultEndTime,
                    onValueChange = {},
                    label = { Text("End Time") },
                    readOnly = true,
                    interactionSource = endTimeInteractionSource,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (defaultDuration.isNotBlank()) {
                item {
                    Text(
                        text = "Duration: $defaultDuration",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isRecurring, onCheckedChange = { isRecurring = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Is Recurring")
                }
            }

            if (isRecurring) {
                // Days of the week selection
                item {
                    Text("Select Days", style = MaterialTheme.typography.labelLarge)

                    val daysOfWeek = listOf("MO" to "Mon", "TU" to "Tue", "WE" to "Wed", "TH" to "Thu", "FR" to "Fri", "SA" to "Sat", "SU" to "Sun")

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        daysOfWeek.forEach { (code, label) ->
                            val isSelected = selectedDays.contains(code)
                            AssistChip(
                                onClick = {
                                    selectedDays = if (isSelected) {
                                        selectedDays - code
                                    } else {
                                        selectedDays + code
                                    }

                                    // Update recurrence rule
                                    if (selectedDays.isNotEmpty()) {
                                        recurrenceRule = "FREQ=WEEKLY;BYDAY=${selectedDays.joinToString(",")};COUNT=$sessionCount"
                                    }
                                },
                                label = { Text(label) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    labelColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                // Number of sessions
                item {
                    OutlinedTextField(
                        value = sessionCount,
                        onValueChange = { newValue ->
                            if (newValue.all { it.isDigit() } && newValue.isNotEmpty()) {
                                sessionCount = newValue

                                // Update recurrence rule
                                if (selectedDays.isNotEmpty()) {
                                    recurrenceRule = "FREQ=WEEKLY;BYDAY=${selectedDays.joinToString(",")};COUNT=$sessionCount"
                                }
                            }
                        },
                        label = { Text("Number of Sessions") },
                        placeholder = { Text("e.g., 12") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }


        }
    }
}