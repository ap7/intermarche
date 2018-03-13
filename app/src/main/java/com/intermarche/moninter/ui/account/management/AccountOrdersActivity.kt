package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.databinding.AccountOrdersActivityBinding
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.bindView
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

    @Inject lateinit var viewModel: AccountOrdersViewModel


    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        DataBindingUtil.bind<AccountOrdersActivityBinding>(findViewById(R.id.account_orders)).apply {
            model = viewModel
        }

    }
}
