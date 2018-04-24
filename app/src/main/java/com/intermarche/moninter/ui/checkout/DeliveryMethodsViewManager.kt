package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.checkout.drive24.DeliveryDrive24Fragment
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go

class DeliveryMethodsViewManager(view: View,
                                 supportFragmentManager: FragmentManager,
                                 sortedDeliveryMethods: List<Store.AccessMode>,
                                 singleMode: Boolean) {

    private val viewpager by view.bindView<ViewPager>(R.id.delivery_methods_viewpager)
    private val tabLayout by view.bindView<TabLayout>(R.id.delivery_methods_tablayout)

    init {
        if (singleMode) tabLayout.go()
        val modeTitles: List<Int> = sortedDeliveryMethods.map { it ->
            when (it) {
                Store.AccessMode.DRIVE -> R.string.delivery_drive_fragment_title
                Store.AccessMode.PICKUP -> R.string.delivery_pickup_fragment_title
                Store.AccessMode.DRIVE24 -> R.string.delivery_drive24_fragment_title
                Store.AccessMode.SHIPPING -> R.string.delivery_shipping_fragment_title
            }
        }
        viewpager.adapter = DeliveryMethodsFragmentPagerAdapter(view.context, supportFragmentManager, modeTitles)
        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        tabLayout.setupWithViewPager(viewpager)
    }

    val activeTabIndex: Int
        get() = viewpager.currentItem

    class DeliveryMethodsFragmentPagerAdapter(private val context: Context, fm: FragmentManager,
                                              private val deliverMethodsList: List<Int>) : FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): Fragment = when (deliverMethodsList[position]) {
            R.string.delivery_drive_fragment_title -> DeliveryDriveFragment.newInstance()
            R.string.delivery_drive24_fragment_title -> DeliveryDrive24Fragment.newInstance()
            R.string.delivery_pickup_fragment_title -> DeliveryPickupFragment.newInstance()
            R.string.delivery_shipping_fragment_title -> DeliveryShippingFragment.newInstance()
            else -> throw IllegalStateException()
        }

        override fun getCount() = deliverMethodsList.size

        override fun getPageTitle(position: Int) = context.getString(deliverMethodsList[position])!!
    }
}