package com.intermarche.moninter

import android.os.Bundle
import android.support.v7.widget.Toolbar


abstract class BaseActivity(private val layoutId: Int = 0) : BuildTypeActivity() {

    var toolbar: Toolbar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) setContentView(layoutId)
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
        findViewById<Toolbar>(R.id.toolbar)?.let {
            toolbar = it
            setSupportActionBar(it)
        }
    }
}
