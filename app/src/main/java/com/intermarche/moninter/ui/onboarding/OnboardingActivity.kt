package com.intermarche.moninter.ui.onboarding

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_FOUR
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_ONE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_THREE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_TWO
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_UPDATE_STEP_ONE
import com.intermarche.moninter.databinding.BilanSpendableActivityBinding
import com.intermarche.moninter.databinding.OnboardingActivityBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSpendableViewModel
import com.intermarche.moninter.ui.account.consomieux.BilanConsoSpendableViewModelFactory
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.*
import com.pixelcan.inkpageindicator.InkPageIndicator
import javax.inject.Inject


class OnboardingActivity : PagerViewBaseActivity(R.layout.onboarding_activity) {
    override var id: Int? = R.id.onboarding_pager
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_STEP_ONE, SCREEN_EVENT_STEP_TWO, SCREEN_EVENT_STEP_THREE, SCREEN_EVENT_STEP_FOUR)

    companion object {
        fun createIntent(source: Activity, update: Boolean = false) = source.intentFor<OnboardingActivity>().apply {
            putExtra(ONBOARDING_UPDATE, update)
        }

        const val SHOW_ON_BOARDING_REQUEST = 1300
        const val ONBOARDING_UPDATE = "onboarding_update"
        const val ONBOARDING_REDIRECTION_KEY = "onboarding_redirection"
    }

    private val pagerIndicator by bindView<InkPageIndicator>(R.id.onboarding_indicator)

    private val factory = OnboardingViewModelFactory()
    private val viewModel by viewModels<OnboardingViewModel> { factory }

    private val bindings by bind<OnboardingActivityBinding>(R.id.container_onboarding)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        pagerView?.apply {
            val update = (intent.extras?.getBoolean(ONBOARDING_UPDATE, false) ?: false) && FeatureFlippingConfig.isOnboardingUpdateEnabled()
            if (update) {
                screenNamesList = listOf(SCREEN_EVENT_UPDATE_STEP_ONE)
            }

            val dataset = getDatasetFromState(update)
            viewModel.dataset.addAll(dataset)
            adapter = OnboardingFragmentPagerAdapter(this@OnboardingActivity, supportFragmentManager, dataset)

            addOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrollStateChanged(state: Int) {}
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

                override fun onPageSelected(position: Int) {
                    viewModel.updateCurrentPosition(position)
                }
            })
            pagerIndicator.setViewPager(pagerView)
        }

        viewModel.actionLiveData.observe(this, Observer {
            when (it) {
                OnboardingActions.FINISH -> {
                    finish()
                }
                OnboardingActions.NEXT -> {
                    pagerView?.apply {
                        currentItem++
                    }
                }
                OnboardingActions.REDIRECTION -> {
                    val intentRedirection = Intent()
                    intentRedirection.apply {
                        putExtra(ONBOARDING_REDIRECTION_KEY, getString(it.dataId))
                    }
                    setResult(RESULT_OK, intentRedirection)
                    finish()
                }
            }
        })
        viewModel.updateCurrentPosition(0)
    }

    fun getDatasetFromState(update: Boolean): List<OnBoardingFragmentViewModel> {
        return if (!update) {
            arrayListOf<OnBoardingFragmentViewModel>().apply {
                add(OnBoardingFragmentViewModel(R.drawable.img_onboarding_step1, R.string.onboarding_step1_title, R.string.onboarding_step1_text))
                add(OnBoardingFragmentViewModel(R.drawable.img_onboarding_step2, R.string.onboarding_step2_title, R.string.onboarding_step2_text))
                add(OnBoardingFragmentViewModel(R.drawable.img_onboarding_step3, R.string.onboarding_step3_title, R.string.onboarding_step3_text))
                add(OnBoardingFragmentViewModel(R.drawable.img_onboarding_step4, R.string.onboarding_step4_title, R.string.onboarding_step4_text))
            }
        } else {
            arrayListOf<OnBoardingUpdateFragmentViewModel>().apply {
                add(OnBoardingUpdateFragmentViewModel(R.drawable.ic_img_onboarding_update_step1, R.string.onboarding_update_step1_title, R.string.onboarding_update_step1_text,
                        ctaText = R.string.onboarding_update_step1_cta, ctaDeeplink = R.string.onboarding_update_step1_cta_deeplink))
            }
        }
    }
}

class OnboardingFragmentPagerAdapter(val context: Context, fragmentManager: FragmentManager, private val steps: List<OnBoardingFragmentViewModel>) : BaseFragmentPagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment = OnboardingFragment.newInstance(steps[position])
    override fun getCount() = steps.size
}
