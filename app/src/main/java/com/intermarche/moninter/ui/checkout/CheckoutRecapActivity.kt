package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.widget.CheckBox
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.text
import javax.inject.Inject

class CheckoutRecapActivity : CheckoutFlowActivity(R.layout.checkout_recap_activity) {

    companion object {
        const val PAYMENT_REQUEST_CODE = 1602
        fun createIntent(source: Context) = source.intentFor<CheckoutRecapActivity>()
    }

    private val instructionsInputLayout by bindView<FormTextInputLayout>(R.id.checkout_instructions_msg_input_layout)
    private val phoneInputLayout by bindView<FormTextInputLayout>(R.id.checkout_instructions_tel_input_layout)
    private val smsCheckBox by bindView<CheckBox>(R.id.checkout_instructions_sms_desc)

    private val formValidator = FormValidator()

    @Inject override lateinit var viewModel: CheckoutViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        formValidator.setFormRootView(rootView)

        initCheckoutFooter(actionNameResource = R.string.delivery_cart_footer_next_action,
                           isDisplayingCartSummary = true) { validateInstructions() }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                    .add(R.id.checkout_recap_container, CheckoutRecapFragment.newInstance())
                    .commit()
        }
//        initView()
    }

    private fun initView() {
        instructionsInputLayout.apply {
            text = viewModel.form.checkoutInstructions
            textChangeListener = viewModel.form::checkoutInstructions::set
        }

        phoneInputLayout.apply {
            text = viewModel.form.orderPhoneNumber
            textChangeListener = viewModel.form::orderPhoneNumber::set
            validator = { value, required -> Field.PhoneField(MOBILE, { viewModel.form.country }).validate(value, required) }
        }

        smsCheckBox.apply {
            isChecked = viewModel.form.orderPhoneNumber != null
            viewModel.form.orderPhoneOptin = isChecked
        }

        smsCheckBox.setOnCheckedChangeListener { _, isChecked ->
            phoneInputLayout.apply {
                if (isChecked) {
                    show(animated = true)
                } else {
                    hide(animated = true)
                    hideKeyboard()
                }
                viewModel.form.orderPhoneOptin = isChecked
                error = null
            }
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.checkout_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun validateInstructions() {
        val isInstructionsValid = if (smsCheckBox.isChecked) formValidator.validateForm() else true
        if (isInstructionsValid) goTo(PaymentActivity.createIntent(this), PAYMENT_REQUEST_CODE)
    }
}