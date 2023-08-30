package com.intermarche.moninter.core.analytics.trackers.contentsquare

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.contentsquare.android.Contentsquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction
import com.intermarche.moninter.core.analytics.TagDebug
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ContentSquareTagManager(private val consentManager: ConsentManager) {

    private val tagDebug = object : TagDebug<Pair<String, String>>() {
        override val debugger: String = "ContentSquare"
        override fun Pair<String, String>.format(): Pair<String, List<String>> =
            first to listOf(second)
    }

    fun getDebugger() = tagDebug

    fun sendScreenView(screenName: String?, technicalName: String) {
        tagDebug.addTag("Screen" to (screenName ?: technicalName))
        if (consentManager.checkVendor(Vendors.CONTENT_SQUARE)) {
            screenName?.let {
                Contentsquare.send(screenName)
            } ?: Contentsquare.send(technicalName)
        } else {
            queueTags.add(screenName ?: technicalName)
        }
    }

    init {
        ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.IO) {
            ProcessLifecycleOwner.get().repeatOnLifecycle(Lifecycle.State.CREATED) {
                consentManager.observeVendor(Vendors.CONTENT_SQUARE).collectLatest {
                    if (it && queueTags.isNotEmpty()) {
                        queueTags.forEach {
                            Contentsquare.send(it)
                        }
                        queueTags.clear()
                    }
                }
            }
        }
    }

    fun orderRecap(
        price: Float,
        orderNumber: String,
        orderType: String,
        itmOrderValue: String,
        itmOrderId: String,
    ) {
        if (consentManager.checkVendor(Vendors.CONTENT_SQUARE)) {
            tagDebug.addTag("Order recap" to "Price: $price - Order number: $orderNumber")
            Contentsquare.send(Transaction.builder(price, Currencies.EUR).id(orderNumber).build())

            tagDebug.addTag("order_type" to orderType)
            Contentsquare.send("order_type", orderType)

            if (itmOrderId.isNotEmpty()) {
                tagDebug.addTag("itm_order_value" to itmOrderValue)
                tagDebug.addTag("itm_order_id" to itmOrderId)
                Contentsquare.send("itm_order_value", itmOrderValue)
                Contentsquare.send("itm_order_id", itmOrderId)
            }
        }
    }

    private val queueTags = ArrayList<String>()
}
