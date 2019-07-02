package com.intermarche.moninter.ui

import android.R.layout
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.Fragment
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.Builder
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale

abstract class BasePlacesFragment : Fragment(), OnConnectionFailedListener {
    override fun onConnectionFailed(connectionResult: ConnectionResult) {

    }

    lateinit var addressSearchViewModel: PlacesViewModel
    private var placesQueryList = mutableMapOf<String, PlaceQuery>()
    private lateinit var placesAutoCompleteAdapter: ArrayAdapter<String>
    private val compositeDisposable = CompositeDisposable()
    abstract val onAddressResolvedListener: OnAddressResolved
    var showAutoComplete = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                            Builder(requireContext())
                                                    .addApi(Places.GEO_DATA_API)
                                                    .enableAutoManage(requireActivity(), this)
                                                    .build(),
                                            Geocoder(requireContext(), Locale.getDefault()))

        val localSource = AndroidLocationSource(requireContext(),
                                                AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(requireActivity())))

        addressSearchViewModel = PlacesViewModel(placeSearch, localSource)
        placesAutoCompleteAdapter = ArrayAdapter(requireContext(), layout.simple_dropdown_item_1line)

    }

    abstract fun getAutoCompleteAddress(): AutoCompleteTextView?

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val autoCompleteAddress = getAutoCompleteAddress()
        autoCompleteAddress?.setAdapter(placesAutoCompleteAdapter)
        autoCompleteAddress?.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable?) {
                if (activity?.currentFocus == autoCompleteAddress) {
                    if (!showAutoComplete) {
                        showAutoComplete = true
                    }
                    s?.toString()?.trim()?.let {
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


        compositeDisposable += addressSearchViewModel.observePlaceQuerysResutl()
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


        compositeDisposable += addressSearchViewModel.getFullAddressByLatLon()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               onAddressResolvedListener.onAddressResolved(it)
                           }, {
                               Timber.e(it.toString())
                           })

        compositeDisposable += addressSearchViewModel.observeErrors().subscribe({ error ->
                                                                                    Log.e("placeQuery", error.toString())
                                                                                    Timber.e(error, "error happened during communication with server ")
                                                                                }, {
                                                                                    Timber.e(it)
                                                                                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeErrors()")
                                                                                })

    }

    open fun updateFromViewModelWithPrimaryAddress(secondAddress: String) {
        getAutoCompleteAddress()?.dismissDropDown()
    }

    override fun onDestroy() {
        compositeDisposable.clear()
        super.onDestroy()
    }

    abstract fun updateAddressFieldInViewModel(text: String)
}

interface OnAddressResolved {
    fun onAddressResolved(address: Address)
}