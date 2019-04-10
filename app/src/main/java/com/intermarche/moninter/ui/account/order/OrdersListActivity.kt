package com.intermarche.moninter.ui.account.order

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.OrdersListActivityBinding
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModelFactory
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class OrdersListActivity : NavigableActivity(R.layout.orders_list_activity, Type.ACCOUNT) {

    companion object {
        private const val EXTRA_TITLE = "EXTRA_TITLE"
        fun createIntent(source: Context, title: String) =
                source.intentFor<OrdersListActivity>().apply {
                    putExtra(EXTRA_TITLE, title)
                }
    }

    //================================================
    // Fields
    //================================================
    private lateinit var title: String

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var accountOrdersViewModelFactory: AccountOrdersViewModelFactory

    private lateinit var accountOrderViewModel: AccountOrdersViewModel
    private val bindings by bind<OrdersListActivityBinding>(R.id.account_orders)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        accountOrderViewModel = getViewModel { accountOrdersViewModelFactory.supply() }

        title = intent.getStringExtra(EXTRA_TITLE)


        bindings.model = accountOrderViewModel
        bindings.model?.listener = object : AccountOrdersViewModel.Listener {
            override fun onClick(order: OrderPlaced) {
                /*
                   here you get the click on order
                 goTo()
                  */
            }

            override fun onDisplayEmptyState() {
                tagManager.sendAccountOrdersEmptyViewTag()
            }

            override fun onDisplayOrders() {
                tagManager.sendAccountOrdersViewTag()
            }
        }
        initToolbar()
        displayUpAsBack(true)
        setTitle(title)
    }

}
