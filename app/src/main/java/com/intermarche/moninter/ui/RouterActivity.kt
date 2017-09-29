package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAssociationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.signin.SignInActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlin.LazyThreadSafetyMode.NONE

class RouterActivity : BaseActivity() {

    companion object {

        private val SIGNIN_REQUEST_CODE = 1000
        private val securedActivities = setOf(
                LoyaltyStoreActivity::class.java.name,
                LoyaltyAssociationActivity::class.java.name)

        fun goTo(source: Activity, intent: Intent) {
            source.startActivity(source.intentFor<RouterActivity>().apply {
                putExtra("intent", intent)
            })
        }
    }

    @Inject lateinit var userPreferences: OnlinePreferences

    private val targetActivity by lazy(NONE) { intent!!.getParcelableExtra<Intent>("intent") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val isActivityDestinationSecured = securedActivities.contains(targetActivity.component.className)
        if (!userPreferences.containsAuthProfile() && isActivityDestinationSecured) {
            var titleResource = R.string.signin_default_title
            var descResource = R.string.signin_default_desc
            when (targetActivity.component.className) {
                LoyaltyStoreActivity::class.java.name -> {
                    titleResource = R.string.loyalty_title
                    descResource = R.string.loyalty_signin_desc
                }
                LoyaltyAssociationActivity::class.java.name -> {
                    titleResource = R.string.loyalty_title
                    descResource = R.string.loyalty_signin_desc
                }

            }
            SignInActivity.start(this, titleResource, descResource, SIGNIN_REQUEST_CODE)

        } else {
            startActivity(targetActivity)
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SIGNIN_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            startActivity(targetActivity)
        }
        finish()
    }
}