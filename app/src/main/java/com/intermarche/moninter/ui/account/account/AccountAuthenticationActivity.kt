package com.intermarche.moninter.ui.account.account

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.account.SignUpEmailActivity
import com.intermarche.moninter.ui.account.signin.SignInActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor


class AccountAuthenticationActivity : NavigableActivity(R.layout.account_authentication, 4) {

    companion object {
        fun start(source: Activity, titleId: Int, requestCode: Int) {
            val intent = source.intentFor<AccountAuthenticationActivity>().apply {
                putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
            }
            source.startActivityForResult(intent, requestCode)
        }
        fun createIntent(source: Activity, titleId: Int) = source.intentFor<AccountAuthenticationActivity>().apply {
                putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
        }
    }

    private val loginButton by bindView<LoadingButton>(R.id.login_button)
    private val registerButton by bindView<LoadingButton>(R.id.register_button)

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (RouterActivity.SIGNIN_REQUEST_CODE == requestCode && resultCode == Activity.RESULT_OK) {
            goTo(AccountActivity.createIntent(this))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.apply {
            setTitle(intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title))
        }

        loginButton.setOnClickListener({ SignInActivity.start(this, intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, string.signin_default_title), string.signin_default_desc, RouterActivity.SIGNIN_REQUEST_CODE) })
        registerButton.setOnClickListener({ goTo(SignUpEmailActivity.createIntent(this)) })
    }
}

const private val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
