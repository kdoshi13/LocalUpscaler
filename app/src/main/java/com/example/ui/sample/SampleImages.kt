package com.example.ui.sample

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface

data class SamplePhotoItem(
    val id: String,
    val title: String,
    val category: String,
    val recommendedModelId: String,
    val description: String,
    val bitmap: Bitmap
)

object SampleImageProvider {

    fun getSamplePhotos(): List<SamplePhotoItem> {
        return listOf(
            createPortraitSample(),
            createAnimeSample(),
            createLandscapeSample(),
            createDocumentSample()
        )
    }

    private fun createPortraitSample(): SamplePhotoItem {
        val width = 480
        val height = 640
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Studio Dark Backdrop Gradient
        val bgPaint = Paint().apply {
            shader = RadialGradient(
                width / 2f, height / 2f, width * 0.8f,
                intColor(0xFF2E1065), intColor(0xFF0F172A),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Face Silhouette Base
        val skinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFFF1C40F)
            shader = LinearGradient(
                width * 0.3f, height * 0.2f, width * 0.7f, height * 0.8f,
                intColor(0xFFFDE047), intColor(0xFFEAB308),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(width * 0.28f, height * 0.25f, width * 0.72f, height * 0.65f, skinPaint)

        // Hair Arc
        val hairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF1E1B4B)
        }
        canvas.drawArc(width * 0.22f, height * 0.18f, width * 0.78f, height * 0.5f, 180f, 180f, true, hairPaint)

        // Eyes
        val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = intColor(0xFF0F172A) }
        canvas.drawCircle(width * 0.40f, height * 0.42f, 18f, eyePaint)
        canvas.drawCircle(width * 0.60f, height * 0.42f, 18f, eyePaint)

        // Sparkle in eyes
        val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(width * 0.42f, height * 0.40f, 6f, sparkPaint)
        canvas.drawCircle(width * 0.62f, height * 0.40f, 6f, sparkPaint)

        // Smile
        val lipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFFE11D48)
            style = Paint.Style.STROKE
            strokeWidth = 8f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(width * 0.42f, height * 0.50f, width * 0.58f, height * 0.58f, 0f, 180f, false, lipPaint)

        // Text Badge
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF94A3B8)
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("SAMPLE 01 • PORTRAIT PHOTO", 30f, height - 30f, textPaint)

        return SamplePhotoItem(
            id = "sample_portrait",
            title = "Studio Portrait",
            category = "Photos & People",
            recommendedModelId = "real_esrgan_photo",
            description = "Test skin texture and face enhancement algorithm",
            bitmap = bitmap
        )
    }

    private fun createAnimeSample(): SamplePhotoItem {
        val width = 480
        val height = 640
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Cyberpunk Neon Background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intColor(0xFF06B6D4), intColor(0xFFD946EF),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Sharp Geometric Shapes (Anime Vector Style)
        val polyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF0F172A)
            style = Paint.Style.FILL
        }
        val path = Path().apply {
            moveTo(width * 0.1f, height * 0.8f)
            lineTo(width * 0.5f, height * 0.2f)
            lineTo(width * 0.9f, height * 0.8f)
            lineTo(width * 0.7f, height * 0.95f)
            lineTo(width * 0.3f, height * 0.95f)
            close()
        }
        canvas.drawPath(path, polyPaint)

        val neonLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFFFACC15)
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        canvas.drawPath(path, neonLinePaint)

        // Center Cyber Sparkle
        val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(width * 0.5f, height * 0.5f, 32f, sparkPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFFFFFFFF)
            textSize = 22f
            typeface = Typeface.MONOSPACE
        }
        canvas.drawText("SAMPLE 02 • NEON ANIME ART", 30f, height - 30f, textPaint)

        return SamplePhotoItem(
            id = "sample_anime",
            title = "Cyberpunk Anime",
            category = "Anime & Vector",
            recommendedModelId = "real_esrgan_anime",
            description = "Test sharp line art and color gradient restoration",
            bitmap = bitmap
        )
    }

    private fun createLandscapeSample(): SamplePhotoItem {
        val width = 640
        val height = 480
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Sky Golden Hour
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height * 0.6f,
                intColor(0xFFF97316), intColor(0xFFFDE047),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height * 0.6f, skyPaint)

        // Mountain Peaks
        val mountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF334155)
        }
        val path = Path().apply {
            moveTo(0f, height * 0.6f)
            lineTo(width * 0.25f, height * 0.25f)
            lineTo(width * 0.45f, height * 0.45f)
            lineTo(width * 0.70f, height * 0.18f)
            lineTo(width.toFloat(), height * 0.6f)
            close()
        }
        canvas.drawPath(path, mountPaint)

        // Snow Cap
        val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val snowPath = Path().apply {
            moveTo(width * 0.62f, height * 0.26f)
            lineTo(width * 0.70f, height * 0.18f)
            lineTo(width * 0.78f, height * 0.28f)
            close()
        }
        canvas.drawPath(snowPath, snowPaint)

        // Water Lake Reflection
        val lakePaint = Paint().apply {
            shader = LinearGradient(
                0f, height * 0.6f, 0f, height.toFloat(),
                intColor(0xFF1E293B), intColor(0xFF0F172A),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, height * 0.6f, width.toFloat(), height.toFloat(), lakePaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFFE2E8F0)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("SAMPLE 03 • MOUNTAIN LANDSCAPE", 30f, height - 25f, textPaint)

        return SamplePhotoItem(
            id = "sample_landscape",
            title = "Mountain Lake",
            category = "Nature & Landscape",
            recommendedModelId = "bsrgan_repair",
            description = "Test foliage, water reflection, and ridge detail sharpening",
            bitmap = bitmap
        )
    }

    private fun createDocumentSample(): SamplePhotoItem {
        val width = 480
        val height = 640
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Paper Texture Background
        canvas.drawColor(intColor(0xFFF8FAFC))

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF0F172A)
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF334155)
            textSize = 18f
        }

        canvas.drawText("Super-Resolution Report", 40f, 70f, textPaint)

        val lines = listOf(
            "Model: Real-ESRGAN v0.3",
            "Precision: 100% On-Device Local",
            "Architecture: RRDBNet Neural Blocks",
            "Security: Zero Cloud Uploads",
            "Enhancement: 4x Scale Factor",
            "Status: Ready for Ultra HD Output"
        )

        var yPos = 130f
        for (line in lines) {
            canvas.drawText("• $line", 40f, yPos, bodyPaint)
            yPos += 45f
        }

        // Draw a simulated barcode/diagram box
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF38BDF8)
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRect(40f, yPos + 20f, width - 40f, yPos + 160f, boxPaint)

        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = intColor(0xFF16A34A)
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("PRIVACY VERIFIED", 70f, yPos + 105f, stampPaint)

        return SamplePhotoItem(
            id = "sample_document",
            title = "Text Document",
            category = "Text & Scans",
            recommendedModelId = "anime4k_realtime",
            description = "Test text legibility and document edge restoration",
            bitmap = bitmap
        )
    }

    private fun intColor(hex: Long): Int = hex.toInt()
}
