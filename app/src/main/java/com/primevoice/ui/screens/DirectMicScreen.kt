package com.primevoice.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.primevoice.shizuku.*
import com.primevoice.service.FloatingService
import com.primevoice.ui.theme.*
import rikka.shizuku.Shizuku

@Composable
fun DirectMicScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
    var injector by remember { mutableStateOf<MicInjectorUserService?>(null) }
    var mixer by remember { mutableStateOf<AudioMixerThread?>(null) }
    var status by remember { mutableStateOf(if (ShizukuManager.hasPermission()) "Shizuku: Ready" else "Shizuku: Not ready") }

    LaunchedEffect(Unit) {
        val pm = context.packageManager
        apps = pm.getInstalledPackages(0).mapNotNull { pkg ->
            try {
                val info = pm.getApplicationInfo(pkg.packageName, 0)
                pm.getApplicationLabel(info).toString() to info.uid
            } catch (_: Exception) { null }
        }.sortedBy { it.first }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Direct Mic Injection", color = NeonBlue, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(status, color = if (status.contains("Ready") || status.contains("Injecting")) NeonBlue else NeonPink)
        
        if (!ShizukuManager.hasPermission()) {
            Button(onClick = { ShizukuManager.requestPermission() }) {
                Text("Grant Shizuku Permission")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(apps) { (name, uid) ->
                Card(
                    Modifier.fillMaxWidth().clickable {
                        try {
                            // Yahan context ki jagah Shizuku ka context use ho raha hai jo error de raha tha
                            val svc = ShizukuServiceBinder.getInjector(context, uid) 
                            if (svc != null) {
                                val mix = AudioMixerThread(context, svc)
                                mix.start()
                                FloatingService.sharedMixer = mix
                                FloatingService.isInjectModeActive = true
                                injector = svc
                                mixer = mix
                                status = "Injecting: $name"
                            } else {
                                status = "Failed to start injector"
                            }
                        } catch (e: Exception) {
                            status = "Error: ${e.message}"
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = BlackCard)
                ) {
                    Text(name, color = TextPrimary, modifier = Modifier.padding(16.dp))
                }
            }
        }

        if (injector != null) {
            Button(
                onClick = {
                    mixer?.stop()
                    injector?.stopInjection()
                    FloatingService.sharedMixer = null
                    FloatingService.isInjectModeActive = false
                    injector = null
                    mixer = null
                    status = "Stopped"
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Stop Injection")
            }
        }
    }
}
