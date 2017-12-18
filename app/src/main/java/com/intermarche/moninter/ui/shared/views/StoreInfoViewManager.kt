package com.intermarche.moninter.ui.shared.views

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullAddress
import com.intermarche.moninter.domain.store.postCodeCity
import com.intermarche.moninter.utils.decorateStoreName
import com.intermarche.moninter.utils.unsafeLazy

class StoreInfoViewManager(private val view: View) {

    private val storeName by unsafeLazy { view.findViewById<TextView>(R.id.store_description_name) }
    private val storeAddress by unsafeLazy { view.findViewById<TextView>(R.id.store_description_address) }
    private val storeCity by unsafeLazy { view.findViewById<TextView>(R.id.store_description_city) }

    fun bindStore(store: Store) {
        storeName.text = store.decorateStoreName(view.context)
        storeAddress.text = store.fullAddress
        storeCity.text = store.postCodeCity
    }
}