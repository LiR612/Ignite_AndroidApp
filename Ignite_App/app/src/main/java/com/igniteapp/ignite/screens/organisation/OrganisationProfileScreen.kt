package com.igniteapp.ignite.screens.organisation

import android.widget.Toast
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
import com.igniteapp.ignite.data.repository.OrganisationRepository
import com.igniteapp.ignite.state.AppState
import java.util.UUID
import com.igniteapp.ignite.data.model.OrganisationProfile
import com.igniteapp.ignite.state.SessionManager
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.igniteapp.ignite.viewmodel.organisation.OrganisationViewModel
import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit

@Composable
fun OrganisationProfileScreen(
    navController: NavHostController,
    parentNavController: NavHostController,
    appState: AppState
) {
    val context = LocalContext.current
    val organisationRepo = remember { OrganisationRepository(appState) }
    val viewModel = remember { OrganisationViewModel(appState) }
    var refreshKey by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var showEditOptions by remember { mutableStateOf(false) }
    var showImageChoice by remember { mutableStateOf(false) }

    val profile by produceState<OrganisationProfile?>(initialValue = null, appState.currentUserInfo?.id, refreshKey) {
        value = appState.currentUserInfo?.id?.let { organisationRepo.getOrganisationProfile(it) }
    }

    // Profile picture crop launcher
    val profilePicCropLauncher = rememberLauncherForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { uri ->
                viewModel.updateRepProfilePicture(
                    context = context,
                    imageUri = uri,
                    onSuccess = {
                        refreshKey = UUID.randomUUID().toString()
                        Toast.makeText(context, "Profile picture updated!", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    // Logo crop launcher
    val logoCropLauncher = rememberLauncherForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { uri ->
                viewModel.updateOrganisationLogo(
                    context = context,
                    imageUri = uri,
                    onSuccess = {
                        refreshKey = UUID.randomUUID().toString()
                        Toast.makeText(context, "Logo updated!", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    // Profile picture picker
    val profilePicPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            profilePicCropLauncher.launch(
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

    // Logo picker
    val logoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            logoCropLauncher.launch(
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

    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val org = profile!!.organisation
    val rep = profile!!

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Edit button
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
                                model = rep.profilePictureUrl,
                                contentDescription = rep.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = rep.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = org.orgProfileRole,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = org.organisationName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "Avg Rating: ${org.averageRating} ⭐",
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
                        StatItem("Opportunities", "${org.totalOpportunitiesPosted}")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Primary Cause", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .wrapContentWidth()
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = org.primaryCause,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("About", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = org.description ?: "No description available.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Contact Info", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoRow("Email", rep.email)
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow("Phone", rep.phone ?: "N/A")
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow("Organisation Phone", org.organisationPhoneNo)
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow("Location", rep.locationAddress ?: "Unknown")
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                item {
                    Text("Registration", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoRow("Reg. Number", org.registrationNumber ?: "N/A")
                    InfoRow("Website", org.website ?: "N/A")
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

        // Edit options dialog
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
                        ProfileEditOption("Update Images") {
                            showEditOptions = false
                            showImageChoice = true
                        }
                        ProfileEditOption("Update Representative Details") {
                            showEditOptions = false
                            navController.navigate("organisationEditRepDetails")
                        }
                        ProfileEditOption("Update Organisation Details") {
                            showEditOptions = false
                            navController.navigate("organisationEditOrgDetails")
                        }
                        ProfileEditOption("Update Location") {
                            showEditOptions = false
                            navController.navigate("organisationEditLocation")
                        }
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

        // Image choice dialog
        if (showImageChoice) {
            AlertDialog(
                onDismissRequest = { showImageChoice = false },
                confirmButton = {},
                title = {
                    Text(
                        text = "Choose Image Type",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProfileEditOption("Update Profile Picture") {
                            showImageChoice = false
                            profilePicPickerLauncher.launch("image/*")
                        }
                        ProfileEditOption("Update Organisation Logo") {
                            showImageChoice = false
                            logoPickerLauncher.launch("image/*")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showImageChoice = false }) {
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

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)))
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f)
        )
    }
}