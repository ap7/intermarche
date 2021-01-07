package com.intermarche.moninter.ui


import android.os.Bundle
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector

class SignOutActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
    }

    override fun onResume() {
        super.onResume()
        showCustomTabSignOut()
    }

    override fun onSignOut() {
        reloadDataLayer()
        goTo(HomeActivity.createIntent(this, true))
        finish()
    }
}
