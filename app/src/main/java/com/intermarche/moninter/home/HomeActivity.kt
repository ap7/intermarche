package com.intermarche.moninter.home

import android.content.Context
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.startActivity

class HomeActivity : BaseActivity(R.layout.home_activity) {

    companion object {
        fun start(source: Context) {
            source.startActivity<HomeActivity>()
        }
    }
}