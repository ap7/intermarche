package com.intermarche.moninter.ui

import android.os.Bundle
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener

abstract class PagerViewBaseActivity(
    layoutId: Int = 0,
    needReWording: Boolean = true,
    remoteConfigFetchEnabled: Boolean = false
) : BaseActivity(layoutId, needReWording, remoteConfigFetchEnabled) {
    var pagerView: ViewPager? = null
    abstract var id: Int?

    // Add class name in the list when there is no pager view in the activity.
    abstract var screenNamesList: List<String>?

    private var currentPagerItemPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pagerView = id?.let { findViewById(it) }
        pagerView?.apply {
            addOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrollStateChanged(state: Int) {
                }

                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                    currentPagerItemPosition = position
                    sendScreenTag()
                }
            })
        }
    }

    override fun sendScreenTag() {
        val name = screenNamesList?.getOrNull(currentPagerItemPosition)
        name?.let { tagManager.tagScreenView(this, it) }
    }
}
