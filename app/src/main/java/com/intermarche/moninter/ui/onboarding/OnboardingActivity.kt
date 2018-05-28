package com.intermarche.moninter.ui.onboarding

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.support.v4.view.ViewPager.OnPageChangeListener
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.pixelcan.inkpageindicator.InkPageIndicator
import javax.inject.Inject


class OnboardingActivity: BaseActivity(R.layout.onboarding_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<OnboardingActivity>()

    }

    //================================================
    // Fields
    //================================================

    private val pager by bindView<ViewPager>(R.id.onboarding_pager)
    private val pagerIndicator by bindView<InkPageIndicator>(R.id.onboarding_indicator)
    private val actionButton by bindView<Button>(R.id.onboarding_action_button)
    private val skipButton by bindView<Button>(R.id.onboarding_skip_button)

    @Inject lateinit var viewModel: OnboardingViewModel

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        pager.apply {
            adapter = OnboardingFragmentPagerAdapter(this@OnboardingActivity, supportFragmentManager)
            addOnPageChangeListener(object: OnPageChangeListener{
                override fun onPageScrollStateChanged(state: Int) {
                }

                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                    if (isLastElement(position)) {
                        skipButton.hide(true)
                        actionButton.apply {
                            text = getString(R.string.onboarding_cta_done)
                            setOnClickListener {
                                finish()
                                viewModel.updateShouldShowOnboardingNextTime(false)
                            }
                        }
                    }
                    else {
                        skipButton.show(true)
                        actionButton.apply {
                            text = getString(R.string.onboarding_cta_next)
                            setOnClickListener { pager.currentItem++ }
                        }
                    }
                    title = pager.adapter.getPageTitle(position)
                }
            })
        }
        actionButton.setOnClickListener { pager.currentItem++ }
        skipButton.setOnClickListener {
            viewModel.updateShouldShowOnboardingNextTime(true)
            finish()
        }
        pagerIndicator.setViewPager(pager)
        title = pager.adapter.getPageTitle(pager.currentItem)
    }

    private fun isLastElement(position: Int) = position == pager.adapter.count - 1
}

class OnboardingFragmentPagerAdapter(val context: Context, fragmentManager: FragmentManager): FragmentPagerAdapter(fragmentManager) {

    private val steps = intArrayOf(R.string.onboarding_step1_toolbar_title, R.string.onboarding_step2_toolbar_title, R.string.onboarding_step3_toolbar_title, R.string.onboarding_step4_toolbar_title)

    override fun getItem(position: Int): Fragment = OnboardingFragment.newInstance(position)

    override fun getCount() = steps.size

    override fun getPageTitle(position: Int) = context.getString(steps[position])!!

}
