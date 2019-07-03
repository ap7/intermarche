package com.intermarche.moninter.ui.account.management.discount

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

class AccountCouponsViewModel(private val couponsInteractor: GetUserCouponsInteractor,
                              private val userStoresManager: UserStoresManager,
                              private val saveStoreInteractor: SaveUserDriveStoreInteractor) : BaseObservable() {

    val isLoading = ObservableBoolean(false)

    @get:Bindable("items")
    val count: Int
        get() = items.sumBy { it.coupons.size }

    @get:Bindable
    var items: List<AccountStoreCouponsViewModel> by bindable(emptyList(), BR.items)
        private set

    @get:Bindable
    var emptyState: EmptyStateViewModel? by bindable(null, BR.emptyState)
        private set

    var onGlobalError: (Throwable) -> Unit = {}

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()
    private val currentStoreStatus = AtomicReference<StoreStatus>()

    /* *********************************************
     * Lifecycle
     * *********************************************/

    fun loadData() {
        compositeDisposable.clear()

        compositeDisposable += userStoresManager
                .observeStoreStatus()
                .subscribe({ storeStatus ->
                               currentStoreStatus.set(storeStatus)
                               (storeStatus as? StorePresent)?.let {
                                   val storeId = it.store.id
                                   items.forEach { viewModel -> viewModel.currentStoreId = storeId }
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                           })

        compositeDisposable += couponsInteractor.getAllCoupons()
                .subscribeOn(ItmSchedulers.io())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribe(
                        ::onSuccess,
                        ::onError
                )
    }

    private fun onSuccess(result: List<StoreCoupons>) {
        val storeId = (currentStoreStatus.get() as? StorePresent)?.store?.id ?: ""
        items = result.map { storeCoupons -> AccountStoreCouponsViewModel(storeCoupons, storeId, ::onStoreChosen) }

        emptyState = if (items.isEmpty()) {
            EmptyStateViewModel(
                    titleRes = R.string.account_coupons_no_coupon_title,
                    infoRes = R.string.account_coupons_no_coupon_subtitle,
                    imageRes = R.drawable.img_coupons)
        } else {
            null
        }
    }

    fun onStoreChosen(storeId: String) {
        compositeDisposable += saveStoreInteractor.execute(storeId)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribe({ Timber.i("Store was changed successfully") }, { onGlobalError(it) })

    }


    private fun onError(throwable: Throwable) {
        emptyState = EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                actions = listOf(
                        ActionViewModel(
                                actionRes = R.string.retry,
                                isPrimary = false,
                                onClick = { loadData() }
                        )
                )
        )
    }

    fun tearDown() {
        compositeDisposable.clear()
    }
}

