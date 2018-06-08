package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go

class DeliveryMethodsViewManager(view: View,
                                 supportFragmentManager: FragmentManager,
                                 sortedDeliveryMethods: List<DeliveryMethod>,
                                 isInSingleMode: Boolean,
                                 cartAmount: Double) {

    private val viewpager by view.bindView<ViewPager>(R.id.delivery_methods_viewpager)
    private val tabLayout by view.bindView<TabLayout>(R.id.delivery_methods_tablayout)

    init {
        if (isInSingleMode) tabLayout.go()
        viewpager.adapter = DeliveryMethodsFragmentPagerAdapter(view.context,
                                                                supportFragmentManager,
                                                                sortedDeliveryMethods,
                                                                isInSingleMode,
                                                                cartAmount)
        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        tabLayout.setupWithViewPager(viewpager)
    }

    val activeTabIndex: Int
        get() = viewpager.currentItem

    class DeliveryMethodsFragmentPagerAdapter(private val context: Context, fm: FragmentManager,
                                              private val deliverMethodsList: List<DeliveryMethod>,
                                              private val isInSingleMode: Boolean,
                                              private val cartAmount: Double) : FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): Fragment = deliverMethodsList[position].let {
            DeliverySlotsFragment.newInstance(deliveryMethod = it,
                                              isInSingleMode = isInSingleMode,
                                              isInEmptyMode = !it.isAvailable(cartAmount))
        }

        override fun getCount() = deliverMethodsList.size

        override fun getPageTitle(position: Int) = context.getString(deliverMethodsList[position].toTitle())!!
    }
}