package com.intermarche.moninter.ui.onboarding

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_FOUR
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_ONE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_THREE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_TWO
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.pixelcan.inkpageindicator.InkPageIndicator
import javax.inject.Inject


class OnboardingActivity : PagerViewBaseActivity(R.layout.onboarding_activity) {
    override var id: Int? = R.id.onboarding_pager
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_STEP_ONE, SCREEN_EVENT_STEP_TWO, SCREEN_EVENT_STEP_THREE, SCREEN_EVENT_STEP_FOUR)

    companion object {
        fun createIntent(source: Activity) = source.intentFor<OnboardingActivity>()
        const val SHOW_ON_BOARDING_REQUEST = 1300
    }

    //================================================
    // Fields
    //================================================

    private val pagerIndicator by bindView<InkPageIndicator>(R.id.onboarding_indicator)
    private val actionButton by bindView<Button>(R.id.onboarding_action_button)
    private val skipButton by bindView<Button>(R.id.onboarding_skip_button)

    @Inject lateinit var viewModel: OnboardingViewModel

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        pagerView?.apply {
            adapter = OnboardingFragmentPagerAdapter(this@OnboardingActivity, supportFragmentManager)
            addOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrollStateChanged(state: Int) {
                }

                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                    if (isLastElement(position)) {
                        skipButton.hide(true)
                        actionButton.apply {
                            wording = getString(R.string.onboarding_cta_done)
                            setOnClickListener {
                                finish()
                            }
                        }
                    } else {
                        skipButton.show(true)
                        actionButton.apply {
                            wording = getString(R.string.onboarding_cta_next)
                            setOnClickListener {
                                pagerView?.let {
                                    it.currentItem++
                                }
                            }
                        }
                    }
                }
            })
            actionButton.setOnClickListener {
                pagerView?.let {
                    it.currentItem++
                }
            }
            skipButton.setOnClickListener { finish() }
            pagerIndicator.setViewPager(pagerView)
        }
    }

    private fun isLastElement(position: Int) = position == pagerView?.adapter!!.count - 1
}

class OnboardingFragmentPagerAdapter(val context: Context, fragmentManager: FragmentManager) : BaseFragmentPagerAdapter(fragmentManager) {

    val step1 = OnBoardingFragmentViewModel(R.drawable.img_onboarding_step1, R.string.onboarding_step1_title, R.string.onboarding_step1_text)
    val step2 = OnBoardingFragmentViewModel(R.drawable.img_onboarding_step2, R.string.onboarding_step2_title, R.string.onboarding_step2_text)
    val step3 = OnBoardingFragmentViewModel(R.drawable.img_onboarding_step3, R.string.onboarding_step3_title, R.string.onboarding_step3_text)
    val step4 = OnBoardingFragmentViewModel(R.drawable.img_onboarding_step4, R.string.onboarding_step4_title, R.string.onboarding_step4_text)
    val steps = listOf(step1, step2, step3, step4)
    override fun getItem(position: Int): Fragment = OnboardingFragment.newInstance(steps[position])

    override fun getCount() = steps.size
}
