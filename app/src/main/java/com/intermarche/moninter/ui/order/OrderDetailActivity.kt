package com.intermarche.moninter.ui.order

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.unsafeLazy

class OrderDetailActivity : BaseActivity(R.layout.order_detail_activity) {

    companion object {
        private const val EXTRA_ORDER = "EXTRA_ORDER"
        fun createIntent(source: Activity, order: OrderPlaced) =
                source.intentFor<OrderDetailActivity>().apply {
                    putExtra(EXTRA_ORDER, order)
                }
    }

    private val viewManager by unsafeLazy {
        OrderViewManager(rootView.findViewById(R.id.order_details_list))
    }

    private lateinit var order: OrderPlaced

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        order = intent.getParcelableExtra(EXTRA_ORDER)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.order_details_activity_title, order.toCreationDateTimeLabel())
        }
        toolbar?.setNavigationOnClickListener { finish() }
        viewManager.setData(order)
    }
}