package com.intermarche.moninter.data.network.favourite

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import io.reactivex.Single

class NetworkFavouriteListsRepository(private val favouriteListsApi: FavouriteListsApi, val onlinePreferences: OnlinePreferences) : FavouriteListsRepository {
    override fun getFavouriteShoppingList(): Single<List<ShoppingListItem>> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return favouriteListsApi.getShoppingList(rcId)
                .map { it.toDomain().shoppingList }
    }

}