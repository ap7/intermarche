package com.intermarche.moninter.ui.account.management.address

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.DividerItemDecoration
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressesActivityBinding
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesViewModel.Listener
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountAddressesActivity :
    NavigableActivity(R.layout.account_addresses_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountAddressesActivity>()
    }

    // ================================================
    // Fields
    // ================================================

    @Inject
    lateinit var vmFactory: AccountAddressesViewModelFactory

    private lateinit var viewModel: AccountAddressesViewModel
    private val bindings by bind<AccountAddressesActivityBinding>(R.id.account_addresses)

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = getViewModel { vmFactory.supply() }

        bindings.model = viewModel
        bindings.decorations = listOf(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = listener
        tagManager.sendAccountAddressesViewTag()
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }
        when (requestCode) {
            COMPLETE_FORM_REQUEST_CODE, EDIT_ADDRESS_REQUEST_CODE -> {
                viewModel.fetchData()
                displaySnackbar(
                    messageRes = R.string.full_form_submit_success_message,
                    duration = Snackbar.LENGTH_LONG
                )
            }
        }
    }

    /* *********************************************
     * ViewModel Listeners
     * *********************************************/
    val listener = object : Listener {
        override fun oncompleteProfile() {
            goTo(
                AccountCompletionActivity.createIntent(this@AccountAddressesActivity),
                COMPLETE_FORM_REQUEST_CODE
            )
        }

        override fun onEditBillingAddress(billingAddress: BillingAddress) {
            goTo(
                AccountEditBillingAddressActivity.createIntent(
                    this@AccountAddressesActivity,
                    billingAddress
                ),
                EDIT_ADDRESS_REQUEST_CODE
            )
        }

        override fun onEditShippingAddress(userAddress: UserAddress) {
            goTo(
                EditShippingAddressActivity.createIntent(
                    this@AccountAddressesActivity,
                    userAddress
                ),
                EDIT_ADDRESS_REQUEST_CODE
            )
        }

        override fun onNewShippingAddress() {
            goTo(
                EditShippingAddressActivity.createIntent(
                    this@AccountAddressesActivity,
                    isMainAddress = viewModel.hasNoDeliveryAddress
                ),
                EDIT_ADDRESS_REQUEST_CODE
            )
        }
    }
}

private const val COMPLETE_FORM_REQUEST_CODE = 15
private const val EDIT_ADDRESS_REQUEST_CODE = 16
