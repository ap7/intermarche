package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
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
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.Listener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.PlacesViewModel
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


class SignUpTypePartFragment : Fragment(), Listener, OnConnectionFailedListener {
    override fun onConnectionFailed(p0: ConnectionResult) {

    }

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    val activity: Activity
        get() = requireActivity()

    @Inject lateinit var viewModel: SignUpViewModel
    private lateinit var addressSearchViewModel: PlacesViewModel

    @Inject
    lateinit var tagManager: TagManager

    private lateinit var binding: FullFormLayoutBinding
    private val compositeDisposable = CompositeDisposable()
    private var alertDialog: AlertDialog? = null

    private lateinit var placesAutoCompleteAdapter: ArrayAdapter<String>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.full_form_layout, container, true)
        tagManager.sendSecondViewCreateAccountParticular()
        return binding.root
    }


    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding.model = viewModel
        val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                            Builder(activity)
                                                    .addApi(Places.GEO_DATA_API)
                                                    .enableAutoManage(activity as FragmentActivity, this)
                                                    .build(),
                                            Geocoder(activity, Locale.getDefault()))

        val localSource = AndroidLocationSource(activity,
                                                AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(activity)))

        addressSearchViewModel = PlacesViewModel(placeSearch, localSource)
        addressSearchViewModel.shouldFilterByCountry = false
        placesAutoCompleteAdapter = ArrayAdapter(activity, android.R.layout.simple_dropdown_item_1line)
        val addressAutoComplete = binding.root.findViewById<AutoCompleteTextView>(R.id.address_auto_complete)
        addressAutoComplete.setAdapter(placesAutoCompleteAdapter)
        addressAutoComplete.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable?) {
                s?.toString()?.let {
                    addressSearchViewModel.newAutoCompleteQuery(it)
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }


            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

        })
        addressAutoComplete.setOnItemClickListener { parent, view, position, id ->
            placesAutoCompleteAdapter.getItem(position)?.let {
                addressSearchViewModel.newAutoCompleteQuery(it)
            }
        }
        compositeDisposable += addressSearchViewModel.observeAutoCompletePlaceResult()
                .observeOn(ItmSchedulers.mainThread())
                .flatMap {
                    Observable.fromIterable(it)
                }
                .map {
                    PlaceQuery(it.placeId, it.fullText.toString())
                }
                .doOnSubscribe {
                    placesAutoCompleteAdapter.clear()
                }
                .subscribe({
                               placesAutoCompleteAdapter.add(it.text)
                               placesAutoCompleteAdapter.notifyDataSetChanged()
                           }, {
                               Timber.e(it.toString())
                           })
        compositeDisposable += addressSearchViewModel.getFullAddressByLatLon()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe {
                    viewModel.form.postCode = it.postalCode ?: ""
                    viewModel.form.city = it.locality ?: ""
                }
        compositeDisposable += addressSearchViewModel.observeErrors().subscribe { error ->
            Timber.e(error, "error happened during communication with server ")
            val message = error.toCommonErrorStringRes()
            activity.displaySnackbar(message, R.string.search_snackbar_cta_ok, Snackbar.LENGTH_INDEFINITE) { snackbar -> snackbar.dismiss() }
        }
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
        compositeDisposable.clear()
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

class PlaceQueryAdapter(context: Context) : ArrayAdapter<PlaceQuery>(context, android.R.layout.simple_dropdown_item_1line) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View? {
        var itemView = convertView
        if (convertView != null) {
            val inflater = (context as Activity).layoutInflater
            itemView = inflater.inflate(android.R.layout.simple_dropdown_item_1line, parent, false)

        }
        val textViewAddress = itemView?.findViewById<TextView>(android.R.id.text1)
        textViewAddress?.text = getItem(position)?.text ?: ""
        return itemView
    }


}

