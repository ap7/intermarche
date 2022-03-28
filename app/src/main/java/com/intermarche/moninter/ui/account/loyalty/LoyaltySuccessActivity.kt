package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.ui.BottomNavBarHelper
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import timber.log.Timber

class LoyaltySuccessActivity : LoyaltyFlowActivity(R.layout.loyalty_success_activity) {

    @Inject
    override lateinit var viewModel: LoyaltyFlowViewModel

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
                titleText = getStringI18N(R.string.loyalty_success_creation_title)
                msgText = getStringI18N(R.string.loyalty_success_creation_msg, email)
                btnText = getStringI18N(R.string.loyalty_success_button)
            }
            is FlowType.LINKING -> {
                titleText = getStringI18N(R.string.loyalty_success_linking_title)
                msgText = getStringI18N(R.string.loyalty_success_linking_msg)
                btnText = getStringI18N(R.string.loyalty_success_button)
            }
            is FlowType.LS_CARD_FLOW -> {
                setTitle(getStringI18N(R.string.loyalty_success_card_activation_page_title))
                titleText = getStringI18N(R.string.loyalty_success_card_activation_title)
                msgText = getStringI18N(
                    if (flowType.isActivationOnly) R.string.loyalty_success_card_activation_message
                    else R.string.loyalty_success_card_attach_message
                )
                btnText = getStringI18N(
                    if (flowType.isActivationOnly) R.string.loyalty_ls_activation_success_button
                    else R.string.loyalty_ls_attach_success_button
                )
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
            registerReceiver(
                it,
                IntentFilter(LoyaltyCardActivationReceiver.ACTION_ACTIVATION_COLLAPSED)
            )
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
        if (BottomNavBarHelper.isRubricageCompteEnabled) {
            goTo(AccountActivity.createIntent(this))
        } else {
            goTo(LoyaltyActivity.createIntent(this, viewModel.customContext))
        }
        finish()
    }

    override fun onBackPressed() {
        leaveFlow()
    }
}
