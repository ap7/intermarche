package com.intermarche.moninter.domain.favourite

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Completable
import io.reactivex.Single

interface FavouriteListsRepository {
    fun getFavouriteShoppingLists(force: Boolean): Single<List<ShoppingListItem>>

    fun getFavouriteShoppingListDetails(listId: String, query: Query): Single<List<Product>>

    fun updateProductsInList(
        listId: String,
        productList: List<Product>,
        isAddCall: Boolean,
    ): Completable

    fun dropFavouriteShoppingListsCache()

    fun createNewFavouriteShoppingList(name: String): Completable

    fun updateNameFavouriteShoppingList(name: String, listId: Int): Completable

    fun deleteFavouriteShoppingList(listId: Int): Completable
}
