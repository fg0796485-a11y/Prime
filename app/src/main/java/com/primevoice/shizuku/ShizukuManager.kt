package com.primevoice.shizuku
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
object ShizukuManager {
    fun isAvailable(): Boolean = try { Shizuku.pingBinder() } catch (_: Exception) { false }
    fun hasPermission(): Boolean = isAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    fun requestPermission() { if (isAvailable()) Shizuku.requestPermission(101) }
}
