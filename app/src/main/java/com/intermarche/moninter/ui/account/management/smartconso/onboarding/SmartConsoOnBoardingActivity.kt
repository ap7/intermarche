package com.intermarche.moninter.ui.account.management.smartconso.onboarding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.google.android.material.tabs.TabLayoutMediator
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_TUTO_BETA_SMART_CONSO
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_TUTO_SCROLL_SMART_CONSO
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_TUTO_THEMES_SMART_CONSO
import com.intermarche.moninter.databinding.SmartConsoOnBoardingActivityBinding
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.management.smartconso.BaseSmartConsoActivity
import com.intermarche.moninter.ui.account.management.smartconso.form.ConsoMieuxPrefsActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import timber.log.Timber

class SmartConsoOnBoardingActivity :
    BaseSmartConsoActivity(R.layout.smart_conso_on_boarding_activity) {

    private val binding by bind<SmartConsoOnBoardingActivityBinding>(R.id.smart_conso_onboarding)
    @Inject
    lateinit var factory: SmartConsoOnBoardingViewModelFactory
    val viewModel by viewModels<SmartConsoOnBoardingViewModel> { factory }
    var adapter: SmartConsoOnBoardingAdapter? = null

    private val onPageChangeCallback: OnPageChangeCallback = object : OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            sendScreenTag()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        binding.model = viewModel
        initToolbar()
        displayUpAsBack(true)
        adapter = SmartConsoOnBoardingAdapter(this@SmartConsoOnBoardingActivity)
        with(binding.pager) {
            adapter = this@SmartConsoOnBoardingActivity.adapter
            sendScreenTag()
            clipToPadding = false
            clipChildren = false
            offscreenPageLimit = adapter?.itemCount ?: 3
            binding.pager.setPageTransformer(
                MarginPageTransformer(
                    this@SmartConsoOnBoardingActivity.convertDpToPixel(
                        8
                    )
                )
            )
            TabLayoutMediator(binding.indicator, binding.pager) { tab, _ ->
                tab.select()
            }.attach()
        }

        viewModel.nextClicked.observe(
            this,
            Observer {
                val nextPosition = binding.pager.currentItem + 1
                if (nextPosition < (binding.pager.adapter?.itemCount ?: 0)) {
                    binding.pager.currentItem = nextPosition
                } else {
                    goToQuestionnaire()
                }
            }
        )
        viewModel.skipClicked.observe(
            this,
            Observer {
                goToQuestionnaire()
            }
        )
    }

    private fun goToQuestionnaire() {
        goTo(
            SmartConsoPreferencesQuestionnaireActivity.createIntent(
                this,
                smartConsoPreferences = (
                    intent.getParcelableExtra(
                        SmartConsoPreferencesQuestionnaireActivity.SMART_CONSO_PREFERENCES_KEY
                    ) as? SmartConsoPreferences
                    )
            )
        )
        finish()
    }

    override fun sendScreenTag() {
        binding.pager.currentItem?.let {
            adapter?.getItem(it)?.screenName?.let { screenName ->
                Timber.e("tag screen tuto $screenName")
                tagManager.tagScreenView(screenName)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.pager.registerOnPageChangeCallback(onPageChangeCallback)
    }

    override fun onPause() {
        super.onPause()
        binding.pager.unregisterOnPageChangeCallback(onPageChangeCallback)
    }

    /* ***************** */
/*       Static      */
/* ***************** */

    companion object {
        fun createIntent(source: Context, smartConsoPreferences: SmartConsoPreferences?): Intent {
            return if (FeatureFlippingConfig.isConsomieuxFormV2Enabled()) {
                source.intentFor<ConsoMieuxPrefsActivity>().apply {
                    putExtra(
                        SmartConsoPreferencesQuestionnaireActivity.SMART_CONSO_PREFERENCES_KEY,
                        smartConsoPreferences
                    )
                }
            } else {
                source.intentFor<SmartConsoOnBoardingActivity>().apply {
                    putExtra(
                        SmartConsoPreferencesQuestionnaireActivity.SMART_CONSO_PREFERENCES_KEY,
                        smartConsoPreferences
                    )
                }
            }
        }
    }
}

class SmartConsoOnBoardingAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {
    private val fragments: List<ONBARDING_FRAGEMENT> =
        listOf(BETA, SCROLL, SHAKE, THEMES).filter { it.enabled }

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment {
        return SmartConsoOnBoardingFragment.newInstance(fragments[position].layout)
    }

    fun getItem(position: Int) = fragments[position]
}

sealed class ONBARDING_FRAGEMENT(
    val layout: Int,
    val screenName: String?,
    val enabled: Boolean = true
)

object BETA : ONBARDING_FRAGEMENT(
    layout = R.layout.smart_conso_beta_onboarding_fragment,
    screenName = SCREEN_TUTO_BETA_SMART_CONSO
)

object SHAKE :
    ONBARDING_FRAGEMENT(layout = R.layout.smart_conso_shake_onboarding_fragment, screenName = null)

object SCROLL : ONBARDING_FRAGEMENT(
    layout = R.layout.smart_conso_scroll_layout,
    screenName = SCREEN_TUTO_SCROLL_SMART_CONSO
)

object THEMES : ONBARDING_FRAGEMENT(
    layout = R.layout.smart_conso_themes_layout,
    screenName = SCREEN_TUTO_THEMES_SMART_CONSO
)
