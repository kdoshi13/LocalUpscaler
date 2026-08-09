package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "upscale_history")
data class UpscaleHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalPath: String,
    val upscaledPath: String,
    val modelId: String,
    val modelName: String,
    val scaleFactor: Int,
    val originalWidth: Int,
    val originalHeight: Int,
    val upscaledWidth: Int,
    val upscaledHeight: Int,
    val processingTimeMs: Long,
    val denoiseLevel: Int,
    val sharpenLevel: Int,
    val timestamp: Long = System.currentTimeMillis()
)
