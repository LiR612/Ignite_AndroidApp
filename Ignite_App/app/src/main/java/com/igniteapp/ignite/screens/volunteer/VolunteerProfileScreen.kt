package com.igniteapp.ignite.screens.volunteer

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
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
import com.canhub.cropper.CropImageContract
import com.igniteapp.ignite.data.model.AvailabilitySlot
import com.igniteapp.ignite.state.SessionManager
import kotlinx.coroutines.launch
import android.graphics.Bitmap

import androidx.activity.result.contract.ActivityResultContracts
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.igniteapp.ignite.navigation.volunteer.VolunteerEditAvailability
import com.igniteapp.ignite.navigation.volunteer.VolunteerEditCommitmentAndModality
import com.igniteapp.ignite.navigation.volunteer.VolunteerEditCauses
import com.igniteapp.ignite.navigation.volunteer.VolunteerEditLocation
import com.igniteapp.ignite.navigation.volunteer.VolunteerEditPersonalDetails
import com.igniteapp.ignite.navigation.volunteer.VolunteerEditSkills
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import java.util.UUID


private val dayOrder = mapOf(
    "monday" to 0,
    "tuesday" to 1,
    "wednesday" to 2,
    "thursday" to 3,
    "friday" to 4,
    "saturday" to 5,
    "sunday" to 6
)

@Composable
fun VolunteerProfileScreen(
    navController: NavHostController,
    parentNavController: NavHostController,
    appState: AppState
)
 {
    val user = appState.currentUserInfo
    val context = LocalContext.current
    val viewModel = remember { VolunteerViewModel(appState) }
    val volunteerRepository = remember { VolunteerRepository(appState) }
    var refreshKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

     val volunteerRaw by produceState<Volunteer?>(initialValue = null, user?.id, refreshKey) {
         value = user?.id?.let { volunteerRepository.getVolunteerDetails(it) }
     }

     val availabilitySlots by produceState<List<AvailabilitySlot>>(initialValue = emptyList(), user?.id, refreshKey) {
         value = user?.id?.let { volunteerRepository.getAvailabilitySlots(it) } ?: emptyList()
     }

     var showEditOptions by remember { mutableStateOf(false) }


     val cropLauncher = rememberLauncherForActivityResult(CropImageContract()) { result ->
         if (result.isSuccessful) {
             result.uriContent?.let { uri ->
                 viewModel.updateVolunteerProfilePicture(
                     context = context,
                     imageUri = uri,
                     onSuccess = {
                         refreshKey = UUID.randomUUID().toString()
                     },

                     onFailure = { error ->
                         Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                     }
                 )
             }
         }
     }

     val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
         uri?.let {
             cropLauncher.launch(
                 CropImageContractOptions(
                     it,
                     CropImageOptions().apply {
                         aspectRatioX = 1
                         aspectRatioY = 1
                         fixAspectRatio = true
                         outputCompressFormat = Bitmap.CompressFormat.PNG
                     }
                 )
             )
         }
     }


    if (user == null || volunteerRaw == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val volunteer = volunteerRaw!!

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = { showEditOptions = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        volunteer.causes.forEach { cause ->
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        cause.replaceFirstChar { it.uppercase() },
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondary),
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
                    val coroutineScope = rememberCoroutineScope()
                    val sessionManager = remember { SessionManager(context, appState) }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                sessionManager.logout(parentNavController)
                                Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(
                            text = "Logout",
                            color = MaterialTheme.colorScheme.onError,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
        if (showEditOptions) {
            AlertDialog(
                onDismissRequest = { showEditOptions = false },
                confirmButton = {},
                title = {
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProfileEditOption("Update Profile Picture") {
                            showEditOptions = false
                            imagePickerLauncher.launch("image/*")
                        }
                        ProfileEditOption("Update Personal Details") {
                            showEditOptions = false
                            navController.navigate(VolunteerEditPersonalDetails)
                        }
                        ProfileEditOption("Update Skills") {
                            showEditOptions = false
                            navController.navigate(VolunteerEditSkills)
                        }
                        ProfileEditOption("Update Causes") {
                            showEditOptions = false
                            navController.navigate(VolunteerEditCauses)
                        }
                        ProfileEditOption("Update Commitment & Modality") {
                            showEditOptions = false
                            navController.navigate(VolunteerEditCommitmentAndModality)
                        }
                        ProfileEditOption("Update Location") {
                            showEditOptions = false
                            navController.navigate(VolunteerEditLocation)
                        }
                        ProfileEditOption("Update Availability") {
                            showEditOptions = false
                            navController.navigate(VolunteerEditAvailability) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditOptions = false }) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
fun ProfileEditOption(
    label: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

