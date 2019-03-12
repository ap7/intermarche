package com.intermarche.moninter.ui.account.signup

import android.app.DatePickerDialog
import android.content.Context
import android.location.Geocoder
import android.os.Bundle
import android.text.Html
import android.text.Spannable
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.places.Places
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.ItmLinkSpan
import com.intermarche.moninter.ui.account.configureForPostalCode
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.DateInputView
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.PlacesViewModel
import com.intermarche.moninter.ui.store.SearchLayoutManager
import com.intermarche.moninter.ui.store.SearchLayoutManager.OnQueryListener
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.findView
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Completable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Locale


abstract class FullFormFragment(private val isDisplayingTermsOfService: Boolean = false,
                                private val actionLabel: Int = R.string.signup_create_account_cta) : Fragment(), OnConnectionFailedListener {


    abstract val validationAction: () -> Completable
    abstract val validationCallback: () -> Unit

    abstract val form: FullFormModel
    private val scrollView by bindView<ScrollView>(R.id.full_form_scrollview)
    private val genderView by bindView<OptionalSpinner>(R.id.full_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_firstname)
    private val emailInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_email)
    private val addressSearchView by bindView<SearchView>(R.id.address_search_view)
    private val birthDate by bindView<DateInputView>(R.id.full_form_birthday)
    private val buildingInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_building)
    private val sublocalityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_locality)
    private val cityInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_city)
    private val postCodeInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_postcode)
    private val countryView by bindView<OptionalSpinner>(R.id.full_form_country_autocomplete)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.full_form_textinput_phone)

    private val optinSms by bindView<BooleanRadioGroup>(R.id.full_form_optin_sms)
    private val optinEmail by unsafeLazy { findView<BooleanRadioGroup>(R.id.full_form_optin_email) }
    private val optinMail by unsafeLazy { findView<BooleanRadioGroup>(R.id.full_form_optin_mail) }
    private val optinShareDetails by unsafeLazy { findView<BooleanRadioGroup>(R.id.full_form_optin_share_details) }

    private val termsOfServiceView by bindView<TextView>(R.id.full_form_part_terms_of_service)

    private val button by bindView<LoadingButton>(R.id.full_form_next_button)

    private val formValidator = FormValidator()

    private val compositeDisposable = CompositeDisposable()

    private var dialog: DatePickerDialog? = null

    private lateinit var searchLayoutManager: SearchLayoutManager
    private lateinit var addressSearchViewModel: PlacesViewModel

    /**
     * Called when a fragment is first attached to its activity.
     * [.onCreate] will be called after this.
     *
     */
    override fun onAttach(context: Context?) {
        super.onAttach(context)
        context?.let {
            val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                                GoogleApiClient.Builder(it)
                                                        .addApi(Places.GEO_DATA_API)
                                                        .enableAutoManage(it as FragmentActivity, this)
                                                        .build(),
                                                Geocoder(it.application, Locale.getDefault()))
            addressSearchViewModel = PlacesViewModel(placeSearch)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.full_form_layout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        formValidator.setFormRootView(scrollView)
        initFormFields()
    }

    override fun onPause() {
        compositeDisposable.clear()
        dialog?.dismiss()
        super.onPause()
    }

    override fun onDestroy() {
        button.dispose()
        super.onDestroy()
    }

    private fun initFormFields() {
        birthDate.date = form.birthDate
        birthDate.onDateChanged = { form.birthDate = it }

        genderView.apply {
            values = form.selectableGenders
            addOnValueChangeListener { value -> form.gender = value as Account.Gender? }
            form.gender?.let { selectedValue = it }
        }

        optinSms.validator = SmsOptinField({ form.country }, { form.phone })
        optinSms.apply {
            addOnOptionChangeListener { value -> form.optinSms = value }
            form.optinSms?.let { value = it }
        }

        optinEmail.apply {
            addOnOptionChangeListener { value -> form.optinEmail = value }
            form.optinEmail?.let { value = it }
        }
        optinMail.apply {
            addOnOptionChangeListener { value -> form.optinMail = value }
            form.optinMail?.let { value = it }
        }
        optinShareDetails.apply {
            addOnOptionChangeListener { value -> form.optinShareDetails = value }
            form.optinShareDetails?.let { value = it }
        }

        countryView.apply {
            values = form.selectableCountries
            addOnValueChangeListener { value ->
                (value as Account.Country?).let { country ->
                    form.country = country
                    country?.let { postCodeInput.configureForPostalCode(it) }
                }
                optinSms.validate(checkIfEmpty = false)
                postCodeInput.validate(checkIfEmpty = false)
            }
            form.country?.let {
                selectedValue = it
                postCodeInput.configureForPostalCode(it)
            }
        }

        lastNameInput.apply {
            text = form.lastName
            validator = Field.LastNameField::validate
            textChangeListener = form::lastName::set
        }

        firstNameInput.apply {
            text = form.firstName
            validator = Field.FirstNameField::validate
            textChangeListener = form::firstName::set
        }

        emailInput.apply {
            text = form.email
            validator = Field.EmailField::validate
            textChangeListener = form::email::set
        }

        phoneInput.apply {
            text = form.phone
            textChangeListener = {
                form.phone = it
                optinSms.validate(checkIfEmpty = false)
            }
            validator = { value, required -> Field.PhoneField(ANY, { form.country }).validate(value, required) }
        }
//        addressInput.apply {
//            text = form.address
//            textChangeListener = form::address::set
//            validator = Field.AddressField::validate
//        }
        addressSearchView.apply {
            searchLayoutManager = SearchLayoutManager(rootView, this).apply {
                onQueryListener = object : OnQueryListener {
                    override fun onQuerySubmit(query: PlaceQuery): Boolean {
                        return addressSearchViewModel.newPlaceQuery(query)
                    }

                    override fun onTextChange(text: String): Boolean {
                        return addressSearchViewModel.newAutoCompleteQuery(text)

                    }

                }
            }

        }
        buildingInput.apply {
            text = form.building
            textChangeListener = form::building::set
            validator = Field.BuildingField::validate
        }
        sublocalityInput.apply {
            text = form.sublocality
            textChangeListener = form::sublocality::set
            validator = Field.SublocalityField::validate
        }

        postCodeInput.apply {
            text = form.postCode
            textChangeListener = form::postCode::set
            validator = { value, required -> Field.PostCodeField({ form.country }).validate(value, required) }
        }

        cityInput.apply {
            text = form.city
            textChangeListener = form::city::set
            validator = Field.CityField::validate
        }

        termsOfServiceView.apply {
            if (isDisplayingTermsOfService) {
                val termsOfServiceSpannable = Html.fromHtml(resources.getString(R.string.signup_terms_of_service)) as Spannable
                for (urlSpan in termsOfServiceSpannable.getSpans(0, termsOfServiceSpannable.length, URLSpan::class.java)) {
                    termsOfServiceSpannable.setSpan(ItmLinkSpan(), termsOfServiceSpannable.getSpanStart(urlSpan), termsOfServiceSpannable.getSpanEnd(urlSpan), 0)
                }
                movementMethod = LinkMovementMethod.getInstance()
                text = termsOfServiceSpannable
                visibility = VISIBLE
            } else {
                visibility = GONE
            }
        }

        formValidator.getNextEmptyField()?.requestFocus()

        button.apply {
            setText(actionLabel)
            setOnClickListener { updateAccount() }
        }


    }

    private fun updateAccount() {
        if (formValidator.validateForm()) {
            compositeDisposable += validationAction()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.startAnimation() }
                    .doFinally { button.revertAnimation() }
                    .subscribe({
                                   validationCallback()
                               },
                               { throwable ->
                                   Timber.w(throwable)
                                   activity?.displaySnackbar(R.string.full_form_submit_error_message,
                                                             R.string.full_form_submit_error_retry,
                                                             Snackbar.LENGTH_LONG,
                                                             SnackbarType.ERROR) { updateAccount() }
                               })
        }
    }

    override fun onConnectionFailed(p0: ConnectionResult) {

    }
}


