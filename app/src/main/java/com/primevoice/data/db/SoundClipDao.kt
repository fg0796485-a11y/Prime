package com.primevoice.data.db
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface SoundClipDao {
    @Query("SELECT * FROM sound_clips WHERE soundboardId = :boardId ORDER BY sortOrder ASC") fun getForBoard(boardId: Long): Flow<List<SoundClip>>
    @Query("SELECT * FROM sound_clips WHERE isFavorite = 1 ORDER BY name ASC") fun getFavorites(): Flow<List<SoundClip>>
    @Query("SELECT * FROM sound_clips WHERE soundboardId = :boardId ORDER BY sortOrder ASC") suspend fun getClipsForBoardSync(boardId: Long): List<SoundClip>
    @Insert suspend fun insert(clip: SoundClip): Long
    @Update suspend fun update(clip: SoundClip)
    @Delete suspend fun delete(clip: SoundClip)
    @Query("DELETE FROM sound_clips WHERE id = :id") suspend fun deleteById(id: Long)
    @Query("UPDATE sound_clips SET soundboardId = :newBoardId WHERE id IN (:clipIds)") suspend fun moveClips(clipIds: List<Long>, newBoardId: Long)
}
