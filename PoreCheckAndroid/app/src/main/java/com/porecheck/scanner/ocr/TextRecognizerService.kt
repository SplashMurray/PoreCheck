package com.porecheck.scanner.ocr

import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.Closeable

class TextRecognizerService : Closeable {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun recognize(
        imageProxy: ImageProxy,
        onSuccess: (String) -> Unit,
        onError: (Throwable) -> Unit,
        onComplete: () -> Unit
    ) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            onError(IllegalStateException("The captured camera image was unavailable."))
            onComplete()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        recognizer.process(inputImage)
            .addOnSuccessListener { result -> onSuccess(result.text) }
            .addOnFailureListener(onError)
            .addOnCompleteListener {
                imageProxy.close()
                onComplete()
            }
    }

    override fun close() {
        recognizer.close()
    }
}
