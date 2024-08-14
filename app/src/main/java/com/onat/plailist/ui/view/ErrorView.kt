package com.onat.plailist.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle


@Composable
fun ErrorView(reason: Error) {
    val message = reason.localizedMessage ?: "Unknown error"
    Surface(modifier = Modifier.background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Error", style = TextStyle(color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.titleLarge.fontSize))
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
