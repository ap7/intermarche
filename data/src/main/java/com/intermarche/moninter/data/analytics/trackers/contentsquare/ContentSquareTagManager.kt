package com.intermarche.moninter.data.analytics.trackers.contentsquare


import android.text.TextUtils
import com.contentsquare.android.ContentSquare
import com.contentsquare.android.api.Currencies
import com.contentsquare.android.api.model.Transaction

class ContentSquareTagManager {

    fun sendScreenView(screenName: String?) {

        if (screenName != null) ContentSquare.send(screenName)
    }

    fun orderRecap(price: Float, orderNumber: String) {
        ContentSquare.send(Transaction.builder(price,
                Currencies.EUR).id(orderNumber).build())
    }

}
