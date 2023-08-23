package com.intermarche.moninter.ui.onboarding

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.OnboardingActivityBinding
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates.PageTemplate
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.toJavaArrayList
import kotlinx.coroutines.launch
import javax.inject.Inject

class OnboardingActivity : PagerViewBaseActivity(R.layout.onboarding_activity) {
    override var id: Int? = R.id.onboarding_pager
    override var screenNamesList: List<String>? = emptyList()

    companion object {
        fun createIntent(context: Context, isUpdate: Boolean, templatesList: List<PageTemplate>) =
            context.intentFor<OnboardingActivity>().apply {
                putParcelableArrayListExtra(ONBOARDING_TEMPLATES, templatesList.toJavaArrayList())
                putExtra(ONBOARDING_UPDATE, isUpdate)
            }

        const val ONBOARDING_TEMPLATES = "ONBOARDING_TEMPLATES"
        const val ONBOARDING_UPDATE = "onboarding_update"
    }

    private val pagerIndicator by bindView<TabLayout>(R.id.onboarding_indicator)

    @Inject
    lateinit var factory: OnboardingViewModelFactory
    private val viewModel by viewModels<OnboardingViewModel> { factory }

    private val bindings by bind<OnboardingActivityBinding>(R.id.container_onboarding)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        val templates =
            intent.extras?.getParcelableArrayList<PageTemplate>(ONBOARDING_TEMPLATES)!!
        val isUpdate = intent.extras?.getBoolean(ONBOARDING_UPDATE, false) ?: false
        setupViewPager(templates, isUpdate)
        viewModel.actionLiveData.observe(
            this,
            Observer {
                when (it) {
                    OnboardingActions.FINISH -> {
                        lifecycleScope.launch {
                            viewModel.isLoading.set(true)
                            viewModel.dontShowInstallOnBoardingNextTime()
                            if (viewModel.isFreshVisitor()) {
                                goTo(WelcomeActivity.createIntent(this@OnboardingActivity))
                            } else {
                                goTo(HomeActivity.createIntent(this@OnboardingActivity))
                            }
                            viewModel.isLoading.set(false)
                        }
                        finish()
                    }

                    OnboardingActions.NEXT -> {
                        pagerView?.apply {
                            currentItem++
                        }
                    }

                    OnboardingActions.REDIRECTION -> {
                        lifecycleScope.launch {
                            viewModel.isLoading.set(true)
                            val redirectUri = it.dataId
                            if (viewModel.isFreshVisitor()) {
                                HomeActivity.redirectionNeeded = it.dataId
                                goTo(WelcomeActivity.createIntent(this@OnboardingActivity))
                            } else {
                                redirect(Uri.parse(redirectUri))
                            }
                            viewModel.isLoading.set(false)
                            finish()
                        }
                    }

                    else -> {
                        // No thing to do
                    }
                }
            },
        )
    }

    private fun setupViewPager(
        templates: ArrayList<OnboardingTemplates.PageTemplate>,
        isUpdate: Boolean,
    ) {
        pagerView?.apply {
            lifecycleScope.launch {
                screenNamesList = templates.mapNotNull { it.gaScreenName }
                val dataset = viewModel.getDatasetFromState(templates, isUpdate)
                adapter = OnboardingFragmentPagerAdapter(
                    this@OnboardingActivity,
                    supportFragmentManager,
                    dataset,
                )

                addOnPageChangeListener(object : OnPageChangeListener {
                    override fun onPageScrollStateChanged(state: Int) {}
                    override fun onPageScrolled(
                        position: Int,
                        positionOffset: Float,
                        positionOffsetPixels: Int,
                    ) {
                    }

                    override fun onPageSelected(position: Int) {
                        viewModel.updateCurrentPosition(position)
                    }
                })
                pagerIndicator.setupWithViewPager(this@apply)
            }
        }
    }
}

class OnboardingFragmentPagerAdapter(
    val context: Context,
    fragmentManager: FragmentManager,
    private val steps: List<OnBoardingFragmentViewHolder>,
) : BaseFragmentPagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment = OnboardingFragment.newInstance(steps[position])
    override fun getCount() = steps.size
}
