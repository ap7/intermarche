package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Intent
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class SignUpSuccessActivity : SignUpSuccessBaseActivity(signUpMessageRes = R.string.signup_success_loyalty_message,
                                                        actionLabel = R.string.signup_success_cta) {

    companion object {
        fun createIntent(source: Activity, email: String): Intent {
            return source.intentFor<SignUpSuccessActivity>().putExtra("email", email)
        }
    }

    override val onAction = {
        goTo(HomeActivity.createIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        })
    }

}