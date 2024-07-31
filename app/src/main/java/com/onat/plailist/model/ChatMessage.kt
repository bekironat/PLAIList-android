package com.onat.plailist.model

import java.util.UUID

enum class Origin {
    SYSTEM,
    USER
}

enum class MessageType {
    ERROR,
    RESULT,
    TEXT
}

data class ChatMessage(val id: String = UUID.randomUUID().toString(),
                       val origin: Origin,
                       val type: MessageType,
                       val text: String = "", val result: AIServicePrompt? = null)
