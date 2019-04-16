package com.intermarche.moninter.ui.account.sav

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.OrdersListActivityBinding
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModelFactory
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class OrdersListSavActivity : NavigableActivity(R.layout.orders_list_activity, Type.ACCOUNT) {

    companion object {
        private const val EXTRA_SAV_THEME = "sav_theme"
        const val REQUEST_SEND_SAV_COMMEND = 1223
        fun createIntent(source: Context, savTheme: SavTheme) =
                source.intentFor<OrdersListSavActivity>().apply {
                    putExtra(EXTRA_SAV_THEME, savTheme)
                }
    }

    //================================================
    // Fields
    //================================================
    private var savTheme: SavTheme? = null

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

        accountOrderViewModel = getViewModel { accountOrdersViewModelFactory.supply(true) }

        savTheme = intent.getParcelableExtra(EXTRA_SAV_THEME)


        bindings.model = accountOrderViewModel
        bindings.model?.listener = object : AccountOrdersViewModel.Listener {
            override fun onClick(order: OrderPlaced) {
                savTheme?.let {
                    goTo(SendMessageSavActivity.createIntent(this@OrdersListSavActivity, savTheme = it, command = order.orderNumber), SendMessageSavActivity.REQUEST_SEND_MESSAGE_SAV_WITH_COMMENT)
                }
            }

            override fun onDisplayEmptyState() {
                tagManager.sendAccountOrdersEmptyViewTag()
            }

            override fun onDisplayOrders() {
                tagManager.sendAccountOrdersViewTag()
            }
        }
        initToolbar()
        savTheme?.label?.let {
            setTitleInToolbar(it)
        }
        displayUpAsBack(true)
        showTitle(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode == SendMessageSavActivity.REQUEST_SEND_MESSAGE_SAV_WITH_COMMENT) && (resultCode == Activity.RESULT_OK)) {
            setResult(Activity.RESULT_OK)
            finish()
        }
    }

}
