package com.greencare.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PendingCameraCapture(
    val contentUri: Uri,
    val file: File
)

object CameraImageManager {

    fun photosDirectory(context: Context): File =
        File(context.filesDir, "photos").apply { mkdirs() }

    fun createCaptureDestination(context: Context, prefix: String = "plant"): PendingCameraCapture {
        val dir = photosDirectory(context)
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "${prefix}_${ts}.jpg")
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        return PendingCameraCapture(contentUri = uri, file = file)
    }

    fun copyUriToInternalStorage(context: Context, sourceUri: Uri, prefix: String = "gallery"): File? {
        return runCatching {
            val dir = photosDirectory(context)
            val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val dest = File(dir, "${prefix}_${ts}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            if (dest.exists() && dest.length() > 0) dest else null
        }.getOrNull()
    }

    fun uriStringToFile(uriString: String?): File? {
        if (uriString.isNullOrBlank()) return null
        return runCatching {
            val parsed = Uri.parse(uriString)
            if (parsed.scheme == "file" && !parsed.path.isNullOrBlank()) {
                File(parsed.path!!)
            } else {
                val direct = File(uriString)
                if (direct.exists()) direct else null
            }
        }.getOrNull()
    }
}
