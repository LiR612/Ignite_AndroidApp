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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.viewmodel.organisation.OrganisationRegistViewModel
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextAlign

@Composable
fun OrganisationRegistRepRoleScreen(
    viewModel: OrganisationRegistViewModel,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val selectedRole by viewModel.profileRole.collectAsState()
    var otherRoleInput by remember { mutableStateOf("") }

    val predefinedRoles = listOf(
        "Volunteer Coordinator",
        "Program Manager",
        "Event Organiser",
        "Outreach Officer",
        "Community Manager"
    )

    val isOtherSelected = selectedRole == "Other"
    val isFormValid = selectedRole.isNotBlank() && (!isOtherSelected || otherRoleInput.isNotBlank())

    RegistrationScaffold(
        currentStep = 3,
        totalSteps = 5,
        titleText = "Organisation Registration",
        subtitleText = "Your Role",
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "What is your role within your organisation?",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                predefinedRoles.forEach { role ->
                    val isSelected = selectedRole == role
                    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background
                    val contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
                    val borderStroke = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable {
                                viewModel.updateProfileRole(role)
                                otherRoleInput = ""
                            },
                        shape = RoundedCornerShape(8.dp),
                        color = backgroundColor,
                        border = borderStroke
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = role,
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

                // "Other" option
                val isOtherChecked = selectedRole == "Other"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            viewModel.updateProfileRole("Other")
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isOtherChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.background,
                    border = if (isOtherChecked) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Other",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isOtherChecked) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (isOtherChecked) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                    }
                }

                if (isOtherChecked) {
                    OutlinedTextField(
                        value = otherRoleInput,
                        onValueChange = { otherRoleInput = it },
                        label = { Text("Enter your role") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val finalRole = if (selectedRole == "Other") {
                        otherRoleInput.split(" ")
                            .filter { it.isNotBlank() }
                            .joinToString(" ") { it.lowercase().replaceFirstChar(Char::uppercase) }
                    } else {
                        selectedRole
                    }
                    viewModel.updateProfileRole(finalRole)
                    onNextClick()
                },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Next", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
        }
    }
}