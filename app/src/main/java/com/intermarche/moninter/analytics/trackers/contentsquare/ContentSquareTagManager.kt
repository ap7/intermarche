package com.intermarche.moninter.analytics.trackers.contentsquare


import com.contentsquare.android.ContentSquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction

class ContentSquareTagManager {

    fun sendScreenView(screenName: String?, technicalName: String) {
        screenName?.let {
            ContentSquare.send(screenName)
        } ?: ContentSquare.send(technicalName)
    }

    fun orderRecap(price: Float, orderNumber: String) {
        ContentSquare.send(Transaction.builder(price,
                                               Currencies.EUR).id(orderNumber).build())
    }

}
