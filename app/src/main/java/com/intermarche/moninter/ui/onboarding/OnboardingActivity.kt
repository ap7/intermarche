package com.intermarche.moninter.ui.onboarding

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.PDMData
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_FOUR
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_ONE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_THREE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_STEP_TWO
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_UPDATE_STEP_ONE
import com.intermarche.moninter.databinding.OnboardingActivityBinding
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates.PageTemplate
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.utils.*
import com.pixelcan.inkpageindicator.InkPageIndicator
import java.util.ArrayList


class OnboardingActivity : PagerViewBaseActivity(R.layout.onboarding_activity) {
    override var id: Int? = R.id.onboarding_pager
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_STEP_ONE, SCREEN_EVENT_STEP_TWO, SCREEN_EVENT_STEP_THREE, SCREEN_EVENT_STEP_FOUR)

    companion object {
        fun createIntent(source: Activity, isUpdate : Boolean, templatesList : List<PageTemplate>) = source.intentFor<OnboardingActivity>().apply {
            putParcelableArrayListExtra(ONBOARDING_TEMPLATES, templatesList.toJavaArrayList())
            putExtra(ONBOARDING_UPDATE, isUpdate)
        }

        const val SHOW_ON_BOARDING_REQUEST = 1300
        const val ONBOARDING_TEMPLATES = "ONBOARDING_TEMPLATES"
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
            val templates = intent.extras?.getParcelableArrayList<PageTemplate>(ONBOARDING_TEMPLATES)!!
            val isUpdate = intent.extras?.getBoolean(ONBOARDING_UPDATE, false) ?: false
            if (isUpdate) {
                screenNamesList = listOf(SCREEN_EVENT_UPDATE_STEP_ONE)
            }
            val dataset = getDatasetFromState(templates, isUpdate)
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
                        putExtra(ONBOARDING_REDIRECTION_KEY, it.dataId)
                    }
                    setResult(RESULT_OK, intentRedirection)
                    finish()
                }
            }
        })
        viewModel.updateCurrentPosition(0)
    }

    private fun getDatasetFromState(templates: ArrayList<PageTemplate>, isUpdate: Boolean): List<OnBoardingFragmentViewHolder> {
        return arrayListOf<OnBoardingFragmentViewHolder>().apply {
            templates.map {
                add(OnBoardingFragmentViewHolder(it.image, it.title, it.description, it.firstCta, it.secondCta, isUpdate))
            }
        }
    }
}

class OnboardingFragmentPagerAdapter(val context: Context, fragmentManager: FragmentManager, private val steps: List<OnBoardingFragmentViewHolder>) : BaseFragmentPagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment = OnboardingFragment.newInstance(steps[position])
    override fun getCount() = steps.size
}
