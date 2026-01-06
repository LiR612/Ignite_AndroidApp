package com.igniteapp.ignite.navigation.volunteer

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.R

sealed class VolunteerTab(
    val route: String,
    val label: String,
    val icon: @Composable (selected: Boolean, tint: Color) -> Unit
) {
    object Home : VolunteerTab("volunteerHomeTab", "Home", { _, tint ->
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = tint
        )
    })

    object Messages : VolunteerTab("volunteerMessages", "Message", { _, tint ->
        Icon(
            imageVector = Icons.Default.Message,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = tint
        )
    })

    object Tasks : VolunteerTab("volunteerTasks", "Tasks", { selected, _ ->
        val logoRes = if (selected) R.drawable.active_navbar_logo else R.drawable.inactive_navbar_logo
        Icon(
            painter = painterResource(id = logoRes),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = Color.Unspecified // ✅ No tinting applied
        )
    })

    object Saved : VolunteerTab("volunteerSaved", "Saved", { _, tint ->
        Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = tint
        )
    })

    object Profile : VolunteerTab("volunteerProfile", "Profile", { _, tint ->
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = tint
        )
    })

    companion object {
        val allTabs = listOf(Home, Messages, Tasks, Saved, Profile)
    }
}