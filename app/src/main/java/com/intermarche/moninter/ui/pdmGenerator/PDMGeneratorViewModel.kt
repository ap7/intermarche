package com.intermarche.moninter.ui.pdmGenerator

import android.content.Context
import android.os.Bundle
import android.os.Environment
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import java.io.BufferedWriter
import java.io.File
import java.util.Locale
import timber.log.Timber

class PDMGeneratorViewModel(private val tagManager: TagManager) : ViewModel(), LifecycleObserver {

    val disposable = CompositeDisposable()

    val isLoading = ObservableBoolean(false)

    val successFileCreation = MutableLiveData<File>()
    val failedFileCreation = MutableLiveData<Throwable>()

    companion object {
        private const val PDM_DIRECTORY_NAME = "PDM"
        private const val PDM_SCREEN_NAME = "pdmScreen.csv"
        private const val PDM_INTERACTION_NAME = "pdmInteraction.csv"
        private const val PDM_ECOM_NAME = "pdmEcom.csv"
        private const val SEPARATOR = ","
    }

    fun generatePdm(context: Context, type: GATagTemplate) {
        disposable.add(
            Single.create<File> {
                val screenPdmFile = createPDMFolder(context, type)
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
                })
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
                            event.second.second.get(id.lowercase(Locale.getDefault()))?.toString()
                                ?: event.second.second.get(id.lowercase(Locale.getDefault()))
                                    ?.toString()
                                ?: getInsideBundleValue(id, event.second.second)
                                ?: "No Value"
                        )
                    }
                }
            }
            val eventFormattedString = eventAttributeslist.joinToString(separator = SEPARATOR)
            eventsFormattedList.add(eventFormattedString)
        }
        return eventsFormattedList
    }

    private fun createPDMFolder(context: Context, type: GATagTemplate): File {
        val rootFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), PDM_DIRECTORY_NAME)
        if (!rootFile.exists()) {
            rootFile.mkdirs()
        }
        val pfmFile = File(rootFile, type.fileName)
        if (pfmFile.exists()) {
            pfmFile.delete()
        }
        pfmFile.createNewFile()
        return pfmFile
    }

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }

    enum class GATagTemplate(val fileName: String, val templateList: List<String>) {
        SCREEN(
            fileName = PDM_SCREEN_NAME,
            templateList = listOf(
                "event_time",
                "business_name",
                "basket_id",
                "store_id_ntf",
                "store_name",
                "store_vocation",
                "store_itm_region",
                "store_postalcode",
                "store_city",
                "store_area",
                "store_ecommerce_status",
                "store_order_services",
                "store_next_slots",
                "store_minimum_order_values",
                "store_online_payment_services",
                "store_performance_score",
                "store_critizr_global_score",
                "store_critizr_ecommerce_score",
                "page_category_id",
                "page_category",
                "page_sub_category",
                "page_sub_sub_category",
                "page_brand",
                "page_name",
                "page_type",
                "page_recipe_name",
                "page_prospectus_name",
                "page_boutique_name",
                "page_article_name",
                "search_keywords",
                "search_page_number",
                "search_results_number",
                "page_filter",
                "page_sort",
                "store_delivery_partner",
                "store_timeslot_delivery_partner",
                "store_petrol_station",
                "page_boutique_category",
                "basket_type"
            )
        ),
        INTERACTION(
            fileName = PDM_INTERACTION_NAME,
            templateList = listOf(
                "event_time",
                "business_name",
                "event_category",
                "event_action",
                "event_label",
                "event_screen"
            )
        ),
        ECOM(
            fileName = PDM_ECOM_NAME,
            templateList = listOf(
                "event_time",
                "business_name",
                "EVENT_ACTION",
                "EVENT_CATEGORY",
                "EVENT_LABEL",
                "INDEX",
                "ITEM_BRAND",
                "ITEM_CREATIVE_NAME",
                "ITEM_CREATIVE_SLOT",
                "ITEM_ID",
                "ITEM_NAME",
                "ITEM_VARIANT",
                "PAGE_NAME",
                "PRICE",
                "QUANTITY",
                "dimension104",
                "dimension108",
                "dimension109",
                "dimension118",
                "dimension119",
                "dimension120",
                "dimension121",
                "dimension57",
                "dimension58",
                "dimension59",
                "dimension60",
                "dimension62",
                "dimension63",
                "dimension64",
                "dimension65",
                "dimension66",
                "dimension106",
                "dimension107",
                "dimension110",
                "dimension122",
                "dimension123",
                "dimension70",
                "dimension71",
                "dimension74",
                "dimension76",
                "dimension77",
                "dimension79",
                "dimension80",
                "dimension81",
                "dimension82",
                "dimension83",
                "dimension84",
                "dimension85",
                "dimension86",
                "dimension127"
            )
        )
        // Ecom not in json "shelf_tree" "list_name" "order_delivery_value" "order_tax" "order_voucher_name" "checkout_delivery_partner" "order_tax_bis" "order_preparation_value" "order_delivery_extracost" "order_voucher_code_name"
    }

    private fun getInsideBundleValue(id: String, bundle: Bundle): String? {
        val resultStringList = mutableListOf<String>()
        (bundle.get("promotions") as? ArrayList<Bundle>)?.forEach {
            it.get(id)?.let {
                resultStringList.add(it.toString())
            } ?: it.get(id.lowercase(Locale.getDefault()))?.let {
                resultStringList.add(it.toString())
            }
        }

        (bundle.get("items") as? Bundle)?.let {
            it.get(id)?.let {
                resultStringList.add(it.toString())
            } ?: it.get(id.lowercase(Locale.getDefault()))?.let {
                resultStringList.add(it.toString())
            }
        }

        (bundle.get("items") as? ArrayList<Bundle>)?.forEach {
            it.get(id)?.let {
                resultStringList.add(it.toString())
            } ?: it.get(id.lowercase(Locale.getDefault()))?.let {
                resultStringList.add(it.toString())
            }
        }

        return if (resultStringList.isEmpty()) {
            null
        } else resultStringList.joinToString(separator = "#")
    }
}

class PDMGeneratorViewModelFactory(private val tagManager: TagManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return PDMGeneratorViewModel(tagManager) as T
    }
}

fun BufferedWriter.writeLn(text: String) {
    this.write(text)
    this.newLine()
}
