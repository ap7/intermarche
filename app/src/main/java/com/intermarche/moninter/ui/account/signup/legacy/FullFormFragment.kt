package com.intermarche.moninter.ui.account.signup.legacy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.internal.OnConnectionFailedListener
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FullFormLayoutBinding
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.ui.BasePlacesFragment
import com.intermarche.moninter.ui.OnAddressResolved
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.go
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

abstract class FullFormFragment(val isAccountCompletionFlow: Boolean = false) :
    BasePlacesFragment(),
    FullFormViewModel.Listener,
    OnConnectionFailedListener,
    OnAddressResolved {

    abstract val viewModel: FullFormViewModel
    private lateinit var binding: FullFormLayoutBinding
    private var alertDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FullFormLayoutBinding.inflate(inflater, container, false)
        binding.model = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.setupForm()
        viewModel.liveLinkClick.observe(viewLifecycleOwner, { requireActivity().openCustomTab(it) })
        checkAccountCompletionViewConditions()
    }

    private fun checkAccountCompletionViewConditions() {
        if (!isAccountCompletionFlow) {
            return
        }
        if (!viewModel.form.firstName.isNullOrBlank()) {
            binding.fullFormTextinputFirstname.isEnabled = false
        }
        if (!viewModel.form.lastName.isNullOrBlank()) {
            binding.fullFormTextinputLastname.isEnabled = false
        }
    }

    override fun sendScreenTag() {
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
        view?.let {
            viewModel.form.validator.setFormRootView(view as ViewGroup)
        }
        if (BuildConfig.FLAVOR != "pt") {
            binding.root.findViewById<FormTextInputLayout>(R.id.full_form_textinput_nif).apply {
                visibility = View.GONE
                isEnabled = false
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.listener === this) {
            viewModel.listener = null
        }
        alertDialog?.dismiss()
    }

    override fun onMissingMandatoryInfoError() {
        alertDialog = requireActivity().showAlertDialog {
            setTitle(R.string.signup_form_alert_title)
            setMessage(R.string.signup_form_alert_body)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun updateAddressFieldInViewModel(text: String) {
        viewModel.form.address = text
    }

    override fun updateFromViewModelWithPrimaryAddress(secondAddress: String) {
        super.updateFromViewModelWithPrimaryAddress(secondAddress)
        viewModel.form.address = secondAddress
        viewModel.form.addressValidator.validate(secondAddress, true)
    }

    override fun onCountryChanged(country: Account.Country) {
        addressSearchViewModel.countryFilterCode = country.code
    }

    override fun onAddressResolved(address: PlaceSearch.Address) {
        viewModel.form.postCode = address.zipCode.orEmpty()
        viewModel.form.city = address.city.orEmpty()
        lifecycleScope.launch(Dispatchers.IO) {
            viewModel.form.countries.firstOrNull { it.code == address.countryCode }?.let {
                withContext(Dispatchers.Main) {
                    viewModel.form.countryBindable = it.label
                }
            }
        }
    }

    override val onAddressResolvedListener: OnAddressResolved
        get() = this

    override fun getAutoCompleteAddress(): MaterialAutoCompleteTextView? =
        binding.root.findViewById<MaterialAutoCompleteTextView>(R.id.address_auto_complete)

    fun hideAddress() {
        binding.apply {
            fullFormTextinputAddress.go()
            fullFormTextinputPostcode.go()
            fullFormTextinputCountry.go()
            fullFormTextinputCity.go()
            fullFormTextinputLocality.go()
            fullFormTextinputBuilding.go()
        }
    }

    override fun onConnectionFailed(p0: ConnectionResult) {
    }
}
