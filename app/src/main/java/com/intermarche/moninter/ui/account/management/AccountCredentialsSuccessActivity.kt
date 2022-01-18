package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoActivity
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoActivityLegacy
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class AccountCredentialsSuccessActivity :
    BaseActivity(R.layout.account_credentials_success_activity) {

    companion object {
        private const val EMAIL_EXTRA = "email"
        fun createIntent(source: Activity, email: String): Intent =
            source.intentFor<AccountCredentialsSuccessActivity>().putExtra(EMAIL_EXTRA, email)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(false)
        }
        val body = findViewById<TextView>(R.id.account_credentials_success_body)
        body.wording =
            getString(R.string.account_credentials_success_body, intent.getStringExtra(EMAIL_EXTRA))

        val button = findViewById<Button>(R.id.account_credentials_success_button)
        button.setOnClickListener {
            if (FeatureFlippingConfig.isRubricageCompteEnabled()) {
                goTo(AccountInfoActivity.createIntent(this))
            } else goTo(AccountInfoActivityLegacy.createIntent(this))
        }
    }
}
