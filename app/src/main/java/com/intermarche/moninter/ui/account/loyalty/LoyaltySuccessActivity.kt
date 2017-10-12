package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.FlowType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltySuccessActivity : LoyaltyFlowActivity(R.layout.loyalty_success_activity) {

    @Inject override lateinit var viewModel: LoyaltyViewModel

    private val title by bindView<TextView>(R.id.loyalty_success_title)
    private val msg by bindView<TextView>(R.id.loyalty_success_msg)
    private val button by bindView<Button>(R.id.loyalty_success_button)

    companion object {
        fun createIntent(source: Activity): Intent {
            return source.intentFor<LoyaltySuccessActivity>().apply {
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val titleText: String
        val msgText: String
        val loyaltyCardNumber = viewModel.getLoyaltyCardNumber()
        val email = viewModel.getUserEmail()
        when (viewModel.flowType) {

            FlowType.CREATION -> {
                titleText = getString(R.string.loyalty_success_creation_title)
                msgText = getString(R.string.loyalty_success_creation_msg, loyaltyCardNumber, email)
            }
            FlowType.LINKING -> {
                titleText = getString(R.string.loyalty_success_linking_title)
                msgText = getString(R.string.loyalty_success_linking_msg, loyaltyCardNumber)
            }
        }
        title.text = titleText
        msg.text = msgText

        button.setOnClickListener {
            injector.releaseSignUpComponent()
            goTo(LoyaltyActivity.createIntent(this))
            finish()
        }
    }
}