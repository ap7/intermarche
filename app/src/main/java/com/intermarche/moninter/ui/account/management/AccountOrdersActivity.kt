package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountOrdersActivityBinding
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigationBehaviour
import com.intermarche.moninter.ui.account.ordersListMarketPlace.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.utils.SnackbarType.ERROR
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountOrdersActivity : NavigableActivity(R.layout.account_orders_activity, Type.ACCOUNT) {

    companion object {
        const val DETAIL_REQUEST_CODE = 1001

        fun createIntent(source: Context) = source.intentFor<AccountOrdersActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var accountOrdersViewModelFactory: AccountOrdersViewModelFactory

    private lateinit var accountOrderViewModel: AccountOrdersViewModel
    private val bindings by bind<AccountOrdersActivityBinding>(R.id.account_orders)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        accountOrderViewModel = getViewModel { accountOrdersViewModelFactory.supply() }

        bindings.model = accountOrderViewModel
        bindings.model?.listener = object : AccountOrdersViewModel.Listener {
            override fun onClick(order: OrderPlaced) {
                goTo(OrderDetailActivity.createIntent(this@AccountOrdersActivity, order), DETAIL_REQUEST_CODE)
            }

            override fun onDisplayEmptyState() {
                tagManager.sendAccountOrdersEmptyViewTag()
            }

            override fun onDisplayOrders() {
                tagManager.sendAccountOrdersViewTag()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home)
        {
            if (isTaskRoot) {
                goTo(AccountActivity.createIntent(this))
                finish()
            } else {
                super.onBackPressed()
            }
        }
        return true
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DETAIL_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            accountOrderViewModel.refreshData()
            if (data?.hasExtra(OrderDetailActivity.EXTRA_SYNC_CART_RESULT) == true) {
                displaySnackbar(getString(R.string.order_relaunch_poduct_successfully_added),
                                Snackbar.LENGTH_LONG, ERROR).apply {
                    setAction(getString(R.string.order_details_see_cart)) {
                        dismiss()
                        goTo(ShoppingCartActivity.createIntent(this@AccountOrdersActivity))
                    }
                    show()
                }
            }
        }
    }
}
