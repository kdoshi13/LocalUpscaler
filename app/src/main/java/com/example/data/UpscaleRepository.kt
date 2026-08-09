package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class UpscaleRepository(
    private val context: Context,
    private val historyDao: UpscaleHistoryDao
) {
    val historyList: Flow<List<UpscaleHistoryEntity>> = historyDao.getAllHistory()

    suspend fun saveProcessedBitmap(
        originalBitmap: Bitmap,
        upscaledBitmap: Bitmap,
        modelId: String,
        modelName: String,
        scaleFactor: Int,
        processingTimeMs: Long,
        denoiseLevel: Int,
        sharpenLevel: Int
    ): UpscaleHistoryEntity = withContext(Dispatchers.IO) {
        val imagesDir = File(context.filesDir, "upscaled_images").apply { if (!exists()) mkdirs() }
        val timestamp = System.currentTimeMillis()

        val origFile = File(imagesDir, "orig_${timestamp}.png")
        FileOutputStream(origFile).use { out ->
            originalBitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
        }

        val upscaledFile = File(imagesDir, "upscaled_${timestamp}.png")
        FileOutputStream(upscaledFile).use { out ->
            upscaledBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }

        val entity = UpscaleHistoryEntity(
            originalPath = origFile.absolutePath,
            upscaledPath = upscaledFile.absolutePath,
            modelId = modelId,
            modelName = modelName,
            scaleFactor = scaleFactor,
            originalWidth = originalBitmap.width,
            originalHeight = originalBitmap.height,
            upscaledWidth = upscaledBitmap.width,
            upscaledHeight = upscaledBitmap.height,
            processingTimeMs = processingTimeMs,
            denoiseLevel = denoiseLevel,
            sharpenLevel = sharpenLevel,
            timestamp = timestamp
        )

        val id = historyDao.insertHistory(entity)
        entity.copy(id = id)
    }

    suspend fun deleteHistoryItem(entity: UpscaleHistoryEntity) = withContext(Dispatchers.IO) {
        historyDao.deleteHistoryById(entity.id)
        runCatching {
            File(entity.originalPath).delete()
            File(entity.upscaledPath).delete()
        }
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        historyDao.clearAllHistory()
        val imagesDir = File(context.filesDir, "upscaled_images")
        if (imagesDir.exists()) {
            imagesDir.deleteRecursively()
        }
    }

    suspend fun loadBitmapFromPath(path: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
