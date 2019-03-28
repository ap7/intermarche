package com.intermarche.moninter.ui.shared.views

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.core.decorateStoreNameWithColor
import com.intermarche.moninter.core.longAddress
import com.intermarche.moninter.core.postCodeCity
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.formatStoreAccessModeIcon
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.unsafeLazy
import java.util.LinkedList

class StoreInfoViewManager(private val view: View) {

    private val storeName by unsafeLazy { view.findViewById<TextView>(R.id.store_description_name) }
    private val storeAddress by unsafeLazy { view.findViewById<TextView>(R.id.store_description_address) }
    private val storeCity by unsafeLazy { view.findViewById<TextView>(R.id.store_description_city) }
    private val storeAccessMode1 by unsafeLazy { view.findViewById<TextView>(R.id.store_locator_store_cell_mode1) }
    private val storeAccessMode2 by unsafeLazy { view.findViewById<TextView>(R.id.store_locator_store_cell_mode2) }
    private val storeAccessMode3 by unsafeLazy { view.findViewById<TextView>(R.id.store_locator_store_cell_mode3) }

    private lateinit var accessModeViews: LinkedList<TextView>

    fun bindStore(store: Store) {

        storeName.text = store.decorateStoreNameWithColor(view.context.getColorCompat(color.accent))
        storeAddress.text = store.longAddress
        storeCity.text = store.postCodeCity
        accessModeViews = LinkedList(mutableListOf(storeAccessMode1.apply { hide() },
                                                   storeAccessMode2.apply { hide() },
                                                   storeAccessMode3.apply { hide() }))
        store.eCommerceServices.displayAccessModeViews(accessModeViews)

    }

    internal fun List<Store.ECommerceService>.displayAccessModeViews(accessModeViews: LinkedList<TextView>, storeCanBeDelivered: Boolean = true) {
        forEach { accessModeViews.poll()?.formatStoreAccessModeIcon(it.accessMode, storeCanBeDelivered) }
    }
}