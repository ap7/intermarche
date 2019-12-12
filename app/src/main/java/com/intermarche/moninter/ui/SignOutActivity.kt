package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.intermarche.moninter.ui.account.management.CustomTabsLogoutHelper
import com.intermarche.moninter.ui.account.management.SignOutViewModel
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import net.openid.appauth.browser.BrowserSelector
import javax.inject.Inject

class SignOutActivity : BaseActivity() {
    @Inject lateinit var signOutViewModelFactory: SignOutViewModelFactory
    lateinit var signOutViewModel: SignOutViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        signOutViewModel = getViewModel { signOutViewModelFactory.supply() }
        CustomTabsLogoutHelper(this,
                               signOutViewModel.endSessionUrl,
                               {
                                   reloadDataLayer()
                                   goTo(HomeActivity.createIntent(this, true))
                                   finish()
                               },
                               {
                                   reloadDataLayer()
                                   goTo(HomeActivity.createIntent(this, true))
                                   finish()
                               },
                               BrowserSelector.select(this, signOutViewModel.authConfig.browserMatcher)?.packageName,
                               true)
    }
}
