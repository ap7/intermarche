package com.intermarche.moninter.data.network.checkout

import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.cart.ProductEntity
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson.HomeDeliveryDetails
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson.ItmDeliveryJson
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson.MkpDeliveryJson
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson.MkpDeliveryJson.PackageJson
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CustomerInfoJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CustomerInfo
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.utils.now
import org.threeten.bp.ZonedDateTime

@Keep
data class CheckoutRequestJson(
    @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime?,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("itemsNumber") val numberItems: Int?,
    @SerializedName("storeId") val storeId: String?,
    @SerializedName("carts") val carts: List<CartJson>?,
    @SerializedName("paymentType") val paymentType: String? = null,
    @SerializedName("customerInfos") val customerInfosJson: CustomerInfoJson? = null,
) {

    companion object {
        fun buildCheckoutRequestV2Json(shoppingCartJson: ShoppingCartJson, storeId: String) =
            CheckoutRequestJson(
                lastSynchronizedDate = shoppingCartJson.lastSynchronizedDate,
                amount = shoppingCartJson.amount,
                numberItems = shoppingCartJson.numberItems,
                storeId = storeId,
                carts = shoppingCartJson.carts?.map { it.toCheckoutCartJson() },
            )
    }

    @Keep
    data class CartJson(
        @SerializedName("items") val products: List<ItemJson>,
        @SerializedName("catalog") val cartType: CartType,
        @SerializedName("amount") val amount: Double,
        @SerializedName("itemsNumber") val numberItems: Int,
        @SerializedName("seller") val seller: CartSellerJson,
        @SerializedName("delivery") val delivery:
        RequestDeliveryJson? = null, // TODO 20211123 : deprecated ?
        @SerializedName("acceptSubstitution") val acceptSubstitution: Boolean? = null,
    ) {

        @Keep
        data class ItemJson(
            @SerializedName("id") val itemId: String?,
            @SerializedName("itemParentId") val itemParentId: String?,
            @SerializedName("item") val itemInfo: ItemInfoJson,
            @SerializedName("quantity") val quantity: Int?,
            @SerializedName("amount") val amount: Double,
            @SerializedName("acceptSubstitution") val acceptSubstitution: Boolean?,
            @SerializedName("comment") val comment: String?,
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime?,
        ) {
            @Keep
            data class ItemInfoJson(
                @SerializedName("avantages") val benefits: List<BenefitJson>?,
            )
        }

        @Keep
        data class ItmDeliveryJson(
            @SerializedName("acceptSubstitution") val acceptSubstitution: Boolean? = null,
            @SerializedName("catalog") val catalog: CatalogType?,
            // jackpot
            @SerializedName("commercialGameId") val commercialGameId: List<Int>? = null,
            // in case of Home delivery with lad disabled : send presta id
            @SerializedName("deliveryProviderId") val deliveryProviderId: String? = null,
            // Créneaux
            @SerializedName("deliveryTimeSlotEndDateTime") val deliveryTimeSlotEndDateTime:
            ZonedDateTime? = null,
            @SerializedName("deliveryTimeSlotStartDateTime") val deliveryTimeSlotStartDateTime:
            ZonedDateTime? = null,
            // type
            @SerializedName("deliveryType") val deliveryType: DeliveryType?,
            // delivery instructions
            @SerializedName("depositDelivery") val depositDelivery: String? = null,
            // Code de réduction
            @SerializedName("discountCode") val discountCode: String? = null,
            // loyalty
            @SerializedName("loyaltyAmountToApply") val loyaltyAmountToApply: Double? = null,
            // Consigne sac
            @SerializedName("needBag") val needBag: Boolean,
            // COMMANDE
            @SerializedName("orderType") val orderType: String = "COMMANDE",
            //
            @SerializedName("paymentCardType") val paymentCardType: PaymentCard?,
            @SerializedName("paymentType") val paymentType: String?,
            @SerializedName("smsInfos") val smsInfos: SmsInfosJson? = null,
            // Is sent empty in iOS - to be checked
            @SerializedName("taxIdentificationNumber") val taxIdentificationNumber: String? = null,
            @SerializedName("timeSlotBookingId") val timeSlotBookingId: String? = null,
            @SerializedName("timeSlotId") val timeSlotId: Int?,
            // delivery provider id
            @SerializedName("homeDeliveryDetails") val homeDeliveryDetails:
            HomeDeliveryDetails? = null,
            // Bond d'achat
            @SerializedName("userCreditNote") val userCreditNote: Boolean? = null,
        ) : RequestDeliveryJson()

        @Keep
        data class MkpDeliveryJson(
            @SerializedName("catalog") val catalog: CatalogType?,
            @SerializedName("packages") val packages: List<PackageJson>?,
        ) : RequestDeliveryJson() {
            // package for each item
            @Keep
            data class PackageJson(
                // from response : delivery packages items id
                @SerializedName("id") val id: String?,
                // mkp response catalog
                @SerializedName("catalog") val catalog: CatalogType?,
                // delivery packages leadtimetoship
                @SerializedName("leadTimeToShip") val leadTimeToShip: Int?,
                // item quantity
                @SerializedName("quantity") val quantity: Int,
                @SerializedName("selectedShippingType") val selectedShippingType: ShippingTypeEnum?,
            )
        }

        // provider id and slot's private data.
        @Keep
        data class HomeDeliveryDetails(
            @SerializedName("deliveryProviderId") val deliveryProviderId: String?,
            @SerializedName("deliveryProviderSlots") val deliveryProviderSlots: String?,
        )

        @Keep
        abstract class RequestDeliveryJson()
    }

    @Keep
    data class CustomerInfoJson(
        @SerializedName("firstName") val firstName: String?,
        @SerializedName("lastName") val lastName: String?,
        @SerializedName("email") val email: String?,
        @SerializedName("civility") val civility: String?,
        @SerializedName("id") val id: String?,
        @SerializedName("rcuId") val rcuId: String?,
    )
}

private fun ShoppingCartJson.CartJson.toCheckoutCartJson(): CartJson = CartJson(
    products = products.map { it.toCheckoutItem() },
    cartType = cartType,
    amount = amount,
    numberItems = numberItems,
    seller = seller,
)

fun CheckoutData.toCheckoutRequest(
    storeId: String,
    customerInfo: CustomerInfo? = null,
): CheckoutRequestJson {
    val carts = mutableListOf<CartJson>()

    deliveries.itmDeliveryMethods?.let {
        carts.add(
            it.cart.toCartJson(
                delivery = createItmDeliveryModel(this),
            ),
        )
    }

    deliveries.mkpDeliveries?.forEach {
        carts.add(
            it.cart.toCartJson(
                delivery = createMkpDeliveryModel(it.cart.seller.id, this),
            ),
        )
    }

    return CheckoutRequestJson(
        lastSynchronizedDate = deliveries.synchronizeDateTime,
        amount = deliveries.amount,
        numberItems = deliveries.itemsCount,
        storeId = storeId,
        carts = carts,
        customerInfosJson = customerInfo?.toJson(),
        paymentType = paymentType?.toJson(),
    )
}

private fun SynchronizedItems.Cart.toCartJson(delivery: CartJson.RequestDeliveryJson?): CartJson {
    return CartJson(
        cartType = cartType,
        numberItems = numberItems,
        amount = amount,
        seller = CartSellerJson(seller.id, seller.name ?: ""),
        products = items.map { it.toInfoProductRequestJson() },
        delivery = delivery,
        acceptSubstitution = acceptsSubstitution,
    )
}

private fun ShoppingCart.Item.toInfoProductRequestJson() = CartJson.ItemJson(
    itemId = product.itemId,
    itemParentId = product.itemParentId,
    quantity = quantityIncrementCount,
    itemInfo = toItemInfoJson(product.benefitsJson),
    amount = price,
    acceptSubstitution = acceptsSubstitution,
    comment = comment,
    modificationDate = modificationDate ?: now(),
)

private fun ItemJson.toCheckoutItem() = CartJson.ItemJson(
    itemId = product.itemId,
    itemParentId = product.itemParentId,
    quantity = quantity,
    itemInfo = ItemInfoJson(product.benefits),
    amount = amount ?: 0.0,
    acceptSubstitution = acceptsSubstitution,
    comment = comment,
    modificationDate = modificationDate,
)

fun CartSnapshot?.toJson(
    storeId: String,
    gson: Gson,
    customerInfo: CustomerInfo? = null,
    checkoutData: CheckoutData? = null,
) = CheckoutRequestJson(
    lastSynchronizedDate = this?.lastSyncDate,
    amount = this?.price,
    numberItems = this?.syncedItems?.count(),
    storeId = storeId,
    carts = this?.syncedItems?.toCartsJson(
        gson,
        checkoutData,
        acceptSubstitution = acceptSubstitution,
    ),
    customerInfosJson = customerInfo?.toJson(),
    paymentType = checkoutData?.paymentType?.toJson(),
)

private fun List<SnapshotItem>.toCartsJson(
    gson: Gson,
    checkoutData: CheckoutData? = null,
    acceptSubstitution: Boolean? = null,
): List<CartJson> {
    val listOfCarts = mutableListOf<CartJson>()
    val sellersList = this.mapNotNull { it.sellerId }.toSet()
    sellersList.map { sellerId ->
        val sellerItemsList = this.filter { it.sellerId == sellerId }.toList()
        listOfCarts.add(
            CartJson(
                cartType = if (sellerId == ITM_SELLER_ID) PDV else MKP,
                numberItems = sellerItemsList.count(),
                amount = sellerItemsList.sumOf { it.price }.round(),
                seller = CartSellerJson(
                    sellerId,
                    sellerItemsList.firstOrNull()?.sellerName
                        ?: "",
                ),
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
                },
                acceptSubstitution = acceptSubstitution,
            ),
        )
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
    modificationDate = modificationDate,
)

private fun toItemInfoJson(benefitsJson: String?): ItemInfoJson {
    return benefitsJson?.let {
        try {
            buildGson().fromJson(it, ItemInfoJson::class.java)
        } catch (e: Exception) {
            ItemInfoJson(emptyList())
        }
    } ?: ItemInfoJson(emptyList())
}

private fun createMkpDeliveryModel(sellerId: String, checkoutData: CheckoutData): MkpDeliveryJson {
    return MkpDeliveryJson(
        catalog = CatalogType.MKP,
        packages = checkoutData.getPickedPackages(sellerId)?.flatMap {
            it.toMkpPackageJson()
        },
    )
}

private fun SynchronizedItems.Delivery.Package.toMkpPackageJson(): List<PackageJson> {
    return items.map { packageItem ->
        PackageJson(
            packageItem.id,
            CatalogType.MKP,
            leadTimeToShip,
            packageItem.quantity,
            pickedShippingType?.type,
        )
    }
}

private fun createItmDeliveryModel(checkoutData: CheckoutData): ItmDeliveryJson? {
    return ItmDeliveryJson(
        acceptSubstitution = true,
        catalog = CatalogType.PDV,
        commercialGameId = checkoutData.commercialGameIds,
        deliveryProviderId = checkoutData.chosenDeliveryProviderId,
        deliveryTimeSlotEndDateTime = checkoutData.getSlot()?.end,
        deliveryTimeSlotStartDateTime = checkoutData.getSlot()?.start,
        deliveryType = checkoutData.getMethod()?.deliveryType,
        depositDelivery = if (checkoutData.isDeliveryInstructionsOn) {
            checkoutData.deliveryInstructions
        } else {
            null
        },
        discountCode = checkoutData.usedDiscount?.code,
        loyaltyAmountToApply = checkoutData.usedLoyalty,
        needBag = checkoutData.needBag ?: true,
        paymentCardType = checkoutData.paymentCard,
        paymentType = checkoutData.paymentType?.toJson(),
        smsInfos = SmsInfosJson(
            checkoutData.isDeliveryConfirmationOn
                ?: false,
            checkoutData.phoneNumber,
        ),
        timeSlotId = checkoutData.getSlot()?.id,
        homeDeliveryDetails = HomeDeliveryDetails(
            checkoutData.chosenDeliveryProviderId,
            checkoutData.getChosenProvider()?.privateData,
        ),
        userCreditNote = checkoutData.useVouchers,
    )
}

@Keep
data class SmsInfosJson(
    @SerializedName("optinSMS") val optin: Boolean,
    @SerializedName(
        "numeroTelephoneSms",
        alternate = ["mobilePhoneNumber"],
    ) val phoneNumber: String?,
)

private fun CustomerInfo.toJson() = CustomerInfoJson(
    firstName = firstName,
    lastName = lastName,
    email = email,
    civility = civility,
    id = id,
    rcuId = rcuId,
)

internal fun DeliveryMethod.PaymentOption.Type.toJson(): String = when (this) {
    DeliveryMethod.PaymentOption.Type.TERMINAL -> "BORNE"
    DeliveryMethod.PaymentOption.Type.ONLINE -> "EN_LIGNE"
    DeliveryMethod.PaymentOption.Type.PICKUP -> "RECEPTION"
    DeliveryMethod.PaymentOption.Type.DELIVERY -> "LIVRAISON"
}
