package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltySuccessActivity : LoyaltyFlowActivity(R.layout.loyalty_success_activity) {

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private val title by bindView<TextView>(R.id.loyalty_success_title)
    private val msg by bindView<TextView>(R.id.loyalty_success_msg)
    private val button by bindView<Button>(R.id.loyalty_success_button)

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltySuccessActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        val titleText: String
        val msgText: String
        val email = viewModel.getUserEmail()
        when (viewModel.flowType) {

            FlowType.CREATION -> {
                titleText = getString(R.string.loyalty_success_creation_title)
                msgText = getString(R.string.loyalty_success_creation_msg, email)
            }
            FlowType.LINKING -> {
                titleText = getString(R.string.loyalty_success_linking_title)
                msgText = getString(R.string.loyalty_success_linking_msg)
            }
            FlowType.ACTIVATION -> {
                titleText = getString(R.string.loyalty_success_card_activation_title)
                msgText = getString(R.string.loyalty_success_card_activation_message)
            }
        }
        title.text = titleText
        msg.text = msgText

        button.setOnClickListener {
            leaveFlow()
        }
    }

    private fun leaveFlow() {
        injector.releaseSignUpComponent()
        goTo(LoyaltyActivity.createIntent(this))
        finish()
    }

    override fun onBackPressed() {
        leaveFlow()
        super.onBackPressed()
    }
}
