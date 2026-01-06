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
fun OrganisationEditRepresentativeDetailsScreen(
    navController: NavHostController,
    appState: AppState,
    viewModel: OrganisationViewModel = remember { OrganisationViewModel(appState) }
) {
    val context = LocalContext.current

    val name by viewModel.repName.collectAsState()
    val phone by viewModel.repPhone.collectAsState()
    val role by viewModel.repRole.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadExistingRepresentativeDetails()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Update Representative Details",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.repName.value = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { viewModel.repPhone.value = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = role,
                onValueChange = { viewModel.repRole.value = it },
                label = { Text("Role in Organization") },
                placeholder = { Text("e.g., Director, Manager, Coordinator") },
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
                    viewModel.updateRepresentativeDetails(
                        onSuccess = {
                            Toast.makeText(context, "Details updated!", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onFailure = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                enabled = name.isNotBlank() && role.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}