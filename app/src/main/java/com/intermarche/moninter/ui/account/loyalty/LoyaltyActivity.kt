package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.goTo
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, 3) {

    companion object {
        fun start(source: Activity) {
            source.startActivity(source.intentFor<LoyaltyActivity>())
        }
    }

    val associateButton by bindView<TextView>(R.id.loyalty_association_button)
    val creationCta by bindView<TextView>(R.id.loyalty_creation_cta)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)

        associateButton.setOnClickListener {
            goTo(intentFor<LoyaltyAssociation>())
        }

        creationCta.setOnClickListener {
            goTo(intentFor<LoyaltyStore>())
        }
    }
}