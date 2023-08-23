package com.intermarche.moninter.data.advertisement.luckycartevents

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.product.price
import org.threeten.bp.ZonedDateTime

@Keep
data class LuckyCartEventJson(
    @SerializedName("eventName") var eventName: String? = null,
    @SerializedName("payload") var payload: PayloadJson? = null,
    @SerializedName("shopperId") var shopperId: String? = null,
    @SerializedName("siteKey") var siteKey: String? = null,
) {
    @Keep
    data class ProductJson(
        @SerializedName("productId") var productId: String? = null,
        @SerializedName("unitAtiAmount") var unitAtiAmount: Double? = null,
        @SerializedName("finalAtiAmount") var finalAtiAmount: Double? = null,
        @SerializedName("quantity") var quantity: Int? = null,
        @SerializedName("unitTfAmount") var unitTfAmount: Double? = null,
        @SerializedName("finalTfAmount") var finalTfAmount: Double? = null,
        @SerializedName("discountAtiAmount") var discountAtiAmount: Double? = null,
        @SerializedName("discountTfAmount") var discountTfAmount: Double? = null,
        @SerializedName("category") var category: String? = null,
        @SerializedName("brand") var brand: String? = null,
        @SerializedName("ean") var ean: String? = null,
    )

    @Keep
    data class PayloadJson(
        @SerializedName("cartId") var cartId: String? = null,
        @SerializedName("transactionDate") var transactionDate: ZonedDateTime? = null,
        @SerializedName("storeId") var storeId: String? = null,
        @SerializedName("storeTypeId") var storeTypeId: String? = null,
        @SerializedName("currency") var currency: String? = null,
        @SerializedName("device") var device: String? = null,
        @SerializedName("lang") var lang: String? = null,
        @SerializedName("finalAtiAmount") var finalAtiAmount: Double? = null,
        @SerializedName("finalTfAmount") var finalTfAmount: Double? = null,
        @SerializedName("totalDiscountAtiAmount") var totalDiscountAtiAmount: Double? = null,
        @SerializedName("totalDiscountTfAmount") var totalDiscountTfAmount: Double? = null,
        @SerializedName("deliveryAtiAmount") var deliveryAtiAmount: Double? = null,
        @SerializedName("deliveryTfAmount") var deliveryTfAmount: Double? = null,
        @SerializedName("deliveryMode") var deliveryMode: String? = null,
        @SerializedName("paymentType") var paymentType: String? = null,
        @SerializedName("products") var products: List<ProductJson>? = null,

    )
}

fun SynchronizedItems.FilledSynchronizedItems.toLuckyCartEvent(
    siteKey: String,
    userId: String,
    storeId: String,
): LuckyCartEventJson {
    return LuckyCartEventJson(
        eventName = "cartUpdated",
        shopperId = userId,
        siteKey = siteKey,
        payload = LuckyCartEventJson.PayloadJson(
            currency = "EUR",
            device = "mobile",

            finalAtiAmount = getITMCart()?.amount,
            totalDiscountAtiAmount = getITMCart()?.valorization?.totalDiscount,
            cartId = cartId,
            storeId = storeId,
            transactionDate = lastSynchronizedDateTime,
            products = getITMCart()?.items?.map {
                LuckyCartEventJson.ProductJson(
                    productId = it.product.itemId,
                    brand = it.product.brand,
                    category = it.product.category,
                    discountAtiAmount = it.product.discountAmount,
                    finalAtiAmount = it.price,
                    quantity = it.quantityIncrementCount,
                    unitAtiAmount = it.product.price,
                )
            },
        ),
    )
}
