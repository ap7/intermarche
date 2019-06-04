package com.intermarche.moninter.ui.account.ordersListMarketPlace

import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import androidx.viewpager.widget.ViewPager
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.ordersListMarketPlace.SectionsPagerAdapter
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class AccountOrdersListWithMarketPlaceActivity : NavigableActivity(R.layout.activity_account_orderds_list_with_market_place, Type.ACCOUNT), TagManagerInterfaceOrderList {
    override fun emptyStateDisplayed() {
        tagManager.sendAccountOrdersEmptyViewTag()

    }

    override fun OrdersDislayed() {
        tagManager.sendAccountOrdersViewTag()
    }

    @Inject override lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val sectionsPagerAdapter = SectionsPagerAdapter(
               arrayOf(
                        getString(R.string.orders_list_intermarcher),
                        getString(R.string.orders_list_marketPlace)),
            supportFragmentManager)
        val viewPager: ViewPager = findViewById(R.id.view_pager)
        viewPager.adapter = sectionsPagerAdapter
        val tabs: TabLayout = findViewById(R.id.tabs)
        tabs.setupWithViewPager(viewPager)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

    }
}