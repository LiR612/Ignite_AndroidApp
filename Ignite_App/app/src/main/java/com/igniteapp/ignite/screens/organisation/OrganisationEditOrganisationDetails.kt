package com.igniteapp.ignite.screens.organisation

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
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.organisation.OrganisationViewModel

@Composable
fun OrganisationEditOrganisationDetailsScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: OrganisationViewModel = remember { OrganisationViewModel(appState) }
) {
    val context = LocalContext.current

    val orgName by viewModel.orgName.collectAsState()
    val orgDescription by viewModel.orgDescription.collectAsState()
    val orgPhone by viewModel.orgPhone.collectAsState()
    val orgWebsite by viewModel.orgWebsite.collectAsState()
    val orgRegistrationNumber by viewModel.orgRegistrationNumber.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadExistingOrganisationDetails()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Update Organisation Details",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = orgName,
                onValueChange = { viewModel.orgName.value = it },
                label = { Text("Organisation Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = orgDescription,
                onValueChange = { viewModel.orgDescription.value = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = orgPhone,
                onValueChange = { viewModel.orgPhone.value = it },
                label = { Text("Organisation Phone") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = orgWebsite,
                onValueChange = { viewModel.orgWebsite.value = it },
                label = { Text("Website") },
                placeholder = { Text("https://example.com") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = orgRegistrationNumber,
                onValueChange = { viewModel.orgRegistrationNumber.value = it },
                label = { Text("Registration Number") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(100.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Button(
                onClick = {
                    viewModel.updateOrganisationDetails(
                        onSuccess = {
                            Toast.makeText(context, "Details updated!", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onFailure = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                enabled = orgName.isNotBlank() && orgPhone.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}