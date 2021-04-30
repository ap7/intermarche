package com.intermarche.moninter.ui.checkout.shipping

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliveryShippingAddressesActivityBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

/**
 * Activity that lets user select a shipping address
 */
class SelectShippingAddressActivity : BaseActivity(R.layout.delivery_shipping_addresses_activity) {

    companion object {
        const val EXTRA_CURRENT_CHOSEN_ADDRESS = "EXTRA_CURRENT_CHOSEN_ADDRESS"
        const val EXTRA_REQUEST_UPDATE = "extra-request-update"
        const val REQUEST_CODE_CREATE = 1
        const val REQUEST_CODE_UPDATE = 2

        private const val EXTRA_RESTRICTED_TO_CURRENT_STORE = "extra-restricted-to-current-store"

        fun createIntent(source: Context, currentAddress: UserAddress?, restrictedToCurrentStore: Boolean = true): Intent {
            return source.intentFor<SelectShippingAddressActivity>().apply {
                putExtra(EXTRA_CURRENT_CHOSEN_ADDRESS, currentAddress)
                putExtra(EXTRA_RESTRICTED_TO_CURRENT_STORE, restrictedToCurrentStore)
            }
        }
    }

    @Inject lateinit var viewModelFactory: SelectShippingAddressViewModelFactory

    private val viewModel by viewModels<SelectShippingAddressViewModel> { viewModelFactory }
    private val bindings by bind<DeliveryShippingAddressesActivityBinding>(R.id.delivery_shipping_addresses)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            viewModel.selectedAddress = intent.getParcelableExtra(EXTRA_CURRENT_CHOSEN_ADDRESS)
        }
        viewModel.isRestrictedToCurrentStore = intent.getBooleanExtra(EXTRA_RESTRICTED_TO_CURRENT_STORE, false)

        bindings.viewModel = viewModel

        viewModel.actionGoTo.observe(this, ::redirect)

        tagManager.sendShippingAddressSelectionView()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQUEST_CODE_CREATE,
            REQUEST_CODE_UPDATE -> finishActivity(true)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.select_shipping_address, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return viewModel.onOptionsItemSelected(item.itemId) || super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean = finish().let { return true }

    private fun finishActivity(requestUpdate: Boolean = false) {
        setResult(Activity.RESULT_OK, Intent().apply {
            if (requestUpdate) {
                putExtra(EXTRA_REQUEST_UPDATE, true)
            } else {
                putExtra(EXTRA_CURRENT_CHOSEN_ADDRESS, viewModel.selectedAddress)
            }
        })
        finish()
    }

    private fun redirect(redirection: SelectShippingAddressRedirection) {
        when(redirection) {
            is SelectShippingAddressRedirection.EditAddress ->
                goTo(AccountEditShippingAddressActivity.createIntent(
                        this,
                        address = redirection.address,
                        markAsFavorite = true,
                        restrictToCurrentStore = redirection.isRestrictedToCurrentStore
                ), REQUEST_CODE_UPDATE)

            is SelectShippingAddressRedirection.CreateAddress ->
                goTo(AccountEditShippingAddressActivity.createIntent(
                        this,
                        markAsFavorite = true,
                        restrictToCurrentStore = redirection.isRestrictedToCurrentStore
                ), REQUEST_CODE_CREATE)

            is SelectShippingAddressRedirection.AddressSelected -> finishActivity()
        }
    }
}
