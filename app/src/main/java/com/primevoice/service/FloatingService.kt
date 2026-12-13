package com.primevoice.service

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.*
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner // YEH IMPORT MISSING THA
import com.primevoice.shizuku.AudioMixerThread
import com.primevoice.ui.FloatingOverlayUI

class FloatingService : Service(), SavedStateRegistryOwner {
    private lateinit var windowManager: WindowManager
    private var composeView: ComposeView? = null
    private lateinit var savedStateRegistryController: SavedStateRegistryController
    private val lifecycleRegistry = LifecycleRegistry(this)

    companion object {
        var sharedMixer: AudioMixerThread? = null
        var isInjectModeActive = false
        var activeBoardId: Long = -1
    }

    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val lifecycle: Lifecycle get() = lifecycleRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController = SavedStateRegistryController.create(this)
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(1, Notification.Builder(this, "pv").setContentTitle("PRIME VOICE").build())
        attachOverlay()
    }

    private fun attachOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, 
            WindowManager.LayoutParams.WRAP_CONTENT, 
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE, 
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, 
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 100; y = 200 }
        
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingService)
            // Yahan setViewTreeSavedStateRegistryOwner use hua hai
            setViewTreeSavedStateRegistryOwner(this@FloatingService) 
            setContent { FloatingOverlayUI(windowManager, view = this, params = params) }
        }
        composeView = view
        windowManager.addView(view, params)
    }

    override fun onDestroy() {
        composeView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        sharedMixer?.stop(); sharedMixer = null; isInjectModeActive = false
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
