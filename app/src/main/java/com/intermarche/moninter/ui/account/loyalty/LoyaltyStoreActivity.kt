package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.view.Gravity
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.ACTIVATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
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
import javax.inject.Inject

class LoyaltyStoreActivity : LoyaltyFlowActivity(R.layout.loyalty_store_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyStoreActivity>()
    }

    private var lsStore: Store? = null
    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private lateinit var storeInfoViewManager: StoreInfoViewManager
    private val storeChange by bindView<TextView>(R.id.loyalty_store_selectedstore_change)
    private val nextButton by bindView<Button>(R.id.loyalty_store_next_button)
    private lateinit var disposable: CompositeDisposable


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
            setOnClickListener { goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY)) }
        }

        storeInfoViewManager = StoreInfoViewManager(rootView)
        nextButton.setOnClickListener {
            if (viewModel.flowType == CREATION) goTo(LoyaltyFormActivity.createIntent(this)) else {
                lsStore?.let {
                    showKeepOrChangeLoyaltyPdvDialog()
                } ?: goTo(LoyaltyTosActivity.createIntent(this))
            }
        }
    }

    private fun showKeepOrChangeLoyaltyPdvDialog() {
        Dialog(this).apply {
            setContentView(R.layout.ls_card_loyalty_store_change_dialog_layout)
            findViewById<TextView>(R.id.ls_dialog_body).text = getString(R.string.loyalty_store_change_dialog_body, lsStore?.fullStoreName).toHtmlSpanned()
            findViewById<Button>(R.id.keep_ls_loyalty_pdv_Button).setOnClickListener {
                goTo(LoyaltyTosActivity.createIntent(this@LoyaltyStoreActivity))
                dismiss()
            }
            findViewById<Button>(R.id.change_ls_loyalty_pdv_Button).setOnClickListener {
                goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY))
                dismiss()
            }
            window?.apply {
                setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                setGravity(Gravity.CENTER)
            }
            show()
        }
    }

    private fun storeObtained(store: Store) {
        viewModel.form.loyaltyStoreId = store.id
        storeInfoViewManager.bindStore(store)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        injector.releaseSignUpComponent()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        super.onResume()
        disposable = CompositeDisposable()
        disposable += viewModel.observeLoyaltyStore()
                .flatMap { localStore ->
                    if (viewModel.flowType == ACTIVATION) {
                        viewModel.lsCardPdvId?.let { lsCardId ->
                            if (localStore.id != lsCardId) {
                                return@flatMap viewModel.getStoreInfos(storeId = lsCardId)
                                        .doOnSuccess {
                                            lsStore = it
                                        }
                                        .doOnError {
                                            throw ShouldPassToTosActivityException()
                                        }
                            } else Single.just(localStore)
                        } ?: Single.just(localStore)
                    } else Single.just(localStore)
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(this::storeObtained, this::handleStoreError)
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

    override fun onStop() {
        disposable.clear()
        super.onStop()
    }

    class ShouldPassToTosActivityException : Exception()
}