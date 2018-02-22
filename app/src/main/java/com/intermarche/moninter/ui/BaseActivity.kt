package com.intermarche.moninter.ui

import android.os.Bundle
import android.support.v7.widget.Toolbar
import com.atinternet.tracker.ATInternet
import com.atinternet.tracker.Debugger
import com.intermarche.moninter.R.id
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.AT_DEBUGGER
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping


abstract class BaseActivity(private val layoutId: Int = 0) : BuildTypeActivity() {

    var toolbar: Toolbar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) setContentView(layoutId)
    }

    override fun onResume() {
        super.onResume()
        if (LocalFeatureFlipping.isFeatureActivated(AT_DEBUGGER)) Debugger.create(this, ATInternet.getInstance().defaultTracker)
    }

    override fun onPause() {
        super.onPause()
        if (LocalFeatureFlipping.isFeatureActivated(AT_DEBUGGER)) Debugger.remove()
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        initToolbar()
    }

    override fun setTitle(titleId: Int) {
        super.setTitle(titleId)
        supportActionBar?.let {
            it.setTitle(titleId)
            it.setDisplayShowTitleEnabled(true)
        }
    }

    fun initToolbar() {
        findViewById<Toolbar>(id.toolbar)?.let {
            toolbar = it
            setSupportActionBar(it)
        }
    }
}
