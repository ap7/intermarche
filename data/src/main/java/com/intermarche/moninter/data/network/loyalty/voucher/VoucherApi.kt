package com.intermarche.moninter.data.network.loyalty.voucher

import com.google.gson.annotations.SerializedName
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface VoucherApi {

    @GET("api/offers/loaded_updated")
    fun getAllVouchers(@Query("accessed") lastAccess: Long? = null): Single<List<VoucherJson>>

    @POST("api/offers/ltc_ordered_for_user")
    fun getOrder(@Body request: VoucherOrderRequestJson): Single<List<String>>

    @POST("api/offers/load")
    fun submitUserVouchers(@Body request: VoucherSubmitRequestJson): Single<VoucherSubmitResponseJson>

    @POST("api/brands")
    fun getBrands(): Single<List<VoucherFilterJson>>

    @POST("api/categories")
    fun getCategories(): Single<List<VoucherFilterJson>>
}

class VoucherFilterJson(
        @SerializedName("id") val id: String,
        @SerializedName("name") val name: String,
        @SerializedName("count_offers") val countOffers: Int
)


data class VoucherOrderRequestJson(
        @SerializedName("fsc") val cryptedLoyaltyId: String,
        @SerializedName("id") val cryptedStoreId: String,
        @SerializedName("email") val cryptedEmail: String?
)

data class VoucherJson(
        @SerializedName("id") val id: String,
        @SerializedName("delivery_id") val deliveryId: String?,
        @SerializedName("offer_type_id") val offerType: Long?,
        @SerializedName("precedence") val precedence: Int,
        @SerializedName("start") val start: Long,
        @SerializedName("end") val end: Long,
        @SerializedName("dtp_code") val internalDptCode: String,
        @SerializedName("amount") val amount: Double,
        @SerializedName("uri") val uri: String?,
        @SerializedName("name") val name: String,
        @SerializedName("headline") val headline: String?,
        @SerializedName("description") val description: String?,
        @SerializedName("text_cart") val textCart: String?,
        @SerializedName("text_code") val internalRefCode: String?,
        @SerializedName("age") val ageRequired: Boolean?,
        @SerializedName("url_more") val internalUrl: String?,
        @SerializedName("image") val imageUrl: String?,
        @SerializedName("image_thumb") val thumbUrl: String?,
        @SerializedName("is_visible_untargeted") val isVisibleUntargeted: Boolean?,
        @SerializedName("is_geo") val isGeo: Boolean?,
        @SerializedName("is_carried") val isCarried: Boolean?,
        @SerializedName("is_award") val isAward: Boolean?,
        @SerializedName("has_award") val hasAward: Boolean?,
        @SerializedName("itm_code") val itmCode: String,
        @SerializedName("created") val created: Long,
        @SerializedName("updated") val updated: Long?,
        @SerializedName("brand_id") val brandId: Long?,
        @SerializedName("brands") val brands: List<String>?,
        @SerializedName("categories") val categories: List<String>?,
        @SerializedName("prints") val prints: Long?,
        @SerializedName("prints_cap") val printsCap: Long?
)

data class VoucherSubmitResponseJson(
        @SerializedName("already_loaded") val alreadyLoaded: List<String>?,
        @SerializedName("loaded") val loaded: List<String>?,
        @SerializedName("failed") val failed: List<String>?,
        @SerializedName("message") val message: String?
)

data class VoucherSubmitRequestJson(
        @SerializedName("fsc") val cryptedLoyaltyId: String,
        @SerializedName("email") val cryptedEmail: String,
        @SerializedName("opcos") val voucherIds: Collection<String>
)

