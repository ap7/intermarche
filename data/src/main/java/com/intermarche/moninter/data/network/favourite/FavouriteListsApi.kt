package com.intermarche.moninter.data.network.favourite

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.search.ProductSearchRequestJson
import com.intermarche.moninter.data.network.product.shops.ShopJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FavouriteListsApi {
    @GET("{rcId}/listes_courses")
    fun getShoppingList(@Path("rcId") rcId: String): Single<ShoppingListJson>

    @POST("{rcId}/listes_courses/{listId}")
    fun getShoppingListDetails(@Path("rcId") rcId: String,
                               @Path("listId") listId: String,
                               @Query("numero_pdv") pdvId: String,
                               @Body body: ProductSearchRequestJson): Single<ShopJson.CategoryJson>

    @PATCH("{rcId}/listes_courses/{listId}/produits")
    fun updateShoppingListProducts(@Path("rcId") rcId: String,
                                   @Path("listId") listId: String,
                                   @Query("numero_pdv") pdvId: String,
                                   @Body request: ProductListRequestJson): Completable

    @POST("{rcId}/listes_courses")
    fun createNewShoppingList(@Path("rcId") rcId: String,
                              @Body request: NameShoppingListRequestJson): Single<ShoppingListItemJson>

    @PATCH("{rcId}/listes_courses/{listId}")
    fun updateShoppingListName(@Path("rcId") rcId: String,
                               @Path("listId") listId: String,
                               @Body request: NameShoppingListRequestJson): Completable

    @DELETE("{rcId}/listes_courses/{listId}")
    fun deleteShoppingList(@Path("rcId") rcId: String,
                           @Path("listId") listId: String): Completable

    data class ErrorJson(@SerializedName("code") val code: String?,
                         @SerializedName("message") val message: String?)

}

