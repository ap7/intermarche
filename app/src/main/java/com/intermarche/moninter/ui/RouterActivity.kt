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
import com.intermarche.moninter.ui.account.loyalty.LoyaltySetupActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountAuthenticationActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.ui.account.signin.LegacySignInActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

class RouterActivity : BaseActivity() {

    companion object {

        private const val EXTRA_INTENT = "intent"
        private const val SIGN_IN_REQUEST_CODE = 1000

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

    private val targetActivityIntent by unsafeLazy { intent!!.getParcelableExtra<Intent>(EXTRA_INTENT) }

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        val isActivityDestinationSecured = securedActivities.contains(targetActivityIntent.component.className)
        if (!userSession.isSignedIn() && isActivityDestinationSecured) {
            when (targetActivityIntent.component.className) {
                LoyaltyLinkingActivity::class.java.name,
                LoyaltyStoreActivity::class.java.name -> {
                    if (isItmConnectActivated) {
                        startActivityForResult(LoyaltyAuthenticationActivity.createIntent(this), SIGN_IN_REQUEST_CODE)
                    } else {
                        startActivityForResult(LegacySignInActivity.createIntent(this, R.string.loyalty_title, R.string.loyalty_signin_desc), SIGN_IN_REQUEST_CODE)
                    }
                }
                LoyaltyActivity::class.java.name -> {
                    startActivity(LoyaltySetupActivity.createIntent(this).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
                    finish()
                }
                AccountProfileActivity::class.java.name,
                AccountActivity::class.java.name -> {
                    startActivity(AccountAuthenticationActivity.createIntent(this).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
                    finish()
                }
            }
        } else {
            startActivity(targetActivityIntent)
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SIGN_IN_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val targetClassName = targetActivityIntent.component.className
            when (targetClassName) {
                LoyaltyActivity::class.java.name -> targetActivityIntent.putExtra(LoyaltyActivity.NEED_STORE_UPDATED_NOTIFICATION, data?.getBooleanExtra(LegacySignInActivity.NEED_STORE_UPDATED_NOTIFICATION, false))

                LoyaltyLinkingActivity::class.java.name -> targetActivityIntent.putExtra(LoyaltyLinkingActivity.NEED_STORE_UPDATED_NOTIFICATION, data?.getBooleanExtra(LegacySignInActivity.NEED_STORE_UPDATED_NOTIFICATION, false))

            }
            startActivity(targetActivityIntent)
        }
        finish()
    }
}

