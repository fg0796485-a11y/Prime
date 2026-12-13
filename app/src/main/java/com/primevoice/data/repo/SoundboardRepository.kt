package com.primevoice.data.repo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.media.MediaMetadataRetriever
import com.primevoice.data.db.AppDatabase
import com.primevoice.data.db.SoundClip
import com.primevoice.data.db.Soundboard
import kotlinx.coroutines.flow.Flow
class SoundboardRepository(private val context: Context) {
    private val db = AppDatabase.get(context)
    private val boardDao = db.soundboardDao()
    private val clipDao = db.soundClipDao()
    fun allBoards(): Flow<List<Soundboard>> = boardDao.getAll()
    fun clipsFor(boardId: Long): Flow<List<SoundClip>> = clipDao.getForBoard(boardId)
    suspend fun createBoard(name: String, icon: String, color: String): Long =
        boardDao.insert(Soundboard(name = name, iconName = icon, colorHex = color))
    suspend fun deleteBoard(id: Long) = boardDao.deleteById(id)
    suspend fun importClip(boardId: Long, uri: Uri, name: String): Long {
        try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
        val duration = getAudioDuration(uri)
        val nextOrder = clipDao.getClipsForBoardSync(boardId).size
        return clipDao.insert(SoundClip(soundboardId = boardId, name = name, uri = uri.toString(), durationMs = duration, sortOrder = nextOrder))
    }
    suspend fun toggleFavorite(clip: SoundClip) = clipDao.update(clip.copy(isFavorite = !clip.isFavorite))
    suspend fun deleteClip(clip: SoundClip) = clipDao.delete(clip)
    private fun getAudioDuration(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try { retriever.setDataSource(context, uri); retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L }
        catch (_: Exception) { 0L } finally { retriever.release() }
    }
}
