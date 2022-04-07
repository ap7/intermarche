package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable

class CheckCartBeforeAuthUseCase(private val shoppingCartRepository: ShoppingCartRepository) {
    fun isLocalCartEmpty() = shoppingCartRepository.getAll(ALL).isEmpty()

    fun deleteLocalCartAndEvents(): Completable {
        return shoppingCartRepository.drop()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun deleteRemoteCartAfterLogin() {
        shoppingCartRepository.markDeleteRemoteCartOnNextSync()
    }
}
