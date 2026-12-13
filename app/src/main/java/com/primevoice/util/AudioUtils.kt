package com.primevoice.util
object AudioUtils {
    fun formatDuration(ms: Long): String {
        if (ms <= 0) return "0:00"
        val seconds = (ms / 1000).toInt()
        return "%d:%02d".format(seconds / 60, seconds % 60)
    }
}
