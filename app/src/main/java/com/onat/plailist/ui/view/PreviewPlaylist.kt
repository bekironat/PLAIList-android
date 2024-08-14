package com.onat.plailist.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.button.MaterialButton
import com.onat.plailist.model.AIPlaylist
import com.onat.plailist.model.AIServicePrompt
import com.onat.plailist.model.ChatMessage
import com.onat.plailist.model.PlaylistTrack

@Composable
fun PreviewPlaylist(result: AIServicePrompt?, onChatSelected: (AIServicePrompt?)-> Unit = {}) {
    val playlist = result?.playlist?.tracks ?: emptyList()
    Column(modifier = Modifier
        .fillMaxSize()) {
        playlist.forEachIndexed { index, it ->
            Column {
                Row(horizontalArrangement = Arrangement.Center) {
                    IndexCircle(index)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = it.song,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Text(text = it.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Text(text = it.album,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                HorizontalDivider(thickness = 1.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 36.dp, end = 16.dp, top = 8.dp))
            }
        }
        Button(onClick = { onChatSelected(result) },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
                .fillMaxWidth()) {
            Text(text = "Generate Playlist")
        }
    }
}

@Composable
fun IndexCircle(index: Int) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(2.dp)
            .size(24.dp)
            .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
    ) {
        Text(
            text = "${index + 1}",
            modifier = Modifier.padding(1.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}

@Preview
@Composable
fun PreviewPlaylistPreview() {
    PreviewPlaylist(result = AIServicePrompt(
        prompt = "Rock trips",
        playlist = AIPlaylist( title = "Rock Trips", tracks =  listOf( PlaylistTrack("Black Wind, Fire and Steel","Manowar","Fighting the World"),
                PlaylistTrack("Tornado Of Souls","Megadeth","Rust In Peace"),
                PlaylistTrack("Fade to black","Metallica","Master of Puppets")
            ))
        )
    )
}