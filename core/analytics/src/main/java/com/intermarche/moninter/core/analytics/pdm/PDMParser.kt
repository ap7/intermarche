package com.intermarche.moninter.core.analytics.pdm

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.intermarche.moninter.core.analytics.PDM_FILE_NAME
import com.intermarche.moninter.core.analytics.data.pdm.TagAnalyticsResponseJson
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.FileNotFoundException
import java.io.InputStream

class PDMParser(
    val gson: Gson,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    val context: Context,
) {
    private var purchaseTagList: List<TagAnalyticsResponseJson.EventTagJson> = emptyList()
    private var eComTagList: List<TagAnalyticsResponseJson.EventTagJson> = emptyList()
    private var screenTagJsonList: List<TagAnalyticsResponseJson.ScreenTAGJson> = emptyList()
    private var eventsTagJsonList: List<TagAnalyticsResponseJson.EventTagJson> = emptyList()
    private var isPdmParsed = false
    private suspend fun initPDMData() {
        withContext(backgroundDispatcher) {
            runSuspendCatching {
                val jsonFile = readFileFromAssets(context, PDM_FILE_NAME)
                if (jsonFile.isNullOrBlank()) throw IllegalStateException("PDM file empty")
                val tagAnalyticsResponseJson = parsePDM(jsonFile)
                screenTagJsonList = tagAnalyticsResponseJson.screens.orEmpty()
                eventsTagJsonList = tagAnalyticsResponseJson.events.orEmpty()
                eComTagList = tagAnalyticsResponseJson.eComTag.orEmpty()
                purchaseTagList = tagAnalyticsResponseJson.purchases.orEmpty()
            }.map {
                isPdmParsed = true
            }.onFailure {
                CrashlyticsExceptionReporter.reportNotFatalException(
                    PDMParseException(it),
                    "${this::class.java.simpleName}.initPDMData()",
                )
            }
        }
    }

    private suspend fun parsePDM(jsonFile: String): TagAnalyticsResponseJson {
        return withContext(backgroundDispatcher) {
            val gson = GsonBuilder().create()
            gson.fromJson(jsonFile, TagAnalyticsResponseJson::class.java)
        }
    }

    internal suspend fun getEComTagJson(
        appellant: String,
    ): TagAnalyticsResponseJson.EventTagJson? {
        return withContext(backgroundDispatcher) {
            if (!isPdmParsed) {
                initPDMData()
            }
            eComTagList.firstOrNull {
                it.technicalName == appellant
            }
        }
    }

    internal suspend fun getEventTagJson(
        name: String,
    ): TagAnalyticsResponseJson.EventTagJson? {
        return withContext(backgroundDispatcher) {
            if (!isPdmParsed) {
                initPDMData()
            }
            eventsTagJsonList.firstOrNull {
                it.technicalName == name
            }
        }
    }

    internal suspend fun getScreenTAGJson(name: String): TagAnalyticsResponseJson.ScreenTAGJson? {
        return withContext(backgroundDispatcher) {
            if (!isPdmParsed) {
                initPDMData()
            }
            screenTagJsonList.firstOrNull {
                it.technicalName.trim() == name.trim() || it.name.trim() == name.trim()
            }
        }
    }
}

data class PDMParseException(val t: Throwable) : Throwable(t)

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
