package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor

class MessageAndAlertActivity : BaseActivity(R.layout.message_and_alerts_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<MessageAndAlertActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}