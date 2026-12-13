package com.primevoice.data.db
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "soundboards")
data class Soundboard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "Folder",
    val colorHex: String = "#00E5FF",
    val createdAt: Long = System.currentTimeMillis()
)
