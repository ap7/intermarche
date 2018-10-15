package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.displayAccessModeViews
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.tint
import io.reactivex.disposables.CompositeDisposable
import java.util.LinkedList
import javax.inject.Inject

class LoyaltyStoreActivity : LoyaltyFlowActivity(R.layout.loyalty_store_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyStoreActivity>()
    }

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private lateinit var storeInfoViewManager: StoreInfoViewManager
    private val storeChange by bindView<TextView>(R.id.loyalty_store_selectedstore_change)
    private val nextButton by bindView<Button>(R.id.loyalty_store_next_button)
    private lateinit var accessModeViews: LinkedList<TextView>
    private lateinit var disposable: CompositeDisposable


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        if (viewModel.userHasCardNumber() || viewModel.isLoyaltyPending()) {
            injector.releaseSignUpComponent()
            goTo(LoyaltyActivity.createIntent(this))
        }
        viewModel.shouldResetLoyaltyFlow = false
        viewModel.flowType = CREATION
        super.onCreate(savedInstanceState)

        storeChange.apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setOnClickListener { goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY)) }
        }

        storeInfoViewManager = StoreInfoViewManager(rootView)
        nextButton.setOnClickListener { goTo(LoyaltyFormActivity.createIntent(this)) }
    }

    private fun storeObtained(store: Store) {
        accessModeViews = LinkedList(mutableListOf(findViewById<TextView>(R.id.loyalty_store_store_cell_mode1).apply { hide() },
                                                   findViewById<TextView>(R.id.loyalty_store_store_cell_mode2).apply { hide() },
                                                   findViewById<TextView>(R.id.loyalty_store_store_cell_mode3).apply { hide() }))
        viewModel.form.loyaltyStoreId = store.id
        storeInfoViewManager.bindStore(store)

        store.eCommerceServices.displayAccessModeViews(accessModeViews)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        injector.releaseSignUpComponent()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    override fun onStart() {
        super.onStart()
        disposable = CompositeDisposable()
        disposable += viewModel.observeLoyaltyStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(this::storeObtained, this::handleStoreError)
    }

    private fun handleStoreError(throwable: Throwable) {
        // TODO handle properly : ask user to choose a store
        displaySnackbar(throwable.toCommonErrorStringRes(), Snackbar.LENGTH_LONG)
    }

    override fun onStop() {
        disposable.dispose()
        super.onStop()
    }
}