package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.location.Address
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FullFormLayoutBinding
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.ui.BasePlacesFragment
import com.intermarche.moninter.ui.OnAddressResolved
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.Listener
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.setTextUrlSpan
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class SignUpTypePartFragment : BasePlacesFragment(), Listener, OnConnectionFailedListener, OnAddressResolved {
    override fun updateAddressFieldInViewModel(text: String) {
        viewModel.form.address = text
    }


    override fun updateFromViewModelWithPrimaryAddress(secondAddress: String) {
        super.updateFromViewModelWithPrimaryAddress(secondAddress)
        viewModel.form.address = secondAddress
        viewModel.form.addressValidator.validate(secondAddress, true)
    }

    override fun onCountryChanged(country: Country) {
        addressSearchViewModel.countryFilterCode = country.code

    }


    override fun onAddressResolved(address: Address) {
        viewModel.form.postCode = address.postalCode ?: ""
        viewModel.form.city = address.locality ?: ""
    }

    override val onAddressResolvedListener: OnAddressResolved
        get() = this

    override fun getAutoCompleteAddress() = binding.root.findViewById<AutoCompleteTextView>(R.id.address_auto_complete)

    override fun onConnectionFailed(p0: ConnectionResult) {

    }

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    val activity: Activity
        get() = requireActivity()

    @Inject lateinit var viewModel: SignUpViewModel

    private lateinit var binding: FullFormLayoutBinding
    private var alertDialog: AlertDialog? = null
    private var isDisplayed: Boolean = false


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.full_form_layout, container, false)
        binding.model = viewModel
        tagManager.sendSecondViewCreateAccountParticular()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val termsOfServiceView = view.findViewById<TextView>(R.id.full_form_part_terms_of_service)
        termsOfServiceView.setTextUrlSpan(R.string.signup_terms_of_service)
        if (isDisplayed) {
            viewModel.form.validator.setFormRootView(view as ViewGroup)
        }
        view.findViewById<TextView>(R.id.optin_message_partners)
                .setTextUrlSpan(R.string.optin_account_creation_form_accept_message_partners)

        viewModel.liveLinkClick.observe(this, Observer { activity.openCustomTab(it) })
    }

    override fun sendScreenTag() {
    }

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        isDisplayed = isVisibleToUser
        view?.let {
            viewModel.form.validator.setFormRootView(view as ViewGroup)
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.listener === this) {
            viewModel.listener = null
        }
        alertDialog?.dismiss()
    }

    override fun onAccountCreated() {
        if (isAdded) {
            tagManager.tagEvent(activity, eventLabel = getString(R.string.event_label_succes), appellant = getString(R.string.interaction_account_creation_identity_create))
        }
        activity.goTo(EmailActivationActivity.createFirstStepIntent(activity, viewModel.form.email!!))
        activity.injector.releaseSignUpComponent()
        activity.finish()
    }

    override fun onError(error: Throwable) {
        if (isAdded) {
            tagManager.tagEvent(activity, eventLabel = getString(R.string.event_label_fail), appellant = getString(R.string.interaction_account_creation_identity_create))
        }
        activity.displaySnackbar(error.toCommonErrorString(resources,true))
    }

    override fun onMissingMandatoryInfoError() {
        alertDialog = activity.showAlertDialog {
            setTitle(R.string.signup_form_alert_title)
            setMessage(R.string.signup_form_alert_body)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }
}

