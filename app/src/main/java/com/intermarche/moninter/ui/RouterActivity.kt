package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountAuthenticationActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

//TODO Reconsider the need for this class
class RouterActivity : BaseActivity() {

    companion object {

        private const val EXTRA_INTENT = "intent"
        private const val SIGN_IN_REQUEST_CODE = 1000

        private val securedActivities = setOf(
                /**
                 * [LoyaltyActivity] now handles it's own signed-in signed-out states
                 */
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

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        val isActivityDestinationSecured = securedActivities.contains(targetActivityIntent.component.className)
        if (!userSession.isSignedIn() && isActivityDestinationSecured) {
            when (targetActivityIntent.component.className) {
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
            startActivity(targetActivityIntent)
        }
        finish()
    }
}

