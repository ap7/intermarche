package com.intermarche.moninter.ui.account.management.address

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressEditActivityBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendSavedShippingAddress
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

/**
 * Edit an address.
 */
class AccountEditShippingAddressActivity : BaseActivity(R.layout.account_address_edit_activity) {

    companion object {
        const val INITIAL_ADDRESS_EXTRA = "INITIAL_ADDRESS_EXTRA"
        private const val MARK_AS_FAVORITE_EXTRA = "MARK_AS_FAVORITE_EXTRA"

        fun createIntent(source: Context, address: UserAddress? = null, markAsFavorite: Boolean = false): Intent =
                source.intentFor<AccountEditShippingAddressActivity>().apply {
                    address?.let { putExtra(INITIAL_ADDRESS_EXTRA, address) }
                    putExtra(MARK_AS_FAVORITE_EXTRA, markAsFavorite)
                }
    }

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var vmFactory: AccountEditShippingAddressViewModelFactory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        val rootView = findViewById<View>(R.id.account_address_edit)
        val viewModel = getViewModel { vmFactory.supply(intent.getParcelableExtra(INITIAL_ADDRESS_EXTRA), intent.getBooleanExtra(MARK_AS_FAVORITE_EXTRA, false)) }
        viewModel.listener = listener

        DataBindingUtil.bind<AccountAddressEditActivityBinding>(rootView).apply {
            model = viewModel
        }
    }

    val listener = object : AccountEditShippingAddressViewModel.Listener {
        override fun onSaveFailed(throwable: Throwable) {
            displaySnackbar(throwable.toCommonErrorStringRes(isWriteOperation = true), Snackbar.LENGTH_LONG)
        }

        override fun onAddressSaved() {
            tagManager.sendSavedShippingAddress()
            setResult(Activity.RESULT_OK)
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        setResult(Activity.RESULT_CANCELED)
        finish()
        return true
    }
}
