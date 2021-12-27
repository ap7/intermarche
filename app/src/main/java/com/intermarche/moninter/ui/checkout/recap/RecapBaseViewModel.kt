package com.intermarche.moninter.ui.checkout.recap

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.toLiveData
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import io.reactivex.BackpressureStrategy
import io.reactivex.disposables.CompositeDisposable

abstract class RecapBaseViewModel(totalCommandUseCase: TotalCommandUseCase) : ViewModel() {
    val disposable = CompositeDisposable()

    // Footer Data
    val price =
        totalCommandUseCase.totalPayable.toFlowable(BackpressureStrategy.LATEST).toLiveData()
    val count: MutableLiveData<Int> = MutableLiveData(totalCommandUseCase.count)
    val savings: MutableLiveData<Double> = MutableLiveData(totalCommandUseCase.savings)

    // Actions
    // action next's value: if true : keep current activity alive else finish it.
    var actionNext = LiveEvent<Unit>()
    var actionEditShippingAddress = LiveEvent<UserAddress?>()
    var actionEditBillingAddress = LiveEvent<BillingAddress?>()

    val isValid: MutableLiveData<Boolean> = MutableLiveData(true)
    val isLoading: MutableLiveData<Boolean> = MutableLiveData(false)

    var cartFooterViewModel = CartFooterViewModel(
        price,
        count,
        savings,
        MutableLiveData(string.op_cart_footer_next),
        isValid,
        isLoading
    ) {
        saveRecap()
        actionNext.pushEvent(Unit)
    }

    abstract fun saveRecap()

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }
}
