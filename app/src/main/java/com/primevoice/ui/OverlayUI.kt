package com.primevoice.ui

import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.primevoice.R
import com.primevoice.audio.AudioPlayerManager
import com.primevoice.data.db.AppDatabase
import com.primevoice.data.db.SoundClip
import com.primevoice.service.FloatingService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun FloatingOverlayUI(windowManager: WindowManager, view: View, params: WindowManager.LayoutParams) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var minimized by remember { mutableStateOf(false) }
    var clips by remember { mutableStateOf<List<SoundClip>>(emptyList()) }
    var volume by remember { mutableStateOf(1f) }
    
    val db = AppDatabase.get(context)
    
    LaunchedEffect(Unit) {
        scope.launch {
            // Fetch all boards and get clips from the first one that has clips
            val boards = db.soundboardDao().getAll().first()
            for (board in boards) {
                val boardClips = db.soundClipDao().getForBoard(board.id).first()
                if (boardClips.isNotEmpty()) {
                    clips = boardClips
                    break // Stop after finding the first board with sounds
                }
            }
        }
    }

    if (minimized) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.Black)
                .border(2.dp, Color(0xFF00E5FF), CircleShape)
                .clickable { minimized = false },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
    } else {
        Card(
            modifier = Modifier
                .width(340.dp)
                .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF050510)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(16.dp).background(Color(0xFF00E5FF), CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text("PRIME VOICE", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row {
                        Box(Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color(0xFF00E5FF), CircleShape), contentAlignment = Alignment.Center) {
                            Text("A", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color(0xFF00E5FF), CircleShape).clickable { AudioPlayerManager.stop() }, contentAlignment = Alignment.Center) {
                            Box(Modifier.size(10.dp).background(Color.White, RoundedCornerShape(2.dp)))
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color(0xFF00E5FF), CircleShape).clickable { minimized = true }, contentAlignment = Alignment.Center) {
                            Text("-", color = Color.White, fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color(0xFF00E5FF), CircleShape).clickable { context.stopService(android.content.Intent(context, FloatingService::class.java)) }, contentAlignment = Alignment.Center) {
                            Text("X", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                    Slider(
                        value = volume,
                        onValueChange = { volume = it },
                        modifier = Modifier.weight(1f).height(24.dp),
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF69F0AE), inactiveTrackColor = Color(0xFF1A1A2E))
                    )
                }
                
                Spacer(Modifier.height(12.dp))
                
                if (clips.isEmpty()) {
                    Text("Koi sound nahi mila. Pehle app me sound import karo.", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 350.dp)
                    ) {
                        items(clips) { clip ->
                            Column(modifier = Modifier.clickable {
                                if (FloatingService.isInjectModeActive) {
                                    FloatingService.sharedMixer?.playAudioFile(android.net.Uri.parse(clip.uri))
                                } else {
                                    AudioPlayerManager.play(context, clip.uri)
                                }
                            }) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(80.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFF4A90E2), Color(0xFF9B51E0))))
                                ) {
                                    Text(
                                        clip.name.take(1).uppercase(), 
                                        color = Color.White, 
                                        fontSize = 24.sp, 
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                    Box(
                                        Modifier.align(Alignment.BottomEnd).padding(4.dp).size(24.dp).clip(CircleShape).background(Color(0xFF0A0A1A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    clip.name,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
