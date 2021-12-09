package com.intermarche.moninter.domain.quickShopping

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingList
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

class QuickShoppingUseCase(
        val ordersPlacedRepository: OrdersPlacedRepository,
        val productSearchRepository: ProductSearchRepository,
        val shoppingListRepository: FavouriteListsRepository,
        val userLocalStoreRepository: UserLocalStoreRepository,
        val storesManager: UserStoresManager,
        val userProfile: UserProfile) {

    fun getProductsFromLastOrder(): Single<List<Product>> {
        return ordersPlacedRepository.placedOrders(
                userProfile.getAuthProfile()?.accountId ?: "",
                withOnGoing = true,
                withFulfilled = true,
                withProductDetails = true,
                withStoreDetails = true,
                withBillingAddress = false,
                resultCount = 999,
                storeId = userLocalStoreRepository.getLocalStore()?.id
                        ?: "")
                .map { orders ->
                    // We fetch the last order
                    orders.first().items
                            .map { product ->
                                product.productId
                            }
                }
                .map { listEans ->
                    productSearchRepository.getProductsDetails(storeId = userLocalStoreRepository.getLocalStore()?.id
                            ?: "", listEans)
                }
                .flatMap {
                    it.map { listProductDetails ->
                        listProductDetails.map { productDetails ->
                            productDetails.product
                        }
                    }
                }
    }


    fun getAvailableProductsFromList(listProducts: List<Product>, shoppingCart: ShoppingCart): Single<List<Product>> {
        val filteredList = listProducts.filter {
            it.isAvailable
        }.filter { product ->
            // If product has a max amount reachable, we check against it
            shoppingCart[product.getIdProduct()]?.let { item ->
                item.quantityIncrementCount + 1 <= minOf(product.maxQuantityIncrementCount, product.stock)
            } ?: true
        }
        return Single.just(filteredList)
    }

    fun getFavoriteProducts(): Single<List<Product>> {
        return productSearchRepository.usualProducts(
                accountId = userProfile.getAuthProfile()?.accountId ?: "",
                store = Optional(userLocalStoreRepository.getLocalStore()),
                noCache = true)
    }

    fun getShoppingLists(): Single<List<ShoppingListItem>> {
        return shoppingListRepository.getFavouriteShoppingLists(true)
    }

}
