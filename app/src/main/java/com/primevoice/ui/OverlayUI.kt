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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.primevoice.R
import com.primevoice.audio.AudioPlayerManager
import com.primevoice.data.db.AppDatabase
import com.primevoice.data.db.SoundClip
import com.primevoice.service.FloatingService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
@Composable fun FloatingOverlayUI(windowManager: WindowManager, view: View, params: WindowManager.LayoutParams) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var minimized by remember { mutableStateOf(false) }
    var clips by remember { mutableStateOf<List<SoundClip>>(emptyList()) }
    val db = AppDatabase.get(context)
    LaunchedEffect(Unit) {
        scope.launch {
            val boards = db.soundboardDao().getAll().first()
            boards.firstOrNull()?.let { clips = db.soundClipDao().getForBoard(it.id).first() }
        }
    }
    if (minimized) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(Color.Black)
            .border(2.dp, Color(0xFF00E5FF), CircleShape).clickable { minimized = false }, contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.logo), "Logo", Modifier.fillMaxSize().clip(CircleShape))
        }
    } else {
        Card(Modifier.width(300.dp).border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A1A))) {
            Column(Modifier.padding(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.logo), "Icon", Modifier.size(24.dp).clip(CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text("PRIME VOICE", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF1A1A2E)), contentAlignment = Alignment.Center) { Text("A", color = Color.White) }
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF1A1A2E)).clickable { AudioPlayerManager.stop() }, contentAlignment = Alignment.Center) { Text("■", color = Color.White) }
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF1A1A2E).copy(alpha=.8f)).clickable { minimized = true }, contentAlignment = Alignment.Center) { Text("-", color = Color.White) }
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF1A1A2E)).clickable { context.stopService(android.content.Intent(context, FloatingService::class.java)) }, contentAlignment = Alignment.Center) { Text("X", color = Color.White) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.heightIn(max = 300.dp)) {
                    items(clips) { clip ->
                        Box(Modifier.height(70.dp).clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF4A90E2), Color(0xFF9B51E0))))
                            .clickable {
                                if (FloatingService.isInjectModeActive) FloatingService.sharedMixer?.playAudioFile(android.net.Uri.parse(clip.uri))
                                else AudioPlayerManager.play(context, clip.uri)
                            }) {
                            Text(clip.name.take(1).uppercase(), color = Color.White, fontSize = 20.sp, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
                            Text(clip.name, color = Color.White, fontSize = 9.sp, maxLines = 1, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp))
                        }
                    }
                }
            }
        }
    }
}
