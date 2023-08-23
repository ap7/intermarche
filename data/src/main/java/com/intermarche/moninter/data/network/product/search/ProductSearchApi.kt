package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.advantages.ProductsResponseJson
import com.intermarche.moninter.data.network.product.AdditiveDetailResponseJson
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.details.ProductDetailsJson
import com.intermarche.moninter.data.network.product.recommendation.RecommendationRequestJson
import com.intermarche.moninter.data.network.product.scan.ProductsEansRequestJson
import com.intermarche.moninter.data.network.product.shops.ShopGaleriesJson
import com.intermarche.moninter.data.network.product.shops.ShopGalleryJson
import com.intermarche.moninter.data.network.product.shops.ShopJson
import com.intermarche.moninter.data.network.product.shops.ShopsLightJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@Suppress("TooManyFunctions")
interface ProductSearchApi {

    @POST("produits/v4/pdvs/{storeId}/products/byKeywordAndCategory")
    fun search(
        @Path("storeId") storeId: String,
        @Body body: ProductSearchRequestJson,
    ): Single<ProductsSearchResponseJson>

    @GET("produits/v2/pdvs/{storeId}/products/byProperty")
    fun getProductDetailsByIdNtf(
        @Path("storeId") storeId: String,
        @Query("nfProductid") listIds: IntArray,
    ): Single<ProductsSearchResponseJson>

    @DELETE("/produits/v2/consommateurs/{accountId}/produits-favoris")
    fun deleteUsualProducts(
        @Path("accountId") accountId: String,
        @Query("eans") eans: List<String>,
    ): Completable

    @GET("produits/v2/consommateurs/{accountId}/produits-favoris")
    fun usualProducts(@Path("accountId") accountId: String): Single<List<ProductJson>>

    @GET("produits/v2/pdvs/{storeId}/boutiques")
    fun shopsLight(@Path("storeId") storeId: String): Single<ShopsLightJson>

    @POST("produits/v2/pdvs/{storeId}/boutiques/{shopId}")
    fun shop(
        @Path("storeId") storeId: String,
        @Path("shopId") shopId: String,
        @Body body: ProductSearchRequestJson,
    ): Single<ShopJson>

    @POST("produits/v2/pdvs/{storeId}/boutiques/{shopId}/rubriques/{categoryId}")
    fun shopProductsByCategory(
        @Path("storeId") storeId: String,
        @Path("shopId") shopId: String,
        @Path("categoryId") categoryId: String,
        @Body body: ProductSearchRequestJson,
    ): Single<ShopJson.CategoryJson>

    @GET("produits/v2/pdvs/{storeId}/produits/{productId}")
    fun productDetails(
        @Path("storeId") storeId: String,
        @Path("productId") productId: String,
        @Query("extensions") extension: List<String>,
        @Query("catalog") catalog: String?,
        @Query("itemId") itemId: String? = null,
    ): Single<ProductDetailsJson>

    @GET("produits/v2/pdvs/{pdvId}/galeries/{type}?scope=BOUTIQUES")
    fun shopGallery(
        @Path("pdvId") storeId: String,
        @Path("type") galleryType: String,
    ): Single<ShopGalleryJson>

    @GET("produits/v2/pdvs/{pdvId}/galeries?scope=BOUTIQUES")
    fun shopGalleries(@Path("pdvId") storeId: String): Single<ShopGaleriesJson>

    @GET("/produits/v1/products/additives?country=FR")
    fun additiveDetails(@Query("keys") keys: String): Single<AdditiveDetailResponseJson>

    @GET("produits/v3/pdvs/{storeId}/products/suggestions")
    fun autocompleteV3(
        @Path("storeId") storeId: String,
        @Query("keyword") keyword: String,
    ): Single<ProductsSearchSuggestionsResponse>

    @GET("produits/v1/products/{productId}/scan")
    fun scan(
        @Path("productId") productId: String,
        @Query("storeId") storeId: String,
        @Query("extensions") extension: String,
    ): Single<ProductDetailsJson>

    @POST("produits/v3/stores/{storeId}/products/recommendations")
    fun getRecommendation(
        @Path("storeId") storeId: String,
        @Body body: RecommendationRequestJson,
    ): Single<List<ProductJson>>

    @POST("produits/v3/stores/{storeId}/products/byEans")
    fun getProductsByEans(
        @Path("storeId") storeId: String,
        @Body body: ProductsEansRequestJson,
    ): Single<ProductsResponseJson>

    @POST("produits/v3/pdvs/{storeId}/products/retrieve")
    suspend fun getProductsByIds(
        @Path("storeId") storeId: String,
        @Body body: RetrieveByIdsRequestJson,
    ): ProductsResponseJson
}
