package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import androidx.viewpager.widget.ViewPager
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.SignUpFlowActivity
import com.intermarche.moninter.ui.account.signup.SignUpViewModel
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class CheckoutSignUpTypeActivity : SignUpFlowActivity(R.layout.signup_type_activity), OnTabSelectedListener {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CheckoutSignUpTypeActivity>().apply {
            addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT)
        }
    }

    private val viewpager by bindView<ViewPager>(R.id.signup_identity_viewpager)
    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject override lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewpager.adapter = CheckoutSignUpTypeFragmentPagerAdapter(this, supportFragmentManager)
        tabLayout.setupWithViewPager(viewpager)
    }

    override fun onResume() {
        super.onResume()
        tabLayout.addOnTabSelectedListener(this)
    }

    override fun onPause() {
        super.onPause()
        tabLayout.removeOnTabSelectedListener(this)
    }

    override fun onSupportNavigateUp() = finish().let { true }

    override fun onTabSelected(tab: Tab) {
        viewModel.form.isPro = tab.position == 1
    }

    override fun onTabReselected(tab: Tab) {
    }

    override fun onTabUnselected(tab: Tab) {
    }
}
