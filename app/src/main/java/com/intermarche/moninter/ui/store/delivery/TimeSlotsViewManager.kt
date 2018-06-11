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
import com.intermarche.moninter.domain.store.delivery.isSingleMode
import com.intermarche.moninter.domain.store.delivery.toSortedList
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
            return TimeSlotsFragment.newInstance(deliveryMethods.toSortedList()[position], deliveryMethods.isSingleMode)
        }

        override fun getCount() = deliveryMethods.deliveryMethods.size

        override fun getPageTitle(position: Int): String = context.getString(deliveryMethods.toSortedList()[position].toTitle())
    }
}
