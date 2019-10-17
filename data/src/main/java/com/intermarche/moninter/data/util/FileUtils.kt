package com.intermarche.moninter.data.util

import android.content.Context
import timber.log.Timber
import java.io.FileNotFoundException
import java.io.InputStream


fun readFileFromAssets(context: Context, fileName: String): String? {
    return try {
        val inputStream: InputStream = context.assets.open(fileName)
        val inputString = inputStream.bufferedReader().use { it.readText() }
        inputString
    } catch (exception: FileNotFoundException) {
        Timber.e(exception)
        null
    }
}


