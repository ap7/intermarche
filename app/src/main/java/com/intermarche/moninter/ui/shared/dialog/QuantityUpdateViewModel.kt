package com.intermarche.moninter.ui.shared.dialog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.LotProductItem
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.LotType.PICNIC
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.hasPicnicLotProducts
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.CompletableObserver
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

open class QuantityUpdateViewModel(
    open val shoppingCart: ShoppingCart,
    open val userSession: UserSession,
    open val tagContext: TagContext,
    open val remoteParamsUseCase: RemoteParamsUseCase? = null
) : ViewModel() {
    companion object {
        const val MAXIMUM_ITM_PRODUCTS_COUNT = 244
    }

    val remoteParamsDisposable = CompositeDisposable()

    private val _alertUserToConnect: MutableLiveData<Boolean> = MutableLiveData<Boolean>()
    val alertUserToConnect: LiveData<Boolean> = _alertUserToConnect

    fun updateItemQuantity(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int = 0,
        withSync: Boolean = true,
        observer: CompletableObserver? = null,
        offerId: String? = null
    ) {
        tagContext.updateProductQuantity(newQuantity)
        if (product.hasPicnicLotProducts()) {
            addLotProductIntoCart(product, newQuantity, oldQuantity, withSync, observer, offerId)
        } else addProductIntoCart(product, newQuantity, oldQuantity, withSync, observer, offerId)
    }

    private fun addProductIntoCart(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int = 0,
        withSync: Boolean = true,
        observer: CompletableObserver? = null,
        offerId: String? = null
    ) {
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
        remoteParamsUseCase?.let { remoteParamsUseCase ->
            remoteParamsDisposable.clear()
            remoteParamsDisposable += remoteParamsUseCase.getRemoteAddToCartCountToAlert()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .map {
                    shoppingCart.getItems().size >= it && !userSession.isSignedIn()
                }
                .subscribe({
                    _alertUserToConnect.value = it
                }, {
                })
        }
    }

    override fun onCleared() {
        super.onCleared()
        remoteParamsDisposable.clear()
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

    private fun addLotProductIntoCart(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        withSync: Boolean,
        observer: CompletableObserver?,
        offerId: String?
    ) {
        val productInCartIndex = shoppingCart.lotListProducts?.indexOfFirst {
            it.productId == product.idProduit
        }
        productInCartIndex?.let {
            val isProductInCart = it != -1
            if (isProductInCart) {
                return@let shoppingCart.lotListProducts?.set(
                    it,
                    LotProductItem(
                        newQuantity, product.idProduit,
                        product.typeLot
                            ?: PICNIC
                    )
                )
            } else {
                return@let shoppingCart.lotListProducts?.add(
                    LotProductItem(
                        newQuantity, product.idProduit,
                        product.typeLot
                            ?: PICNIC
                    )
                )
            }
        }
            ?: shoppingCart.lotListProducts?.add(
                LotProductItem(
                    newQuantity, product.idProduit,
                    product.typeLot
                        ?: PICNIC
                )
            )
        product.productsLotList?.map { lotProduct ->
            lotProduct.lotItemQuantity?.let {
                addProductIntoCart(
                    lotProduct,
                    newQuantity * it,
                    oldQuantity * it,
                    withSync,
                    observer,
                    offerId
                )
            }
        }
    }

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
