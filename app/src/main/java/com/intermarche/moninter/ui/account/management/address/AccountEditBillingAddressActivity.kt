package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressBillingEditActivityBinding
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendEditBillingAddressView
import com.intermarche.moninter.tools.analytics.sendSavedBillingAddress
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import javax.inject.Inject

/**
 * Edit user's billing address.
 */
class AccountEditBillingAddressActivity : BaseActivity(R.layout.account_address_billing_edit_activity) {

    companion object {
        private const val INITIAL_BILLING_ADDRESS_EXTRA = "INITIAL_BILLING_ADDRESS_EXTRA"

        fun createIntent(context: Context, billingAddress: BillingAddress): Intent {
            return context.intentFor<AccountEditBillingAddressActivity>().apply {
                putExtra(INITIAL_BILLING_ADDRESS_EXTRA, billingAddress)
            }
        }
    }

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var vmFactory: AccountEditBillingAddressViewModelFactory
    lateinit var viewModel: AccountEditBillingAddressViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = getViewModel { vmFactory.supply(intent.getParcelableExtra(INITIAL_BILLING_ADDRESS_EXTRA)) }

        DataBindingUtil.bind<AccountAddressBillingEditActivityBinding>(findViewById(R.id.account_address_edit)).apply {
            model = viewModel
        }

        tagManager.sendEditBillingAddressView()
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = listener
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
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