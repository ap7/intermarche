package com.intermarche.moninter.data.util

import android.content.Context
import android.util.Log
import java.io.InputStream


fun readFileFromAssets(context: Context, fileName: String) {
    val inputStream: InputStream = context.assets.open(fileName)
    val inputString = inputStream.bufferedReader().use { it.readText() }
    Log.d("TAG", inputString)

    parsePDM(inputString);


}
