package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager.PDMData.SCREEN_EVENT_PARTICULAR_STEP
import com.intermarche.moninter.data.analytics.TagManager.PDMData.SCREEN_EVENT_PROFESSIONAL_STEP
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class SignUpTypeActivity : SignUpFlowActivity(R.layout.signup_type_activity), OnTabSelectedListener {
    override var id: Int? = R.id.signup_identity_viewpager
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_PARTICULAR_STEP, SCREEN_EVENT_PROFESSIONAL_STEP)

    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpTypeActivity>()
    }

    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject override lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        pagerView?.adapter = SignUpTypeFragmentPagerAdapter(this@SignUpTypeActivity, supportFragmentManager)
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

    override fun onBackPressed() {
        tagManager.sendAccountCreationAborted()
        super.onBackPressed()
    }

    override fun onSupportNavigateUp(): Boolean {
        tagManager.sendAccountCreationAborted()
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
