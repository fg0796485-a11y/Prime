package com.primevoice.ui.screens
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.primevoice.data.db.SoundClip
import com.primevoice.data.db.Soundboard
import com.primevoice.ui.components.NeonButton
import com.primevoice.ui.theme.*
@Composable fun BoardDetailScreen(board: Soundboard, clips: List<SoundClip>, onImport: (Uri) -> Unit,
    onPlay: (SoundClip) -> Unit, playingClipId: Long?, onFavorite: (SoundClip) -> Unit,
    onDelete: (SoundClip) -> Unit, onBack: () -> Unit) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> uris.forEach(onImport) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = NeonBlue) }
            Text(board.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(12.dp))
        NeonButton("Import Audio Clips", { picker.launch(arrayOf("audio/*")) }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(clips) { clip ->
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onPlay(clip) }) { Icon(Icons.Default.PlayArrow, "Play", tint = NeonBlue) }
                    Text(clip.name, color = TextPrimary, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onFavorite(clip) }) { Text(if (clip.isFavorite) "★" else "☆", color = NeonBlue) }
                    IconButton(onClick = { onDelete(clip) }) { Icon(Icons.Default.Delete, "Delete", tint = NeonPink) }
                }
            }
        }
    }
}
