package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.igniteapp.ignite.data.model.Message
import com.igniteapp.ignite.data.repository.MessageRepository
import com.igniteapp.ignite.state.AppState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OrganisationChatScreen(
    conversationId: String,
    navController: NavHostController,
    appState: AppState
) {
    val currentUserId = appState.currentUserInfo?.id ?: return
    val messageRepository = MessageRepository(appState)
    val coroutineScope = rememberCoroutineScope()

    var messages by remember { mutableStateOf<List<Message>>(emptyList()) }
    var messageText by remember { mutableStateOf("") }

    LaunchedEffect(conversationId) {
        while (true) {
            messages = messageRepository.getMessagesForConversation(conversationId)
            messageRepository.markMessagesAsRead(conversationId, currentUserId)
            delay(3000)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Get the other person's name from messages
        val otherPersonName = remember(messages) {
            messages.firstOrNull { it.senderId != currentUserId }?.senderName ?: ""
        }

        Text(
            text = otherPersonName,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(messages) { msg ->
                ChatBubble(
                    message = msg,
                    isReceived = msg.senderId != currentUserId
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = messageText,
                onValueChange = { messageText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") }
            )
            IconButton(onClick = {
                if (messageText.isNotBlank()) {
                    coroutineScope.launch {
                        messageRepository.sendMessage(
                            conversationId = conversationId,
                            senderId = currentUserId,
                            content = messageText
                        )
                        messageText = ""
                        messages = messageRepository.getMessagesForConversation(conversationId)
                    }
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun ChatBubble(message: Message, isReceived: Boolean) {
    val bubbleColor = if (isReceived) Color.LightGray else MaterialTheme.colorScheme.primary
    val textColor = if (isReceived) Color.Black else MaterialTheme.colorScheme.onPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = if (isReceived) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.Top
    ) {
        if (isReceived) {
            AsyncImage(
                model = message.profilePictureUrl,
                contentDescription = message.senderName,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        Column(horizontalAlignment = if (isReceived) Alignment.Start else Alignment.End) {
            Text(
                text = message.senderName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bubbleColor
            ) {
                Text(
                    text = message.content,
                    color = textColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (!isReceived) {
            AsyncImage(
                model = message.profilePictureUrl,
                contentDescription = message.senderName,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}