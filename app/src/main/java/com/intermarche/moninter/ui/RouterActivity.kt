package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity.Companion
import com.intermarche.moninter.ui.account.loyalty.LoyaltySetupActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountAuthenticationActivity
import com.intermarche.moninter.ui.account.management.AccountProfileActivity
import com.intermarche.moninter.ui.account.signin.SignInActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

class RouterActivity : BaseActivity() {

    companion object {

        private val securedActivities = setOf(
                LoyaltyStoreActivity::class.java.name,
                LoyaltyActivity::class.java.name,
                LoyaltyLinkingActivity::class.java.name,
                AccountActivity::class.java.name,
                AccountProfileActivity::class.java.name)


        fun goTo(source: Activity, intent: Intent) {
            source.startActivity(source.intentFor<RouterActivity>().apply {
                putExtra(EXTRA_INTENT, intent)
            })
        }

        fun goTo(source: Activity, intent: Intent, requestCode: Int) {
            source.startActivityForResult(intent, requestCode)
        }
    }

    @Inject lateinit var userSession: UserSession

    private val targetActivity by unsafeLazy { intent!!.getParcelableExtra<Intent>(EXTRA_INTENT) }

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        val isActivityDestinationSecured = securedActivities.contains(targetActivity.component.className)
        if (!userSession.isLoggedIn() && isActivityDestinationSecured) {
            val titleResource: Int
            val descResource: Int
            when (targetActivity.component.className) {
                LoyaltyStoreActivity::class.java.name -> {
                    titleResource = R.string.loyalty_title
                    descResource = R.string.loyalty_signin_desc
                    if (isItmConnectActivated) {
                        LoyaltyAuthenticationActivity.start(this, titleResource, SIGNIN_REQUEST_CODE)
                    } else {
                        SignInActivity.start(this, titleResource, descResource, SIGNIN_REQUEST_CODE)
                    }
                }
                LoyaltyLinkingActivity::class.java.name -> {
                    titleResource = R.string.loyalty_title
                    descResource = R.string.loyalty_signin_desc
                    if (isItmConnectActivated) {
                        LoyaltyAuthenticationActivity.start(this, titleResource, SIGNIN_REQUEST_CODE)
                    } else {
                        SignInActivity.start(this, titleResource, descResource, SIGNIN_REQUEST_CODE)
                    }
                }
                LoyaltyActivity::class.java.name -> {
                    startActivity(LoyaltySetupActivity.createIntent(this))
                    finish()
                }
                AccountActivity::class.java.name -> {
                    val toolbarTitleResource = R.string.account_title
                    startActivity(AccountAuthenticationActivity.createIntent(this, toolbarTitleResource))
                    finish()
                }
                AccountProfileActivity::class.java.name -> {
                    val toolbarTitleResource = R.string.account_title
                    startActivity(AccountAuthenticationActivity.createIntent(this, toolbarTitleResource))
                    finish()
                }
            }
        } else {
            startActivity(targetActivity)
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SIGNIN_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val targetClassName = targetActivity.component.className
            when (targetClassName) {
                LoyaltyActivity::class.java.name -> targetActivity.putExtra(LoyaltyActivity.NEED_STORE_UPDATED_NOTIFICATION, data?.getBooleanExtra(LoyaltyAuthenticationActivity.NEED_STORE_UPDATED_NOTIFICATION, false))

                LoyaltyLinkingActivity::class.java.name -> targetActivity.putExtra(LoyaltyLinkingActivity.NEED_STORE_UPDATED_NOTIFICATION, data?.getBooleanExtra(LoyaltyAuthenticationActivity.NEED_STORE_UPDATED_NOTIFICATION, false))

            }
            startActivity(targetActivity)
        }
        finish()
    }
}

private const val EXTRA_INTENT = "intent"
private const val SIGNIN_REQUEST_CODE = 1000

