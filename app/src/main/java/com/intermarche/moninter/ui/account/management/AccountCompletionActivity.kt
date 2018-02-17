package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor


class AccountCompletionActivity : BaseActivity(R.layout.full_form_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountCompletionActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                    .add(R.id.full_form_container, AccountCompletionFragment())
                    .commit()
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }

}
