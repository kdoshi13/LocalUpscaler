package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.UpscaleHistoryEntity
import com.example.data.UpscaleRepository
import com.example.model.ScaleFactor
import com.example.model.UpscaleModel
import com.example.processing.LocalUpscalerEngine
import com.example.processing.ProcessingParams
import com.example.processing.ProcessingProgress
import com.example.processing.UpscaleResult
import com.example.ui.sample.SampleImageProvider
import com.example.ui.sample.SamplePhotoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStream

sealed interface UiProcessingState {
    object Idle : UiProcessingState
    data class Processing(val progress: ProcessingProgress) : UiProcessingState
    data class Success(val result: UpscaleResult) : UiProcessingState
    data class Error(val message: String) : UiProcessingState
}

class UpscaleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UpscaleRepository
    private val upscalerEngine: LocalUpscalerEngine

    init {
        val db = AppDatabase.getDatabase(application)
        repository = UpscaleRepository(application, db.upscaleHistoryDao())
        upscalerEngine = LocalUpscalerEngine(application)
    }

    val historyList: StateFlow<List<UpscaleHistoryEntity>> = repository.historyList
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val samplePhotos: List<SamplePhotoItem> by lazy { SampleImageProvider.getSamplePhotos() }

    private val _selectedModel = MutableStateFlow(UpscaleModel.defaultModel())
    val selectedModel: StateFlow<UpscaleModel> = _selectedModel.asStateFlow()

    private val _selectedScale = MutableStateFlow(ScaleFactor.SCALE_4X)
    val selectedScale: StateFlow<ScaleFactor> = _selectedScale.asStateFlow()

    private val _scaleMultiplier = MutableStateFlow(4.0f)
    val scaleMultiplier: StateFlow<Float> = _scaleMultiplier.asStateFlow()

    private val _denoiseLevel = MutableStateFlow(0.3f)
    val denoiseLevel: StateFlow<Float> = _denoiseLevel.asStateFlow()

    private val _sharpenLevel = MutableStateFlow(0.5f)
    val sharpenLevel: StateFlow<Float> = _sharpenLevel.asStateFlow()

    private val _faceEnhance = MutableStateFlow(true)
    val faceEnhance: StateFlow<Boolean> = _faceEnhance.asStateFlow()

    private val _colorRecovery = MutableStateFlow(false)
    val colorRecovery: StateFlow<Boolean> = _colorRecovery.asStateFlow()

    private val _currentInputBitmap = MutableStateFlow<Bitmap?>(null)
    val currentInputBitmap: StateFlow<Bitmap?> = _currentInputBitmap.asStateFlow()

    private val _currentUpscaledBitmap = MutableStateFlow<Bitmap?>(null)
    val currentUpscaledBitmap: StateFlow<Bitmap?> = _currentUpscaledBitmap.asStateFlow()

    private val _processingState = MutableStateFlow<UiProcessingState>(UiProcessingState.Idle)
    val processingState: StateFlow<UiProcessingState> = _processingState.asStateFlow()

    private val _compareSliderPosition = MutableStateFlow(0.5f)
    val compareSliderPosition: StateFlow<Float> = _compareSliderPosition.asStateFlow()

    private val _showModelInfoDialog = MutableStateFlow(false)
    val showModelInfoDialog: StateFlow<Boolean> = _showModelInfoDialog.asStateFlow()

    private val _showHistorySheet = MutableStateFlow(false)
    val showHistorySheet: StateFlow<Boolean> = _showHistorySheet.asStateFlow()

    init {
        // Load default portrait sample on launch
        if (samplePhotos.isNotEmpty()) {
            selectSamplePhoto(samplePhotos.first())
        }
    }

    fun selectModel(model: UpscaleModel) {
        _selectedModel.value = model
        _selectedScale.value = model.recommendedScale
        _scaleMultiplier.value = model.recommendedScale.multiplier.toFloat()
    }

    fun setScaleFactor(scale: ScaleFactor) {
        _selectedScale.value = scale
        _scaleMultiplier.value = scale.multiplier.toFloat()
    }

    fun setScaleMultiplier(multiplier: Float) {
        val rounded = (multiplier * 10).toInt() / 10.0f
        _scaleMultiplier.value = rounded
        val nearestScale = when {
            rounded < 3.0f -> ScaleFactor.SCALE_2X
            rounded < 6.0f -> ScaleFactor.SCALE_4X
            else -> ScaleFactor.SCALE_8X
        }
        _selectedScale.value = nearestScale
    }

    fun setDenoiseLevel(level: Float) {
        _denoiseLevel.value = level
    }

    fun setSharpenLevel(level: Float) {
        _sharpenLevel.value = level
    }

    fun toggleFaceEnhance(enabled: Boolean) {
        _faceEnhance.value = enabled
    }

    fun toggleColorRecovery(enabled: Boolean) {
        _colorRecovery.value = enabled
    }

    fun setCompareSliderPosition(position: Float) {
        _compareSliderPosition.value = position.coerceIn(0f, 1f)
    }

    fun toggleModelInfoDialog(show: Boolean) {
        _showModelInfoDialog.value = show
    }

    fun toggleHistorySheet(show: Boolean) {
        _showHistorySheet.value = show
    }

    fun selectSamplePhoto(sample: SamplePhotoItem) {
        _currentInputBitmap.value = sample.bitmap
        _currentUpscaledBitmap.value = null
        _processingState.value = UiProcessingState.Idle
        _compareSliderPosition.value = 0.5f

        // Auto match model if found
        UpscaleModel.ALL_MODELS.find { it.id == sample.recommendedModelId }?.let { model ->
            _selectedModel.value = model
        }
    }

    fun loadBitmapFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    _currentInputBitmap.value = bitmap
                    _currentUpscaledBitmap.value = null
                    _processingState.value = UiProcessingState.Idle
                    _compareSliderPosition.value = 0.5f
                }
            } catch (e: Exception) {
                _processingState.value = UiProcessingState.Error("Failed to load image: ${e.localizedMessage}")
            }
        }
    }

    fun startUpscaleProcess() {
        val input = _currentInputBitmap.value ?: return
        viewModelScope.launch {
            val params = ProcessingParams(
                model = _selectedModel.value,
                scaleMultiplier = _scaleMultiplier.value,
                denoiseLevel = _denoiseLevel.value,
                sharpenLevel = _sharpenLevel.value,
                faceEnhance = _faceEnhance.value,
                colorRecovery = _colorRecovery.value
            )

            _processingState.value = UiProcessingState.Processing(
                ProcessingProgress(1, 4, "Preparing local model memory...", 0.05f)
            )

            try {
                val result = upscalerEngine.processImage(input, params) { progress ->
                    _processingState.value = UiProcessingState.Processing(progress)
                }

                _currentUpscaledBitmap.value = result.enhancedBitmap
                _processingState.value = UiProcessingState.Success(result)
                _compareSliderPosition.value = 0.5f

                // Save to Room DB history
                repository.saveProcessedBitmap(
                    originalBitmap = input,
                    upscaledBitmap = result.enhancedBitmap,
                    modelId = params.model.id,
                    modelName = params.model.name,
                    scaleFactor = params.scaleMultiplier.toInt(),
                    processingTimeMs = result.durationMs,
                    denoiseLevel = (params.denoiseLevel * 100).toInt(),
                    sharpenLevel = (params.sharpenLevel * 100).toInt()
                )
            } catch (e: Exception) {
                _processingState.value = UiProcessingState.Error("Upscaling failed: ${e.localizedMessage}")
            }
        }
    }

    fun loadHistoryEntry(entity: UpscaleHistoryEntity) {
        viewModelScope.launch {
            val orig = repository.loadBitmapFromPath(entity.originalPath)
            val upscaled = repository.loadBitmapFromPath(entity.upscaledPath)

            if (orig != null && upscaled != null) {
                _currentInputBitmap.value = orig
                _currentUpscaledBitmap.value = upscaled
                _compareSliderPosition.value = 0.5f
                _showHistorySheet.value = false

                UpscaleModel.ALL_MODELS.find { it.id == entity.modelId }?.let {
                    _selectedModel.value = it
                }
            }
        }
    }

    fun deleteHistoryEntry(entity: UpscaleHistoryEntity) {
        viewModelScope.launch {
            repository.deleteHistoryItem(entity)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
