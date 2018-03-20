package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class AccountHelpActivity : NavigableActivity(R.layout.account_help_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountHelpActivity>()
    }

    @Inject override lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<View>(R.id.account_help_call_img).setOnClickListener { makeCall() }
    }

    private fun makeCall() {
        startActivity(createDialerIntent(getString(R.string.account_help_call_phone_number)))
    }
}
