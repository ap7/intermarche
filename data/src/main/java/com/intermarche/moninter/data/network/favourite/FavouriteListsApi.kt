package com.intermarche.moninter.data.network.favourite

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface FavouriteListsApi {
    @GET("{rcId}/liste_courses")
    fun getShoppingList(@Path("rcId") rcId: String): Single<ShoppingListJson>
}