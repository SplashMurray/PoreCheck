package com.porecheck.scanner.ocr

import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.Closeable

class TextRecognizerService : Closeable {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * Reads the whole, unmodified photo, then keeps the lines inside [frame]. Do not crop the photo
     * first: cutting through letters at the edges makes the recognizer invent characters.
     */
    fun recognize(
        imageProxy: ImageProxy,
        frame: ScanFrame,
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

        val rotation = imageProxy.imageInfo.rotationDegrees
        val region = frameInUprightPhoto(imageProxy, frame, rotation)
        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

        recognizer.process(inputImage)
            .addOnSuccessListener { result -> onSuccess(textInside(result, region)) }
            .addOnFailureListener(onError)
            .addOnCompleteListener {
                imageProxy.close()
                onComplete()
            }
    }

    private fun frameInUprightPhoto(image: ImageProxy, frame: ScanFrame, rotation: Int): PixelRect? {
        if (!frame.isUsable) return null
        // The crop rectangle describes the visible preview only while both share an orientation.
        val crop = image.cropRect
        val area = if (frame.captureTurnDegrees == 0 && !crop.isEmpty) {
            PixelRect(crop.left, crop.top, crop.right, crop.bottom)
        } else {
            PixelRect(0, 0, image.width, image.height)
        }
        return frame.toPhotoRect(area, rotation).turned(image.width, image.height, rotation)
    }

    /** Falls back to all of the text, which the user can edit, rather than discarding a good read. */
    private fun textInside(result: Text, region: PixelRect?): String {
        if (region == null) return result.text
        val inside = result.textBlocks.flatMap { it.lines }.filter { line ->
            line.boundingBox?.let { region.contains(it.centerX(), it.centerY()) } ?: false
        }
        return if (inside.isEmpty()) result.text else inside.joinToString("\n") { it.text }
    }

    override fun close() {
        recognizer.close()
    }
}
