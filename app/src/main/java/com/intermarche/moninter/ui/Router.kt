package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.gson.Gson
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.ui.account.AccountActivity
import com.intermarche.moninter.ui.account.SignInActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAssociation
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStore
import com.intermarche.moninter.utils.intentFor
import kotlin.LazyThreadSafetyMode.NONE

class RouterActivity : BaseActivity() {

    companion object {

        private val SIGNIN_REQUEST_CODE = 1000
        private val configuration = mapOf(
                AccountActivity::class.java.name to false,
                LoyaltyActivity::class.java.name to false,
                LoyaltyStore::class.java.name to true,
                LoyaltyAssociation::class.java.name to true)

        fun goTo(source: Activity, intent: Intent) {
            source.startActivity(source.intentFor<RouterActivity>().apply {
                putExtra("intent", intent)
            })
        }
    }

    private val userPreferences by lazy(NONE) { UserPreferences(AndroidSharedPreferencesStorage(this), Gson()) }

    private val targetActivity by lazy(NONE) { intent!!.getParcelableExtra<Intent>("intent") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isActivityDestinationSecured = configuration[targetActivity.component.className] == true
        if (!userPreferences.containsToken() && isActivityDestinationSecured) {
            var titleResource = R.string.signin_default_title
            var descResource = R.string.signin_default_desc
            when (targetActivity.component.className) {
                LoyaltyStore::class.java.name -> {
                    titleResource = R.string.loyalty_title
                    descResource = R.string.loyalty_signin_desc
                }
                LoyaltyAssociation::class.java.name -> {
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


fun Activity.goTo(intent: Intent) {
    RouterActivity.goTo(this, intent)
}