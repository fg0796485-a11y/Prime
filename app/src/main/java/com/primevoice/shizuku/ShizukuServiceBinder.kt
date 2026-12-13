package com.primevoice.shizuku
import android.content.Context
/**
 * Scaffold only: this is NOT a real Shizuku UserService binding.
 * The returned object still runs in the app process.
 */
object ShizukuServiceBinder {
    fun getInjector(context: Context, targetUid: Int): MicInjectorUserService? =
        try { MicInjectorUserService(context).apply { startInjection(targetUid) } }
        catch (_: Exception) { null }
}
