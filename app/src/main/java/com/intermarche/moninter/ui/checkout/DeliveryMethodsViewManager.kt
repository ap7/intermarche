package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.support.v4.view.ViewPager.OnPageChangeListener
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import org.threeten.bp.ZonedDateTime

class DeliveryMethodsViewManager(view: View,
                                 supportFragmentManager: FragmentManager,
                                 sortedDeliveryMethods: List<DeliveryMethod>,
                                 isInSingleMode: Boolean,
                                 cartSummary: ShoppingCartSummary,
                                 benefitExpirationDate: ZonedDateTime?,
                                 cumbersome: List<ShoppingCart.Item>,
                                 tagManager: TagManager) {

    private val viewpager by view.bindView<ViewPager>(R.id.delivery_methods_viewpager)
    private val tabLayout by view.bindView<TabLayout>(R.id.delivery_methods_tablayout)

    init {
        if (isInSingleMode) tabLayout.go()
        viewpager.adapter = DeliveryMethodsFragmentPagerAdapter(view.context,
                                                                supportFragmentManager,
                                                                sortedDeliveryMethods,
                                                                isInSingleMode,
                                                                cartSummary,
                                                                cumbersome,
                                                                benefitExpirationDate)
        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        tabLayout.setupWithViewPager(viewpager)
        viewpager.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

            override fun onPageSelected(position: Int) {
                tagManager.sendShowTimeSlotsFromCheckout(sortedDeliveryMethods[position].toTitle(view.context))
            }
        })
        if (sortedDeliveryMethods.isNotEmpty()) tagManager.sendShowTimeSlotsFromCheckout(sortedDeliveryMethods[0].toTitle(view.context))
    }

    val activeTabIndex: Int
        get() = viewpager.currentItem

    class DeliveryMethodsFragmentPagerAdapter(private val context: Context, fm: FragmentManager,
                                              private val deliverMethodsList: List<DeliveryMethod>,
                                              private val isInSingleMode: Boolean,
                                              private val cartSummary: ShoppingCartSummary,
                                              private val cumbersome: List<ShoppingCart.Item>,
                                              private val benefitExpirationDate: ZonedDateTime?) : FragmentPagerAdapter(fm) {

        override fun getItem(position: Int): Fragment = deliverMethodsList[position].let {
            when (it.accessMode) {
                Store.AccessMode.DRIVE24 -> DeliverySlotsDrive24Fragment.newInstance(deliveryMethod = it,
                                                                                     isInSingleMode = isInSingleMode,
                                                                                     benefitExpirationDate = benefitExpirationDate,
                                                                                     cumbersome = cumbersome,
                                                                                     cartSummary = cartSummary)
                Store.AccessMode.SHIPPING -> DeliverySlotsShippingFragment.newInstance(deliveryMethod = it,
                                                                                       isInSingleMode = isInSingleMode,
                                                                                       cartSummary = cartSummary,
                                                                                       benefitExpirationDate = benefitExpirationDate)
                else -> DeliverySlotsFragment.newInstance(deliveryMethod = it,
                                                          isInSingleMode = isInSingleMode,
                                                          cartSummary = cartSummary,
                                                          benefitExpirationDate = benefitExpirationDate)
            }
        }

        override fun getCount() = deliverMethodsList.size

        override fun getPageTitle(position: Int) = deliverMethodsList[position].toTitle(context)
    }
}