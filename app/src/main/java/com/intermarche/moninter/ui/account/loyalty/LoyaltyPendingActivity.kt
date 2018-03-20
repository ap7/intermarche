package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltyPendingActivity : NavigableActivity(R.layout.loyalty_pending_activity, Type.LOYALTY) {

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var userProfile: UserProfile
    private val msg by bindView<TextView>(R.id.loyalty_pending_msg)

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyPendingActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        msg.text = getString(R.string.loyalty_pending_msg, userProfile.getAccount()?.email)
    }
}