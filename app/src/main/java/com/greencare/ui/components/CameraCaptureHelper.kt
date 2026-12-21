package com.greencare.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.greencare.util.CameraImageManager
import com.greencare.util.PendingCameraCapture

class PlantMediaController(
    private val onTakePhotoClick: () -> Unit,
    private val onPickGalleryClick: () -> Unit
) {
    fun captureWithCamera() = onTakePhotoClick()
    fun pickFromGallery() = onPickGalleryClick()
}

/**
 * Gère la permission critique CAMERA à l'exécution (Contrainte #4),
 * la capture via FileProvider et la sélection depuis la galerie.
 */
@Composable
fun rememberPlantMediaController(
    filePrefix: String = "greencare",
    onPhotoReady: (uriString: String, filePath: String) -> Unit,
    onCameraPermissionDenied: () -> Unit
): PlantMediaController {
    val context = LocalContext.current
    var pendingCapture by remember { mutableStateOf<PendingCameraCapture?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capture = pendingCapture
        if (success && capture != null && capture.file.exists() && capture.file.length() > 0L) {
            onPhotoReady(capture.file.toURI().toString(), capture.file.absolutePath)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val dest = CameraImageManager.createCaptureDestination(context, filePrefix)
            pendingCapture = dest
            takePictureLauncher.launch(dest.contentUri)
        } else {
            onCameraPermissionDenied()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { selectedUri: Uri? ->
        if (selectedUri != null) {
            val copied = CameraImageManager.copyUriToInternalStorage(context, selectedUri, filePrefix)
            if (copied != null) {
                onPhotoReady(copied.toURI().toString(), copied.absolutePath)
            }
        }
    }

    return remember(filePrefix) {
        PlantMediaController(
            onTakePhotoClick = {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    val dest = CameraImageManager.createCaptureDestination(context, filePrefix)
                    pendingCapture = dest
                    takePictureLauncher.launch(dest.contentUri)
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onPickGalleryClick = {
                galleryLauncher.launch("image/*")
            }
        )
    }
}
