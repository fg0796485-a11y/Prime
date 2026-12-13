package com.primevoice.data.db
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "sound_clips",
    foreignKeys = [ForeignKey(entity = Soundboard::class, parentColumns = ["id"], childColumns = ["soundboardId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("soundboardId")])
data class SoundClip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val soundboardId: Long,
    val name: String,
    val uri: String,
    val durationMs: Long = 0,
    val isFavorite: Boolean = false,
    val sortOrder: Int = 0
)
