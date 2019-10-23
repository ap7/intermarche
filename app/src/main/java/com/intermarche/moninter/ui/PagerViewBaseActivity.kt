package com.intermarche.moninter.ui

import android.os.Bundle
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener

abstract class PagerViewBaseActivity(layoutId: Int = 0) : BaseActivity(layoutId) {
    lateinit var pagerView: ViewPager
    abstract var id: Int
    abstract var pagerAdapter: PagerAdapter
    abstract var screenNamesList: List<String>
    abstract var listener: PagerListener

    private var currentPagerItemPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pagerView = findViewById(id)
        pagerView.apply {
            adapter = pagerAdapter
            addOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrollStateChanged(state: Int) {
                    listener.onPageScrollStateChanged(state)
                }

                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                    listener.onPageScrolled(position, positionOffset, positionOffsetPixels)
                }

                override fun onPageSelected(position: Int) {
                    listener.onPageSelected(position)
                    currentPagerItemPosition = position
                    sendScreenTag()
                }
            })
        }
    }

    override fun sendScreenTag() {
        val name = screenNamesList[currentPagerItemPosition]
        tagManager.tagScreenView(this, name)
    }

    interface PagerListener {
        fun onPageScrollStateChanged(state: Int)
        fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int)
        fun onPageSelected(position: Int)
    }
}