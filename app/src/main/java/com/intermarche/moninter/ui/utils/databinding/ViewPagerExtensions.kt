package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.BindingAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

@BindingAdapter("indicator")
fun bindIndicator(viewPager: ViewPager2, tabLayout: TabLayout) {
    if (viewPager.adapter == null) return
    TabLayoutMediator(tabLayout, viewPager) { _, _ ->
    }.attach()
}

@BindingAdapter("app:onPageChangeListener")
fun bindOnPageChangeListener(
    viewPager: ViewPager2,
    onPageChangeListener: ViewPager2.OnPageChangeCallback,
) {
    viewPager.unregisterOnPageChangeCallback(onPageChangeListener)
    viewPager.registerOnPageChangeCallback(onPageChangeListener)
}
