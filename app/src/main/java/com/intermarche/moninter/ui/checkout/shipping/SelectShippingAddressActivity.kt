package com.intermarche.moninter.ui.checkout.shipping

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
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
        const val EXTRA_RESTRICTED_TO_CURRENT_STORE = "extra-restricted-to-current-store"

        fun createIntent(source: Context, currentAddress: UserAddress?, restrictedToCurrentStore: Boolean = true): Intent {
            return source.intentFor<SelectShippingAddressActivity>().apply {
                putExtra(EXTRA_CURRENT_CHOSEN_ADDRESS, currentAddress)
                putExtra(EXTRA_RESTRICTED_TO_CURRENT_STORE, restrictedToCurrentStore)
            }
        }
    }

    @Inject lateinit var viewModelFactory: SelectShippingAddressViewModelFactory

    lateinit var viewModel: SelectShippingAddressViewModel
    private val bindings by bind<DeliveryShippingAddressesActivityBinding>(R.id.delivery_shipping_addresses)
    private var isRestrictedToCurrentStore = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recyclerView: RecyclerView = findViewById(R.id.delivery_shipping_addresses_recycler)
        recyclerView.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        recyclerView.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))

        viewModel = getViewModel { viewModelFactory.supply() }
        if (savedInstanceState == null) {
            viewModel.selectedAddress = intent.getParcelableExtra(EXTRA_CURRENT_CHOSEN_ADDRESS)
        }
        viewModel.isRestrictedToCurrentStore = intent.getBooleanExtra(EXTRA_RESTRICTED_TO_CURRENT_STORE, false).also {
            isRestrictedToCurrentStore = it
        }

        bindings.viewModel = viewModel
        viewModel.onAddressSelected.observe(this, Observer { finishActivity() })

        tagManager.sendShippingAddressSelectionView()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQUEST_CODE_CREATE -> finishActivity(true)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.select_shipping_address, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.create_address -> onCreateAddress().let { true }
        else -> super.onOptionsItemSelected(item)
    }

    private fun onCreateAddress() {
        goTo(AccountEditShippingAddressActivity.createIntent(this, markAsFavorite = true, restrictToCurrentStore = isRestrictedToCurrentStore), REQUEST_CODE_CREATE)
    }

    override fun onSupportNavigateUp(): Boolean = finish().let { return true }

    private fun finishActivity(requestUpdate: Boolean = false) {
        setResult(Activity.RESULT_OK, Intent().apply {
            putExtra(EXTRA_CURRENT_CHOSEN_ADDRESS, viewModel.selectedAddress)
            if (requestUpdate){
                putExtra(EXTRA_REQUEST_UPDATE, true)
            }
        })
        finish()
    }

}
