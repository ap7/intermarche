package com.intermarche.moninter.ui.home

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        HomeActivity.start(this, pos = 0)
        StoreLocatorActivity.start(this)
        finish()
    }
}