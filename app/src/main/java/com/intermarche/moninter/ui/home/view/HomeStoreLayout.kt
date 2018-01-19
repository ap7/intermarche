package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.decorateStoreName
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toEpochMilli

class HomeStoreLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val storeNameView by bindView<TextView>(R.id.home_store_name)
    private val storeSchedulesView by bindView<TextView>(R.id.home_store_schedules)

    fun bindStore(store: Store) {
        storeNameView.text = store.decorateStoreName(context)
        storeSchedulesView.text = store.computeOpenTillMessage(context, now().toEpochMilli())
    }
}