package com.intermarche.moninter.domain.product.details

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.Single

class GetProductDetailsInteractor(private val productDetailsRepository: ProductDetailsRepository,
                                  private val storesManager: UserStoresManager) {

    fun get(product: Product): Single<ProductDetails> {
        return storesManager.getStoreOrError()
                .flatMap { store ->
                    productDetailsRepository.getProductDetails(
                            storeId = store.id,
                            productId = product.idProduit,
                            isMarketPlace = product.marketPlace != null
                    )
                }.map {
                    it.get()
                }
    }

    fun getProductById(productId: String): Single<Optional<ProductDetails>> {
        return storesManager.getStoreOrError()
                .flatMap {
                    productDetailsRepository.getProductDetails(
                            storeId = it.id,
                            productId = productId
                    )
                }
    }

    fun getStoreId(): Single<String> {
        return storesManager.getStoreOrError()
                .map {
                    it.id
                }
    }

}
