package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.LOYALTY_LS_ACTIVATION_SUCCESS_BUTTON
import com.intermarche.moninter.ui.LOYALTY_LS_ATTACH_SUCCESS_BUTTON
import com.intermarche.moninter.ui.LOYALTY_SUCCESS_ACCOUNT_CREATION_CARD_ATTACH_MESSAGE
import com.intermarche.moninter.ui.LOYALTY_SUCCESS_CARD_ACTIVATION_MESSAGE
import com.intermarche.moninter.ui.LOYALTY_SUCCESS_CARD_ACTIVATION_PAGE_TITLE
import com.intermarche.moninter.ui.LOYALTY_SUCCESS_CARD_ACTIVATION_TITLE
import com.intermarche.moninter.ui.LOYALTY_SUCCESS_CARD_ATTACH_MESSAGE
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import javax.inject.Inject

class LoyaltySuccessActivity : LoyaltyFlowActivity(R.layout.loyalty_success_activity) {

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private val title by bindView<TextView>(R.id.loyalty_success_title)
    private val msg by bindView<TextView>(R.id.loyalty_success_msg)
    private val button by bindView<Button>(R.id.loyalty_success_button)
    private val image by bindView<ImageView>(R.id.activity_success_image)

    private var loyaltyReceiver: LoyaltyCardActivationReceiver? = null

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltySuccessActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        val titleText: String
        val msgText: String
        val btnText: String
        val email = viewModel.getUserEmail()
        when (val flowType = viewModel.flowType) {

            is FlowType.CREATION -> {
                titleText = getString(R.string.loyalty_success_creation_title)
                msgText = getString(R.string.loyalty_success_creation_msg, email)
                btnText = getString(R.string.loyalty_success_button)
            }
            is FlowType.LINKING -> {
                titleText = getString(R.string.loyalty_success_linking_title)
                msgText = getString(R.string.loyalty_success_linking_msg)
                btnText = getString(R.string.loyalty_success_button)
            }
            is FlowType.LS_CARD_FLOW -> {
                setTitle(WordingServiceImp.getStringByName(LOYALTY_SUCCESS_CARD_ACTIVATION_PAGE_TITLE))
                titleText = WordingServiceImp.getStringByName(LOYALTY_SUCCESS_CARD_ACTIVATION_TITLE)
                msgText = WordingServiceImp.getStringByName(if (flowType.isActivationOnly) LOYALTY_SUCCESS_CARD_ACTIVATION_MESSAGE else LOYALTY_SUCCESS_CARD_ATTACH_MESSAGE)
                btnText = WordingServiceImp.getStringByName((if (flowType.isActivationOnly) LOYALTY_LS_ACTIVATION_SUCCESS_BUTTON else LOYALTY_LS_ATTACH_SUCCESS_BUTTON))
                if (!flowType.isActivationOnly) image.setImageResource(R.drawable.ic_ls_waiting_association)
            }
        }
        title.wording = titleText
        msg.wording = msgText
        button.wording = btnText

        button.setOnClickListener {
            leaveFlow()
        }

    }

    override fun onStart() {
        super.onStart()
        loyaltyReceiver = viewModel.loyaltyActivationReceiverRegistration {
            Timber.d("Loyalty card activated, profile updated")
            leaveFlow()
        }?.also {
            registerReceiver(it, IntentFilter(LoyaltyCardActivationReceiver.ACTION_ACTIVATION_COLLAPSED))
        }
    }

    override fun onStop() {
        loyaltyReceiver?.let {
            unregisterReceiver(it)
            loyaltyReceiver = null
        }
        super.onStop()
    }


    private fun leaveFlow() {
        injector.releaseSignUpComponent()
        goTo(LoyaltyActivity.createIntent(this, viewModel.customContext))
        finish()
    }

    override fun onBackPressed() {
        leaveFlow()
    }
}
