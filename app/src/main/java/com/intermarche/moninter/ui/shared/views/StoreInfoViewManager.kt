package com.intermarche.moninter.ui.shared.views

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.core.decorateStoreNameWithColor
import com.intermarche.moninter.core.longAddress
import com.intermarche.moninter.core.postCodeCity
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.unsafeLazy

class StoreInfoViewManager(private val view: View) {

    private val storeName by unsafeLazy { view.findViewById<TextView>(R.id.store_description_name) }
    private val storeAddress by unsafeLazy { view.findViewById<TextView>(R.id.store_description_address) }
    private val storeCity by unsafeLazy { view.findViewById<TextView>(R.id.store_description_city) }

    fun bindStore(store: Store) {
        storeName.text = store.decorateStoreNameWithColor(view.context.getColorCompat(color.accent))
        storeAddress.text = store.longAddress
        storeCity.text = store.postCodeCity
    }
}