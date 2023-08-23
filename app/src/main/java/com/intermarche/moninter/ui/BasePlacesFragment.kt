package com.intermarche.moninter.ui

import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.material.textfield.MaterialAutoCompleteTextView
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
    private val compositeDisposable = CompositeDisposable()
    abstract val onAddressResolvedListener: OnAddressResolved
    var showAutoComplete = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val placeSearch = GooglePlaceSearch(
            geocoder = Geocoder(requireContext(), countryLocale),
            client = monInterApplication.placesClient,
        )

        val localSource = AndroidLocationSource(
            requireContext(),
            AndroidLocationProvider(
                client = LocationServices.getFusedLocationProviderClient(
                    requireActivity(),
                ),
                context = requireContext(),
            ),
        )

        addressSearchViewModel =
            PlacesViewModel(placeSearch, localSource, application = requireActivity().application)
    }

    abstract fun getAutoCompleteAddress(): MaterialAutoCompleteTextView?

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val autoCompleteAddress = getAutoCompleteAddress()
        autoCompleteAddress?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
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

            override fun afterTextChanged(s: Editable?) {
            }
        })
        autoCompleteAddress?.setOnItemClickListener { parent, view, position, id ->
            autoCompleteAddress.text.toString().let {
                Timber.e("selection $it")
                placesQueryList[it]?.let {
                    autoCompleteAddress.setText(it.primaryText, false)
                    addressSearchViewModel.newPlaceQuery(it)
                    updateFromViewModelWithPrimaryAddress(it.primaryText)
                }
            }
        }

        compositeDisposable += addressSearchViewModel.observePlaceQuerysResutlDistinct(ADDRESS)
            .subscribeOn(ItmSchedulers.io())
            .map {
                placesQueryList.clear()
                it.map {
                    val fullText = it.fullText
                    placesQueryList[fullText] = it
                    fullText
                }
            }
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                autoCompleteAddress?.setSimpleItems(emptyArray())
            }
            .subscribe({ list ->
                autoCompleteAddress?.setSimpleItems(list.toTypedArray())
            }, {
                Timber.e(it.toString())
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
