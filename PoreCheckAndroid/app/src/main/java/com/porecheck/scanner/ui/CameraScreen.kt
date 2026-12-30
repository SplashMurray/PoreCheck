package com.porecheck.scanner.ui

import android.Manifest
import android.content.pm.PackageManager
import android.view.Surface as DisplaySurface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.camera.view.RotationProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.porecheck.scanner.ocr.ScanFrame

@Composable
fun CameraScreen(
    isProcessing: Boolean,
    onBack: () -> Unit,
    onImageCaptured: (ImageProxy, ScanFrame) -> Unit,
    onError: (String) -> Unit
) {
    // Return to the main screen instead of leaving the app; wait while a photo is being read.
    BackHandler { if (!isProcessing) onBack() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var captureRequested by remember { mutableStateOf(false) }
    var cameraReady by remember { mutableStateOf(false) }
    val view = LocalView.current
    var previewSize by remember { mutableStateOf(IntSize.Zero) }
    var frameBounds by remember { mutableStateOf(Rect.Zero) }

    // The camera controller turns photos to match how the phone is held, even when the screen
    // is locked to one orientation. Follow the same signal so the frame can be matched.
    var heldRotation by remember { mutableStateOf<Int?>(null) }
    DisposableEffect(context) {
        val provider = RotationProvider(context)
        val listener = RotationProvider.Listener { rotation -> heldRotation = rotation }
        provider.addListener(ContextCompat.getMainExecutor(context), listener)
        onDispose { provider.removeListener(listener) }
    }

    fun currentScanFrame(): ScanFrame {
        val screenRotation = view.display?.rotation ?: DisplaySurface.ROTATION_0
        return ScanFrame(
            previewWidth = previewSize.width.toFloat(),
            previewHeight = previewSize.height.toFloat(),
            left = frameBounds.left,
            top = frameBounds.top,
            right = frameBounds.right,
            bottom = frameBounds.bottom,
            // Surface rotation constants count quarter turns.
            captureTurnDegrees = ((heldRotation ?: screenRotation) - screenRotation) * 90
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (!granted) onError("Camera permission is required to scan an ingredient label.")
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            imageCaptureFlashMode = ImageCapture.FLASH_MODE_AUTO
        }
    }

    DisposableEffect(lifecycleOwner, permissionGranted) {
        if (permissionGranted) {
            try {
                cameraController.bindToLifecycle(lifecycleOwner)
                cameraReady = true
            } catch (error: Exception) {
                cameraReady = false
                onError(error.message ?: "The camera could not be opened.")
            }
        }

        onDispose {
            cameraReady = false
            cameraController.unbind()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { previewSize = it }
    ) {
        if (permissionGranted) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    PreviewView(viewContext).apply {
                        controller = cameraController
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    }
                },
                update = { previewView -> previewView.controller = cameraController }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.9f)
                    .height(260.dp)
                    .onGloballyPositioned { frameBounds = it.boundsInParent() }
                    .border(
                        width = 2.dp,
                        color = Color.White,
                        shape = RoundedCornerShape(20.dp)
                    )
            )
        } else {
            PermissionRequired(
                modifier = Modifier.align(Alignment.Center),
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(),
            color = Color.Black.copy(alpha = 0.58f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, enabled = !isProcessing) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scan ingredients",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Only text inside the frame is read",
                        color = Color.White.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color.Black.copy(alpha = 0.58f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isProcessing) {
                        "Reading the label on this device…"
                    } else {
                        "Use even lighting and hold the phone steady."
                    },
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isProcessing) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    FilledIconButton(
                        onClick = {
                            captureRequested = true
                            val scanFrame = currentScanFrame()
                            cameraController.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        captureRequested = false
                                        onImageCaptured(image, scanFrame)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        captureRequested = false
                                        onError(exception.message ?: "The photo could not be captured.")
                                    }
                                }
                            )
                        },
                        enabled = permissionGranted && cameraReady && !captureRequested &&
                            currentScanFrame().isUsable,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                    ) {
                        if (captureRequested) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(30.dp),
                                strokeWidth = 3.dp
                            )
                        } else {
                            Icon(
                                Icons.Default.Camera,
                                contentDescription = "Take photo",
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRequired(
    modifier: Modifier,
    onRequestPermission: () -> Unit
) {
    Surface(
        modifier = modifier.padding(24.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Camera permission required",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "PoreCheck only uses the camera to read the ingredient label. The image is processed in memory and is not saved by the app.",
                textAlign = TextAlign.Center
            )
            Button(onClick = onRequestPermission) {
                Text("Grant camera permission")
            }
        }
    }
}
