package com.intermarche.moninter.ui.checkout.shipping

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliveryShippingAddressesActivityBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendShippingAddressSelectionView
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

/**
 * Activity that lets user select a shipping address
 */
class SelectShippingAddressActivity : BaseActivity(R.layout.delivery_shipping_addresses_activity) {

    companion object {
        const val EXTRA_CURRENT_CHOSEN_ADDRESS = "EXTRA_CURRENT_CHOSEN_ADDRESS"

        fun createIntent(source: Context, currentAddress: UserAddress?): Intent {
            return source.intentFor<SelectShippingAddressActivity>().apply {
                putExtra(EXTRA_CURRENT_CHOSEN_ADDRESS, currentAddress)
            }
        }
    }

    lateinit var bindings: DeliveryShippingAddressesActivityBinding
    @Inject lateinit var viewModelFactory: SelectShippingAddressViewModelFactory
    @Inject lateinit var tagManager: TagManager

    lateinit var viewModel: SelectShippingAddressViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        val recyclerView: RecyclerView = findViewById(R.id.delivery_shipping_addresses_recycler)
        recyclerView.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        recyclerView.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))

        bindings = DataBindingUtil.bind(findViewById(R.id.delivery_shipping_addresses))

        viewModel = getViewModel { viewModelFactory.supply() }
        if (savedInstanceState == null) {
            viewModel.selectedAddress = intent.getParcelableExtra(EXTRA_CURRENT_CHOSEN_ADDRESS)
        }

        bindings.viewModel = viewModel

        tagManager.sendShippingAddressSelectionView()
    }

    override fun onSupportNavigateUp(): Boolean = finish().let { return true }

    override fun finish() {
        setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_CURRENT_CHOSEN_ADDRESS, viewModel.selectedAddress))
        super.finish()
    }

}