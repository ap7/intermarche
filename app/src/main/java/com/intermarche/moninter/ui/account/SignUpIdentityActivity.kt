package com.intermarche.moninter.ui.account

import android.content.Context
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.v4.view.ViewPager
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor


class SignUpIdentityActivity : BaseActivity(R.layout.signup_identity_activity) {

    companion object {
        fun start(source: Context) {
            val intent = source.intentFor<SignUpIdentityActivity>()
            source.startActivity(intent)
        }
    }

    private val viewpager by bindView<ViewPager>(R.id.signup_identity_viewpager)
    private val tabLayout by bindView<TabLayout>(R.id.signup_identity_tablayout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.signup_identity_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewpager.adapter = SignUpIdentityFormFragmentPagerAdapter(this, supportFragmentManager)
        tabLayout.setupWithViewPager(viewpager)
    }
}
