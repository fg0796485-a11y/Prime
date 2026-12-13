package com.primevoice.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.primevoice.data.db.SoundClip
import com.primevoice.data.db.Soundboard
import com.primevoice.ui.components.NeonButton
import com.primevoice.ui.theme.*

@Composable
fun BoardDetailScreen(
    board: Soundboard,
    clips: List<SoundClip>,
    onImport: (Uri) -> Unit,
    onPlay: (SoundClip) -> Unit,
    playingClipId: Long?,
    onFavorite: (SoundClip) -> Unit,
    onDelete: (SoundClip) -> Unit,
    onBack: () -> Unit
) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> uris.forEach { onImport(it) } }

    Column(Modifier.fillMaxSize().background(BlackDeep).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = NeonBlue) }
                Text("My voices (${clips.size})", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
            }
            NeonButton("+ Add voice", { picker.launch(arrayOf("audio/mpeg", "audio/wav", "audio/mp4", "audio/ogg", "audio/x-m4a")) })
        }
        
        Spacer(Modifier.height(12.dp))
        Text("Tap a card to play, tap again to stop - Long-press to edit/delete", color = TextSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        
        OutlinedTextField(
            value = "", onValueChange = {}, 
            placeholder = { Text("Search voices...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = GlassBorder, focusedBorderColor = NeonBlue,
                unfocusedContainerColor = BlackCard.copy(alpha = 0.5f), focusedContainerColor = BlackCard.copy(alpha = 0.8f)
            ),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(Modifier.height(16.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(clips) { clip ->
                Card(
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { onPlay(clip) },
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(Modifier.background(Brush.linearGradient(listOf(Color(0xFF4A90E2), Color(0xFF9B51E0))))) {
                        Box(Modifier.fillMaxWidth().height(120.dp)) {
                            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Box(Modifier.size(24.dp).clip(CircleShape).background(BlackDeep.copy(alpha=0.5f)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Menu, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Box(Modifier.size(24.dp).clip(CircleShape).background(BlackDeep.copy(alpha=0.5f)).clickable { onFavorite(clip) }, contentAlignment = Alignment.Center) {
                                    Icon(if(clip.isFavorite) Icons.Default.Star else Icons.Default.StarBorder, null, tint = if(clip.isFavorite) NeonPink else Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = clip.name.take(1).uppercase(),
                                color = Color.White,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            Box(Modifier.align(Alignment.BottomEnd).padding(8.dp).size(28.dp).clip(CircleShape).background(BlackDeep.copy(alpha=0.6f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                            }
                        }
                        Box(Modifier.fillMaxWidth().background(BlackDeep).padding(8.dp)) {
                            Text(
                                text = clip.name,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
