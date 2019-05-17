package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.home.v2.AcceuilActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class SignUpSuccessActivity : SignUpSuccessBaseActivity(signUpMessageRes = R.string.signup_success_loyalty_message,
                                                        actionLabel = R.string.signup_success_cta) {

    @Inject lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
    }

    override fun onStart() {
        super.onStart()
        tagManager.sendSignupSuccessFromAccountCompletion()
    }

    companion object {
        fun createIntent(source: Activity, email: String): Intent {
            return source.intentFor<SignUpSuccessActivity>().putExtra("email", email)
        }
    }

    override val onAction = {
//        goTo(HomeActivity.createIntent(this).apply {
//            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
//        })
        goTo(AcceuilActivity.createIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        })
    }

}