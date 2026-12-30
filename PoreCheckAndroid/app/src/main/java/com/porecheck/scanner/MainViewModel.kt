package com.porecheck.scanner

import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import com.porecheck.scanner.domain.AnalysisResult
import com.porecheck.scanner.domain.IngredientAnalyzer
import com.porecheck.scanner.domain.IngredientTextParser
import com.porecheck.scanner.ocr.ScanFrame
import com.porecheck.scanner.ocr.TextRecognizerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainUiState(
    val inputText: String = "",
    val analysis: AnalysisResult? = null,
    val isScanning: Boolean = false,
    val errorMessage: String? = null
)

class MainViewModel : ViewModel() {
    private val analyzer = IngredientAnalyzer()
    private val textRecognizer = TextRecognizerService()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text, analysis = null, errorMessage = null) }
    }

    fun analyzeInput() {
        val input = _uiState.value.inputText.trim()
        if (input.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter or scan an ingredient list first.") }
            return
        }

        val result = analyzer.analyze(input)
        if (result.ingredients.isEmpty()) {
            _uiState.update {
                it.copy(
                    analysis = null,
                    errorMessage = "No individual ingredients could be separated. Add commas or line breaks and try again."
                )
            }
        } else {
            _uiState.update { it.copy(analysis = result, errorMessage = null) }
        }
    }

    fun processCapturedImage(imageProxy: ImageProxy, frame: ScanFrame, onFinished: () -> Unit) {
        _uiState.update { it.copy(isScanning = true, errorMessage = null) }

        textRecognizer.recognize(
            imageProxy = imageProxy,
            frame = frame,
            onSuccess = { rawText ->
                val cleaned = IngredientTextParser.cleanOcrText(rawText)
                if (cleaned.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isScanning = false,
                            errorMessage = "No readable text was found inside the frame. Try again with sharper focus and even lighting."
                        )
                    }
                } else {
                    val result = analyzer.analyze(cleaned)
                    _uiState.update {
                        it.copy(
                            inputText = cleaned,
                            analysis = result.takeIf { analysis -> analysis.ingredients.isNotEmpty() },
                            isScanning = false,
                            errorMessage = if (result.ingredients.isEmpty()) {
                                "Text was detected, but it could not be separated into ingredients. Review the captured text."
                            } else {
                                null
                            }
                        )
                    }
                }
            },
            onError = { error ->
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        errorMessage = error.message ?: "Text recognition failed."
                    )
                }
            },
            onComplete = onFinished
        )
    }

    fun clearAll() {
        _uiState.value = MainUiState()
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        textRecognizer.close()
        super.onCleared()
    }
}
