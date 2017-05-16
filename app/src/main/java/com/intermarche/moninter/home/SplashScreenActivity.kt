package com.intermarche.moninter.home

import com.intermarche.moninter.BaseActivity

class SplashScreenActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        HomeActivity.start(this)
        finish()
    }
}