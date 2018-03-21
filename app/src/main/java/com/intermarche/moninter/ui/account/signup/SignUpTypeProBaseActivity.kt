package com.intermarche.moninter.ui.account.signup

import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.widget.ArrayAdapter
import android.widget.ScrollView
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendStep2ProAccountCreationViewTag
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.Field.AddressField
import com.intermarche.moninter.ui.Field.BuildingField
import com.intermarche.moninter.ui.Field.CityField
import com.intermarche.moninter.ui.Field.CompanyNameField
import com.intermarche.moninter.ui.Field.EmailField
import com.intermarche.moninter.ui.Field.FirstNameField
import com.intermarche.moninter.ui.Field.LastNameField
import com.intermarche.moninter.ui.Field.PhoneField
import com.intermarche.moninter.ui.Field.SirenField
import com.intermarche.moninter.ui.Field.SmsOptinField
import com.intermarche.moninter.ui.Field.SublocalityField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

abstract class SignUpTypeProBaseActivity : SignUpFlowActivity(R.layout.signup_type_pro_activity) {

    abstract val onSuccessValidation: () -> Unit

    private val scrollView by bindView<ScrollView>(R.id.signup_pro_scrollview)
    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_pro_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_email)
    private val companyNameInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_company_name)
    private val sirenInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_siren)
    private val addressInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_address)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_sublocality)
    private val cityInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_locality)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_postcode)
    private val countrySpinner by bindView<AutoCompleteSpinner>(R.id.signup_pro_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_phone)

    private val optinSmsInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_optin_sms)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_email_autocomplete)
    private val optinMail by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_mail_autocomplete)
    private val optinShareDetails by bindView<AutoCompleteSpinner>(R.id.signup_pro_optin_share_details_autocomplete)

    private val button by bindView<LoadingButton>(R.id.signup_pro_next_button)

    private val disposable = CompositeDisposable()
    private val formValidator = FormValidator()

    private var alertDialog: AlertDialog? = null

    @Inject override lateinit var viewModel: SignUpViewModel
    @Inject lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        formValidator.setFormRootView(scrollView)

        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.genders)
        genderSpinner.setAdapter(genderAdapter)
        genderSpinner.setOnItemClickListener { _, _, position, _ -> viewModel.form.gender = genderAdapter.getItem(position) }
        viewModel.form.gender?.let { genderSpinner.text.set(it.toString()) }

        optinSmsInput.validator = SmsOptinField(viewModel.form.optinValues.find { it.value }!!.label, { viewModel.form.country }, { viewModel.form.phone })::validate
        val optinSmsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ ->
            viewModel.form.optinSms = optinSmsAdapter.getItem(position)
            optinSmsInput.validate()
        }
        viewModel.form.optinSms?.let { optinSms.text.set(it.toString()) }

        val optinEmailAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinEmail.setAdapter(optinEmailAdapter)
        optinEmail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinEmail = optinEmailAdapter.getItem(position) }
        viewModel.form.optinEmail?.let { optinEmail.text.set(it.toString()) }

        val optinMailAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinMail.setAdapter(optinMailAdapter)
        optinMail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinMail = optinMailAdapter.getItem(position) }
        viewModel.form.optinMail?.let { optinMail.text.set(it.toString()) }

        val optinShareDetailsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinShareDetails.setAdapter(optinShareDetailsAdapter)
        optinShareDetails.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinShareDetails = optinShareDetailsAdapter.getItem(position) }
        viewModel.form.optinShareDetails?.let { optinShareDetails.text.set(it.toString()) }


        val countriesAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, viewModel.form.countries)
        countrySpinner.setAdapter(countriesAdapter)
        countrySpinner.setOnItemClickListener { _, _, position, _ ->
            val country = countriesAdapter.getItem(position)
            viewModel.form.country = country
            postCodeInput.configureForPostalCode(country)
            optinSmsInput.validate(checkIfEmpty = false)
            postCodeInput.validate(checkIfEmpty = false)
        }
        viewModel.form.country?.let {
            countrySpinner.text.set(it.toString())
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

        companyNameInput.apply {
            text = viewModel.form.companyName
            validator = CompanyNameField::validate
            textChangeListener = viewModel.form::companyName::set
        }

        emailInput.apply {
            text = viewModel.form.email
            validator = EmailField::validate
            textChangeListener = viewModel.form::email::set
        }

        phoneInput.apply {
            text = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
                optinSmsInput.validate(checkIfEmpty = false)
            }
            validator = { value, required -> PhoneField(false, { viewModel.form.country }).validate(value, required) }
        }

        sirenInput.apply {
            text = viewModel.form.siren
            validator = SirenField::validate
            textChangeListener = viewModel.form::siren::set
        }
        addressInput.apply {
            text = viewModel.form.address
            textChangeListener = viewModel.form::address::set
            validator = AddressField::validate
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

    }

    override fun onResume() {
        super.onResume()
        button.setOnClickListener {
            if (formValidator.validateForm()) {
                disposable += viewModel.createAccount()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .doOnSubscribe { button.startAnimation() }
                        .doFinally { button.revertAnimation() }
                        .subscribe(
                                {
                                    injector.releaseSignUpComponent()
                                    onSuccessValidation()
                                },
                                { t ->
                                    when (t) {
                                        is EmailAlreadyExistException -> {
                                            alertDialog = showAlertDialog {
                                                setTitle(R.string.signup_email_error_dialog_already_exist_title)
                                                setMessage(R.string.signup_email_error_dialog_already_exist_message)
                                                setPositiveButton(R.string.signup_email_error_dialog_already_exist_action) { dialog, _ -> dialog.dismiss() }
                                            }
                                        }
                                        is InactiveAccountException -> {
                                            alertDialog = showAlertDialog {
                                                setTitle(R.string.signup_email_error_dialog_inactive_account_title)
                                                setMessage(R.string.signup_email_error_dialog_inactive_account_message)
                                                setPositiveButton(R.string.signup_email_error_dialog_inactive_account_action) { dialog, _ -> dialog.dismiss() }
                                            }
                                        }
                                        else -> {
                                            alertDialog = showAlertDialog {
                                                setTitle(R.string.signup_email_error_dialog_unkown_title)
                                                t.message?.let { setMessage(it) }
                                                setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                                            }
                                        }
                                    }
                                }
                        )
            } else {
                alertDialog = showAlertDialog {
                    setTitle(R.string.signup_form_alert_title)
                    setMessage(R.string.signup_form_alert_body)
                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                }
            }
        }
        tagManager.sendStep2ProAccountCreationViewTag()
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
        alertDialog?.dismiss()
    }

    override fun onDestroy() {
        super.onDestroy()
        button.dispose()
    }

    override fun onSupportNavigateUp() = finish().let { true }
}
