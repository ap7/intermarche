package com.intermarche.moninter.data.network.favourite

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.data.network.product.shops.toProductList
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Single

class NetworkFavouriteListsRepository(private val favouriteListsApi: FavouriteListsApi, val onlinePreferences: OnlinePreferences, private val storesManager: UserStoresManager, val cache: Cache<Array<ShoppingListItem>>) : FavouriteListsRepository {

    companion object {
        const val FAVOURITE_SHOPPING_LISTS_CACHE_KEY = "FAVOURITE_SHOPPING_LISTS_CACHE_KEY"
    }

    override fun getFavouriteShoppingList(): Single<List<ShoppingListItem>> {
        val favouriteLists = cache.get(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return if (favouriteLists != null) {
            Single.just(favouriteLists.toList())
        } else favouriteListsApi.getShoppingList(rcId)
                .map { it.toDomain().shoppingList }
                .doOnSubscribe {
                    dropFavouriteShoppingListsCache()
                }
                .doOnSuccess {
                    cache.put(FAVOURITE_SHOPPING_LISTS_CACHE_KEY, it.toTypedArray())
                }
    }

    override fun getFavouriteShoppingListDetails(listId: String, query: Query): Single<List<Product>> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return storesManager.getStoreOrError()
                .flatMap {
                    favouriteListsApi.getShoppingListDetails(rcId = rcId, listId = listId, pdvId = it.id, body = query.toJson(true))
                }.map { category ->
                    category.toProductList(withFilter = false).products
                }
    }

    override fun updateProductsInList(listId: String, productList: List<Product>, isAddCall: Boolean): Completable {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return storesManager.getStoreOrError()
                .flatMapCompletable {
                    favouriteListsApi.updateShoppingListProducts(rcId = rcId, listId = listId, pdvId = it.id, request = ProductListRequestJson(products = productList.map { currentProduct ->
                        currentProduct.toProductItemJson(quantity = if (isAddCall) 1 else 0)
                    }.toList()))
                }.doOnComplete {
                    dropFavouriteShoppingListsCache()
                }
    }

    override fun dropFavouriteShoppingListsCache() {
        cache.drop(FAVOURITE_SHOPPING_LISTS_CACHE_KEY)
    }
}