package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_PARTICULAR_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_PROFESSIONAL_STEP
import com.intermarche.moninter.domain.account.ManageAuthSuccessUseCase
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class SignUpTypeActivity :
    SignUpFlowActivity(R.layout.signup_type_activity),
    OnTabSelectedListener {
    override var id: Int? = R.id.signup_identity_viewpager
    override var screenNamesList: List<String>? =
        listOf(SCREEN_EVENT_PARTICULAR_STEP, SCREEN_EVENT_PROFESSIONAL_STEP)

    companion object {
        private const val MINIMAL_INFO_KEY = "MINIMAL_INFO_KEY"
        fun createIntent(source: Context) = source.intentFor<SignUpTypeActivity>()

        fun createIntent(
            source: Context,
            minimalAccountInfo: ManageAuthSuccessUseCase.MinimalAccountInfo
        ) =
            source.intentFor<SignUpTypeActivity>().apply {
                putExtra(MINIMAL_INFO_KEY, minimalAccountInfo)
            }
    }

    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject
    override lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        intent.parcelable<ManageAuthSuccessUseCase.MinimalAccountInfo>(MINIMAL_INFO_KEY)?.let {
            viewModel.shouldResetSignUpFlow = false
            viewModel.isSocialAccountCompletion = true
            viewModel.form.email = it.email
            viewModel.form.firstName = it.firstName
            viewModel.form.lastName = it.lastName
        }
        super.onCreate(savedInstanceState)
        pagerView?.adapter =
            SignUpTypeFragmentPagerAdapter(this@SignUpTypeActivity, supportFragmentManager)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        tabLayout.setupWithViewPager(pagerView)
    }

    override fun onResume() {
        super.onResume()
        sendDisplayTag()
        tabLayout.addOnTabSelectedListener(this)
    }

    override fun onPause() {
        super.onPause()
        tabLayout.removeOnTabSelectedListener(this)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onTabSelected(tab: Tab) {
        viewModel.form.isPro = tab.position == 1
        sendDisplayTag()
    }

    override fun onTabReselected(tab: Tab) {
    }

    override fun onTabUnselected(tab: Tab) {
    }

    private fun sendDisplayTag() {
        tagManager.apply { if (tabLayout.selectedTabPosition == 1) sendStep1ProAccountCreationViewTag() else sendPartAccountCreationPartViewTag() }
    }
}
