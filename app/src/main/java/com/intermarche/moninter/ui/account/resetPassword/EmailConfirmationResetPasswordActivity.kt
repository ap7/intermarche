package com.intermarche.moninter.ui.account.resetPassword

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector

class EmailConfirmationResetPasswordActivity :
    BaseActivity(layoutId = R.layout.activity_email_confirmation_rest_passowrd) {
    companion object {
        const val EMAIL_EXTRA_KEY = "email_extra_key"
        fun createIntent(source: Context, email: String?): Intent {
            return Intent(source, EmailConfirmationResetPasswordActivity::class.java)
                .apply {
                    putExtra(EMAIL_EXTRA_KEY, email ?: "")
                }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_OK)
        findViewById<TextView>(R.id.body).text = getString(
            R.string.email_rest_password_succes,
            intent.getStringExtra(EMAIL_EXTRA_KEY),
        ).toHtmlSpanned()
        findViewById<Button>(R.id.principal_action).setOnClickListener {
            openEmailsApps()
        }
        findViewById<Button>(R.id.later).setOnClickListener {
            goTo(HomeActivity.createIntentNewTask(this))
        }
    }

    override fun onBackPressed() {
        goTo(HomeActivity.createIntentNewTask(this))
    }
}
