package com.intermarche.moninter.analytics.trackers.contentsquare


import com.contentsquare.android.Contentsquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction
import com.intermarche.moninter.tools.featureflipping.DidomiFeatureFlipping

class ContentSquareTagManager {

    fun sendScreenView(screenName: String?, technicalName: String) {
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
            Contentsquare.send(Transaction.builder(price,
                                                   Currencies.EUR).id(orderNumber).build())
        }
    }

    private val queueTags = ArrayList<String>()
}
