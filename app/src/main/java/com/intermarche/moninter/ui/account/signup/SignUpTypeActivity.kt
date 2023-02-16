package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_PARTICULAR_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_PROFESSIONAL_STEP
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegate
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegateImpl
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class SignUpTypeActivity :
    SignUpFlowActivity(R.layout.signup_type_activity),
    OnTabSelectedListener,
    SocialAccountSignoutDelegate by SocialAccountSignoutDelegateImpl() {
    override var id: Int? = R.id.signup_identity_viewpager
    override var screenNamesList: List<String>? =
        listOf(SCREEN_EVENT_PARTICULAR_STEP, SCREEN_EVENT_PROFESSIONAL_STEP)

    companion object {
        private const val IS_ACCOUNT_INCOMPLETE_FLOW_KEY = "IS_ACCOUNT_INCOMPLETE_FLOW_KEY"
        private const val IS_FROM_STORE_LOC_KEY = "IS_FROM_STORE_LOC_KEY"
        fun createIntent(source: Context) = source.intentFor<SignUpTypeActivity>()

        fun createIntent(
            source: Context,
            isAccountIncompleteFlow: Boolean = false,
            isFromStoreLoc: Boolean = false
        ) = source.intentFor<SignUpTypeActivity>().apply {
            putExtra(IS_ACCOUNT_INCOMPLETE_FLOW_KEY, isAccountIncompleteFlow)
            putExtra(IS_FROM_STORE_LOC_KEY, isFromStoreLoc)
        }
    }

    private var isAccountIncompleteFlow = false
    private var isFromStoreLoc = false
    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            manageBackPress()
        }
    }
    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject
    override lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        checkAccountIncompleteFlow()
        super.onCreate(savedInstanceState)
        pagerView?.adapter =
            SignUpTypeFragmentPagerAdapter(this@SignUpTypeActivity, supportFragmentManager)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        tabLayout.setupWithViewPager(pagerView)
    }

    private fun checkAccountIncompleteFlow() {
        isAccountIncompleteFlow = intent.getBooleanExtra(IS_ACCOUNT_INCOMPLETE_FLOW_KEY, false)
        isFromStoreLoc = intent.getBooleanExtra(IS_FROM_STORE_LOC_KEY, false)
        if (isAccountIncompleteFlow) {
            viewModel.shouldResetSignUpFlow = false
            viewModel.isSocialAccountCompletion = true
            viewModel.fillFormWithAccountInfo()
            setTitle(R.string.account_incomplete_title)
            onBackPressedDispatcher.addCallback(this, backPressedCallback)
        } else setTitle(R.string.signup_type_title)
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
        manageBackPress()
        return true
    }

    private fun manageBackPress() {
        if (isAccountIncompleteFlow) {
            if (isFromStoreLoc) finish() else handleSocialAccountSignOutPopup(this, true)
        } else finish()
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
