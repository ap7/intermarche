package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.cart.ProductEntity
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.ItemJson
import com.intermarche.moninter.data.network.checkout.OrderRequestJson.SmsInfosJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.HomeDeliveryDetails
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItmDeliveryJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.MkpDeliveryJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.MkpDeliveryJson.PackageJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CustomerInfoJson
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.newcheckout.CustomerInfo
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.utils.buildGson
import org.threeten.bp.ZonedDateTime

data class CheckoutRequestV2Json(
        @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime?,
        @SerializedName("amount") val amount: Double?,
        @SerializedName("itemsNumber") val numberItems: Int?,
        @SerializedName("storeId") val storeId: String?,
        @SerializedName("carts") val carts: List<CartJson>?,
        @SerializedName("paymentType") val paymentType: String? = null,
        @SerializedName("customerInfos") val customerInfosJson: CustomerInfoJson? = null) {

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
            @SerializedName("seller") val seller: CartSellerJson,
            @SerializedName("delivery") val delivery: RequestDeliveryJson? = null) {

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

        data class ItmDeliveryJson(
                @SerializedName("acceptSubstitution") val acceptSubstitution: Boolean? = null,
                @SerializedName("catalog") val catalog: CatalogType?,
                //jackpot
                @SerializedName("commercialGameId") val commercialGameId: List<Int>? = null,
                //in case of Home delivery with lad disabled : send presta id
                @SerializedName("deliveryProviderId") val deliveryProviderId: String? = null,
                //Créneaux
                @SerializedName("deliveryTimeSlotEndDateTime") val deliveryTimeSlotEndDateTime: ZonedDateTime? = null,
                @SerializedName("deliveryTimeSlotStartDateTime") val deliveryTimeSlotStartDateTime: ZonedDateTime? = null,
                //type
                @SerializedName("deliveryType") val deliveryType: String?,
                //delivery instructions
                @SerializedName("depositDelivery") val depositDelivery: String? = null,
                //Code de réduction
                @SerializedName("discountCode") val discountCode: String? = null,
                //loyalty
                @SerializedName("loyaltyAmountToApply") val loyaltyAmountToApply: Double? = null,
                //Consigne sac
                @SerializedName("needBag") val needBag: Boolean,
                //COMMANDE
                @SerializedName("orderType") val orderType: String = "COMMANDE",
                //
                @SerializedName("paymentCardType") val paymentCardType: PaymentCard?,
                @SerializedName("paymentType") val paymentType: String?,
                @SerializedName("smsInfos") val smsInfos: SmsInfosJson? = null,
                //Is sent empty in iOS - to be checked
                @SerializedName("taxIdentificationNumber") val taxIdentificationNumber: String? = null,
                @SerializedName("timeSlotBookingId") val timeSlotBookingId: String? = null,
                @SerializedName("timeSlotId") val timeSlotId: Int?,
                //delivery provider id
                @SerializedName("homeDeliveryDetails") val homeDeliveryDetails: HomeDeliveryDetails? = null,
                //Bond d'achat
                @SerializedName("userCreditNote") val userCreditNote: Boolean? = null
        ) : RequestDeliveryJson()

        data class MkpDeliveryJson(@SerializedName("catalog") val catalog: CatalogType?,
                                   @SerializedName("packages") val packages: List<PackageJson>?) : RequestDeliveryJson() {
            //package for each item
            data class PackageJson(
                    //from response : delivery packages items id
                    @SerializedName("id") val id: String?,
                    //mkp response catalog
                    @SerializedName("catalog") val catalog: CatalogType?,
                    //delivery packages leadtimetoship
                    @SerializedName("leadTimeToShip") val leadTimeToShip: Int?,
                    //item quantity
                    @SerializedName("quantity") val quantity: Int,
                    @SerializedName("selectedShippingType") val selectedShippingType: ShippingTypeEnum?
            )
        }
        //provider id and slot's private data.
        data class HomeDeliveryDetails(@SerializedName("deliveryProviderId") val deliveryProviderId: String?,
                                       @SerializedName("deliveryProviderSlots") val deliveryProviderSlots: String?)

        abstract class RequestDeliveryJson()
    }

    data class CustomerInfoJson(@SerializedName("firstName") val firstName: String?,
                                @SerializedName("lastName") val lastName: String?,
                                @SerializedName("email") val email: String?,
                                @SerializedName("civility") val civility: String?)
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

fun CartSnapshot?.toJson(storeId: String, gson: Gson, customerInfo: CustomerInfo? = null, checkoutData: CheckoutData? = null) = CheckoutRequestV2Json(
        lastSynchronizedDate = this?.lastSyncDate,
        amount = this?.price,
        numberItems = this?.syncedItems?.count(),
        storeId = storeId,
        carts = this?.syncedItems?.toCartsJson(gson, checkoutData),
        customerInfosJson = customerInfo?.toJson(),
        paymentType = checkoutData?.paymentType?.toJson()
)

private fun List<SnapshotItem>.toCartsJson(gson: Gson, checkoutData: CheckoutData? = null): List<CartJson> {
    val listOfCarts = mutableListOf<CartJson>()
    val sellersList = this.mapNotNull { it.sellerId }.toSet()
    sellersList.map { sellerId ->
        val sellerItemsList = this.filter { it.sellerId == sellerId }.toList()
        listOfCarts.add(CartJson(cartType = if (sellerId == ITM_SELLER_ID) PDV else MKP,
                                 numberItems = sellerItemsList.count(),
                                 amount = sellerItemsList.sumOf { it.price }.round(),
                                 seller = CartSellerJson(sellerId, sellerItemsList.firstOrNull()?.sellerName
                                         ?: ""),
                                 products = sellerItemsList.map { it.toJson(gson) },
                                 delivery = when {
                                     checkoutData == null -> {
                                         null
                                     }
                                     sellerId == ITM_SELLER_ID -> {
                                         createItmDeliveryModel(checkoutData)
                                     }
                                     else -> {
                                         createMkpDeliveryModel(sellerId, checkoutData)
                                     }
                                 }
        ))
    }
    return listOfCarts
}

fun SnapshotItem.toJson(gson: Gson) = CartJson.ItemJson(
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

private fun createMkpDeliveryModel(sellerId: String, checkoutData: CheckoutData): MkpDeliveryJson? {
    return MkpDeliveryJson(catalog = CatalogType.MKP,
                           packages = checkoutData.getPickedPackages(sellerId)?.flatMap {
                               it.toMkpPackageJson()
                           }
    )
}

private fun SynchronizedItems.Delivery.Package.toMkpPackageJson(): List<PackageJson> {
    return items.map { packageItem ->
        PackageJson(packageItem.id, CatalogType.MKP, leadTimeToShip, packageItem.quantity, pickedShippingType?.type)
    }
}

private fun createItmDeliveryModel(checkoutData: CheckoutData): ItmDeliveryJson? {
    return ItmDeliveryJson(acceptSubstitution = true,
                           catalog = CatalogType.PDV,
                           commercialGameId = checkoutData.animationIds,
                           deliveryProviderId = checkoutData.chosenDeliveryProviderId,
                           deliveryTimeSlotEndDateTime = checkoutData.getSlot()?.end,
                           deliveryTimeSlotStartDateTime = checkoutData.getSlot()?.start,
                           deliveryType = checkoutData.getMethod()?.deliveryType,
                           depositDelivery = if (checkoutData.isDeliveryInstructionsOn) checkoutData.deliveryInstructions else null,
                           discountCode = checkoutData.usedDiscount?.code,
                           loyaltyAmountToApply = checkoutData.usedLoyalty,
                           needBag = checkoutData.needBag?: true,
                           paymentCardType = checkoutData.paymentCard,
                           paymentType = checkoutData.paymentType?.toJson(),
                           smsInfos = SmsInfosJson(checkoutData.isDeliveryConfirmationOn
                                                           ?: false, checkoutData.phoneNumber),
                           timeSlotId = checkoutData.getSlot()?.id,
                           homeDeliveryDetails = HomeDeliveryDetails(checkoutData.chosenDeliveryProviderId,
                                                                     checkoutData.getChosenProvider()?.privateData),
                           userCreditNote = checkoutData.useVouchers
    )
}

private fun CustomerInfo.toJson() = CustomerInfoJson(firstName, lastName, email, civility)
