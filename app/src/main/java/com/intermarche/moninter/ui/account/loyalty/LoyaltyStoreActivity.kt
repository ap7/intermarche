package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.ACTIVATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity.Companion.EXTRA_STORE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.tint
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class LoyaltyStoreActivity : LoyaltyFlowActivity(R.layout.loyalty_store_activity) {

    companion object {
        private const val STORE_REQUEST_CODE = 1092
        fun createIntent(source: Activity) = source.intentFor<LoyaltyStoreActivity>()
    }

    private var lsStore: Store? = null
    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private lateinit var storeInfoViewManager: StoreInfoViewManager
    private val storeChange by bindView<TextView>(R.id.loyalty_store_selectedstore_change)
    private val nextButton by bindView<Button>(R.id.loyalty_store_next_button)
    private var disposable = CompositeDisposable()
    var dialog: AlertDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        if (!LocalFeatureFlipping.isFeatureLsCardEnabled() && (viewModel.userHasCardNumber() || viewModel.isLoyaltyPending())) {
            injector.releaseSignUpComponent()
            goTo(LoyaltyActivity.createIntent(this))
        }
        viewModel.shouldResetLoyaltyFlow = false
        viewModel.flowType = viewModel.lsCardPdvId?.let { ACTIVATION } ?: CREATION
        super.onCreate(savedInstanceState)

        storeChange.apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setOnClickListener { goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY), STORE_REQUEST_CODE) }
        }

        storeInfoViewManager = StoreInfoViewManager(rootView)
        nextButton.setOnClickListener {
            if (viewModel.flowType == CREATION) goTo(LoyaltyFormActivity.createIntent(this)) else {
                viewModel.observeStore()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({ localStore ->
                                       if (localStore.id != lsStore?.id) {
                                           showKeepOrChangeLoyaltyPdvDialog()
                                       } else goTo(LoyaltyTosActivity.createIntent(this))
                                   }, {
                                       Timber.e(it)
                                       if (it is StoreStatusException) {
                                           handleStoreStatus(it.storeStatus)
                                       } else goTo(LoyaltyTosActivity.createIntent(this))
                                   })
            }
        }
        manageLoyaltyStore()
    }

    private fun showKeepOrChangeLoyaltyPdvDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setView(R.layout.ls_card_loyalty_store_change_dialog_layout)
        dialog = builder.show()
        dialog?.apply {
            findViewById<TextView>(R.id.ls_dialog_body).text = getString(R.string.loyalty_store_change_dialog_body, lsStore?.fullStoreName).toHtmlSpanned()
            findViewById<Button>(R.id.keep_ls_loyalty_pdv_Button).setOnClickListener {
                this.dismiss()
                goTo(LoyaltyTosActivity.createIntent(this@LoyaltyStoreActivity))
            }
            findViewById<Button>(R.id.change_ls_loyalty_pdv_Button).setOnClickListener {
                this.dismiss()
                goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY), STORE_REQUEST_CODE)
            }
        }
    }

    private fun showStore(store: Store) {
        viewModel.form.loyaltyStoreId = store.id
        storeInfoViewManager.bindStore(store)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && viewModel.flowType == ACTIVATION) {
            val chosenStore = data?.getParcelableExtra<Store>(EXTRA_STORE)
            chosenStore?.let {
                lsStore = it
                viewModel.lsCardPdvId = it.id
                showStore(it)
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        injector.releaseSignUpComponent()
    }

    private fun manageLoyaltyStore() {
        disposable += viewModel.observeLoyaltyStore()
                .flatMap { localStore ->
                    if (viewModel.flowType == ACTIVATION) {
                        viewModel.lsCardPdvId?.let { lsCardId ->
                            if (localStore.id != lsCardId) {
                                return@flatMap viewModel.getStoreInfos(storeId = lsCardId)
                                        .map {
                                            lsStore = it
                                            it
                                        }
                                        .onErrorResumeNext {
                                            Single.error<Store>(ShouldPassToTosActivityException())
                                        }
                            } else Single.just(localStore)
                        } ?: Single.just(localStore)
                    } else Single.just(localStore)
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(this::showStore, this::handleStoreError)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    private fun handleStoreError(throwable: Throwable) {
        // TODO handle properly : ask user to choose a store
        if (throwable is ShouldPassToTosActivityException) {
            goTo(LoyaltyTosActivity.createIntent(this))
            finish()
            return
        }
        displaySnackbar(throwable.toCommonErrorStringRes(), Snackbar.LENGTH_LONG)
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
        dialog?.dismiss()
    }

    class ShouldPassToTosActivityException : Exception()
}