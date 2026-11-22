package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File

class ChatHistoryRepository(private val context: Context) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, ChatMessageEntity::class.java)
    private val adapter = moshi.adapter<List<ChatMessageEntity>>(listType)
    private val historyFile = File(context.filesDir, "chat_history.json")

    fun loadMessages(): List<ChatMessage> {
        return try {
            if (!historyFile.exists()) return emptyList()
            val json = historyFile.readText()
            val entities = adapter.fromJson(json) ?: emptyList()
            entities.map { it.toChatMessage() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveMessages(messages: List<ChatMessage>) {
        try {
            val entities = messages.takeLast(50).map { ChatMessageEntity.fromChatMessage(it) }
            val json = adapter.toJson(entities)
            historyFile.writeText(json)
        } catch (_: Exception) {}
    }

    fun clearMessages() {
        try {
            if (historyFile.exists()) historyFile.delete()
        } catch (_: Exception) {}
    }
}

data class ChatMessageEntity(
    val id: String,
    val sender: String,
    val text: String,
    val imageBase64: String? = null,
    val videoUri: String? = null,
    val timestamp: Long,
    val modelUsed: String? = null,
    val isHighThinking: Boolean = false
) {
    fun toChatMessage(): ChatMessage {
        return ChatMessage(
            id = id,
            sender = if (sender == "USER") MessageSender.USER else MessageSender.GEMINI,
            text = text,
            imageBase64 = imageBase64,
            videoUri = videoUri,
            timestamp = timestamp,
            modelUsed = modelUsed,
            isHighThinking = isHighThinking
        )
    }

    companion object {
        fun fromChatMessage(msg: ChatMessage): ChatMessageEntity {
            return ChatMessageEntity(
                id = msg.id,
                sender = msg.sender.name,
                text = msg.text,
                imageBase64 = msg.imageBase64,
                videoUri = msg.videoUri,
                timestamp = msg.timestamp,
                modelUsed = msg.modelUsed,
                isHighThinking = msg.isHighThinking
            )
        }
    }
}
