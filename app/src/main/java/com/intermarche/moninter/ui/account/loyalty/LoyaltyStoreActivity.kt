package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.tint
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class LoyaltyStoreActivity : LoyaltyFlowActivity(R.layout.loyalty_store_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyStoreActivity>()
    }

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private lateinit var storeInfoViewManager: StoreInfoViewManager
    private val storeChange by bindView<TextView>(R.id.loyalty_store_selectedstore_change)
    private val drive by bindView<ImageView>(R.id.loyalty_store_cell_drive)
    private val drivePedestrian by bindView<ImageView>(R.id.loyalty_store_cell_drive_pedestrian)
    private val delivery by bindView<ImageView>(R.id.loyalty_store_cell_delivery)
    private val drive24 by bindView<ImageView>(R.id.loyalty_store_cell_drive_24)
    private val gas by bindView<ImageView>(R.id.loyalty_store_cell_gas)
    private val nextButton by bindView<Button>(R.id.loyalty_store_next_button)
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
        viewModel.form.loyaltyStoreId = store.id
        storeInfoViewManager.bindStore(store)
        toggleServices(StoreService.from(store))
    }

    private fun toggleServices(servicesArray: Int) {
        if (StoreService.DRIVE.isAvailable(servicesArray)) drive.visibility = View.VISIBLE else drive.visibility = View.GONE
        if (StoreService.DRIVE_PEDESTRIAN.isAvailable(servicesArray)) drivePedestrian.visibility = View.VISIBLE else drivePedestrian.visibility = View.GONE
        if (StoreService.DELIVERY.isAvailable(servicesArray)) delivery.visibility = View.VISIBLE else delivery.visibility = View.GONE
        if (StoreService.DRIVE24.isAvailable(servicesArray)) drive24.visibility = View.VISIBLE else drive24.visibility = View.GONE
        if (StoreService.FUEL.isAvailable(servicesArray)) gas.visibility = View.VISIBLE else gas.visibility = View.GONE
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