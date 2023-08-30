package com.intermarche.moninter.ui.pdmGenerator

import android.content.Context
import android.os.Bundle
import android.os.Environment
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.core.analytics.pdm.GATagTemplate
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.safeCreateFile
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.io.BufferedWriter
import java.io.File

class PDMGeneratorViewModel(private val tagManager: TagManager) : ViewModel(), LifecycleObserver {

    val disposable = CompositeDisposable()

    val isLoading = ObservableBoolean(false)

    val successFileCreation = MutableLiveData<File>()
    val failedFileCreation = MutableLiveData<Throwable>()

    companion object {
        private const val PDM_DIRECTORY_NAME = "PDM"
        private const val SEPARATOR = ","
    }

    fun generatePdm(context: Context, type: GATagTemplate) {
        disposable.add(
            Single.create<File> {
                val screenPdmFile = createPDMFolder(context, type.fileName)
                try {
                    screenPdmFile.bufferedWriter().use { writer ->
                        writer.writeLn(type.templateList.joinToString(SEPARATOR))
                        getTagLines(type).map { eventLine ->
                            writer.writeLn(eventLine)
                        }
                    }
                    it.onSuccess(screenPdmFile)
                } catch (e: Exception) {
                    it.onError(e)
                }
            }.subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribe({
                    successFileCreation.postValue(it)
                }, {
                    Timber.e(it)
                    failedFileCreation.postValue(it)
                }),
        )
    }

    private fun getTagLines(type: GATagTemplate): List<String> {
        val eventsFormattedList = mutableListOf<String>()
        tagManager.getDebuggerEvents(type).map { event ->
            val eventAttributeslist = mutableListOf<String>()
            type.templateList.map { id ->
                when (id) {
                    "event_time" -> {
                        eventAttributeslist.add(event.first)
                    }
                    "business_name" -> {
                        eventAttributeslist.add(event.second.first)
                    }
                    else -> {
                        eventAttributeslist.add(
                            event.second.second.get(id.lowercase(countryLocale))?.toString()
                                ?: event.second.second.get(id.lowercase(countryLocale))
                                    ?.toString()
                                ?: getInsideBundleValue(id, event.second.second)
                                ?: "No Value",
                        )
                    }
                }
            }
            val eventFormattedString = eventAttributeslist.joinToString(separator = SEPARATOR)
            eventsFormattedList.add(eventFormattedString)
        }
        return eventsFormattedList
    }

    private fun createPDMFolder(context: Context, fileName: String): File {
        val rootFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), PDM_DIRECTORY_NAME)
        return safeCreateFile(rootFile, fileName)
    }

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }

    private fun getInsideBundleValue(id: String, bundle: Bundle): String? {
        val resultStringList = mutableListOf<String>()
        (bundle.get("promotions") as? ArrayList<Bundle>)?.forEach {
            it.get(id)?.let {
                resultStringList.add(it.toString())
            } ?: it.get(id.lowercase(countryLocale))?.let {
                resultStringList.add(it.toString())
            }
        }

        (bundle.get("items") as? Bundle)?.let {
            it.get(id)?.let {
                resultStringList.add(it.toString())
            } ?: it.get(id.lowercase(countryLocale))?.let {
                resultStringList.add(it.toString())
            }
        }

        (bundle.get("items") as? ArrayList<Bundle>)?.forEach {
            it.get(id)?.let {
                resultStringList.add(it.toString())
            } ?: it.get(id.lowercase(countryLocale))?.let {
                resultStringList.add(it.toString())
            }
        }

        return if (resultStringList.isEmpty()) {
            null
        } else {
            resultStringList.joinToString(separator = "#")
        }
    }
}

class PDMGeneratorViewModelFactory(private val tagManager: TagManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PDMGeneratorViewModel(tagManager) as T
    }
}

fun BufferedWriter.writeLn(text: String) {
    this.write(text)
    this.newLine()
}
