package com.igniteapp.ignite.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.OrgVolunteerApplicationPreview
import com.igniteapp.ignite.data.model.VolunteerApplicationPreview

@Composable
fun VolunteerCard(
    app: VolunteerApplicationPreview,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
            .clickable { onClick() } // ✅ Trigger navigation
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = app.profilePictureUrl
                ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/profile-pictures/default/default_pic.png",
            contentDescription = app.volunteerName,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(app.volunteerName, fontWeight = FontWeight.Bold)
            Text(app.opportunityTitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun VolunteerCardOpp(
    app: OrgVolunteerApplicationPreview,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
            .clickable { onClick() } // ✅ Trigger navigation
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = app.profilePictureUrl
                ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/profile-pictures/default/default_pic.png",
            contentDescription = app.volunteerName,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(app.volunteerName, fontWeight = FontWeight.Bold)
            Text(app.opportunityTitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}