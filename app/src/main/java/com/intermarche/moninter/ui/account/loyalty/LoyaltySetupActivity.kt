package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltySetupActivity : NavigableActivity(R.layout.loyalty_setup_activity, Type.LOYALTY) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltySetupActivity>()
    }

    @Inject override lateinit var tagManager: TagManager
    private val linkingButton by bindView<TextView>(R.id.loyalty_association_button)
    private val creationCta by bindView<TextView>(R.id.loyalty_creation_cta)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        linkingButton.setOnClickListener {
            goTo(LoyaltyLinkingActivity.createIntent(this, false))
        }

        creationCta.setOnClickListener {
            goTo(LoyaltyStoreActivity.createIntent(this))
        }
    }
}