package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.decorateStoreNameWithColor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.showPopupMenu
import com.intermarche.moninter.utils.toEpochMilli

class HomeStoreLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val storeNameView by bindView<TextView>(R.id.home_store_name)
    private val storeSchedulesView by bindView<TextView>(R.id.home_store_schedules)
    private val homeStoreMore by bindView<View>(R.id.home_store_more)


    fun bindStore(store: Store,
                  onChangeStoreClickListener: () -> Unit,
                  onStoreDetailsClickListener: () -> Unit,
                  onTimeSlotsClickListener: () -> Unit) {

        storeNameView.text = store.decorateStoreNameWithColor(context.getColorCompat(color.accent))
        storeSchedulesView.text = store.computeOpenTillMessage(context, now().toEpochMilli())

        setOnClickListener { onStoreDetailsClickListener() }

        homeStoreMore.setOnClickListener { view ->
            val menu = if (store.eCommerceIsAvailable()) R.menu.home_store_menu else R.menu.home_store_no_ecommerce_menu
            view.showPopupMenu(menu) { item ->
                when (item.itemId) {
                    R.id.home_store_menu_change -> onChangeStoreClickListener()
                    R.id.home_store_menu_time_slots -> onTimeSlotsClickListener()
                }
            }
        }
    }
}