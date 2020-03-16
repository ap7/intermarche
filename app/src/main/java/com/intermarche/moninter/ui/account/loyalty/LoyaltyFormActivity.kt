package com.intermarche.moninter.ui.account.loyalty

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.account.signup.legalSubscriptionBirthDate
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.DateInputView
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject


class LoyaltyFormActivity : LoyaltyFlowActivity(R.layout.loyalty_creation_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<LoyaltyFormActivity>()
    }

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private val scrollView by bindView<ScrollView>(R.id.full_form_scrollview)
    private val genderView by bindView<OptionalSpinner>(R.id.full_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_email)
    private val birthDate by bindView<DateInputView>(R.id.full_form_birthday)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_locality)
    private val adressInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_address)
    private val cityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_postcode)
    private val countryView by bindView<OptionalSpinner>(R.id.full_form_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_phone)
    private val optinSms by bindView<BooleanRadioGroup>(R.id.full_form_optin_sms)
    private val optinEmail by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.full_form_optin_email) }
    private val optinMail by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.full_form_optin_mail) }
    private val optinShareDetails by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.full_form_optin_share_details) }
    private val optinGroupement by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.full_form_optin_groupement) }

    private val seeMore by bindView<LinearLayout>(R.id.see_more)
    private val tosTextViewForeground by bindView<View>(R.id.signup_terms_of_service_foreground)
    private val tosLayout by bindView<LinearLayout>(R.id.full_form_tos_layout)
    private val tosAgeTextView by bindView<TextView>(R.id.full_form_part_terms_of_service)
    private val tosTextView by bindView<TextView>(R.id.signup_terms_of_service)


    private val button by bindView<Button>(R.id.full_form_next_button)

    private val formValidator = FormValidator()
    private var dialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        formValidator.setFormRootView(scrollView)
        initFormFields()
    }

    override fun onPause() {
        dialog?.dismiss()
        super.onPause()
    }

    private fun initFormFields() {
        if (viewModel.flowType is FlowType.CREATION) {
            setTitle(R.string.loyalty_form_title)
            button.setText(R.string.loyalty_form_create_cta)
            birthDate.date = viewModel.form.birthDate
            birthDate.onDateChanged = { viewModel.form.birthDate = it }
            birthDate.maxDate = legalSubscriptionBirthDate
        } else {
            setTitle(R.string.loyalty_linking_title)
            button.setText(R.string.loyalty_form_link_cta)
            birthDate.editText?.apply {
                isEnabled = false
                isFocusable = false
                isFocusableInTouchMode = false
            }
            firstNameInput.editText?.isEnabled = false
            lastNameInput.editText?.isEnabled = false
        }

        viewModel.form.birthDate?.let { birthDate.date = it }

        genderView.apply {
            values = viewModel.form.selectableGenders
            addOnValueChangeListener { value -> viewModel.form.gender = value as Account.Gender? }
            viewModel.form.gender?.let { selectedValue = it }
        }

        optinSms.validator = SmsOptinField({ viewModel.form.country }, { viewModel.form.phone })
        optinSms.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinSms = value }
            viewModel.form.optinSms?.let { value = it }
        }

        optinEmail.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinEmail = value }
            viewModel.form.optinEmail?.let { value = it }
        }
        optinMail.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinMail = value }
            viewModel.form.optinMail?.let { value = it }
        }
        optinShareDetails.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinShareDetails = value }
            viewModel.form.optinShareDetails?.let { value = it }
        }

        optinGroupement.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinGroupement = value }
            viewModel.form.optinGroupement?.let { value = it }
        }

        countryView.values = viewModel.form.selectableCountries
        countryView.addOnValueChangeListener { value ->
            (value as Account.Country?).let { country ->
                viewModel.form.country = country
                country?.let { postCodeInput.configureForPostalCode(it) }
            }
            optinSms.validate(checkIfEmpty = false)
            postCodeInput.validate(checkIfEmpty = false)
        }

        adressInput.apply {
            text = viewModel.form.address
            textChangeListener = viewModel.form::address::set
            validator = AddressField::validate
        }

        viewModel.form.country?.let {
            countryView.selectedValue = it
            postCodeInput.configureForPostalCode(it)
        }

        lastNameInput.apply {
            text = viewModel.form.lastName
            validator = LastNameField::validate
            textChangeListener = viewModel.form::lastName::set
        }

        firstNameInput.apply {
            text = viewModel.form.firstName
            validator = FirstNameField::validate
            textChangeListener = viewModel.form::firstName::set
        }

        emailInput.apply {
            text = if (viewModel.newEmail != null) {
                isEnabled=false
                viewModel.newEmail
            } else {
                isEnabled=true
                viewModel.form.email
            }
            validator = EmailField::validate
            textChangeListener = viewModel.form::email::set
        }

        phoneInput.apply {
            text = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
                optinSms.validate()
            }
            validator = { value, required -> PhoneField(ANY, { viewModel.form.country }).validate(value, required) }
        }

        buildingInput.apply {
            text = viewModel.form.building
            textChangeListener = viewModel.form::building::set
            validator = BuildingField::validate
        }
        sublocalityInput.apply {
            text = viewModel.form.sublocality
            textChangeListener = viewModel.form::sublocality::set
            validator = SublocalityField::validate
        }

        postCodeInput.apply {
            text = viewModel.form.postCode
            textChangeListener = viewModel.form::postCode::set
            validator = { value, required -> Field.PostCodeField({ viewModel.form.country }).validate(value, required) }
        }

        cityInput.apply {
            text = viewModel.form.city
            textChangeListener = viewModel.form::city::set
            validator = CityField::validate
        }

        formValidator.getNextEmptyField()?.requestFocus()

        tosAgeTextView.go()
        tosLayout.show()
        tosTextView.apply {
            text = getString(R.string.full_form_submit_long_terms_of_service).toHtmlSpanned()
            movementMethod = LinkMovementMethod.getInstance()
        }

        seeMore.setOnClickListener {
            tosTextViewForeground.go(true)
            tosTextView.maxLines = Int.MAX_VALUE
            seeMore.go(true)
        }

        button.setOnClickListener { attemptNext() }
    }

    private fun attemptNext() {
        if (formValidator.validateForm()) {
            tagManager.tagEvent(this, eventLabel = getString(R.string.event_label_succes), appellant = getString(R.string.interaction_loyalty_create_validate))
            goTo(LoyaltyTosActivity.createIntent(this))
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}