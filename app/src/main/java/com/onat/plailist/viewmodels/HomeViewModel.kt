package com.onat.plailist.viewmodels

import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onat.plailist.model.ChatMessage
import com.onat.plailist.model.MessageType
import com.onat.plailist.model.Origin
import com.onat.plailist.service.GeminiService
import kotlinx.coroutines.launch


class HomeViewModel(val geminiService: GeminiService) : ViewModel() {
    fun prompt(promptText: String) {
        _chats.add(ChatMessage(origin = Origin.USER, type = MessageType.TEXT, text = promptText))
        viewModelScope.launch {
            val result = geminiService.prompt(promptText)
            if(result.isSuccess) {
                _chats.add(
                    ChatMessage(
                        origin = Origin.SYSTEM,
                        type = MessageType.RESULT,
                        result = result.getOrNull()
                    )
                )
            } else {
                _chats.add(
                    ChatMessage(
                        origin = Origin.SYSTEM,
                        type = MessageType.ERROR,
                        text = result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    private val _chats = mutableListOf<ChatMessage>().toMutableStateList()
    val chatMessages: List<ChatMessage>
        get() = _chats.reversed()

}