package com.intermarche.moninter.analytics.trackers.contentsquare


import com.contentsquare.android.Contentsquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.tools.featureflipping.DidomiFeatureFlipping

class ContentSquareTagManager {

    private val tagDebug = object : TagDebug<Pair<String, String>>() {
        override val debugger: String = "ContentSquare"
        override fun Pair<String, String>.format(): Pair<String, List<String>>  = first to listOf(second)
    }

    fun getDebugger() = tagDebug

    fun sendScreenView(screenName: String?, technicalName: String) {
        tagDebug.addTag("Screen" to (screenName ?: technicalName))
        if (DidomiFeatureFlipping.contentSquareEnabled) {
            screenName?.let {
                Contentsquare.send(screenName)
            } ?: Contentsquare.send(technicalName)
        } else {
            queueTags.add(screenName ?: technicalName)
        }
    }

    init {
        DidomiFeatureFlipping.contentSquareEnableListener = {
            if (it && queueTags.isNotEmpty()) {
                queueTags.forEach {
                    Contentsquare.send(it)
                }
                queueTags.clear()
            }
        }
    }


    fun orderRecap(price: Float, orderNumber: String) {
        if (DidomiFeatureFlipping.contentSquareEnabled) {
            tagDebug.addTag("Order recap" to "Price: $price - Order number: $orderNumber")
            Contentsquare.send(Transaction.builder(price,
                                                   Currencies.EUR).id(orderNumber).build())
        }
    }

    private val queueTags = ArrayList<String>()
}
