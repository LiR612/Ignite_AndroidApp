package com.igniteapp.ignite.screens.volunteer

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.repository.VolunteerRepository
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import io.ktor.client.*
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun VolunteerEditAvailabilityScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: VolunteerViewModel = remember { VolunteerViewModel(appState) }
) {
    val selectedDay by viewModel.selectedDay.collectAsState()
    val availability by viewModel.availability.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val volunteerRepository = remember { VolunteerRepository(appState) }

    LaunchedEffect(Unit) {
        viewModel.loadExistingAvailability()
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Update Availability",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Day Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30))
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                        .padding(horizontal = 5.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    viewModel.daysOfWeek.forEach { day ->
                        val label = day.take(1).uppercase()
                        val isSelected = day == selectedDay
                        Text(
                            text = label,
                            modifier = Modifier
                                .clip(RoundedCornerShape(30))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.secondary
                                    else Color.Transparent
                                )
                                .clickable { viewModel.selectDay(day) }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            color = if (isSelected)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Time Slots
                availability[selectedDay].orEmpty().forEachIndexed { index, slot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    viewModel.updateSlotStart(
                                        selectedDay,
                                        index,
                                        LocalTime.of(hour, minute)
                                    )
                                },
                                slot.start.hour,
                                slot.start.minute,
                                false
                            ).show()
                        }) {
                            Text("Start: ${slot.start}")
                        }

                        Text("to")

                        TextButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    viewModel.updateSlotEnd(
                                        selectedDay,
                                        index,
                                        LocalTime.of(hour, minute)
                                    )
                                },
                                slot.end.hour,
                                slot.end.minute,
                                false
                            ).show()
                        }) {
                            Text("End: ${slot.end}")
                        }

                        IconButton(onClick = {
                            viewModel.removeSlot(selectedDay, index)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Slot")
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                }

                Button(
                    onClick = { viewModel.addSlot(selectedDay) },
                    modifier = Modifier
                        .wrapContentWidth()
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Text("Add Slot")
                }

                Spacer(modifier = Modifier.height(100.dp))
            }

            // Save Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Button(
                    onClick = {
                        viewModel.updateAvailability(
                            onSuccess = {
                                coroutineScope.launch {
                                    appState.currentUserInfo?.id?.let { userId ->
                                        volunteerRepository.clearRecommendationCache(userId)
                                    }
                                    snackbarHostState.showSnackbar("Availability updated!")
                                }
                                navController.popBackStack()
                            },
                            onFailure = { error ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(error)
                                }
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}