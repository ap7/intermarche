package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.core.view.isVisible
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.OrdersRedirectionType
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class AccountOrdersListActivity :
    NavigableActivity(R.layout.activity_account_orderds_list_with_market_place, Type.ACCOUNT),
    TagManagerInterfaceOrderList {

    companion object {
        fun createIntent(
            source: Context,
            redirection: OrdersRedirectionType = OrdersRedirectionType.NONE
        ) =
            if (FeatureFlippingConfig.isOrdersHistoryV2Enabled())
                OrdersHistoryActivity.createIntent(source, redirection) else
                source.intentFor<AccountOrdersListActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val sectionsPagerAdapter = SectionsPagerAdapter(
            if (BuildConfig.FLAVOR == "pt")
                arrayOf(
                    getString(R.string.orders_list_intermarcher),
                )
            else
                arrayOf(
                    getString(R.string.orders_list_intermarcher),
                    getString(R.string.orders_list_marketPlace)
                ),
            supportFragmentManager
        )
        val viewPager: ViewPager = findViewById(R.id.view_pager)
        viewPager.adapter = sectionsPagerAdapter
        val tabs: TabLayout = findViewById(R.id.tabs)
        tabs.setupWithViewPager(viewPager)
        tabs.isVisible = sectionsPagerAdapter.count > 1
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            if (isTaskRoot) {
                goTo(AccountActivity.createIntent(this))
                finish()
            } else {
                super.onBackPressed()
            }
        }
        return true
    }

    override fun emptyStateDisplayed() {
        tagManager.sendAccountOrdersEmptyViewTag()
    }

    override fun OrdersDislayed() {
        tagManager.sendAccountOrdersViewTag()
    }
}
