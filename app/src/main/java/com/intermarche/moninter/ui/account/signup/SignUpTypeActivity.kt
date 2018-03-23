package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.support.v4.view.ViewPager
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendPartAccountCreationPartViewTag
import com.intermarche.moninter.tools.analytics.sendStep1ProAccountCreationViewTag
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class SignUpTypeActivity : SignUpFlowActivity(R.layout.signup_type_activity), OnTabSelectedListener {

    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpTypeActivity>()
    }

    private val viewpager by bindView<ViewPager>(R.id.signup_identity_viewpager)
    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject override lateinit var viewModel: SignUpViewModel
    @Inject lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewpager.adapter = SignUpTypeFragmentPagerAdapter(this, supportFragmentManager)
        tabLayout.setupWithViewPager(viewpager)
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

    override fun onSupportNavigateUp() = finish().let { true }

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
