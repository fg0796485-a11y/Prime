package com.primevoice.data.db
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface SoundboardDao {
    @Query("SELECT * FROM soundboards ORDER BY createdAt DESC") fun getAll(): Flow<List<Soundboard>>
    @Insert suspend fun insert(soundboard: Soundboard): Long
    @Update suspend fun update(soundboard: Soundboard)
    @Query("DELETE FROM soundboards WHERE id = :id") suspend fun deleteById(id: Long)
}
