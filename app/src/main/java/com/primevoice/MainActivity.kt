package com.primevoice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.primevoice.data.db.SoundClip
import com.primevoice.data.db.Soundboard
import com.primevoice.data.repo.SoundboardRepository
import com.primevoice.ui.screens.BoardDetailScreen
import com.primevoice.ui.screens.BoardListScreen
import com.primevoice.ui.screens.DirectMicScreen
import com.primevoice.ui.theme.PrimeVoiceTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var repo: SoundboardRepository
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = SoundboardRepository(this)
        setContent {
            PrimeVoiceTheme {
                val nav = rememberNavController()
                var boards by remember { mutableStateOf<List<Soundboard>>(emptyList()) }
                var currentBoard by remember { mutableStateOf<Soundboard?>(null) }
                var clips by remember { mutableStateOf<List<SoundClip>>(emptyList()) }
                var playingClipId by remember { mutableStateOf<Long?>(null) }
                LaunchedEffect(Unit) { lifecycleScope.launch { repo.allBoards().collect { boards = it } } }
                LaunchedEffect(currentBoard?.id) {
                    currentBoard?.let { b ->
                        lifecycleScope.launch { repo.clipsFor(b.id).collect { clips = it } }
                    }
                }
                NavHost(nav, startDestination = "list") {
                    composable("list") {
                        BoardListScreen(boards, { currentBoard = it; nav.navigate("detail") },
                            { lifecycleScope.launch { repo.createBoard("New Board", "Folder", "#00E5FF") } },
                            { nav.navigate("mic") })
                    }
                    composable("detail") {
                        currentBoard?.let { board ->
                            BoardDetailScreen(board, clips,
                                { uri -> lifecycleScope.launch { repo.importClip(board.id, uri, "Clip") } },
                                { clip -> playingClipId = clip.id },
                                playingClipId,
                                { lifecycleScope.launch { repo.toggleFavorite(it) } },
                                { lifecycleScope.launch { repo.deleteClip(it) } },
                                { nav.popBackStack() })
                        }
                    }
                    composable("mic") { DirectMicScreen(onBack = { nav.popBackStack() }) }
                }
            }
        }
    }
}
