package com.intermarche.moninter.core.analytics.data.pixie

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.cart.ShoppingCart
import kotlinx.android.parcel.Parcelize

@Parcelize
@Keep
data class OrderPixieTag(

    @SerializedName("order_id") val orderId: String? = null,
    @SerializedName("currency") val currency: String? = null,
    @SerializedName("products") val products: List<ProductOrderPixie> = arrayListOf(),
    @SerializedName("user_id") val userId: String? = null,

) : Parcelable

@Parcelize
@Keep
data class ProductOrderPixie(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("price")
    val price: Double? = null,
    @SerializedName("quantity")
    val quantity: Int? = null,
) : Parcelable

fun ShoppingCart.Item.toProductOrderPixie(): ProductOrderPixie {
    return ProductOrderPixie(
        id = this.product.idProduit,
        price = this.price,
        quantity = this.quantityIncrementCount,
    )
}

@Parcelize
@Keep
data class AddToCartPixie(
    val price: Double,

    @SerializedName("auction_id")
    val auctionID: String,

    val currency: String,

    @SerializedName("product_id")
    val productID: String,

    val quantity: Int,
) : Parcelable
