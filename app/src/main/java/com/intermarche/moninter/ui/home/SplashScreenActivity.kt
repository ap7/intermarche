package com.intermarche.moninter.ui.home

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.network.account.SignInService
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.Completable
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity() {

//    lateinit var userManager: UserManager
    @Inject lateinit var localPreferences: LocalPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        if (/*userManager.isLoggedIn() ||*/ localPreferences.containsStore()) {
            goTo(HomeActivity.createIntent(this))
        } else {
            goTo(WelcomeActivity.createIntent(this))
        }
        finish()
    }
}


class UserManager(private val signInService: SignInService,
                  private val onlinePreferences: OnlinePreferences) {

    fun isLoggedIn(): Boolean {
        return onlinePreferences.getToken() != null
    }

    fun signIn(): Completable {
        return signInService.signIn("", "")
    }

    fun signOut() {
        onlinePreferences.removeToken()
    }

}