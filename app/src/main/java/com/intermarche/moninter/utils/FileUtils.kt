package com.intermarche.moninter.utils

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
