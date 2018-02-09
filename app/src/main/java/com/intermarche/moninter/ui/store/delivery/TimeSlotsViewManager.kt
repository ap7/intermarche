package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.isSingleMode
import com.intermarche.moninter.domain.store.delivery.sortedAccessModeList
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go

class TimeSlotsViewManager(view: View,
                           supportFragmentManager: FragmentManager,
                           val deliveryMethods: DeliveryMethods) {

    private val viewpager by view.bindView<ViewPager>(R.id.time_slots_viewpager)
    private val tabLayout by view.bindView<TabLayout>(R.id.time_slots_tablayout)

    init {
        if (deliveryMethods.isSingleMode) tabLayout.go()
        viewpager.adapter = TimeSlotsFragmentPagerAdapter(view.context, supportFragmentManager, deliveryMethods)
        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        tabLayout.setupWithViewPager(viewpager)
    }

    class TimeSlotsFragmentPagerAdapter(private val context: Context,
                                        fm: FragmentManager,
                                        private val deliveryMethods: DeliveryMethods) : FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): Fragment {
            val deliveryMethod = deliveryMethods.deliveryMethods[deliveryMethods.sortedAccessModeList()[position]]
            return TimeSlotsFragment.newInstance(deliveryMethod)
        }

        override fun getCount() = deliveryMethods.deliveryMethods.size

        override fun getPageTitle(position: Int) = when (deliveryMethods.sortedAccessModeList().get(position)) {
            Store.AccessMode.DRIVE -> context.getString(R.string.delivery_drive_fragment_title)
            Store.AccessMode.DRIVE24 -> context.getString(R.string.delivery_drive24_fragment_title)
            Store.AccessMode.PICKUP -> context.getString(R.string.delivery_pickup_fragment_title)
            Store.AccessMode.SHIPPING -> context.getString(R.string.delivery_shipping_fragment_title)
            else -> throw IllegalStateException()
        }
    }
}
