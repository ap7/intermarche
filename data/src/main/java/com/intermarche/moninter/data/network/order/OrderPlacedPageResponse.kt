package com.intermarche.moninter.data.network.order

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.product.Product
import kotlinx.android.parcel.Parcelize

data class OrderPlacedPageResponseJson(
        @SerializedName("total") val total: Int,
        @SerializedName("page") val page: Int,
        @SerializedName("size") val size: Int,
        @SerializedName("customerId") val customerId: String,
        @SerializedName("subOrders") val subOrders: List<OrderPlacedV2Json>
)

data class OrderPlacedV2Json(
        @SerializedName("id") val id: String,
        @SerializedName("status") val status: String?,
        @SerializedName("statusDate") val statusDate: String?,
        @SerializedName("amount") val amount: Double?,
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("createdDate") val createdDate: String?,
        @SerializedName("slot") val slot: OrderPlacedSlotJson?,
        @SerializedName("seller") val seller: CartSellerJson?,
        @SerializedName("items") val items: List<ItemJson>?,
        @SerializedName("shippingDetails") val shippingDetailsJson: ShippingDetailsJson?,
        @SerializedName("billingAddress") val billingAddressJson: Neo9OrderAddressJson?,
        @SerializedName("shippingAddress") val shippingAddressJson: Neo9OrderAddressJson?

) {
    data class ItemJson(
            @SerializedName("id") val id: String,
            @SerializedName("itemParentId") val itemParentId: String,
            @SerializedName("quantity") val quantity: Int,
            @SerializedName("initialPrice") val initialPrice: Double,
            @SerializedName("price") val price: Double,
            @SerializedName("label") val label: String,
            @SerializedName("picture") val picture: String,
            @SerializedName("brandName") val brandName: String,
            @SerializedName("amount") val amount: Double,
            @SerializedName("status") val status: String)
}

data class OrderPlacedAddressJson(
        @SerializedName("city") val city: String,
        @SerializedName("civility") val civility: String = "",
        @SerializedName("country") val country: String = "",
        @SerializedName("street1") val street1: String = "",
        @SerializedName("street2") val street2: String = "",
        @SerializedName("zipCode") val zipCode: Int,
        @SerializedName("firstname") val firstname: String = "",
        @SerializedName("lastname") val lastname: String = ""
) {
    override fun toString(): String {
        val addressBuilder: StringBuilder = StringBuilder()
        if (civility.isNotBlank()) {
            addressBuilder.append("$civility ")
        }
        if (lastname.isNotBlank()) {
            addressBuilder.append("$lastname ")
        }
        if (firstname.isNotBlank()) {
            addressBuilder.append("$firstname \n")
        }
        addressBuilder.append("$street1 \n")
        if (street2.isNotBlank()) {
            addressBuilder.append("$street2 \n")
        }
        addressBuilder.append("$city ,$zipCode $country")
        return addressBuilder.toString()
    }
}

data class OrderPlacedSlotJson(
        @SerializedName("beginDate") val beginDate: String,
        @SerializedName("endDate") val endDate: String
)

data class OrderPlacedItemJson(
        @SerializedName("id") val id: Int,
        @SerializedName("itemParentId") val itemParentId: String,
        @SerializedName("quantity") val quantity: Int,
        @SerializedName("price") val price: Double,
        @SerializedName("label") val label: String,
        @SerializedName("picture") val picture: String
) {
}

data class ShippingDetailsJson(
        @SerializedName("selectedShippingTypeId") val selectedShippingTypeId : ShippingTypeEnum?,
        @SerializedName("selectedShippingTypeName") val selectedShippingTypeName : String?,
        @SerializedName("selectedShippingTypePrice") val selectedShippingTypePrice : Double?,
        @SerializedName("leadTimeToShip") val leadTimeToShip : Int?,
        @SerializedName("totalDeliveryTime") val totalDeliveryTime : Int,
        @SerializedName("packageTrackingNumber") val packageTrackingNumber : String?,
        @SerializedName("urlTracking") val urlTracking : String?,
        @SerializedName("carrier") val carrier : String?,
)

data class 	Neo9OrderAddressJson(
        @SerializedName("additionalInfo") val additionalInfo : String?,
        @SerializedName("city") val city : String?,
        @SerializedName("civility") val civility : String?,
        @SerializedName("country") val country : String?,
        @SerializedName("countryIsoCode") val countryIsoCode : String?,
        @SerializedName("street1") val street1 : String?,
        @SerializedName("street2") val street2 : String?,
        @SerializedName("zipCode") val zipCode : String?,
        @SerializedName("firstname") val firstname : String?,
        @SerializedName("lastname") val lastname : String?,
        @SerializedName("digicode") val digicode : String?,
        @SerializedName("mobile") val mobile : String?,
        @SerializedName("phone") val phone : String?
)

