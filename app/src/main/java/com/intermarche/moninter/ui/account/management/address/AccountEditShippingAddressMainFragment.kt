package com.intermarche.moninter.ui.account.management.address

import android.R.layout
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProviders
import com.google.android.libraries.places.api.model.TypeFilter.ADDRESS
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressEditMainFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.account_address_edit_main_fragment.view.*
import timber.log.Timber

class AccountEditShippingAddressMainFragment : BaseFragment(), Listener {

    companion object {
        private const val ARG_INITIAL_ADDRESS = "INITIAL_ADDRESS"
        private const val ARG_FORCE_FAVORITE = "FORCE_FAVORITE"
        private const val ARG_RESTRICT_TO_STORE = "RESTRICT_TO_STORE"

        fun newInstance(initialAddress: UserAddress?, forceFavorite: Boolean, restrictToStore: Boolean = false): AccountEditShippingAddressMainFragment =
                AccountEditShippingAddressMainFragment().apply {
                    arguments = Bundle().apply {
                        putParcelable(ARG_INITIAL_ADDRESS, initialAddress)
                        putBoolean(ARG_FORCE_FAVORITE, forceFavorite)
                        putBoolean(ARG_RESTRICT_TO_STORE, restrictToStore)
                    }
                }
    }

    /* *********************************************
     * Callbacks
     * *********************************************/
    interface Callbacks {
        fun onAddressSaved()
        fun onSaveFailed(throwable: Throwable)
        fun onBackToZipcodeRestrictedPart()
        fun onAddressDeleted()
        fun onDeleteFailed(throwable: Throwable)
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Lifecycle
     * *********************************************/

    lateinit var bindings: AccountAddressEditMainFragmentBinding
    private val autoCompleteAddressAdapter by lazy {
        ArrayAdapter<String>(requireContext(), layout.simple_dropdown_item_1line)
    }
    private val placesQueryList = mutableMapOf<String, PlaceQuery>()

    private var compositeDisposable = CompositeDisposable()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        DataBindingUtil.inflate<AccountAddressEditMainFragmentBinding>(inflater,
                                                                       R.layout.account_address_edit_main_fragment,
                                                                       container,
                                                                       false).let {
            bindings = it
            return it.root
        }
    }

    lateinit var viewModel: AccountEditShippingAddressViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProviders.of(requireActivity()).get(AccountEditShippingAddressViewModel::class.java)
        bindings.model = viewModel

        view.auto_complete_shipping.setAdapter(autoCompleteAddressAdapter)
        view.auto_complete_shipping.setOnItemClickListener { parent, _, position, id ->
            autoCompleteAddressAdapter.getItem(position)?.let { textAddress ->
                placesQueryList[textAddress]?.let {
                    viewModel.newPlaceQuery(it)
                    viewModel.setSecondAddressText(it.primaryText)
                    view.auto_complete_shipping?.dismissDropDown()
                    autoCompleteAddressAdapter.clear()
                }
            }
        }
        if (viewModel.restrictToStore) {
            compositeDisposable += viewModel.cityBounds
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribeOn(ItmSchedulers.io())
                    .subscribe({
                                   compositeDisposable += viewModel.observeAutoCompletePlaceResultRestrictedByCity(latLonBounds = it)
                                           .observeOn(ItmSchedulers.mainThread())
                                           .flatMap {
                                               Observable.fromIterable(it)
                                           }
                                           .map {
                                               PlaceQuery(id = it.placeId, fullText = it.fullText.toString(), primaryText = it.primaryText.toString())
                                           }
                                           .distinct()
                                           .doOnSubscribe {
                                               autoCompleteAddressAdapter.clear()
                                               placesQueryList.clear()
                                           }
                                           .subscribe({
                                                          placesQueryList[it.fullText] = it
                                                          autoCompleteAddressAdapter.add(it.fullText)
                                                          Log.e("placeQuery", it.toString())
                                                          autoCompleteAddressAdapter.notifyDataSetChanged()
                                                      }, {
                                                          Timber.e(it.toString())
                                                      })
                               }, {
                                   compositeDisposable += notRestrictedStoreAutoComplete()
                               })
        } else {
            compositeDisposable += notRestrictedStoreAutoComplete()

        }


    }

    private fun notRestrictedStoreAutoComplete(): Disposable {
        return viewModel.observePlaceQuerysResutlDistinct(ADDRESS)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    autoCompleteAddressAdapter.clear()
                    placesQueryList.clear()
                }
                .subscribe({
                               placesQueryList[it.fullText] = it
                               autoCompleteAddressAdapter.add(it.fullText)
                               Log.e("placeQuery", it.toString())
                               autoCompleteAddressAdapter.notifyDataSetChanged()
                           }, {
                               Timber.e(it.toString())
                           })
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        callbacks = context as? Callbacks
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
        compositeDisposable.clear()
    }

    /* *********************************************
     * View Model Handlers
     * *********************************************/

    override fun onAddressSaved() {
        callbacks?.onAddressSaved()
    }

    override fun onSaveFailed(throwable: Throwable) {
        callbacks?.onSaveFailed(throwable)
    }

    override fun onEditRestrictedPart() {
        if (arguments?.getBoolean(ARG_RESTRICT_TO_STORE) == false) return
        callbacks?.onBackToZipcodeRestrictedPart()
    }

    override fun onAddressDeleted() {
        callbacks?.onAddressDeleted()
    }

    override fun onDeleteFailed(throwable: Throwable) {
        callbacks?.onDeleteFailed(throwable)
    }
}
