package com.intermarche.moninter.domain.favourite

import io.reactivex.Single

interface FavouriteListsRepository {
    fun getFavouriteShoppingList(): Single<List<ShoppingListItem>>
}