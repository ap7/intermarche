package com.intermarche.moninter.ui.account.management.address

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressEditMainFragmentBinding
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch.TypeFilter.ADDRESS
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.launch
import timber.log.Timber

class AccountEditShippingAddressMainFragment : BaseFragment(), Listener {

    companion object {
        private const val ARG_FORCE_FAVORITE = "FORCE_FAVORITE"
        private const val ARG_RESTRICT_TO_STORE = "RESTRICT_TO_STORE"

        fun newInstance(
            forceFavorite: Boolean,
            restrictToStore: Boolean = false
        ): AccountEditShippingAddressMainFragment =
            AccountEditShippingAddressMainFragment().apply {
                arguments = Bundle().apply {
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
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Lifecycle
     * *********************************************/

    lateinit var bindings: AccountAddressEditMainFragmentBinding

    private val placesQueryList = mutableMapOf<String, PlaceQuery>()

    private var compositeDisposable = CompositeDisposable()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        DataBindingUtil.inflate<AccountAddressEditMainFragmentBinding>(
            inflater,
            R.layout.account_address_edit_main_fragment,
            container,
            false
        ).let {
            bindings = it
            return it.root
        }
    }

    val viewModel: AccountEditShippingAddressViewModel by activityViewModels {
        (requireActivity() as AccountEditShippingAddressActivity).viewModelFactory
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindings.model = viewModel

        bindings.autoCompleteShipping.setOnItemClickListener { parent, view, position, id ->
            bindings.autoCompleteShipping.text.toString().let {
                Timber.e("selection $it")
                placesQueryList[it]?.let {
                    bindings.autoCompleteShipping.setText(it.primaryText, false)
                    viewModel.newPlaceQuery(it)
                }
            }
        }
        if (viewModel.restrictToStore) {
            compositeDisposable += viewModel.cityBounds
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ latLonBounds ->
                    compositeDisposable += viewModel.observeAutoCompletePlaceResultRestrictedByCity(
                        latLonBounds = latLonBounds
                    )
                        .observeOn(ItmSchedulers.mainThread())
                        .map { autocompletePredictions ->
                            autocompletePredictions.distinct().map {
                                PlaceQuery(
                                    id = it.placeId,
                                    fullText = it.fullText.toString(),
                                    primaryText = it.primaryText.toString()
                                )
                            }
                        }
                        .doOnSubscribe {
                            placesQueryList.clear()
                        }
                        .subscribe({
                            bindings.autoCompleteShipping.setSimpleItems(
                                it.map {
                                    val fullText = it.fullText
                                    placesQueryList[fullText] = it
                                    fullText
                                }.toTypedArray()
                            )

                            Log.e("placeQuery", it.toString())
                        }, {
                            Timber.e(it.toString())
                        })
                }, {
                    compositeDisposable += notRestrictedStoreAutoComplete()
                })
        } else {
            compositeDisposable += notRestrictedStoreAutoComplete()
        }
        collectEvents()
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        is AccountEditShippingAddressViewModel.SingleEvent.OnDeleteFailure -> {
                            requireActivity().displaySnackbar(
                                messageString = it.throwable.toCommonErrorString(
                                    resources,
                                    isWriteOperation = true
                                ),
                                duration = Snackbar.LENGTH_LONG
                            )
                        }
                        AccountEditShippingAddressViewModel.SingleEvent.OnDeleteSuccess -> {
                            tagManager.sendDeleteShippingAddress()
                            requireActivity().apply {
                                setResult(Activity.RESULT_OK)
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun notRestrictedStoreAutoComplete(): Disposable {
        return viewModel.observePlaceQuerysResutlDistinct(ADDRESS)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                placesQueryList.clear()
            }
            .subscribe({ list ->
                bindings.autoCompleteShipping.setSimpleItems(
                    list.map {
                        placesQueryList[it.fullText] = it
                        it.fullText
                    }.toTypedArray()
                )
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
}
