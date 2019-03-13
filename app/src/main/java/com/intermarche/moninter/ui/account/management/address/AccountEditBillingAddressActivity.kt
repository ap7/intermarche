package com.intermarche.moninter.ui.account.management.address

import android.R.layout
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountAddressBillingEditActivityBinding
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.SearchLayoutManager.PlaceQuery
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.account_address_billing_edit_activity.*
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

        viewModel = getViewModel { vmFactory.supply(intent.getParcelableExtra(INITIAL_BILLING_ADDRESS_EXTRA)) }

        bindings.model = viewModel

        address_billing_auto_complete.setOnItemClickListener { parent, view, position, id ->
            autoCompleteAddressAdapter.getItem(position)?.let { textAddress ->
                placesQueryList[textAddress]?.let {
                    viewModel.newPlaceQuery(it)
                }
            }
        }

        compositeDisposable += viewModel.observePlaceQuerysResutl()
                .doOnSubscribe {
                    autoCompleteAddressAdapter.clear()
                    placesQueryList.clear()
                }
                .subscribe({
                               placesQueryList[it.text] = it
                               autoCompleteAddressAdapter.add(it.text)
                               autoCompleteAddressAdapter.notifyDataSetChanged()
                           }, {
                               Timber.e(it.toString())
                           })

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