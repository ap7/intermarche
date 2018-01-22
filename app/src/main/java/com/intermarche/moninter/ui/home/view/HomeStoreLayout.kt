package com.intermarche.moninter.ui.home.view

import android.app.Activity
import android.content.Context
import android.support.constraint.ConstraintLayout
import android.support.v7.widget.PopupMenu
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.decorateStoreName
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toEpochMilli

class HomeStoreLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val storeNameView by bindView<TextView>(R.id.home_store_name)
    private val storeSchedulesView by bindView<TextView>(R.id.home_store_schedules)
    private val homeStoreMore by bindView<View>(R.id.home_store_more)


    fun bindStore(store: Store, onChangeStoreClickListener: () -> Unit) {
        storeNameView.text = store.decorateStoreName(context)
        storeSchedulesView.text = store.computeOpenTillMessage(context, now().toEpochMilli())

        homeStoreMore.setOnClickListener { view -> showPopupStoreMenu(view, onChangeStoreClickListener) }
    }

    private fun showPopupStoreMenu(view: View, onChangeStoreClickListener: () -> Unit) {
        val popup = PopupMenu(context, view)
        popup.inflate(R.menu.home_store_menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.home_store_menu_change -> {
                    onChangeStoreClickListener()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}