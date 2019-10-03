package com.intermarche.moninter.data.network.favourite

import com.intermarche.moninter.data.network.product.search.toListItemDetailsRequestJson
import com.intermarche.moninter.data.network.product.shops.toProductList
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class NetworkFavouriteListsRepository(private val favouriteListsApi: FavouriteListsApi, val onlinePreferences: OnlinePreferences, private val storesManager: UserStoresManager) : FavouriteListsRepository {

    override fun getFavouriteShoppingList(): Single<List<ShoppingListItem>> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return favouriteListsApi.getShoppingList(rcId)
                .map { it.toDomain().shoppingList }
    }

    override fun getFavouriteShoppingListDetails(listId: String, query: Query): Single<List<Product>> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return storesManager.getStoreOrError()
                .flatMap {
                    favouriteListsApi.getShoppingListDetails(rcId = rcId, listId = listId, pdvId = it.id, body = query.toListItemDetailsRequestJson())
                }.map { category ->
                    category.toProductList(withFilter = false).products
                }
    }
}