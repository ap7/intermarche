package com.intermarche.moninter.ui.account.management.discount

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.GetUserDiscountCodesInteractor
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class AccountDiscountCodesViewModel(private val interactor: GetUserDiscountCodesInteractor, private val userStoresManager: UserStoresManager) : BaseObservable() {

    val isLoading = ObservableBoolean(false)

    val count: Int
        @Bindable("items") get() = items.size

    @get:Bindable
    var emptyState: EmptyStateViewModel? by bindable(null, BR.emptyState)
        private set

    @get:Bindable
    var items: List<AccountDiscountCodeViewModel> by bindable(emptyList(), BR.items)
        private set

    @get:Bindable
    var currentStore: CharSequence? by bindable(null, BR.currentStore)
        private set

    var onShowDetails: (BenefitCode) -> Unit = {}


    /* ****************************************
     * Core
     * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    fun loadData() {
        compositeDisposable.clear()
        compositeDisposable +=
                userStoresManager.observeStoreStatus()
                        .doOnNext(::updateStore)
                        .switchMapSingle {
                            interactor.execute()
                                    .doOnSubscribe { isLoading.set(true) }
                                    .doFinally { isLoading.set(false) }
                        }
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe(::onResult, ::onError)
    }

    fun tearDown() {
        compositeDisposable.clear()
    }

    /* ****************************************
     * Internal
     * ****************************************/
    private fun onResult(result: List<BenefitCode>) {
        emptyState = if (result.isEmpty()) {
            EmptyStateViewModel(
                    titleRes = R.string.account_discount_codes_none,
                    infoRes = R.string.account_discount_codes_none_details,
                    imageRes = R.drawable.img_discount_codes_empty
            )
        } else {
            null
        }

        items = result.map { AccountDiscountCodeViewModel(it, onShowDetails) }
    }

    private fun updateStore(storeStatus: StoreStatus) {
        currentStore = when (storeStatus) {
            is StorePresent -> storeStatus.store.fullStoreName
            else -> null
        }
    }

    private fun onError(throwable: Throwable) {
        emptyState = EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(false),
                actions = listOf(
                        ActionViewModel(
                                actionRes = R.string.retry,
                                isPrimary = false,
                                onClick = ::loadData
                        )
                )
        )
    }

}

