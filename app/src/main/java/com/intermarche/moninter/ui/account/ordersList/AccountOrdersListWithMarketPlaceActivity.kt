package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class AccountOrdersListWithMarketPlaceActivity :
    NavigableActivity(R.layout.activity_account_orderds_list_with_market_place, Type.ACCOUNT),
    TagManagerInterfaceOrderList {

    companion object {
        const val DETAIL_REQUEST_CODE = 1001

        fun createIntent(source: Context) = source.intentFor<AccountOrdersListWithMarketPlaceActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val sectionsPagerAdapter = SectionsPagerAdapter(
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
