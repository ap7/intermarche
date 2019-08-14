package com.intermarche.moninter.ui.shared.dialog

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import io.reactivex.CompletableObserver

open class QuantityPickerViewModel(open val shoppingCart: ShoppingCart, val userSession: UserSession) : ViewModel() {
    fun updateItemQuantity(product: Product, newQuantity: Int, oldQuantity: Int = 0, withSync: Boolean = true, observer: CompletableObserver? = null, offerId: String?=null) {
        if (observer == null) {
            shoppingCart.addProductIntoCart(product, newQuantity - oldQuantity, withSync,offerId = offerId)
        } else {
            shoppingCart.addProductIntoCartBlocking(product, newQuantity - oldQuantity, observer,offerId)
        }
    }

    @SuppressLint("CheckResult")
    fun setShouldLoggoutBehaviorSubscriber() {
        shoppingCart.shouldLoggoutBehaviorSubject
                .subscribe({
                               if (it) {
                                   userSession.signOut()
                               }
                           }, {

                           })
    }

}