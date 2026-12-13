package com.primevoice.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.primevoice.R
import com.primevoice.data.db.Soundboard
import com.primevoice.ui.components.GlassCard
import com.primevoice.ui.components.NeonButton
import com.primevoice.ui.theme.*

@Composable
fun BoardListScreen(
    boards: List<Soundboard>,
    onBoardClick: (Soundboard) -> Unit,
    onCreate: () -> Unit,
    onSettings: () -> Unit,
    onStartOverlay: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(BlackDeep).padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Text("PRIME VOICE", color = NeonBlue, style = MaterialTheme.typography.headlineLarge)
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, "Settings", tint = NeonPurple)
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        NeonButton("Start Floating Overlay", onStartOverlay, Modifier.fillMaxWidth(), color = NeonPurple)
        Spacer(Modifier.height(8.dp))
        
        NeonButton("Create New Soundboard", onCreate, Modifier.fillMaxWidth())
        
        Spacer(Modifier.height(16.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(boards) { board ->
                GlassCard(Modifier.clickable { onBoardClick(board) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .background(Color(android.graphics.Color.parseColor(board.colorHex)), RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(16.dp))
                        Text(board.name, color = TextPrimary)
                    }
                }
            }
        }
    }
}
