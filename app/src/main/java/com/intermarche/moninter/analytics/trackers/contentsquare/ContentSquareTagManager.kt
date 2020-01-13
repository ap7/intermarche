package com.intermarche.moninter.analytics.trackers.contentsquare


import com.contentsquare.android.ContentSquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction
import com.intermarche.moninter.data.analytics.trackers.DidomiFeatureFlipping

class ContentSquareTagManager {

    fun sendScreenView(screenName: String?, technicalName: String) {
        if (DidomiFeatureFlipping.contentSquareEnabled) {
            screenName?.let {
                ContentSquare.send(screenName)
            } ?: ContentSquare.send(technicalName)
        } else {
            queueTags.add(screenName ?: technicalName)
        }
    }

    init {
        DidomiFeatureFlipping.contentSquareEnableListener = {
            if (it && queueTags.isNotEmpty()) {
                queueTags.forEach {
                    ContentSquare.send(it)
                }
                queueTags.clear()
            }
        }
    }


    fun orderRecap(price: Float, orderNumber: String) {
        if (DidomiFeatureFlipping.contentSquareEnabled) {
            ContentSquare.send(Transaction.builder(price,
                                                   Currencies.EUR).id(orderNumber).build())
        }
    }

    private val queueTags = ArrayList<String>()
}
