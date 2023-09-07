package com.intermarche.moninter.data.retailmedia.s2s.network

import androidx.annotation.IntDef
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import kotlin.annotation.AnnotationRetention.SOURCE

interface TrackingRetailMediaAdsApi {

    companion object {
        private const val HEADER_REFERER = "Referer"
        private const val HEADER_X_RC_RETAILER_ID = "x-rc-retailer-id"
        private const val HEADER_X_RC_VISITOR_ID = "x-rc-visitor-id"
        private const val QUERY_TOKEN = "token"
        private const val QUERY_AUCTION_ID = "auctionId"
        private const val QUERY_SLIDE_TYPE = "type"
        private const val QUERY_PRICE = "price"
        private const val QUERY_PRODUCT_ID = "productId"
        private const val QUERY_QUANTITY = "quantity"

        const val LEFT = 1
        const val RIGHT = 2

        @Retention(SOURCE)
        @IntDef(LEFT, RIGHT)
        annotation class SlideDirection
    }

    @GET("/api/v1/user/click")
    suspend fun trackClickEvent(
        @Header(HEADER_REFERER) referer: String,
        @Header(HEADER_X_RC_RETAILER_ID) retailerId: String,
        @Header(HEADER_X_RC_VISITOR_ID) visitorId: String,
        @Query(QUERY_TOKEN) clickToken: String,
        @Query(QUERY_AUCTION_ID) auctionId: String,
    ): Response<Unit>

    @GET("/api/v1/imp")
    suspend fun trackImpressionEvent(
        @Header(HEADER_REFERER) referer: String,
        @Header(HEADER_X_RC_RETAILER_ID) retailerId: String,
        @Header(HEADER_X_RC_VISITOR_ID) visitorId: String,
        @Query(QUERY_TOKEN) impressionToken: String,
        @Query(QUERY_AUCTION_ID) auctionId: String,
    ): Response<Unit>

    @GET("/api/v1/user/slide")
    suspend fun trackSlideEvent(
        @Header(HEADER_REFERER) referer: String,
        @Header(HEADER_X_RC_RETAILER_ID) retailerId: String,
        @Header(HEADER_X_RC_VISITOR_ID) visitorId: String,
        @Query(QUERY_AUCTION_ID) auctionId: String,
        @Query(QUERY_SLIDE_TYPE) @SlideDirection type: Int,
    ): Response<Unit>

    @GET("/api/v1/user/add_cart")
    suspend fun trackAddToCartEvent(
        @Header(HEADER_REFERER) referer: String,
        @Header(HEADER_X_RC_RETAILER_ID) retailerId: String,
        @Header(HEADER_X_RC_VISITOR_ID) visitorId: String,
        @Query(QUERY_AUCTION_ID) auctionId: String,
        @Query(QUERY_PRICE) price: Double,
        @Query(QUERY_PRODUCT_ID) productId: String,
        @Query(QUERY_QUANTITY) quantity: Int,
    )

    @POST("/api/v1/user/purchase")
    suspend fun trackPurchaseEvent(
        @Header(HEADER_REFERER) referer: String,
        @Header(HEADER_X_RC_RETAILER_ID) retailerId: String,
        @Header(HEADER_X_RC_VISITOR_ID) visitorId: String,
        @Body body: AdPurchaseTrackEvent,
    )
}

@Keep
data class AdPurchaseTrackEvent(
    @SerializedName("orderId")
    val orderId: String,
    @SerializedName("products")
    val products: List<AdPurchaseProductItem>,

)

@Keep
data class AdPurchaseProductItem(
    @SerializedName("id")
    val id: String,
    @SerializedName("price")
    val totalPrice: Long,
    @SerializedName("quantity")
    val quantity: Int,
)
