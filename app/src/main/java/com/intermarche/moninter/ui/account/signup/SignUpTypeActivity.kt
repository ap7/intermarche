package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity.Companion.SCREEN_EVENT_PARTICULAR_STEP
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity.Companion.SCREEN_EVENT_PROFESSIONAL_STEP
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class SignUpTypeActivity : SignUpFlowActivity(R.layout.signup_type_activity), OnTabSelectedListener {

    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpTypeActivity>()
        const val SCREEN_EVENT_PROFESSIONAL_STEP = "creation_compte_identifiants_professionnel"
        const val SCREEN_EVENT_PARTICULAR_STEP = "creation_compte_identifiants_particulier"
    }

    private val viewpager by bindView<ViewPager>(R.id.signup_identity_viewpager)
    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject override lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        tagManager.tagScreenView(this@SignUpTypeActivity, SCREEN_EVENT_PARTICULAR_STEP)

        viewpager.apply {
            adapter = SignUpTypeFragmentPagerAdapter(this@SignUpTypeActivity, supportFragmentManager)
            addOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrollStateChanged(state: Int) {
                }

                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                    //Send screen event.
                    val step = (adapter as SignUpTypeFragmentPagerAdapter).forms[position]
                    tagManager.tagScreenView(this@SignUpTypeActivity, step.toEventName())
                }
            })
        }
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

private fun Int.toEventName(): String {
    return when (this) {
        R.string.signup_identity_form_pro_title -> SCREEN_EVENT_PROFESSIONAL_STEP
        R.string.signup_identity_form_part_title -> SCREEN_EVENT_PARTICULAR_STEP
        else -> throw Exception("must update step name or verify steps!!")
    }
}
