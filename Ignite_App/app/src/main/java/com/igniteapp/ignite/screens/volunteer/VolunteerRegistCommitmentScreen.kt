package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.R
import com.igniteapp.ignite.screens.common.AccountTypeOption
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.ui.theme.IgniteTheme
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerRegistViewModel

@Composable
fun VolunteerRegistCommitmentScreen(
    viewModel: VolunteerRegistViewModel,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var selectedTypes by remember { mutableStateOf<List<String>>(emptyList()) }

    Box(modifier = Modifier.fillMaxSize()) {
        RegistrationScaffold(
            currentStep = 4,
            totalSteps = 7,
            titleText = "Volunteer Registration",
            subtitleText = "Your Commitment Preference",
            onBackClick = onBackClick
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 5.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Select one or both",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CommitmentTypeOption(
                        title = "One-Time",
                        subtitle = "I prefer one-time opportunities (Events etc)",
                        iconRes = R.drawable.lightning_icon,
                        isSelected = selectedTypes.contains("one-time"),
                        onClick = {
                            selectedTypes = selectedTypes.toMutableList().apply {
                                if (contains("one-time")) remove("one-time") else add("one-time")
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 280.dp)
                    )

                    CommitmentTypeOption(
                        title = "Ongoing",
                        subtitle = "I prefer long-term opportunities (Full-time, part-time etc)",
                        iconRes = R.drawable.calendar_icon,
                        isSelected = selectedTypes.contains("ongoing"),
                        onClick = {
                            selectedTypes = selectedTypes.toMutableList().apply {
                                if (contains("ongoing")) remove("ongoing") else add("ongoing")
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 280.dp)
                    )
                }

                Spacer(modifier = Modifier.height(80.dp)) // Reserve space for button
            }
        }

        // Fixed-position button at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Button(
                onClick = {
                    viewModel.updateCommitmentTypes(selectedTypes)
                    onNextClick()
                },
                enabled = selectedTypes.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Next", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun CommitmentTypeOption(
    title: String,
    subtitle: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    else MaterialTheme.colorScheme.background

    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = if (isSelected) 4.dp else 2.dp,
        color = backgroundColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 24.dp, horizontal = 10.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(50)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = "$title Icon",
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}
