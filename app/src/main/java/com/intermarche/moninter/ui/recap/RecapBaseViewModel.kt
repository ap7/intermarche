package com.intermarche.moninter.ui.recap

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import io.reactivex.disposables.CompositeDisposable

abstract class RecapBaseViewModel(checkoutViewModel: CheckoutViewModel) : ViewModel() {


    val disposable = CompositeDisposable()

    //Footer Data
    val price: MutableLiveData<Double> = MutableLiveData(checkoutViewModel.totalPayable)
    val count: MutableLiveData<Int> = MutableLiveData(checkoutViewModel.productCount)
    val savings: MutableLiveData<Double> = MutableLiveData(checkoutViewModel.shoppingCartSummary.uiCartBenefits?.totalDiscountSource
                                                                           ?: 0.0)


    //Actions
    var actionNext = MutableLiveData<Boolean>()
    var actionEditShippingAddress = MutableLiveData<UserAddress>()
    var actionEditBillingAddress = MutableLiveData<BillingAddress>()

    val isValid: MutableLiveData<Boolean> = MutableLiveData(true)
    val isLoading: MutableLiveData<Boolean> = MutableLiveData(false)

    var cartFooterViewModel = CartFooterViewModel(price, count, savings, string.op_cart_footer_next, isValid, isLoading) {
        saveRecap()

        actionNext.value = true
    }

    abstract fun saveRecap()


    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }
}