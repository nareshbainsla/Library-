package com.libraryhub.app.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp

val Ink = Color(0xFF1E2A5A)
val Brass = Color(0xFFE0A526)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme())
        darkColorScheme(primary = Color(0xFFB7C4FF), secondary = Brass, background = Color(0xFF121521), surface = Color(0xFF121521))
    else lightColorScheme(primary = Ink, secondary = Brass, background = Color(0xFFF6F7FB), surface = Color(0xFFF6F7FB))
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
fun Field(value: String, label: String, type: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit) =
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (type == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None)

@Composable
fun Row2(title: String, detail: String, action: @Composable () -> Unit = {}) =
    ElevatedCard(Modifier.fillMaxWidth()) {
        ListItem(headlineContent = { Text(title) }, supportingContent = { Text(detail) }, trailingContent = action)
    }

@Composable
fun Stat(label: String, value: String, modifier: Modifier) =
    ElevatedCard(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
