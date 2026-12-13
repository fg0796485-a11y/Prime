package com.primevoice.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
private val Scheme = darkColorScheme(primary = NeonBlue, secondary = NeonPurple, background = BlackDeep, surface = BlackCard)
@Composable fun PrimeVoiceTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = Scheme, content = content) }
