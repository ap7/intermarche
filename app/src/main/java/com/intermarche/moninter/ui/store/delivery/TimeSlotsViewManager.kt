package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import com.google.android.material.tabs.TabLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.getAccessModePosition
import com.intermarche.moninter.domain.store.delivery.isSingleMode
import com.intermarche.moninter.domain.store.delivery.toSortedList
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go

class TimeSlotsViewManager(view: View,
                           supportFragmentManager: FragmentManager,
                           deliveryMethods: DeliveryMethods,
                           defaultAccessMode: Store.AccessMode?) {

    private val viewpager by view.bindView<ViewPager>(R.id.time_slots_viewpager)
    private val tabLayout by view.bindView<TabLayout>(R.id.time_slots_tablayout)

    init {
        if (deliveryMethods.isSingleMode) tabLayout.go()
        viewpager.adapter = TimeSlotsFragmentPagerAdapter(view.context, supportFragmentManager, deliveryMethods)
        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        defaultAccessMode?.let {
            deliveryMethods.getAccessModePosition(it).takeIf { it >= 0 }?.let { viewpager.currentItem = it }
        }
        tabLayout.setupWithViewPager(viewpager)
    }

    class TimeSlotsFragmentPagerAdapter(private val context: Context,
                                        fm: FragmentManager,
                                        private val deliveryMethods: DeliveryMethods) : BaseFragmentPagerAdapter(fm) {

        override fun getItem(position: Int): Fragment {

            return TimeSlotsFragment.newInstance(deliveryMethods.toSortedList()[position], deliveryMethods.isSingleMode)
        }

        override fun getCount() = deliveryMethods.deliveryMethods.size

        override fun getPageTitle(position: Int): String = deliveryMethods.toSortedList()[position].toTitle(context)
    }
}
