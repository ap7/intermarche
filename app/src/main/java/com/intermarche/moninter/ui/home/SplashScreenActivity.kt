package com.intermarche.moninter.ui.home

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity() {

    @Inject lateinit var localPreferences: LocalPreferences

    @Inject lateinit var userSession: UserSession


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        if (userSession.isLoggedIn() || localPreferences.containsDriveStore()) {
            goTo(HomeActivity.createIntent(this))
        } else {
            goTo(WelcomeActivity.createIntent(this))
        }
        finish()
    }
}

