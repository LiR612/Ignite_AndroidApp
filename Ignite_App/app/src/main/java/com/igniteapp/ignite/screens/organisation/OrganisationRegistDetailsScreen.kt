package com.igniteapp.ignite.screens.organisation

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.viewmodel.organisation.OrganisationRegistViewModel

@Composable
fun OrganisationRegistDetailsScreen(
    viewModel: OrganisationRegistViewModel,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val organisationName by viewModel.organisationName.collectAsState()
    val organisationPhone by viewModel.organisationPhone.collectAsState()
    val registrationNumber by viewModel.registrationNumber.collectAsState()
    val website by viewModel.website.collectAsState()
    val description by viewModel.description.collectAsState()
    val logoUri by viewModel.logoUri.collectAsState()

    val organisationNameError by viewModel.organisationNameError.collectAsState()
    val registrationNumberError by viewModel.registrationNumberError.collectAsState()
    val organisationNameTouched by viewModel.organisationNameTouched.collectAsState()
    val registrationNumberTouched by viewModel.registrationNumberTouched.collectAsState()
    val isFormValid by viewModel.isOrgDetailsValid.collectAsState()

    val cropLauncher = rememberLauncherForActivityResult(
        contract = CropImageContract()
    ) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { viewModel.updateLogo(it) }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            cropLauncher.launch(
                CropImageContractOptions(
                    uri,
                    CropImageOptions().apply {
                        aspectRatioX = 1
                        aspectRatioY = 1
                        fixAspectRatio = true
                        maxCropResultWidth = 500
                        maxCropResultHeight = 500
                        outputCompressFormat = Bitmap.CompressFormat.PNG
                    }
                )
            )
        }
    }

    RegistrationScaffold(
        currentStep = 1,
        totalSteps = 5,
        titleText = "Organisation Registration",
        subtitleText = "Your Organisation",
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                LogoUploadSection(
                    onLogoClick = { imagePickerLauncher.launch("image/*") },
                    logoPainter = logoUri?.let { rememberAsyncImagePainter(it) }
                )
            }

            OutlinedTextField(
                value = organisationName,
                onValueChange = viewModel::updateOrganisationName,
                label = { Text("Organisation Name") },
                isError = organisationNameTouched && organisationNameError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (organisationNameTouched && organisationNameError != null) {
                Text(
                    organisationNameError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = viewModel::updateDescription,
                label = { Text("Description / Bio") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = organisationPhone,
                onValueChange = viewModel::updateOrganisationPhone,
                label = { Text("Organisation Phone Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = registrationNumber,
                onValueChange = viewModel::updateRegistrationNumber,
                label = { Text("ROS Registration Number") },
                isError = registrationNumberTouched && registrationNumberError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (registrationNumberTouched && registrationNumberError != null) {
                Text(
                    registrationNumberError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = website,
                onValueChange = viewModel::updateWebsite,
                label = { Text("Website Address (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onNextClick,
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
fun LogoUploadSection(
    onLogoClick: () -> Unit,
    logoPainter: androidx.compose.ui.graphics.painter.Painter?
) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onLogoClick)
            .background(MaterialTheme.colorScheme.tertiary),
        contentAlignment = Alignment.Center
    ) {
        if (logoPainter != null) {
            Image(
                painter = logoPainter,
                contentDescription = "Organisation Logo",
                modifier = Modifier.size(100.dp)
            )
        } else {
            Text(
                text = "Upload Logo",
                style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                color = MaterialTheme.colorScheme.onTertiary
            )
        }
    }
}