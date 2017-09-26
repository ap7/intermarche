package com.intermarche.moninter.ui.home

import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.ui.account.SignUpEmailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity() {

    @Inject lateinit var userPreferences: LocalPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        if (userPreferences.containsStore()) {
            goTo(SignUpEmailActivity.createIntent(this))
            finish()
        } else {
            StoreLocatorActivity.startForResult(this, 1)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            goTo(SignUpEmailActivity.createIntent(this))
        }
        finish()
    }
}