package com.igniteapp.ignite.screens.organisation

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.model.uploadImageToSupabase
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.viewmodel.organisation.OrganisationRegistViewModel
import io.ktor.client.*
import kotlinx.coroutines.launch

@Composable
fun OrganisationRegistCauseScreen(
    viewModel: OrganisationRegistViewModel,
    httpClient: HttpClient,
    navController: NavHostController,
    onBackClick: () -> Unit
) {
    val selectedPrimaryCause by viewModel.selectedPrimaryCause.collectAsState()
    val availableCauses by viewModel.availableCauses.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {padding->
        RegistrationScaffold(
            currentStep = 4,
            totalSteps = 5,
            titleText = "Organisation Registration",
            subtitleText = "Your Organisation's Primary Cause",
            onBackClick = onBackClick
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Select one primary cause your organisation is involved in",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    availableCauses.forEach { cause ->
                        val isSelected = cause.name == selectedPrimaryCause
                        val backgroundColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background
                        val contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
                        val borderStroke = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable {
                                    viewModel.updateSelectedPrimaryCause(cause.name)
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = backgroundColor,
                            border = borderStroke
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cause.name,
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

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            val logoUrl = viewModel.logoUri.value?.let {
                                uploadImageToSupabase(
                                    context = context,
                                    httpClient = httpClient,
                                    imageUri = it,
                                    fileName = viewModel.representativeEmail.value,
                                    folder = "org_logos",
                                    bucket = "organisation-logos"
                                )
                            }

                            viewModel.registerOrganisation(
                                httpClient = httpClient,
                                logoUrlOverride = logoUrl,
                                onSuccess = {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Registration Successful")
                                    }
                                    navController.navigate("login")  },
                                onError = { message ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(message)
                                    }
                                }
                            )
                        }
                    },
                    enabled = selectedPrimaryCause != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Register", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}