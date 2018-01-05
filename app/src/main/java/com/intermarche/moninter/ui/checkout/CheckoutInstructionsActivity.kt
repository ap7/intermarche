package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import android.widget.CheckBox
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.text
import javax.inject.Inject

class CheckoutInstructionsActivity : CheckoutFlowActivity(R.layout.checkout_instructions_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CheckoutInstructionsActivity>()
    }

    private val phoneInputLayout by bindView<FormTextInputLayout>(R.id.checkout_instructions_tel_input_layout)
    private val smsCheckBox by bindView<CheckBox>(R.id.checkout_instructions_sms_desc)

    private val formValidator = FormValidator()

    @Inject override lateinit var viewModel: CheckoutViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        formValidator.setFormRootView(rootView as ViewGroup)

        footerView = FooterCartView(findViewById(R.id.shopping_cart_footer),
                                    R.string.delivery_cart_footer_next_action,
                                    {
                                        validateInstructions()
                                    })

        phoneInputLayout.apply {
            viewModel.userCellPhone?.let { text = it }
            textChangeListener = viewModel.form::phone::set
            validator = { value, required -> Field.PhoneField(true, { viewModel.form.country }).validate(value, required) }
        }

        smsCheckBox.setOnCheckedChangeListener { _, isChecked ->
            phoneInputLayout.apply {
                if (isChecked) show(animated = true) else hide(animated = true)
                error = null
            }
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }

    private fun validateInstructions() {
        val isInstructionsValid = if (smsCheckBox.isChecked) formValidator.validateForm() else true
        if (isInstructionsValid) goTo(PaymentActivity.createIntent(this))
    }
}