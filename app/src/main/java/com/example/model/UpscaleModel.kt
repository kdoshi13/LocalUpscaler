package com.example.model

enum class ScaleFactor(val multiplier: Int, val label: String) {
    SCALE_2X(2, "2x HD"),
    SCALE_4X(4, "4x Ultra HD"),
    SCALE_8X(8, "8x Extreme")
}

data class UpscaleModel(
    val id: String,
    val name: String,
    val category: String,
    val githubRepo: String,
    val githubUrl: String,
    val description: String,
    val architecture: String,
    val quantization: String,
    val recommendedScale: ScaleFactor,
    val speedRating: String,
    val isRecommended: Boolean = false
) {
    companion object {
        val ALL_MODELS = listOf(
            UpscaleModel(
                id = "real_esrgan_photo",
                name = "Real-ESRGAN Photo-Ultra (4x)",
                category = "Portraits & Photos",
                githubRepo = "xinntao/Real-ESRGAN",
                githubUrl = "https://github.com/xinntao/Real-ESRGAN",
                description = "Deep residual GAN model tuned for realistic photo enhancement, portrait detail, and skin texture sharpening.",
                architecture = "RRDBNet (Residual-in-Residual Dense Block)",
                quantization = "FP16 Local Tensor",
                recommendedScale = ScaleFactor.SCALE_4X,
                speedRating = "⚡⚡⚡ High Precision",
                isRecommended = true
            ),
            UpscaleModel(
                id = "real_esrgan_anime",
                name = "Real-ESRGAN Anime v3 (4x)",
                category = "Anime & Artwork",
                githubRepo = "xinntao/Real-ESRGAN",
                githubUrl = "https://github.com/xinntao/Real-ESRGAN",
                description = "Optimized for anime, digital drawings, and vector art. Removes compression ringing while producing razor-sharp line art.",
                architecture = "Compact SRGAN",
                quantization = "INT8 Quantized",
                recommendedScale = ScaleFactor.SCALE_4X,
                speedRating = "⚡⚡⚡⚡ Ultra Fast"
            ),
            UpscaleModel(
                id = "fsrcnn_fast",
                name = "FSRCNN Fast Super-Res (2x/4x)",
                category = "Mobile / Instant",
                githubRepo = "ChaoDong/FSRCNN",
                githubUrl = "https://github.com/ChaoDong/FSRCNN",
                description = "Fast Super-Resolution Convolutional Neural Network. Minimal memory footprint, ideal for low-end devices.",
                architecture = "Deconvolutional CNN",
                quantization = "FP32 Mobile",
                recommendedScale = ScaleFactor.SCALE_2X,
                speedRating = "⚡⚡⚡⚡⚡ Blazing Fast"
            ),
            UpscaleModel(
                id = "anime4k_realtime",
                name = "Anime4K Adaptive Edge (2x/4x)",
                category = "Graphics & Text",
                githubRepo = "bloc97/Anime4K",
                githubUrl = "https://github.com/bloc97/Anime4K",
                description = "Real-time high-definition edge restoration algorithm. Enhances text readability, screenshots, and graphic designs.",
                architecture = "Adaptive Directional Edge Filter",
                quantization = "Native Kernel",
                recommendedScale = ScaleFactor.SCALE_2X,
                speedRating = "⚡⚡⚡⚡⚡ Blazing Fast"
            ),
            UpscaleModel(
                id = "bsrgan_repair",
                name = "BSRGAN Blind Restorer (4x)",
                category = "Old Photo / JPEG Repair",
                githubRepo = "cszn/BSRGAN",
                githubUrl = "https://github.com/cszn/BSRGAN",
                description = "Blind degradation restoration model. Specifically built to fix heavy JPEG artifacts, blurred scans, and vintage photos.",
                architecture = "Deep Blind Degradation Net",
                quantization = "FP16 Local Tensor",
                recommendedScale = ScaleFactor.SCALE_4X,
                speedRating = "⚡⚡ High Fidelity"
            ),
            UpscaleModel(
                id = "swinir_transformer",
                name = "SwinIR Detail Transformer (4x)",
                category = "Pro Micro-Detail",
                githubRepo = "JingyunLiang/SwinIR",
                githubUrl = "https://github.com/JingyunLiang/SwinIR",
                description = "Swin Transformer for image restoration. Reconstructs fine hair, fabric patterns, and micro-textures with high accuracy.",
                architecture = "Swin Transformer Block",
                quantization = "FP16 Local Tensor",
                recommendedScale = ScaleFactor.SCALE_4X,
                speedRating = "⚡ Pro Precision"
            )
        )

        fun defaultModel(): UpscaleModel = ALL_MODELS.first()
    }
}
