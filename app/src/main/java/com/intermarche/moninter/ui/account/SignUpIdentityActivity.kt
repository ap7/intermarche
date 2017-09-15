package com.intermarche.moninter.ui.account

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.support.v4.view.ViewPager
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.injector
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class SignUpIdentityActivity : BaseActivity(R.layout.signup_identity_activity), OnTabSelectedListener {

    companion object {
        fun start(source: Context) {
            val intent = source.intentFor<SignUpIdentityActivity>()
            source.startActivity(intent)
        }
    }

    private val viewpager by bindView<ViewPager>(R.id.signup_identity_viewpager)
    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    @Inject lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)
        setSupportActionBar(findViewById(R.id.signup_identity_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewpager.adapter = SignUpIdentityFormFragmentPagerAdapter(this, supportFragmentManager)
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

    override fun onTabSelected(tab: Tab) {
        viewModel.form.isPro = tab.position == 1
    }

    override fun onTabReselected(tab: Tab) {
    }

    override fun onTabUnselected(tab: Tab) {
    }
}
