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
fun VolunteerRegistModalityScreen(
    viewModel: VolunteerRegistViewModel,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var selectedTypes by remember { mutableStateOf<List<String>>(emptyList()) }

    Box(modifier = Modifier.fillMaxSize()) {
        RegistrationScaffold(
            currentStep = 5,
            totalSteps = 7,
            titleText = "Volunteer Registration",
            subtitleText = "Your Modality Preference",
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
                    ModalityTypeOption(
                        title = "In-person",
                        subtitle = "I prefer in-person face-to-face opportunities",
                        iconRes = R.drawable.person_icon,
                        isSelected = selectedTypes.contains("in-person"),
                        onClick = {
                            selectedTypes = selectedTypes.toMutableList().apply {
                                if (contains("in-person")) remove("in-person") else add("in-person")
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 250.dp)
                    )

                    ModalityTypeOption(
                        title = "Remote",
                        subtitle = "I prefer online remote opportunities",
                        iconRes = R.drawable.computer_icon,
                        isSelected = selectedTypes.contains("remote"),
                        onClick = {
                            selectedTypes = selectedTypes.toMutableList().apply {
                                if (contains("remote")) remove("remote") else add("remote")
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 250.dp)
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
                    viewModel.updateModalityTypes(selectedTypes)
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
fun ModalityTypeOption(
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
