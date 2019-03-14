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
import com.intermarche.moninter.databinding.AccountAddressEditZipcodeFragmentBinding
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressMainFragment.Companion
import com.intermarche.moninter.ui.account.management.address.EditCityViewModel.Listener
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.account_address_edit_main_fragment.view.*
import kotlinx.android.synthetic.main.account_address_edit_zipcode_fragment.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class AccountEditShippingAddressRestrictZipcodeFragment : Fragment(), Listener {


    companion object {
        private const val ARG_FORCE_FAVORITE = "FORCE_FAVORITE"


        fun newInstance(forceFavorite: Boolean) = AccountEditShippingAddressRestrictZipcodeFragment().apply {
            arguments = Bundle().apply {
                putBoolean(ARG_FORCE_FAVORITE, forceFavorite)
            }
        }
    }

    /* *********************************************
     * Callbacks
     * *********************************************/
    interface Callbacks {
        fun onZipcodeValidated(zipcodeView: View, cityView: View)
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Lifecycle
     * *********************************************/

    val compositeDisposable = CompositeDisposable()

    lateinit var binding: AccountAddressEditZipcodeFragmentBinding
    @Inject lateinit var vmFactory: EditShippingAddressAssets

    lateinit var viewModel: AccountEditShippingAddressViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        DataBindingUtil.inflate<AccountAddressEditZipcodeFragmentBinding>(inflater,
                                                                          R.layout.account_address_edit_zipcode_fragment,
                                                                          container,
                                                                          false).let {
            binding = it
            return it.root
        }
    }

    private val autoCompleteAddressAdapter by lazy {
        ArrayAdapter<String>(requireContext(), layout.simple_dropdown_item_1line)
    }
    private val placesQueryList = mutableMapOf<String, PlaceQuery>()


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        injector.appComponent().inject(this)
        val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                            Builder(requireContext())
                                                    .addApi(Places.GEO_DATA_API)
                                                    .enableAutoManage(requireActivity(), requireActivity() as OnConnectionFailedListener)
                                                    .build(),
                                            Geocoder(requireContext(), Locale.getDefault()))
        val locationSource = AndroidLocationSource(requireContext(),
                                                   AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(requireActivity())))
        // Depending on the situation, this viewModel may be shared with another fragment inside the same activity
        // => that's why getActivityViewModel()
        requiredArguments {
            viewModel = AccountEditShippingAddressViewModelPlacesFactory(vmFactory, null, getBoolean(ARG_FORCE_FAVORITE, false), true, placeSearch, locationSource).supply()
        }
        view.auto_complete_shipping?.setOnItemClickListener { parent, _, position, id ->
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
        binding.cityViewModel = viewModel.cityViewModel
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        callbacks = context as Callbacks
        compositeDisposable.clear()
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    override fun onResume() {
        super.onResume()
        viewModel.cityViewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.cityViewModel.listener = null

    }

    override fun onAddressValidated() {
        callbacks?.onZipcodeValidated(account_address_edit_zipcode, account_address_edit_city)
    }

}