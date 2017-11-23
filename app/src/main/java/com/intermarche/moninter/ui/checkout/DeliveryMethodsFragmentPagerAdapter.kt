package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import com.intermarche.moninter.R

class DeliveryMethodsFragmentPagerAdapter(private val context: Context, fm: FragmentManager,
                                          private val deliverMethodsList: List<Int>) : FragmentPagerAdapter(fm) {

    companion object {
        fun getFragment(string: Int) = when (string) {
            R.string.delivery_drive_fragment_title -> DeliveryDriveFragment.newInstance()
            R.string.delivery_drive24_fragment_title -> DeliveryDrive24Fragment.newInstance()
            R.string.delivery_pickup_fragment_title -> DeliveryPickupFragment.newInstance()
            R.string.delivery_shipping_fragment_title -> DeliveryShippingFragment.newInstance()
            else -> throw IllegalStateException()
        }
    }

    override fun getItem(position: Int): Fragment = getFragment(deliverMethodsList[position])

    override fun getCount() = deliverMethodsList.size

    override fun getPageTitle(position: Int) = context.getString(deliverMethodsList[position])!!
}