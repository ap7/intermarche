package com.intermarche.moninter.ui


import android.os.Bundle
import com.intermarche.moninter.ui.account.management.CustomTabsLogoutHelper
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import net.openid.appauth.browser.BrowserSelector

class SignOutActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
    }

    override fun onResume() {
        super.onResume()
        CustomTabsLogoutHelper(this,
                               signOutViewModel.endSessionUrl,
                               {
                                   onUserSignOut()
                               },
                               {
                                   onUserSignOut()
                               },
                               BrowserSelector.select(this, signOutViewModel.authConfig.browserMatcher)?.packageName,
                               true)

    }

    private fun onUserSignOut() {
        reloadDataLayer()
        goTo(HomeActivity.createIntent(this, true))
        finish()
    }
}
