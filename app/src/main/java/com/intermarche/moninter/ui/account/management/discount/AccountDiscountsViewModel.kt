package com.intermarche.moninter.ui.account.management.discount

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.GetUserDiscountCodesInteractor
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.user.UserStoresManager

/**
 * This viewModel is a simple aggregator and lifecycle-aware container. All business is inside sub-viewModels.
 */
class AccountDiscountsViewModel(
    val coupons: AccountCouponsViewModel,
    val codes: AccountDiscountCodesViewModel
) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Interactions with listeners
     * *********************************************/

    var listener: Listener? = null

    fun onShowCoupons() {
        listener?.onShowCoupons()
    }

    fun onShowDiscountCodes() {
        listener?.onShowDiscountCodes()
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun onCreate() {
        loadData()
    }

    override fun onCleared() {
        super.onCleared()
        tearDown()
    }

    /* *********************************************
     * Core
     * *********************************************/

    fun loadData() {
        coupons.loadData()
        coupons.onGlobalError = { listener?.onGlobalError(it) }
        codes.loadData()
        codes.onShowDetails = { code -> listener?.onShowDiscountCodeDetails(code) }
    }

    fun tearDown() {
        coupons.tearDown()
        codes.tearDown()
    }

    /* *********************************************
     * Listener
     * *********************************************/
    interface Listener {
        fun onShowCoupons()
        fun onGlobalError(throwable: Throwable)
        fun onShowDiscountCodes()
        fun onShowDiscountCodeDetails(code: BenefitCode)
    }
}

/* *********************************************
 * Factory
 * *********************************************/

class AccountDiscountsViewModelFactory(
    private val getCouponsInteractor: GetUserCouponsInteractor,
    private val userStoresManager: UserStoresManager,
    private val storeInteractor: SaveUserDriveStoreInteractor,
    private val discountCodesInteractor: GetUserDiscountCodesInteractor
) {
    fun supply() = AccountDiscountsViewModel(
        coupons = AccountCouponsViewModel(getCouponsInteractor, userStoresManager, storeInteractor),
        codes = AccountDiscountCodesViewModel(discountCodesInteractor, userStoresManager)
    )
}
