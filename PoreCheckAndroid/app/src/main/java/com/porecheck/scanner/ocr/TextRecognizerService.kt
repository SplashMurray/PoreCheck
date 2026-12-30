package com.porecheck.scanner.ocr

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.Closeable
import java.util.concurrent.Executors

class TextRecognizerService : Closeable {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val imageExecutor = Executors.newSingleThreadExecutor()

    /** Reads only the part of the photo inside [frame]. Callbacks run on the main thread. */
    fun recognize(
        imageProxy: ImageProxy,
        frame: ScanFrame,
        onSuccess: (String) -> Unit,
        onError: (Throwable) -> Unit,
        onComplete: () -> Unit
    ) {
        Tasks.call(imageExecutor) { imageProxy.use { cropToFrame(it, frame) } }
            .continueWithTask { cropped -> recognizer.process(InputImage.fromBitmap(cropped.result, 0)) }
            .addOnSuccessListener { result -> onSuccess(result.text) }
            .addOnFailureListener(onError)
            .addOnCompleteListener { onComplete() }
    }

    private fun cropToFrame(image: ImageProxy, frame: ScanFrame): Bitmap {
        val photo = try {
            image.toBitmap()
        } catch (error: OutOfMemoryError) {
            throw IllegalStateException("The photo was too large to read. Close other apps and try again.", error)
        }
        // The crop rectangle describes the visible preview only while both share an orientation.
        val crop = image.cropRect
        val area = if (frame.captureTurnDegrees == 0 && !crop.isEmpty) {
            PixelRect(
                crop.left.coerceIn(0, photo.width - 1),
                crop.top.coerceIn(0, photo.height - 1),
                crop.right.coerceIn(1, photo.width),
                crop.bottom.coerceIn(1, photo.height)
            )
        } else {
            PixelRect(0, 0, photo.width, photo.height)
        }
        val rotation = image.imageInfo.rotationDegrees
        val region = frame.toPhotoRect(area, rotation)
        val upright = Matrix().apply { postRotate(rotation.toFloat()) }
        return Bitmap.createBitmap(photo, region.left, region.top, region.width, region.height, upright, true)
    }

    override fun close() {
        recognizer.close()
        imageExecutor.shutdown()
    }
}
