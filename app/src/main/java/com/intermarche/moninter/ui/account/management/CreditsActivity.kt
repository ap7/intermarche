package com.intermarche.moninter.ui.account.management

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor

class CreditsActivity : BaseActivity(R.layout.credits_activity) {

    companion object {

        fun createIntent(context: Context) = context.intentFor<CreditsActivity>()
    }
}