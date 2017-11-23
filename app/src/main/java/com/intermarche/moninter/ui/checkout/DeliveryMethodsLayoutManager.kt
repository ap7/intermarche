package com.intermarche.moninter.ui.checkout

import android.support.design.widget.TabLayout
import android.support.v4.app.FragmentActivity
import android.support.v4.view.ViewPager
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.cart.FooterCartView
import com.intermarche.moninter.utils.bindView

class DeliveryMethodsLayoutManager(private val context: FragmentActivity, actionCart: () -> Unit) {

    private val viewpager by context.bindView<ViewPager>(R.id.delivery_methods_viewpager)
    private val tabLayout by context.bindView<TabLayout>(R.id.delivery_methods_tablayout)
    val footerView: FooterCartView = FooterCartView(context.findViewById(id.shopping_cart_footer),
                                                    string.delivery_cart_footer_next_action,
                                                    actionCart)

    fun initView(deliveryMethodsList: List<Int>, singleMode: Boolean) {
        if (singleMode) {
            initiateSingleTabMode(deliveryMethodsList[0])
        } else {
            viewpager.adapter = DeliveryMethodsFragmentPagerAdapter(context, context.supportFragmentManager, deliveryMethodsList)
            tabLayout.setupWithViewPager(viewpager)
        }
    }

    private fun initiateSingleTabMode(deliveryModeRes: Int) {
        tabLayout.visibility = View.GONE
        context.supportFragmentManager
                .beginTransaction()
                .add(id.delivery_methods_single_mode_stub,
                     DeliveryMethodsFragmentPagerAdapter.getFragment(deliveryModeRes), DeliveryMethodsActivity.TAG)
                .disallowAddToBackStack()
                .commit()
    }

    fun addOnTabSelectedListener(deliveryMethodsActivity: DeliveryMethodsActivity) = tabLayout.addOnTabSelectedListener(deliveryMethodsActivity)
    fun removeOnTabSelectedListener(deliveryMethodsActivity: DeliveryMethodsActivity) = tabLayout.removeOnTabSelectedListener(deliveryMethodsActivity)
}