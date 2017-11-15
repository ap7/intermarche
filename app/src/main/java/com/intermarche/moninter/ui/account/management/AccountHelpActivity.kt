package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.intentFor


class AccountHelpActivity : NavigableActivity(R.layout.account_help_activity, 4) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountHelpActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<View>(R.id.account_help_call_img).setOnClickListener { makeCall() }
    }

    private fun makeCall() {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + getString(R.string.account_help_call_phone_number)))
        startActivity(intent)
    }
}
