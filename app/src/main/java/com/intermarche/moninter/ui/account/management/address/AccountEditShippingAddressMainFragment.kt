package com.intermarche.moninter.ui.account.management.address

import android.R.layout
import android.content.Context
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.Builder
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressEditMainFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.account_address_billing_edit_activity.*
import kotlinx.android.synthetic.main.account_address_edit_main_fragment.view.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class AccountEditShippingAddressMainFragment : Fragment(), Listener {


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
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Lifecycle
     * *********************************************/

    lateinit var bindings: AccountAddressEditMainFragmentBinding
    @Inject lateinit var vmFactory: EditShippingAddressAssets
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
        val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                            Builder(requireContext())
                                                    .addApi(Places.GEO_DATA_API)
                                                    .enableAutoManage(requireActivity(), requireActivity() as OnConnectionFailedListener)
                                                    .build(),
                                            Geocoder(requireContext(), Locale.getDefault()))
        val locationSource = AndroidLocationSource(requireContext(),
                                                   AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(requireActivity())))
        injector.appComponent().inject(this)

        // Depending on the situation, this viewModel may be shared with another fragment inside the same activity
        // => that's why getActivityViewModel()
        requiredArguments {
            viewModel = AccountEditShippingAddressViewModelPlacesFactory(vmFactory, getParcelable(ARG_INITIAL_ADDRESS), getBoolean(ARG_FORCE_FAVORITE, false), getBoolean(ARG_RESTRICT_TO_STORE, false), placeSearch, locationSource).supply()
            bindings.model = viewModel
        }
        view.auto_complete_shipping.setAdapter(autoCompleteAddressAdapter)
        view.auto_complete_shipping.setOnItemClickListener { parent, view, position, id ->
            autoCompleteAddressAdapter.getItem(position)?.let { textAddress ->
                placesQueryList[textAddress]?.let {
                    viewModel.newPlaceQuery(it)
                }
            }
        }

        compositeDisposable += viewModel.observePlaceQuerysResutl()
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    autoCompleteAddressAdapter.clear()
                    placesQueryList.clear()
                }
                .subscribe({
                               placesQueryList[it.text] = it
                               autoCompleteAddressAdapter.add(it.text)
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

    override fun onAttach(context: Context?) {
        super.onAttach(context)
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
        if (!arguments!!.getBoolean(ARG_RESTRICT_TO_STORE)) throw IllegalStateException("Not in zipcode-restricted mode !")
        callbacks?.onBackToZipcodeRestrictedPart()
    }
}
