package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.support.v4.view.ViewPager
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.SignUpFlowActivity
import com.intermarche.moninter.ui.account.signup.SignUpViewModel
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class CheckoutSignUpTypeActivity : SignUpFlowActivity(R.layout.signup_type_activity), OnTabSelectedListener {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CheckoutSignUpTypeActivity>()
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
