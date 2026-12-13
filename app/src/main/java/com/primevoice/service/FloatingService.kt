package com.primevoice.service
import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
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
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("pv", "PRIME VOICE", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "pv").setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("PRIME VOICE").build()
        else @Suppress("DEPRECATION") Notification.Builder(this).setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("PRIME VOICE").build()
        startForeground(1, notification)
        attachOverlay()
    }
    private fun attachOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 100; y = 200 }
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingService)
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
