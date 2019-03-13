package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.Builder
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.FullFormLayoutBinding
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.BasePlacesFragment
import com.intermarche.moninter.ui.OnAddressResolved
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.Listener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class SignUpTypePartFragment : BasePlacesFragment(), Listener, OnConnectionFailedListener, OnAddressResolved {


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

    @Inject
    lateinit var tagManager: TagManager

    private lateinit var binding: FullFormLayoutBinding
    private var alertDialog: AlertDialog? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.full_form_layout, container, true)
        binding.model = viewModel
        tagManager.sendSecondViewCreateAccountParticular()
        return binding.root
    }


    override fun onAttach(context: Context?) {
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
        activity.goTo(EmailActivationActivity.createFirstStepIntent(activity, viewModel.form.email!!))
        activity.injector.releaseSignUpComponent()
        activity.finish()
    }

    override fun onError(error: Throwable) {
        activity.displaySnackbar(error.toCommonErrorStringRes(true))
    }

    override fun onMissingMandatoryInfoError() {
        alertDialog = activity.showAlertDialog {
            setTitle(R.string.signup_form_alert_title)
            setMessage(R.string.signup_form_alert_body)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }


}

