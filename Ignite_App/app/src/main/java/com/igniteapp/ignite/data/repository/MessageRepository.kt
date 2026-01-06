package com.igniteapp.ignite.data.repository

import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.Message
import com.igniteapp.ignite.data.model.SenderInfo
import com.igniteapp.ignite.state.AppState
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.Json

class MessageRepository(private val appState: AppState) {
    private val httpClient = appState.httpClient
    private val json = Json { ignoreUnknownKeys = true }
    val token = appState.accessToken

    suspend fun getMessagesForConversation(conversationId: String): List<Message> {
        return try {
            //  Fetch messages
            val messageResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/messages") {
                url {
                    parameters.append("select", "id,conversation_id,sender_id,content,message_type,is_read,created_at")
                    parameters.append("conversation_id", "eq.$conversationId")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawMessages = messageResponse.bodyAsText()
            val messages = json.decodeFromString<List<Message>>(rawMessages)

            // Collect unique sender IDs
            val senderIds = messages.map { it.senderId }.distinct()

            // Fetch sender details
            val senderResponse = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/users") {
                url {
                    parameters.append("select", "id,name,profile_picture_url")
                    parameters.append("id", "in.(${senderIds.joinToString(",")})")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Accept", "application/json")
                }
            }
            val rawSenders = senderResponse.bodyAsText()
            val senderList = json.decodeFromString<List<SenderInfo>>(rawSenders)
            val senderMap = senderList.associateBy { it.id }

            // Merge sender info into messages
            return messages.map { msg ->
                val sender = senderMap[msg.senderId]
                msg.copy(
                    senderName = sender?.name ?: "Unknown",
                    profilePictureUrl = sender?.profilePictureUrl
                )
            }
        } catch (e: Exception) {
            println("Message fetch error: ${e.message}")
            emptyList()
        }
    }


    suspend fun sendMessage(conversationId: String, senderId: String, content: String): Boolean {
        return try {
            val response = httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/messages") {
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=representation")
                }
                setBody(
                    """{
                        "conversation_id": "$conversationId",
                        "sender_id": "$senderId",
                        "content": "$content"
                    }"""
                )
            }

            response.status == HttpStatusCode.Created || response.status == HttpStatusCode.OK
        } catch (e: Exception) {
            println("Message send error: ${e.message}")
            false
        }
    }

    suspend fun markMessagesAsRead(conversationId: String, receiverId: String) {
        try {
            httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/messages") {
                url {
                    parameters.append("conversation_id", "eq.$conversationId")
                    parameters.append("sender_id", "neq.$receiverId")
                    parameters.append("is_read", "eq.false")
                }
                headers {
                    append("Authorization", "Bearer $token")
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Content-Type", "application/json")
                    append("Prefer", "return=minimal")
                }
                setBody("""{ "is_read": true }""")
            }
        } catch (e: Exception) {
            println("❌ Failed to mark messages as read: ${e.message}")
        }
    }
}