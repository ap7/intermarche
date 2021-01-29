package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.cart.ProductEntity
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.ItemJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.utils.buildGson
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
                @SerializedName("quantity") val quantity: Int?,
                @SerializedName("amount") val amount: Double,
                @SerializedName("acceptSubstitution") val acceptSubstitution: Boolean?,
                @SerializedName("comment") val comment: String?,
                @SerializedName("modificationDate") val modificationDate: ZonedDateTime?) {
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
        itemInfo = ItemInfoJson(product.benefits),
        amount = amount ?: 0.0,
        acceptSubstitution = acceptsSubstitution,
        comment = comment,
        modificationDate = modificationDate
)

fun CartSnapshot?.toJson(storeId: String, gson: Gson) = CheckoutRequestV2Json(
        lastSynchronizedDate = this?.lastSyncDate,
        amount = this?.price,
        numberItems = this?.syncedItems?.count(),
        storeId = storeId,
        carts = this?.syncedItems?.toCartsJson(gson)
)

private fun List<SnapshotItem>.toCartsJson(gson: Gson): List<CartJson> {
    val listOfCarts = mutableListOf<CartJson>()
    val sellersList = this.mapNotNull { it.sellerId }.toSet()
    sellersList.map { sellerId ->
        val sellerItemsList = this.filter { it.sellerId == sellerId }.toList()
        listOfCarts.add(CartJson(cartType = if (sellerId == ITM_SELLER_ID) PDV else MKP,
                                 numberItems = sellerItemsList.count(),
                                 amount = sellerItemsList.sumByDouble { it.price }.round(),
                                 seller = CartSellerJson(sellerId, sellerItemsList.firstOrNull()?.sellerName
                                         ?: ""),
                                 products = sellerItemsList.map { it.toJson(gson) }
        ))
    }
    return listOfCarts
}

private fun SnapshotItem.toJson(gson: Gson) = CartJson.ItemJson(
        itemId = itemId,
        itemParentId = itemParentId,
        quantity = quantity,
        itemInfo = toItemInfoJson(gson.fromJson(productJson, ProductEntity::class.java).benefitsJson),
        amount = price,
        acceptSubstitution = acceptSubstitution,
        comment = comment,
        modificationDate = modificationDate)

private fun toItemInfoJson(benefitsJson: String?): ItemInfoJson {
    return benefitsJson?.let {
        try {
            buildGson().fromJson(it, ItemInfoJson::class.java)
        } catch (e: Exception) {
            ItemInfoJson(emptyList())
        }
    } ?: ItemInfoJson(emptyList())
}

