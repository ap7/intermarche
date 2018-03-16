package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.databinding.DataBindingUtil
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.databinding.AccountOrdersActivityBinding
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountOrdersActivity : NavigableActivity(layout.account_orders_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountOrdersActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject
    lateinit var accountOrdersViewModelFactory: AccountOrdersViewModelFactory


    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        DataBindingUtil.bind<AccountOrdersActivityBinding>(findViewById(R.id.account_orders)).apply {
            model = getViewModel { accountOrdersViewModelFactory.supply() }
            model?.listener = object : AccountOrdersViewModel.Listener {
                override fun onClick(order: OrderPlaced) {
                    goTo(OrderDetailActivity.createIntent(this@AccountOrdersActivity, order))
                }

            }
        }
    }
}
