package com.intermarche.moninter.domain.favourite

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single

interface FavouriteListsRepository {
    fun getFavouriteShoppingLists(): Single<List<ShoppingListItem>>

    fun getFavouriteShoppingListDetails(listId: String, query: Query): Single<List<Product>>
}