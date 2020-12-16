package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.ItemJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import org.threeten.bp.ZonedDateTime

data class CheckoutRequestV2Json(
        @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime?,
        @SerializedName("amount") val amount: Double?,
        @SerializedName("itemsNumber") val numberItems: Int?,
        @SerializedName("storeId") val storeId: String?,
        @SerializedName("carts") val carts: List<CartJson>?) {

    companion object {
        fun buildCheckoutRequestV2Json(shoppingCartJsonV2: ShoppingCartJsonV2, storeId: String) = CheckoutRequestV2Json(
                lastSynchronizedDate = shoppingCartJsonV2.lastSynchronizedDate,
                amount = shoppingCartJsonV2.amount,
                numberItems = shoppingCartJsonV2.numberItems,
                storeId = storeId,
                carts = shoppingCartJsonV2.carts?.map { it.toCheckoutCartJson() }
        )
    }

    data class CartJson(
            @SerializedName("items") val products: List<ItemJson>,
            @SerializedName("catalog") val cartType: CartType,
            @SerializedName("amount") val amount: Double,
            @SerializedName("itemsNumber") val numberItems: Int,
            @SerializedName("seller") val seller: CartSellerJson
    ) {
        data class ItemJson(
                @SerializedName("id") val itemId: String?,
                @SerializedName("itemParentId") val itemParentId: String?,
                @SerializedName("item") val itemInfo: ItemInfoJson,
                @SerializedName("quantity") val quantity: Int?) {
            data class ItemInfoJson(
                    @SerializedName("avantages") val benefits: List<BenefitJson>?
            )
        }
    }
}

private fun ShoppingCartJsonV2.CartJson.toCheckoutCartJson(): CartJson = CartJson(
        products = products.map { it.toCheckoutItem() },
        cartType = cartType,
        amount = amount,
        numberItems = numberItems,
        seller = seller
)

private fun ItemJson.toCheckoutItem() = CartJson.ItemJson(
        itemId = product.itemId,
        itemParentId = product.itemParentId,
        quantity = quantity,
        itemInfo = ItemInfoJson(product.benefits)
)
