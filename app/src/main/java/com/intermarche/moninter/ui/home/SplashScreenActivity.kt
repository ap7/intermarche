package com.intermarche.moninter.ui.home

import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.ui.account.SignUpEmailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        goTo(WelcomeActivity.createIntent(this))
        finish()
    }
}