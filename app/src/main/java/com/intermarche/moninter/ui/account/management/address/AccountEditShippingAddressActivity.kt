package com.intermarche.moninter.ui.account.management.address

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import android.view.View
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

/**
 * Edit an address.
 */
class AccountEditShippingAddressActivity : BaseActivity(R.layout.account_address_edit_activity),
        AccountEditShippingAddressMainFragment.Callbacks, AccountEditShippingAddressRestrictZipcodeFragment.Callbacks, OnConnectionFailedListener {
    override fun onConnectionFailed(p0: ConnectionResult) {

    }

    companion object {
        const val INITIAL_ADDRESS_EXTRA = "INITIAL_ADDRESS_EXTRA"
        private const val MARK_AS_FAVORITE_EXTRA = "MARK_AS_FAVORITE_EXTRA"
        private const val RESTRICT_TO_STORE_EXTRA = "RESTRICT_TO_STORE_EXTRA"

        fun createIntent(source: Context, address: UserAddress? = null, markAsFavorite: Boolean = false, restrictToCurrentStore: Boolean = false): Intent =
                source.intentFor<AccountEditShippingAddressActivity>().apply {
                    address?.let { putExtra(INITIAL_ADDRESS_EXTRA, address) }
                    putExtra(MARK_AS_FAVORITE_EXTRA, markAsFavorite)
                    putExtra(RESTRICT_TO_STORE_EXTRA, restrictToCurrentStore)
                }
    }

    @Inject lateinit var tagManager: TagManager

    private var initialAddress: UserAddress? = null
    private var forceFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        initialAddress = intent.getParcelableExtra(INITIAL_ADDRESS_EXTRA)
        forceFavorite = intent.getBooleanExtra(MARK_AS_FAVORITE_EXTRA, false)

        val restrictToCurrentStore = intent.getBooleanExtra(RESTRICT_TO_STORE_EXTRA, false)

        if (savedInstanceState == null) {
            if (restrictToCurrentStore && initialAddress == null) {
                supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_placeholder,
                                 AccountEditShippingAddressRestrictZipcodeFragment.newInstance(forceFavorite)
                                         .applyDefaultTransitions(reenterStartOffset = 300)
                        )
                        .commit()
            } else {
                supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_placeholder, AccountEditShippingAddressMainFragment.newInstance(initialAddress, forceFavorite))
                        .commit()
            }
        }

    }

    override fun onSaveFailed(throwable: Throwable) {
        displaySnackbar(throwable.toCommonErrorStringRes(isWriteOperation = true), Snackbar.LENGTH_LONG)
    }

    override fun onAddressSaved() {
        tagManager.sendSavedShippingAddress()
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onBackToZipcodeRestrictedPart() {
        supportFragmentManager.popBackStack()
    }

    override fun onZipcodeValidated(zipcodeView: View, cityView: View) {
        supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_placeholder,
                         AccountEditShippingAddressMainFragment
                                 .newInstance(initialAddress, forceFavorite, true)
                                 .applyDefaultTransitions(
                                         sharedElementsReturnStartOffset = 300 // Animate zipcode/city fields after 300ms
                                 ))
                .addSharedElement(zipcodeView, getString(R.string.shared_elt_zipcode))
                .addSharedElement(cityView, getString(R.string.shared_elt_city))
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
}
