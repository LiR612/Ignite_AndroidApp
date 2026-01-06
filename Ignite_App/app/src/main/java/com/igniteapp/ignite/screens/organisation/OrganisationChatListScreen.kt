package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.igniteapp.ignite.data.model.OrgConversationPreview
import com.igniteapp.ignite.data.repository.ConversationRepository
import com.igniteapp.ignite.navigation.organisation.OrganisationChatRoute
import coil.compose.AsyncImage

@Composable
fun OrganisationChatListScreen(
    navController: NavHostController,
    conversationRepository: ConversationRepository,
    currentUserId: String
) {
    var isLoading by remember { mutableStateOf(true) }
    var conversations by remember { mutableStateOf<List<OrgConversationPreview>>(emptyList()) }

    LaunchedEffect(currentUserId) {
        isLoading = true
        conversations = conversationRepository.getConversationsForOrganisation(currentUserId)
        isLoading = false
    }


    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Messages", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            conversations.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No conversations yet.\nVolunteers will appear here once they initiate a chat.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                LazyColumn {
                    items(conversations) { convo ->
                        OrganisationChatListItem(convo) {
                            navController.navigate("$OrganisationChatRoute/${convo.id}")
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            thickness = DividerDefaults.Thickness,
                            color = DividerDefaults.color
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrganisationChatListItem(convo: OrgConversationPreview, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile Picture on the Left
        AsyncImage(
            model = convo.profilePictureUrl ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/profile-pictures/default/default_pic.png",
            contentDescription = "${convo.name}'s profile picture",
            modifier = Modifier
                .padding(end = 12.dp)
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        // Name Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(convo.name, fontWeight = FontWeight.Bold)
        }

        // Timestamp + Unread Count
        Column(horizontalAlignment = Alignment.End) {
            Text(convo.timestamp, fontSize = 10.sp)
            if (convo.unreadCount > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "${convo.unreadCount}",
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}