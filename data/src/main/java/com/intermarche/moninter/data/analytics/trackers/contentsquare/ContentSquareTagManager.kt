package com.intermarche.moninter.data.analytics.trackers.contentsquare


import com.contentsquare.android.ContentSquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction
import com.intermarche.moninter.data.analytics.TagManager.ScreenName

class ContentSquareTagManager {

    fun sendScreenView(screenName: ScreenName) {
        screenName.pdmName?.let {
            ContentSquare.send(screenName.pdmName)
        } ?: ContentSquare.send(screenName.technicalName)
    }

    fun orderRecap(price: Float, orderNumber: String) {
        ContentSquare.send(Transaction.builder(price,
                                               Currencies.EUR).id(orderNumber).build())
    }

}
