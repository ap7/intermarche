package com.intermarche.moninter.ui.shared.dialog

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.dialog.OnAddToCartAdditionalEventHandler.ActionOnAddToCart
import io.reactivex.CompletableObserver
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

open class QuantityUpdateViewModel(
    open val shoppingCart: ShoppingCart,
    open val userSession: UserSession,
    open val tagContext: TagContext,
    open val remoteParamsUseCase: RemoteParamsUseCase? = null
    // open val quantityUpdateUseCase: QuantityUpdateUseCase
) : ViewModel() {
    companion object {
        const val MAXIMUM_ITM_PRODUCTS_COUNT = 244
    }

    private val disposable = CompositeDisposable()

    fun updateItemQuantity(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int = 0,
        withSync: Boolean = true,
        observer: CompletableObserver? = null,
        offerId: String? = null
    ) {
        tagContext.updateProductQuantity(newQuantity)
        if (observer == null) {
            shoppingCart.addProductIntoCart(
                product,
                newQuantity - oldQuantity,
                withSync,
                offerId = offerId
            )
        } else {
            shoppingCart.addProductIntoCartBlocking(
                product,
                newQuantity - oldQuantity,
                observer,
                offerId
            )
        }
        manageAdditionalEvents()
    }

    private fun manageAdditionalEvents() {
        disposable.clear()
        disposable += Single.fromCallable {
            Pair(userSession.isSignedIn(), userSession.isAccountMinimal())
        }.flatMapMaybe { (isUserSignedIn, isAccountMinimal) ->
            if (isUserSignedIn && isAccountMinimal &&
                OnAddToCartAdditionalEventHandler.firstTimeShowingCompletionPopup.get()
            ) {
                OnAddToCartAdditionalEventHandler.firstTimeShowingCompletionPopup.set(false)
                Maybe.just(ActionOnAddToCart.PushUserToCompleteAccount)
            } else {
                remoteParamsUseCase?.let { remoteParamsUseCase ->
                    remoteParamsUseCase.getRemoteAddToCartCountToAlert()
                        .subscribeOn(ItmSchedulers.io())
                        .flatMapMaybe {
                            if (shoppingCart.getItems().size >= it && !userSession.isSignedIn()) {
                                Maybe.just(ActionOnAddToCart.PushUserToConnect)
                            } else Maybe.empty()
                        }
                } ?: Maybe.empty()
            }
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                OnAddToCartAdditionalEventHandler.addToCartEvents.pushEvent(it)
            }, {})
    }

    override fun onCleared() {
        super.onCleared()
        disposable.clear()
    }

    fun removeFlashSaleFromShoppingCart(productId: String) {
        shoppingCart[productId]?.apply {
            shoppingCart.addProductIntoCart(
                product = this.product,
                units = -this.quantityIncrementCount,
                withSync = true,
                offerId = null
            )
        }
    }

    fun isProductAdditionLimitExceededForProducts(products: List<Product> = emptyList()): Boolean {
        val cartProductsIds = shoppingCart.getItems(ITM).map { it.product.idProduit }
        val shoppingCartProductsCount = cartProductsIds.size
        val numberOfProductsToBeAdded =
            products.filter { !it.isMarketPlace && !cartProductsIds.contains(it.idProduit) }.size
        return (numberOfProductsToBeAdded + shoppingCartProductsCount) > MAXIMUM_ITM_PRODUCTS_COUNT
    }

    fun getShoppingCartItem(ean13: String, offerId: String? = null): Item? =
        if (offerId == null) shoppingCart[ean13] else shoppingCart[ean13, offerId]

    fun replaceProduct(
        newProduct: Product,
        oldProduct: Product,
        newQuantity: Int,
        observer: (() -> Unit)?
    ) {
        val oldProductQuantity = shoppingCart[oldProduct.getIdProduct()]?.quantityIncrementCount
            ?: 0
        shoppingCart.addProductIntoCart(
            newProduct,
            newQuantity,
            false,
            offerId = newProduct.marketPlace?.offerId,
            action = {
                shoppingCart.addProductIntoCart(
                    oldProduct,
                    -oldProductQuantity,
                    false,
                    observer,
                    offerId = newProduct.marketPlace?.offerId
                )
            }
        )
    }
}
