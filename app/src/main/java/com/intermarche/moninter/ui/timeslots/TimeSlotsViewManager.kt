package com.intermarche.moninter.ui.timeslots

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.timeslots.TimeSlotsFragment.Companion.DELIVERY_METHOD_ARG
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import org.parceler.Parcels

class TimeSlotsViewManager(view: View,
                           supportFragmentManager: FragmentManager,
                           val viewModel: TimeSlotsViewModel) {

    private val viewpager by view.bindView<ViewPager>(R.id.time_slots_viewpager)
    private val tabLayout by view.bindView<TabLayout>(R.id.time_slots_tablayout)

    init {
        if (viewModel.isSingleMode) tabLayout.go()
        val modeTitles: List<Int> = viewModel.sortedAccessModeList.map { it ->
            when (it) {
                Store.AccessMode.DRIVE -> R.string.delivery_drive_fragment_title
                Store.AccessMode.PICKUP -> R.string.delivery_pickup_fragment_title
                Store.AccessMode.DRIVE24 -> R.string.delivery_drive24_fragment_title
                Store.AccessMode.SHIPPING -> R.string.delivery_shipping_fragment_title
            }
        }
        viewpager.adapter = TimeSlotsFragmentPagerAdapter(view.context, supportFragmentManager, modeTitles, viewModel)
        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        tabLayout.setupWithViewPager(viewpager)
    }

    class TimeSlotsFragmentPagerAdapter(private val context: Context, fm: FragmentManager,
                                        private val deliverMethodsList: List<Int>,
                                        val viewModel: TimeSlotsViewModel) : FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): Fragment {
            val fragment = TimeSlotsFragment.newInstance()
            fragment.arguments = Bundle().apply {
                val deliveryMethod = when (deliverMethodsList[position]) {
                    R.string.delivery_drive_fragment_title -> viewModel.driveDeliveryMethod
                    R.string.delivery_drive24_fragment_title -> viewModel.drive24DeliveryMethod
                    R.string.delivery_pickup_fragment_title -> viewModel.pickupDeliveryMethod
                    R.string.delivery_shipping_fragment_title -> viewModel.shippingDeliveryMethod
                    else -> throw IllegalStateException()
                }
                putParcelable(DELIVERY_METHOD_ARG, Parcels.wrap(deliveryMethod))
            }
            return fragment
        }

        override fun getCount() = deliverMethodsList.size

        override fun getPageTitle(position: Int) = context.getString(deliverMethodsList[position])!!
    }
}
