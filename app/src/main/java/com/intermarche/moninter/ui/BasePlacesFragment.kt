package com.intermarche.moninter.ui

import android.R.layout
import android.location.Address
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.Fragment
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

abstract class BasePlacesFragment : Fragment() {
    private lateinit var addressSearchViewModel: PlacesViewModel
    private var placesQueryList = mutableMapOf<String, PlaceQuery>()
    private lateinit var placesAutoCompleteAdapter: ArrayAdapter<String>
    private val compositeDisposable = CompositeDisposable()
    abstract val onAddressResolvedListener: OnAddressResolved


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        placesAutoCompleteAdapter = ArrayAdapter(requireContext(), layout.simple_dropdown_item_1line)

    }

    abstract fun getAutoCompleteAddress(): AutoCompleteTextView?

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val autoCompleteAddress = getAutoCompleteAddress()
        autoCompleteAddress?.setAdapter(placesAutoCompleteAdapter)
        autoCompleteAddress?.setAdapter(placesAutoCompleteAdapter)
        autoCompleteAddress?.addTextChangedListener(object : TextWatcher {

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
        autoCompleteAddress?.setOnItemClickListener { parent, view, position, id ->
            placesAutoCompleteAdapter.getItem(position)?.let { textAddress ->
                placesQueryList[textAddress]?.let {
                    addressSearchViewModel.newPlaceQuery(it)
                }
            }
        }


        compositeDisposable += addressSearchViewModel.observePlaceQuerysResutl()
                .doOnSubscribe {
                    placesQueryList.clear()
                    placesAutoCompleteAdapter.clear()
                }
                .subscribe({
                               placesQueryList[it.text] = it
                               placesAutoCompleteAdapter.add(it.text)
                               placesAutoCompleteAdapter.notifyDataSetChanged()
                           }, {
                               Timber.e(it.toString())
                           })


        compositeDisposable += addressSearchViewModel.getFullAddressByLatLon()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe {
                    onAddressResolvedListener.onAddressResolved(it)
                }

        compositeDisposable += addressSearchViewModel.observeErrors().subscribe { error ->
            Timber.e(error, "error happened during communication with server ")
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.clear()
    }
}

interface OnAddressResolved {
    fun onAddressResolved(address: Address)
}