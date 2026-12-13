package com.primevoice

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.primevoice.audio.AudioPlayerManager
import com.primevoice.data.db.SoundClip
import com.primevoice.data.db.Soundboard
import com.primevoice.data.repo.SoundboardRepository
import com.primevoice.service.FloatingService
import com.primevoice.ui.screens.BoardDetailScreen
import com.primevoice.ui.screens.BoardListScreen
import com.primevoice.ui.screens.DirectMicScreen
import com.primevoice.ui.theme.PrimeVoiceTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var repo: SoundboardRepository

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = SoundboardRepository(this)

        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        requestPermissions.launch(permissions.toTypedArray())

        setContent {
            PrimeVoiceTheme {
                val nav = rememberNavController()
                var boards by remember { mutableStateOf<List<Soundboard>>(emptyList()) }
                var currentBoard by remember { mutableStateOf<Soundboard?>(null) }
                var clips by remember { mutableStateOf<List<SoundClip>>(emptyList()) }
                var playingClipId by remember { mutableStateOf<Long?>(null) }

                LaunchedEffect(Unit) {
                    lifecycleScope.launch { repo.allBoards().collect { boards = it } }
                }

                LaunchedEffect(currentBoard) {
                    currentBoard?.let { b ->
                        lifecycleScope.launch { repo.clipsFor(b.id).collect { clips = it } }
                    }
                }

                NavHost(nav, startDestination = "list") {
                    composable("list") {
                        BoardListScreen(
                            boards = boards,
                            onBoardClick = { 
                                currentBoard = it
                                nav.navigate("detail") 
                            },
                            onCreate = { lifecycleScope.launch { repo.createBoard("New Board", "Folder", "#00E5FF") } },
                            onSettings = { nav.navigate("mic") },
                            onStartOverlay = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                                    overlayPermissionLauncher.launch(intent)
                                } else {
                                    startService(Intent(this@MainActivity, FloatingService::class.java))
                                }
                            }
                        )
                    }
                    composable("detail") {
                        currentBoard?.let { board ->
                            BoardDetailScreen(
                                board = board, 
                                clips = clips, 
                                onImport = { uri -> lifecycleScope.launch { repo.importClip(board.id, uri, "Clip") } }, 
                                onPlay = { clip -> 
                                    // Yahan AudioPlayerManager add kiya gaya hai
                                    if (playingClipId == clip.id) {
                                        AudioPlayerManager.stop()
                                        playingClipId = null
                                    } else {
                                        AudioPlayerManager.play(this@MainActivity, clip.uri)
                                        playingClipId = clip.id
                                    }
                                }, 
                                playingClipId = playingClipId, 
                                onFavorite = { lifecycleScope.launch { repo.toggleFavorite(it) } }, 
                                onDelete = { lifecycleScope.launch { repo.deleteClip(it) } }, 
                                onBack = { nav.popBackStack() }
                            )
                        }
                    }
                    composable("mic") { DirectMicScreen(onBack = { nav.popBackStack() }) }
                }
            }
        }
    }
}
