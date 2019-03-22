package com.intermarche.moninter.ui.account.management.address

import android.R.layout
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.Builder
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.places.Places
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountAddressBillingEditActivityBinding
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.account_address_billing_edit_activity.*
import kotlinx.android.synthetic.main.full_form_layout.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

/**
 * Edit user's billing address.
 */
class AccountEditBillingAddressActivity : BaseActivity(R.layout.account_address_billing_edit_activity), OnConnectionFailedListener {
    override fun onConnectionFailed(connectionResult: ConnectionResult) {

    }

    companion object {
        private const val INITIAL_BILLING_ADDRESS_EXTRA = "INITIAL_BILLING_ADDRESS_EXTRA"

        fun createIntent(context: Context, billingAddress: BillingAddress): Intent {
            return context.intentFor<AccountEditBillingAddressActivity>().apply {
                putExtra(INITIAL_BILLING_ADDRESS_EXTRA, billingAddress)
            }
        }
    }

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var vmAssets: EditBillingAddressViewModelAssets
    lateinit var viewModel: AccountEditBillingAddressViewModel
    private val bindings by bind<AccountAddressBillingEditActivityBinding>(R.id.account_address_edit)
    private val autoCompleteAddressAdapter by lazy {
        ArrayAdapter<String>(this, layout.simple_dropdown_item_1line)
    }
    private val placesQueryList = mutableMapOf<String, PlaceQuery>()

    private var compositeDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val placeSearch = GooglePlaceSearch(Places.GeoDataApi,
                                            Builder(this)
                                                    .addApi(Places.GEO_DATA_API)
                                                    .enableAutoManage(this, this)
                                                    .build(),
                                            Geocoder(this, Locale.getDefault()))
        val locationSource = AndroidLocationSource(this,
                                                   AndroidLocationProvider(LocationServices.getFusedLocationProviderClient(this)))
        viewModel = AccountEditBillingAddressViewModelPlacesFactory(editBillingAddressViewModelAssets = vmAssets, placeSearch = placeSearch, locationSource = locationSource).supply(initialAddress = intent.getParcelableExtra(INITIAL_BILLING_ADDRESS_EXTRA))

        bindings.model = viewModel
        bindings.addressBillingAutoComplete.setAdapter(autoCompleteAddressAdapter)
        address_billing_auto_complete.setOnItemClickListener { parent, view, position, id ->
            autoCompleteAddressAdapter.getItem(position)?.let { textAddress ->
                placesQueryList[textAddress]?.let {
                    viewModel.setSecondAddressText(it.primaryText)
                    viewModel.newPlaceQuery(it)
                    address_billing_auto_complete?.dismissDropDown()
                    autoCompleteAddressAdapter.clear()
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
                               placesQueryList[it.fullText] = it
                               autoCompleteAddressAdapter.add(it.fullText)
                               autoCompleteAddressAdapter.notifyDataSetChanged()
                           }, {
                               Timber.e(it.toString())
                           })

        tagManager.sendEditBillingAddressView()
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) {
            viewModel.listener = listener
        }
    }

    override fun onPause() {
        super.onPause()
        if (::viewModel.isInitialized) {
            viewModel.listener = null
        }
    }


    /* *********************************************
     * ViewModel listener
     * *********************************************/
    private val listener = object : AccountEditBillingAddressViewModel.Listener {
        override fun onAddressSaved() {
            tagManager.sendSavedBillingAddress()
            setResult(RESULT_OK)
            finish()
        }

        override fun onSaveError(throwable: Throwable) {
            Timber.w(throwable, "Save billing address failed")
            displaySnackbar(throwable.toCommonErrorStringRes(isWriteOperation = true), Snackbar.LENGTH_LONG)
        }
    }

    /* *********************************************
     * Navigation
     * *********************************************/

    override fun onSupportNavigateUp(): Boolean = finish().let { true }

}
