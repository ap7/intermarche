package com.intermarche.moninter.ui.store

import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.data.store.StoreLight
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.tint

class StoreLayoutManager(private val rootView: View, store: StoreLight?) {

    init {
        store?.let {
            rootView.apply {
                (findViewById(R.id.store_label) as TextView).text = "Intermarché ${it.tradeNameLabel}"
                (findViewById(R.id.store_address) as TextView).text = it.address.toString()
                (findViewById(R.id.store_tel) as TextView).text = it.tel
                (findViewById(R.id.store_cta_call) as Button).compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                (findViewById(R.id.store_cta_choose) as Button).compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                (findViewById(R.id.store_cta_goto) as Button).compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                (findViewById(R.id.store_access_mode_list) as RecyclerView).apply {
                    if (it.eCommerceServices.hasAtLeastAService()) {
                        visibility = View.VISIBLE
                        layoutManager = LinearLayoutManager(rootView.context, LinearLayoutManager.VERTICAL, false)
                        adapter = StoreAccessModeListAdapter(rootView.context, it.eCommerceServices)
                    } else {
                        visibility = View.GONE
                    }
                }
            }
        }
    }
}