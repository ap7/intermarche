package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.drive24.DeliverySlotsDrive24Fragment
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.utils.PagerAware
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import org.threeten.bp.ZonedDateTime
import java.util.WeakHashMap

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
        viewpager.removeAllViews()
        val adapter = DeliveryMethodsFragmentPagerAdapter(view.context,
                                                          supportFragmentManager,
                                                          sortedDeliveryMethods,
                                                          isInSingleMode,
                                                          cartSummary,
                                                          cumbersome,
                                                          benefitExpirationDate)

        viewpager.addOnPageChangeListener(adapter)
        viewpager.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
                view.context?.let {
                    tagManager.tagEvent(it, it.getString(R.string.interaction_checkout_shipping_tab), sortedDeliveryMethods[position].toTitle(it))
                }
            }

        })
        viewpager.adapter = adapter

        //Never more than 3 delivery methods
        viewpager.offscreenPageLimit = 3
        tabLayout.setupWithViewPager(viewpager)
        if (sortedDeliveryMethods.isNotEmpty()) tagManager.sendShowTimeSlotsFromCheckout(sortedDeliveryMethods[0])
    }

    val activeTabIndex: Int
        get() = viewpager.currentItem

    class DeliveryMethodsFragmentPagerAdapter(private val context: Context, fm: FragmentManager,
                                              private val deliverMethodsList: List<DeliveryMethod>,
                                              private val isInSingleMode: Boolean,
                                              private val cartSummary: ShoppingCartSummary,
                                              private val cumbersome: List<Item>,
                                              private val benefitExpirationDate: ZonedDateTime?) : FragmentStatePagerAdapter(fm), OnPageChangeListener {

        private val weakRefs = WeakHashMap<Int, PagerAware>()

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
            }.also { fragment ->
                weakRefs[position] = fragment
            }

        }

        override fun getCount() = deliverMethodsList.size

        override fun getPageTitle(position: Int) = deliverMethodsList[position].toTitle(context)

        override fun onPageScrollStateChanged(state: Int) {}

        override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

        override fun onPageSelected(position: Int) {
            weakRefs[position]?.onPageSelected()
        }

        override fun getItemPosition(`object`: Any): Int {
            return PagerAdapter.POSITION_NONE
        }

    }
}