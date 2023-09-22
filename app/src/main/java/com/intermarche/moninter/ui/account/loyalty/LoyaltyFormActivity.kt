package com.intermarche.moninter.ui.account.loyalty

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatCheckBox
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType
import com.intermarche.moninter.ui.account.signup.legacy.legalSubscriptionBirthDate
import com.intermarche.moninter.ui.account.signup.legacy.minSubscriptionBirthDate
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.DateInputView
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
import com.intermarche.moninter.utils.children
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.wording
import javax.inject.Inject

class LoyaltyFormActivity : LoyaltyFlowActivity(R.layout.loyalty_creation_activity) {

    companion object {
        fun createIntent(
            source: Context,
            flowExpress: Boolean = false,
        ) = source.intentFor<LoyaltyFormActivity>().apply {
            putExtra(FLOW_EXPRESS, flowExpress)
        }
    }

    @Inject
    override lateinit var viewModel: LoyaltyFlowViewModel

    private val optinContainer by bindView<ViewGroup>(R.id.optin_container)

    private val scrollView by bindView<ScrollView>(R.id.full_form_scrollview)
    private val genderView by bindView<MaterialAutoCompleteTextView>(
        R.id.full_form_gender_autocomplete,
    )
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_email)
    private val birthDate by bindView<DateInputView>(R.id.full_form_birthday)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_locality)
    private val adressInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_address)
    private val cityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_postcode)
    private val countryView by bindView<MaterialAutoCompleteTextView>(
        R.id.full_form_country_autocomplete,
    )
    private val phoneInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_phone)

    private val optinEmailItm by bindView<BooleanRadioGroup>(R.id.full_form_optin_email_itm)
    private val optinSmsItm by bindView<BooleanRadioGroup>(R.id.full_form_optin_sms_itm)
    private val optinEmailPartner by bindView<BooleanRadioGroup>(R.id.full_form_optin_email_partner)
    private val optinSmsPartner by bindView<BooleanRadioGroup>(R.id.full_form_optin_sms_partner)
    private val optinDecline by bindView<AppCompatCheckBox>(R.id.optin_decline_checkbox)
    private val optinTitlePartners by bindView<TextView>(R.id.optin_message_partners)
    private val nif by bindView<FormTextInputLayout>(R.id.full_form_textinput_nif)

    private val tosAgeTextView by bindView<TextView>(R.id.full_form_part_terms_of_service)

    private val button by bindView<Button>(R.id.full_form_next_button)

    private val formValidator = FormValidator()
    private var datePickerDialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        formValidator.setFormRootView(scrollView)
        initFormFields()
    }

    override fun onPause() {
        datePickerDialog?.dismiss()
        super.onPause()
    }

    private fun initFormFields() {
        if (viewModel.flowType is FlowType.CREATION) {
            setTitle(R.string.loyalty_form_title)
            button.setText(R.string.loyalty_form_create_cta)
            birthDate.date = viewModel.form.birthDate
            birthDate.onDateChanged = { viewModel.form.birthDate = it }
            birthDate.maxDate = legalSubscriptionBirthDate
            birthDate.minDate = minSubscriptionBirthDate
            val isFlowWithAccountCreation = viewModel.flowType.withAccountCreation
            if (!isFlowWithAccountCreation) {
                disableFirstNameAndLastName()
            }
        } else {
            setTitle(R.string.loyalty_linking_title)
            button.setText(R.string.loyalty_form_link_cta)
            birthDate.editText?.apply {
                isEnabled = false
                isFocusable = false
                isFocusableInTouchMode = false
            }
            disableFirstNameAndLastName()
        }

        nif.apply {
            if (isPtFlavor()) {
                isEnabled = true
                validator = { value, required ->
                    Field.NineNumbersField.validate(value, required)
                }
                wording = viewModel.form.nif
                textChangeListener = viewModel.form::nif::set
                show()
            } else {
                isEnabled = false
                go()
            }
        }

        viewModel.form.birthDate?.let { birthDate.date = it }

        genderView.apply {
            val genderLabels = viewModel.form.getGendersLabels()
            setSimpleItems(genderLabels)
            viewModel.form.gender?.let {
                this.setText(it.label, false)
            }
            setOnItemClickListener { parent, view, position, id ->
                val selectedGenderLabel = genderLabels[position]
                viewModel.form.gender =
                    viewModel.form.genders.firstOrNull { selectedGenderLabel == it.label }
            }
        }
        setupOptins()
        val countriesNames = viewModel.form.getCountriesNames()
        countryView.setSimpleItems(countriesNames)
        countryView.setOnItemClickListener { parent, view, position, id ->
            val selectedCountry = viewModel.form.countries.firstOrNull {
                it.label == countriesNames[position]
            }
            viewModel.form.country = selectedCountry
            selectedCountry?.let { postCodeInput.configureForPostalCode(it) }
            postCodeInput.validate(checkIfEmpty = false)
        }

        adressInput.apply {
            wording = viewModel.form.address
            textChangeListener = viewModel.form::address::set
            validator = AddressField::validate
        }

        viewModel.form.country?.let {
            countryView.setText(it.label, false)
            postCodeInput.configureForPostalCode(it)
        }

        lastNameInput.apply {
            wording = viewModel.form.lastName
            validator = LastNameField::validate
            textChangeListener = viewModel.form::lastName::set
        }

        firstNameInput.apply {
            wording = viewModel.form.firstName
            validator = FirstNameField::validate
            textChangeListener = viewModel.form::firstName::set
        }

        emailInput.apply {
            wording = if (viewModel.newEmail != null) {
                isEnabled = false
                viewModel.newEmail
            } else {
                isEnabled = true
                viewModel.form.email
            }
            validator = EmailField::validate
            textChangeListener = viewModel.form::email::set
        }

        phoneInput.apply {
            wording = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
            }
            validator = { value, required ->
                PhoneField(ANY, { viewModel.form.country }).validate(
                    value,
                    required,
                )
            }
        }

        buildingInput.apply {
            wording = viewModel.form.building
            textChangeListener = viewModel.form::building::set
            validator = BuildingField::validate
        }
        sublocalityInput.apply {
            wording = viewModel.form.sublocality
            textChangeListener = viewModel.form::sublocality::set
            validator = SublocalityField::validate
        }

        postCodeInput.apply {
            wording = viewModel.form.postCode
            textChangeListener = viewModel.form::postCode::set
            validator = { value, required ->
                Field.PostCodeField({ viewModel.form.country }).validate(value, required)
            }
        }

        cityInput.apply {
            wording = viewModel.form.city
            textChangeListener = viewModel.form::city::set
            validator = CityField::validate
        }

        formValidator.getNextEmptyField()?.requestFocus()
        tosAgeTextView.go()
        button.setOnClickListener { attemptNext() }
        if (isFlowExpress()) attemptNext()
    }

    private fun disableFirstNameAndLastName() {
        if (!viewModel.form.firstName.isNullOrBlank()) {
            firstNameInput.editText?.isEnabled = false
        }
        if (!viewModel.form.lastName.isNullOrBlank()) {
            lastNameInput.editText?.isEnabled = false
        }
    }

    private fun setupOptins() {
        optinContainer.show()
        optinSmsItm.validator = SmsOptinField({ viewModel.form.country }, { viewModel.form.phone })
        optinSmsItm.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinSmsItm = value }
            viewModel.form.optinSmsItm?.let { value = it }
        }
        optinEmailItm.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinEmailItm = value }
            viewModel.form.optinEmailItm?.let { value = it }
        }
        optinSmsPartner.validator =
            SmsOptinField({ viewModel.form.country }, { viewModel.form.phone })
        optinSmsPartner.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinSmsPartner = value }
            viewModel.form.optinSmsPartner?.let { value = it }
        }
        optinEmailPartner.apply {
            addOnOptionChangeListener { value -> viewModel.form.optinEmailPartner = value }
            viewModel.form.optinEmailPartner?.let { value = it }
        }
        optinDecline.apply {
            setOnCheckedChangeListener { buttonView, isChecked ->
                viewModel.form.optoutCommunications = isChecked
            }
            viewModel.form.optoutCommunications?.let { isChecked = it }
        }

        optinTitlePartners.text =
            getString(R.string.optin_account_creation_form_accept_message_partners).toHtmlSpanned()
        optinTitlePartners.setOnClickListener {
            openCustomTab(
                getStringI18N(R.string.optin_account_creation_form_partners_link),
            )
        }
    }

    private fun ViewGroup.enableContent(isEnabled: Boolean) {
        for (child in children) {
            child.isEnabled = isEnabled
            if (child is ViewGroup) {
                child.enableContent(isEnabled)
            }
        }
    }

    private fun attemptNext() {
        if (formValidator.validateForm()) {
            tagManager.sendAdjustFidCreationEvent()
            tagManager.tagEvent(
                appellant = getString(R.string.interaction_loyalty_create_validate),
                eventLabel = getString(R.string.event_label_succes),
            )
            goTo(LoyaltyTosActivity.createIntent(this))
            if (isFlowExpress()) finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
