package com.intermarche.moninter.ui.home

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.ui.account.SignUpActivity

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SignUpActivity.start(this)
        finish()
    }
}