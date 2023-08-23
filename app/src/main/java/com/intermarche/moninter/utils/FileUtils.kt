package com.intermarche.moninter.utils

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import java.io.File

fun safeCreateFile(rootFile: File, fileName: String, deleteIfExist: Boolean = true): File {
    val outputFile = File(rootFile, fileName)
    if (outputFile.exists()) {
        if (deleteIfExist) {
            outputFile.delete()
            outputFile.createNewFile()
        }
    } else {
        outputFile.parentFile?.mkdirs()
        outputFile.createNewFile()
    }
    return outputFile
}

const val MIME_ACCEPTED_JPG = "image/jpg"
const val MIME_ACCEPTED_JPEG = "image/jpeg"
const val MIME_ACCEPTED_GIF = "image/gif"
const val MIME_ACCEPTED_PNG = "image/png"
const val MIME_ACCEPTED_PDF = "application/pdf"
const val TYPE_ACCEPTED_ALL = "*/*"

/**
 * No permission needed here
 * Open a system file picker that allows the user to choose a single file and returns an URI
 * allowing the current app to handle it
 * Type and Mime are optional
 */
fun chooseAndOpenDocument(
    launcher: ActivityResultLauncher<Intent>,
    typeAccepted: String? = null,
    mimeAccepted: Array<String>? = null,
) {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        typeAccepted?.let {
            type = it
        }
        mimeAccepted?.let {
            putExtra(Intent.EXTRA_MIME_TYPES, it)
        }
    }
    launcher.launch(intent)
}
