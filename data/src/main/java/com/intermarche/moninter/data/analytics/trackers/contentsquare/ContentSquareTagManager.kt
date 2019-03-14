package com.intermarche.moninter.data.analytics.trackers.contentsquare


import com.contentsquare.android.ContentSquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction

class ContentSquareTagManager {

    fun orderRecap(price: Float, orderNumber: String) {
        ContentSquare.send(Transaction.builder(price,
                                               Currencies.EUR).id(orderNumber).build())
    }

}