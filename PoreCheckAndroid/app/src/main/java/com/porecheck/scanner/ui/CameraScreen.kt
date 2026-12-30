package com.porecheck.scanner.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text

/**
 * Camera capture is wired through the CameraX service in the full app flow.
 * This placeholder composable remains intentionally simple; the main screen
 * currently exposes paste/manual entry. Restore the camera screen implementation
 * from the 1.0.2 source archive when integrating the capture flow.
 */
@Composable
fun CameraScreen(modifier: Modifier = Modifier) {
    Text("Camera capture is available in the full source baseline.", modifier = modifier)
}
