package com.intermarche.moninter.ui.account.management.address

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProviders
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.gms.location.LocationServices
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.GooglePlaceSearch
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.monInterApplication
import javax.inject.Inject

/**
 * Edit an address.
 */
class AccountEditShippingAddressActivity :
    BaseActivity(R.layout.account_address_edit_activity),
    AccountEditShippingAddressMainFragment.Callbacks,
    AccountEditShippingAddressRestrictZipcodeFragment.Callbacks,
    OnConnectionFailedListener {

    companion object {
        const val INITIAL_ADDRESS_EXTRA = "INITIAL_ADDRESS_EXTRA"
        private const val MARK_AS_FAVORITE_EXTRA = "MARK_AS_FAVORITE_EXTRA"
        private const val RESTRICT_TO_STORE_EXTRA = "RESTRICT_TO_STORE_EXTRA"
        fun createIntent(
            source: Context,
            address: UserAddress? = null,
            markAsFavorite: Boolean = false,
            restrictToCurrentStore: Boolean = false
        ): Intent =
            source.intentFor<AccountEditShippingAddressActivity>().apply {
                address?.let { putExtra(INITIAL_ADDRESS_EXTRA, address) }
                putExtra(MARK_AS_FAVORITE_EXTRA, markAsFavorite)
                putExtra(RESTRICT_TO_STORE_EXTRA, restrictToCurrentStore)
            }
    }

    @Inject
    lateinit var vmFactory: EditShippingAddressAssets
    lateinit var sharedViewModel: AccountEditShippingAddressViewModel
    private var initialAddress: UserAddress? = null
    private var forceFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        initialAddress = intent.getParcelableExtra(INITIAL_ADDRESS_EXTRA)
        forceFavorite = intent.getBooleanExtra(MARK_AS_FAVORITE_EXTRA, false)

        val restrictToCurrentStore = intent.getBooleanExtra(RESTRICT_TO_STORE_EXTRA, false)

        val placeSearch = GooglePlaceSearch(
            geocoder = Geocoder(this, countryLocale),
            client = monInterApplication.placesClient
        )
        val locationSource = AndroidLocationSource(
            context = this,
            AndroidLocationProvider(
                client = LocationServices.getFusedLocationProviderClient(this),
                context = this
            )
        )

        sharedViewModel = ViewModelProviders.of(
            this,
            AccountEditShippingAddressViewModelPlacesFactory(
                vmFactory,
                intent?.getParcelableExtra(INITIAL_ADDRESS_EXTRA),
                intent?.getBooleanExtra(MARK_AS_FAVORITE_EXTRA, false)
                    ?: false,
                intent?.getBooleanExtra(RESTRICT_TO_STORE_EXTRA, false)
                    ?: false,
                placeSearch,
                locationSource
            )
        )
            .get(AccountEditShippingAddressViewModel::class.java)

        if (savedInstanceState == null) {
            if (restrictToCurrentStore && initialAddress == null) {
                supportFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_placeholder,
                        AccountEditShippingAddressRestrictZipcodeFragment.newInstance(forceFavorite)

                    )
                    .commit()
            } else {
                supportFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_placeholder,
                        AccountEditShippingAddressMainFragment.newInstance(forceFavorite)
                    )
                    .commit()
            }
        }
    }

    override fun onSaveFailed(throwable: Throwable) {
        displaySnackbar(
            messageString = throwable.toCommonErrorString(
                resources = resources,
                isWriteOperation = true
            ),
            duration = Snackbar.LENGTH_LONG
        )
    }

    override fun onAddressSaved() {
        tagManager.sendSavedShippingAddress()
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onAddressDeleted() {
        tagManager.sendDeleteShippingAddress()
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onDeleteFailed(throwable: Throwable) {
        displaySnackbar(
            messageString = throwable.toCommonErrorString(resources, isWriteOperation = true),
            duration = Snackbar.LENGTH_LONG
        )
    }

    override fun onBackToZipcodeRestrictedPart() {
        supportFragmentManager.popBackStack()
    }

    override fun onZipcodeValidated(zipcodeView: View, cityView: View) {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_placeholder,
                AccountEditShippingAddressMainFragment.newInstance(forceFavorite, true)
            )
            .addToBackStack(null)
            .commit()
    }

    override fun onBackPressed() {
        onSupportNavigateUp()
    }

    override fun onSupportNavigateUp(): Boolean {
        setResult(Activity.RESULT_CANCELED)
        finish()
        return true
    }

    override fun onConnectionFailed(connectionResult: ConnectionResult) {
    }
}
