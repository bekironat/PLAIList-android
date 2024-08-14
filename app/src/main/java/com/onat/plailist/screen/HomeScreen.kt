package com.onat.plailist.screen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.onat.plailist.NavigationItem
import com.onat.plailist.Screen
import com.onat.plailist.TopBar
import com.onat.plailist.model.AIPlaylist
import com.onat.plailist.model.AIServicePrompt
import com.onat.plailist.model.ChatMessage
import com.onat.plailist.model.DataStore
import com.onat.plailist.model.MessageType
import com.onat.plailist.model.Origin
import com.onat.plailist.service.GeminiService
import com.onat.plailist.ui.theme.Purple40
import com.onat.plailist.ui.view.PreviewPlaylist
import com.onat.plailist.viewmodels.HomeViewModel
import kotlinx.serialization.KSerializer
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = koinInject()) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
            .systemBarsPadding(),
        topBar = {
            TopBar(scrollBehavior)
        },
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .imePadding()) {
            ChatMessageList(chats = viewModel.chatMessages, modifier = Modifier.padding(16.dp)
                .fillMaxSize().weight(1f), onChatSelected = { prompt ->
                if (prompt != null) {
                    navController.navigate(NavigationItem.Playlist.route.goto(prompt.id.toString()))
                }
            })
            TextInput(viewModel)
        }
    }
}

@Composable
private fun TextInput(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    var promptText: String by remember { mutableStateOf("") }
    Row(
        modifier = modifier
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)
            .background(color = Color.White, shape = RoundedCornerShape(corner = CornerSize(16.dp)))
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                shape = RoundedCornerShape(corner = CornerSize(16.dp))
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = promptText, onValueChange = { promptText = it },
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(horizontal = 2.dp, vertical = 2.dp)
                .border(0.dp, Color.Transparent),
            colors = TextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.primary,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = { Text(text = "Enter your prompt") }
        )
        IconButton(onClick = { viewModel.prompt(promptText) },
            colors = IconButtonColors(contentColor = Color.White,
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.secondary,
                disabledContentColor = Color.White.copy(alpha = 0.6f)),
            modifier = Modifier
                .size(48.dp)
                .background(Purple40, CircleShape)
                .align(Alignment.CenterVertically)) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = "Send",
                modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
fun ChatMessageList(chats: List<ChatMessage>,modifier: Modifier,  onChatSelected: (AIServicePrompt?)-> Unit = {}) {
    LazyColumn(reverseLayout = true, modifier = modifier) {
        items(items = chats,
            key = { item -> item.id }) {
            ChatBubbleView(chat = it, onChatSelected = onChatSelected)
        }
    }
}

@Composable
fun ChatBubbleView(chat: ChatMessage, onChatSelected: (AIServicePrompt?)-> Unit = {}) {
    ChatBubble(chat = chat, onChatSelected = onChatSelected) {
        when (chat.type) {
            MessageType.ERROR -> Text(text = chat.text)
            MessageType.RESULT -> PreviewPlaylist(
                result = chat.result,
                onChatSelected = onChatSelected
            )
            MessageType.TEXT -> ChatBubbleText(text = chat.text)
        }
    }
}

@Composable
fun ChatBubble(chat: ChatMessage, onChatSelected: (AIServicePrompt?) -> Unit = {}, content: @Composable () -> Unit) {
        val arrangement = if (chat.origin == Origin.SYSTEM) Arrangement.Start else Arrangement.End
        val textAlignment = if (chat.origin == Origin.SYSTEM) Alignment.Start else Alignment.End
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = arrangement) {
            Surface(shape = MaterialTheme.shapes.medium,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color.Transparent)) {
                Row(modifier = Modifier.padding(all = 4.dp)) {
                    if(chat.origin == Origin.USER) {
                        Spacer(modifier = Modifier.padding(all = 8.dp))
                    }
                    Column(
                        modifier = Modifier.fillMaxSize(fraction = 0.8f),
                        horizontalAlignment = textAlignment,
                        verticalArrangement = Arrangement.Center
                    ) {
                        content()
                    }
                    if(chat.origin == Origin.SYSTEM)  {
                        Spacer(modifier = Modifier.padding(all = 8.dp))
                    }
                }
            }
        }
}

@Composable
fun ChatBubbleText(text: String) {
    Text(text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .padding(8.dp)
            .background(Color.Transparent))

}

@Preview
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(navController = navController,
        viewModel = HomeViewModel(geminiService = GeminiService(),
            dataStore = DataStore(AIPlaylist.serializer())))
}

@Preview(showBackground = true)
@Composable
fun ChatMessageListPreview() {
    ChatMessageList(chats = listOf(ChatMessage(origin = Origin.USER, type = MessageType.TEXT, text = "Hello"),
        ChatMessage(origin = Origin.USER, type = MessageType.TEXT, text = "Second Message")),
        modifier = Modifier.fillMaxSize()
    )
}

