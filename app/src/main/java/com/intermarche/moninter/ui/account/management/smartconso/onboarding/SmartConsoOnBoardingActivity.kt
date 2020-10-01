package com.intermarche.moninter.ui.account.management.smartconso.onboarding

import android.content.Context
import android.os.Bundle
import android.transition.Fade
import android.transition.TransitionManager
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_TUTO_BETA_SMART_CONSO
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_TUTO_SCROLL_SMART_CONSO
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_TUTO_THEMES_SMART_CONSO
import com.intermarche.moninter.databinding.SmartConsoBetaOnboardingFragmentBinding
import com.intermarche.moninter.databinding.SmartConsoOnBoardingActivityBinding
import com.intermarche.moninter.databinding.SmartConsoScrollLayoutBinding
import com.intermarche.moninter.databinding.SmartConsoThemesLayoutBinding
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.smart_conso_on_boarding_activity.*
import timber.log.Timber
import javax.inject.Inject

class SmartConsoOnBoardingActivity : BaseActivity(R.layout.smart_conso_on_boarding_activity) {

    private val binding by bind<SmartConsoOnBoardingActivityBinding>(R.id.smart_conso_onboarding)

    @Inject
    lateinit var factory: SmartConsoOnBoardingViewModelFactory
    val viewModel by viewModels<SmartConsoOnBoardingViewModel> { factory }
    var adapter: SmartConsoOnBoardingAdapter? = null
    val numberOfSlides = if (LocalFeatureFlipping.isSmartConsoQuestionnaireBetaEnabled()) 3 else 2
    private val onPageChangeCallback: OnPageChangeCallback = object : OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            var needUpdate = true
            super.onPageSelected(position)
            viewModel.skipVisible.set(position < (numberOfSlides - 1))
            sendScreenTag()
            adapter?.getItem(position)?.let {
                if (it is BETA) {
                    smart_conso_onboarding.setBackgroundResource(R.drawable.bg_smart_conso_beta)
                    needUpdate = true
                } else {
                    if (needUpdate) {
                        smart_conso_onboarding.setBackgroundResource(R.drawable.bg_smart_conso_recap_title)
                    } else {
                        needUpdate = false
                    }
                }
            }
        }

    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        binding.model = viewModel
        initToolbar()
        displayUpAsBack(true)
        adapter = SmartConsoOnBoardingAdapter(this@SmartConsoOnBoardingActivity)
        with(pager) {
            adapter = this@SmartConsoOnBoardingActivity.adapter
            sendScreenTag()
            clipToPadding = false
            clipChildren = false
            offscreenPageLimit = numberOfSlides
            pager.setPageTransformer(MarginPageTransformer(this@SmartConsoOnBoardingActivity.convertDpToPixel(8)))
            indicator.setViewPager2(pager)
        }

        viewModel.nextClicked.observe(this, Observer {
            val nextPosition = pager.currentItem + 1
            if (nextPosition < (pager?.adapter?.itemCount ?: 0)) {
                pager.currentItem = nextPosition
            } else {
                goTo(SmartConsoPreferencesQuestionnaireActivity.createIntent(this, smartConsoPreferences = null))
                finish()
            }
        })
        viewModel.skipClicked.observe(this, Observer {
            goTo(SmartConsoPreferencesQuestionnaireActivity.createIntent(this, smartConsoPreferences = null))
            finish()
        })
    }

    override fun sendScreenTag() {
        pager?.currentItem?.let {
            adapter?.getItem(it)?.screenName?.let { screenName ->
                Timber.e("tag screen tuto $screenName")
                tagManager.tagScreenView(this@SmartConsoOnBoardingActivity, screenName)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        pager.registerOnPageChangeCallback(onPageChangeCallback)

    }

    override fun onPause() {
        super.onPause()
        pager.unregisterOnPageChangeCallback(onPageChangeCallback)

    }

    /* ***************** */
/*       Static      */
/* ***************** */

    companion object {
        fun createIntent(source: Context) = source.intentFor<SmartConsoOnBoardingActivity>()
    }
}

class SmartConsoOnBoardingAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {
    private val fragments: List<ONBARDING_FRAGEMENT> = if (LocalFeatureFlipping.isSmartConsoQuestionnaireBetaEnabled()) listOf(BETA, SCROLL, THEMES) else listOf(SCROLL, THEMES)
    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment {
        return SmartConsoOnBoardingFragment(fragments[position].layout)
    }

    fun getItem(position: Int) = fragments[position]

}

sealed class ONBARDING_FRAGEMENT(val layout: Int, val screenName: String)
object BETA : ONBARDING_FRAGEMENT(layout = R.layout.smart_conso_beta_onboarding_fragment, screenName = SCREEN_TUTO_BETA_SMART_CONSO)
object SCROLL : ONBARDING_FRAGEMENT(layout = R.layout.smart_conso_scroll_layout, screenName = SCREEN_TUTO_SCROLL_SMART_CONSO)
object THEMES : ONBARDING_FRAGEMENT(layout = R.layout.smart_conso_themes_layout, screenName = SCREEN_TUTO_THEMES_SMART_CONSO)





