package com.igniteapp.ignite.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Opportunity

@Composable
fun OpportunityCard(
    opportunity: Opportunity,
    onClick: () -> Unit
) {
    val cardColor = MaterialTheme.colorScheme.secondary
    val textColor = MaterialTheme.colorScheme.onSecondary
    val chipColor = MaterialTheme.colorScheme.background.copy(alpha = 0.2f)
    val chipTextColor = MaterialTheme.colorScheme.background

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = opportunity.logoUrl ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/organisation-logos/default/org_default.png",
                    contentDescription = "${opportunity.organisationId} logo",
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(48.dp)
                        .clip(RoundedCornerShape(20))
                )

                Column {
                    Text(
                        text = opportunity.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor
                    )
                    Text(
                        text = "By ${opportunity.organisationName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Skills:", style = MaterialTheme.typography.bodySmall, color = textColor)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                opportunity.requiredSkills.forEach { skill ->
                    AssistChip(
                        onClick = {},
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = chipColor,
                            labelColor = chipTextColor
                        ),
                        label = { Text(skill) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Mode:", style = MaterialTheme.typography.bodySmall, color = textColor)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                opportunity.modality.forEach { mode ->
                    AssistChip(
                        onClick = {},
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = chipColor,
                            labelColor = chipTextColor
                        ),
                        label = { Text(mode) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Commitment:", style = MaterialTheme.typography.bodySmall, color = textColor)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = chipColor,
                        labelColor = chipTextColor
                    ),
                    label = { Text(opportunity.commitmentType) }
                )
            }

            Text("Start: ${opportunity.startDate}", style = MaterialTheme.typography.bodySmall, color = textColor)
            opportunity.defaultDuration?.let {
                Text("Duration: $it", style = MaterialTheme.typography.bodySmall, color = textColor)
            }
        }
    }
}