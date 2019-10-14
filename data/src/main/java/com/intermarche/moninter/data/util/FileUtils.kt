package com.intermarche.moninter.data.util

import android.content.Context
import android.util.Log
import timber.log.Timber
import java.io.FileNotFoundException
import java.io.InputStream


fun readFileFromAssets(context: Context, fileName: String) {
    try {
        val inputStream: InputStream = context.assets.open(fileName)
        val inputString = inputStream.bufferedReader().use { it.readText() }
        updatePDM(inputString)
    } catch (exception: FileNotFoundException) {
        Timber.e(exception)
    }
}


