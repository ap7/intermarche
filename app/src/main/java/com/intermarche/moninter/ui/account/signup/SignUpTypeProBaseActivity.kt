package com.intermarche.moninter.ui.account.signup

import android.R.layout
import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.Builder
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.OnAddressResolved
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.setTextUrlSpan
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.ui.shared.views.form.Field.CompanyNameField
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.SirenField
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.Field.SublocalityField
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

abstract class SignUpTypeProBaseActivity : SignUpFlowActivity(R.layout.signup_type_pro_activity), OnConnectionFailedListener, OnAddressResolved {

    abstract val onSuccessValidation: () -> Unit

    private val scrollView by bindView<ScrollView>(R.id.signup_pro_scrollview)
    private val genderView by bindView<OptionalSpinner>(R.id.signup_pro_gender_autocomplete)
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
    private val countryView by bindView<OptionalSpinner>(R.id.signup_pro_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_pro_textinput_phone)
    private val termsOfServiceText by bindView<TextView>(R.id.full_form_part_terms_of_service)

    private val optinSms by bindView<BooleanRadioGroup>(R.id.signup_pro_optin_sms)
    private val optinEmail by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.signup_pro_optin_email) }
    private val optinMail by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.signup_pro_optin_mail) }
    private val optinShareDetails by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.signup_pro_optin_share_details) }
    private val optinGroupement by unsafeLazy { findViewById<BooleanRadioGroup>(R.id.signup_pro_optin_groupement) }

    private val button by bindView<LoadingButton>(R.id.signup_pro_next_button)

    private val disposable = CompositeDisposable()
    private val formValidator = FormValidator()

    private var alertDialog: AlertDialog? = null

    @Inject override lateinit var viewModel: SignUpViewModel
    @Inject lateinit var tagManager: TagManager

    lateinit var addressSearchViewModel: PlacesViewModel
    private var placesQueryList = mutableMapOf<String, PlaceQuery>()
    private lateinit var placesAutoCompleteAdapter: ArrayAdapter<String>
    var showAutoComplete = true


    companion object {
        const val SHOW_PRO_ACTIVITY_EXTRA = 1249
        const val SHOW_EMAIL_ACTIVATION_PRO = 1350
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        formValidator.setFormRootView(scrollView)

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

        countryView.apply {
            values = viewModel.form.selectableCountries
            addOnValueChangeListener { value ->
                (value as Account.Country?).let { country ->
                    viewModel.form.country = country
                    country?.let { postCodeInput.configureForPostalCode(it) }
                }
                optinSms.validate(checkIfEmpty = false)
                postCodeInput.validate(checkIfEmpty = false)
            }
            viewModel.form.country?.let {
                selectedValue = it
                postCodeInput.configureForPostalCode(it)
            }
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
                optinSms.validate(checkIfEmpty = false)
            }
            validator = { value, required -> PhoneField(ANY, { viewModel.form.country }).validate(value, required) }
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

        termsOfServiceText.setTextUrlSpan(R.string.signup_terms_of_service)

        formValidator.getNextEmptyField()?.requestFocus()

        val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                            Builder(this)
                                                    .addApi(Places.GEO_DATA_API)
                                                    .enableAutoManage(this, this)
                                                    .build(),
                                            Geocoder(this, Locale.getDefault()))

        val localSource = AndroidLocationSource(this,
                                                AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(this)))

        addressSearchViewModel = PlacesViewModel(placeSearch, localSource)
        placesAutoCompleteAdapter = ArrayAdapter(this, layout.simple_dropdown_item_1line)

        initAutoCompleation()

    }

    fun initAutoCompleation() {
        val autoCompleteAddress = findViewById<AutoCompleteTextView>(R.id.address_auto_complete)
        autoCompleteAddress?.setAdapter(placesAutoCompleteAdapter)
        autoCompleteAddress?.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(currentText: Editable?) {
                if (currentFocus == autoCompleteAddress) {
                    if (!showAutoComplete) {
                        showAutoComplete = true
                    }
                    currentText?.toString()?.trim()?.let {
                        updateAddressFieldInViewModel(it)
                        addressSearchViewModel.newAutoCompleteQuery(it)
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }


            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

        })

        autoCompleteAddress?.setOnItemClickListener { parent, view, position, id ->
            placesAutoCompleteAdapter.getItem(position)?.let { textAddress ->
                placesQueryList[textAddress]?.let {
                    addressSearchViewModel.newPlaceQuery(it)
                    autoCompleteAddress.setText(it.primaryText)
                    autoCompleteAddress.dismissDropDown()
                    showAutoComplete = false
                    updateFromViewModelWithPrimaryAddress(it.primaryText)

                }
            }
        }

        disposable += addressSearchViewModel.observePlaceQuerysResutl()
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    placesQueryList.clear()
                    placesAutoCompleteAdapter.clear()
                }
                .subscribe({
                               if (showAutoComplete) {
                                   placesQueryList[it.fullText] = it
                                   placesAutoCompleteAdapter.add(it.fullText)
                                   placesAutoCompleteAdapter.notifyDataSetChanged()
                               }
                           }, {
                               Timber.e(it.toString())
                               showAutoComplete = true
                           })

        disposable += addressSearchViewModel.getFullAddressByLatLon()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               onAddressResolved(it)
                           }, {
                               Timber.e(it.toString())
                           })

        disposable += addressSearchViewModel.observeErrors().subscribe({ error ->
                                                                           Log.e("placeQuery", error.toString())
                                                                           Timber.e(error, "error happened during communication with server ")
                                                                       }, {
                                                                           Timber.e(it)
                                                                           CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeErrors()")
                                                                       })

    }

    override fun onAddressResolved(address: Address) {
        viewModel.form.postCode = address.postalCode ?: ""
        viewModel.form.city = address.locality ?: ""
        cityInput.text = viewModel.form.city
        postCodeInput.text = viewModel.form.postCode
    }

    fun updateFromViewModelWithPrimaryAddress(secondAddress: String) {
        findViewById<AutoCompleteTextView>(R.id.address_auto_complete)?.dismissDropDown()
        viewModel.form.address = secondAddress
        viewModel.form.addressValidator.validate(secondAddress, true)
    }

    fun updateAddressFieldInViewModel(text: String) {
        viewModel.form.address = text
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SHOW_EMAIL_ACTIVATION_PRO) {
            finish()
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }
}
