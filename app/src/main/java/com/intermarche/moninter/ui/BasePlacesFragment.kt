package com.intermarche.moninter.ui

import android.R.layout
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch.TypeFilter.ADDRESS
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.monInterApplication
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

abstract class BasePlacesFragment : BaseFragment(), OnConnectionFailedListener {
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

        val placeSearch = GooglePlaceSearch(
            geocoder = Geocoder(requireContext(), countryLocale),
            client = monInterApplication.placesClient
        )

        val localSource = AndroidLocationSource(
            requireContext(),
            AndroidLocationProvider(
                client = LocationServices.getFusedLocationProviderClient(
                    requireActivity()
                ),
                context = requireContext()
            )
        )

        addressSearchViewModel = PlacesViewModel(placeSearch, localSource)
        placesAutoCompleteAdapter =
            ArrayAdapter(requireContext(), layout.simple_dropdown_item_1line)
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
                    autoCompleteAddress.setSelection(it.primaryText.length)
                    autoCompleteAddress.dismissDropDown()
                    showAutoComplete = false
                    updateFromViewModelWithPrimaryAddress(it.primaryText)
                }
            }
        }

        compositeDisposable += addressSearchViewModel.observePlaceQuerysResutlDistinct(ADDRESS)
            .subscribeOn(ItmSchedulers.io())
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

        compositeDisposable += addressSearchViewModel.observePlaceSearchResult()
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                it.value?.let {
                    onAddressResolvedListener.onAddressResolved(it)
                }
            }, {
                Timber.e(it.toString())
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
    fun onAddressResolved(address: PlaceSearch.Address)
}
