package com.igniteapp.ignite.screens.volunteer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.ConversationPreview
import com.igniteapp.ignite.data.model.Message
import com.igniteapp.ignite.data.repository.ConversationRepository
import com.igniteapp.ignite.data.repository.MessageRepository
import com.igniteapp.ignite.navigation.volunteer.VolunteerChatRoute

@Composable
fun VolunteerChatListScreen(
    navController: NavHostController,
    conversationRepository: ConversationRepository,
    currentUserId: String
) {
    var isLoading by remember { mutableStateOf(true) }
    var conversations by remember { mutableStateOf<List<ConversationPreview>>(emptyList()) }

    LaunchedEffect(currentUserId) {
        isLoading = true
        conversations = conversationRepository.getConversationsForUser(
            userId = currentUserId,
            userType = "volunteer"
        )
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Messages", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            }

            conversations.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No conversations yet.\n Initiate a chat via the organisation profile!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                }
            }

            else -> {
                LazyColumn {
                    items(conversations) { convo ->
                        ChatListItem(convo) {
                            navController.navigate("$VolunteerChatRoute/${convo.id}")
                        }
                        HorizontalDivider(Modifier.padding(horizontal = 8.dp), DividerDefaults.Thickness, DividerDefaults.color)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatListItem(convo: ConversationPreview, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile Picture on the Left
        AsyncImage(
            model = convo.profilePictureUrl ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/organisation-logos/default/org_default.png",
            contentDescription = "${convo.name}'s profile picture",
            modifier = Modifier
                .padding(end = 12.dp)
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        // Name and Organization Column
        Column(modifier = Modifier.weight(1f)) {
            Text(convo.name, fontWeight = FontWeight.Bold)
            Text(convo.organisationName, fontSize = 12.sp, maxLines = 1)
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

