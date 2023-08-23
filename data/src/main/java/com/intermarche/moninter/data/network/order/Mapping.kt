package com.intermarche.moninter.data.network.order

import androidx.annotation.Keep
import com.intermarche.moninter.data.network.order.OrdersPlacedResponse.OrderPlacedJson
import com.intermarche.moninter.data.network.order.OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toType
import com.intermarche.moninter.data.network.store.firstWord
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressInfo
import com.intermarche.moninter.domain.account.address.UserInfo
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedSlot
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2MinimInfo
import com.intermarche.moninter.domain.order.OrderStatus
import com.intermarche.moninter.domain.order.OrderStatus.UNKNOWN
import com.intermarche.moninter.domain.order.ShippingDetails
import com.intermarche.moninter.domain.store.delivery.formatDeliveryDatePackages
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.parseInstantDate
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

@Keep
private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun OrdersPlacedResponse.toOrders(): List<OrderPlaced> = orders.map { it.toOrderPlaced() }

@SuppressWarnings("TooManyFunctions")
fun OrderPlacedJson.toOrderPlaced() = OrderPlaced(
    orderNumber = orderNumber,
    storeName = storeName,
    store = store?.toStoreInfo(),
    deliveryMethod = deliveryType.toAccessMode(),
    status = orderStatus.toStatus(),
    creationDateTime = creationDateTime,
    itemCount = itemCount,
    pickupTimeSlot = pickupTimeSlot?.toTimeSlot(),
    deliveryDateTime = deliveryDateTime,
    paymentOption = PaymentOption(
        paymentMethod?.toPaymentMethodOrNull(),
        paymentType.toPaymentType(),
    ),
    totalPayable = totalPayable - totalBri - totalBonsAchat - totalCodeReduction,
    totalPaid = totalPaid,
    isCancelable = isCancelable,
    items = items?.map { it.toItem() } ?: emptyList(),
    currency = Currency.getInstance(currency),
    invoiceUrl = invoiceUrl,
    cancellationDateTime = cancellationDateTime,
)

fun OrderPlacedJson.StoreInfoJson.toStoreInfo() = OrderPlaced.StoreInfo(
    storeId = storeId,
    address = address,
    zipCode = zipCode,
    city = city,
    region = region,
    tradeName = tradeName.firstWord().lowercase().capitalize(),
    model = model?.firstWord()?.lowercase()?.capitalize() ?: "",
)

internal fun OrderPlacedJson.ItemJson.toItem(): OrderPlaced.Item {
    return OrderPlaced.Item(
        isProductReplacementOn = isProductReplacementOn,
        clientInstructions = clientInstructions,
        productId = productId,
        imageUrl = image,
        product = product?.toProduct(),
        label = label,
        brand = brand,
        type = productType.toType(),
        price = price,
        firstQuantityIncrement = firstQuantityIncrement,
        quantityIncrement = quantityIncrement,
        quantityIncrementCount = quantityIncrementCount,
        amountPaid = amountPaid,
    )
}

internal fun TimeSlotJson.toTimeSlot(): TimeSlot? {
    if (this.date == null || this.end == null || this.start == null) return null
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return TimeSlot(
        ZonedDateTime.of(date, LocalTime.parse(start, timeFormatter), ZONE_ID_PARIS)
            .withFixedOffsetZone(),
        ZonedDateTime.of(date, LocalTime.parse(end, timeFormatter), ZONE_ID_PARIS)
            .withFixedOffsetZone(),
    )
}

internal fun String.toPaymentMethodOrNull(): PaymentOption.Method? = when (this) {
    "CB" -> PaymentOption.Method.CARD
    "CHEQUE" -> PaymentOption.Method.CHECK
    "AUCUN" -> PaymentOption.Method.NONE
    "BON_SOGEC" -> PaymentOption.Method.BON_SOGEC
    "BON_ACHAT" -> PaymentOption.Method.BON_ACHAT
    "FID" -> PaymentOption.Method.FID
    "BRI" -> PaymentOption.Method.BRI
    "CD_REDUCTION" -> PaymentOption.Method.CD_REDUCTION
    "E_VIREMENT" -> PaymentOption.Method.E_VIREMENT
    else -> null
}

internal fun String?.toPaymentType(): PaymentOption.Type = when (this) {
    "BORNE" -> PaymentOption.Type.TERMINAL
    "EN_LIGNE" -> PaymentOption.Type.ONLINE
    "RECEPTION" -> PaymentOption.Type.PICKUP
    "LIVRAISON" -> PaymentOption.Type.DELIVERY
    else -> throw IllegalArgumentException("payment type not known $this")
}

internal fun String?.toStatus(): Status = when (this) {
    "ATTENTE_VALIDATION" -> Status.PENDING_VALIDATION
    "VALIDEE" -> Status.CONFIRMED
    "EN_PREPARATION" -> Status.IN_PREPARATION
    "PREPAREE" -> Status.READY
    "EN_LIVRAISON" -> Status.IN_DELIVERY
    "LIVREE" -> Status.DELIVERED
    "REFUSEE" -> Status.DENIED
    "ANNULEE" -> Status.CANCELED
    "CONTACT_MAGASIN" -> Status.CONTACT_STORE
    else -> throw IllegalArgumentException("status not known $this")
}

@Suppress("ComplexCondition")
fun ShippingDetailsJson.toDomain(createdDate: ZonedDateTime, days: String): ShippingDetails? {
    return if (selectedShippingTypeId != null && selectedShippingTypePrice != null &&
        leadTimeToShip != null && selectedShippingTypeName != null
    ) {
        formatDeliveryDatePackages(
            leadTimeToShip,
            true,
            createdDate.toCalendar(),
            days,
        )?.let {
            ShippingDetails(
                label = selectedShippingTypeName,
                price = selectedShippingTypePrice,
                shippingTypeEnum = selectedShippingTypeId,
                leadTimeToShipDate = it,
                packageTrackingNumber = packageTrackingNumber,
                urlTracking = urlTracking,
                carrier = carrier,
                selectedShippingTypeName = selectedShippingTypeName,
                totalDeliveryTime = totalDeliveryTime,
                leadTimeToShip = leadTimeToShip,
            )
        }
    } else {
        null
    }
}

fun OrderPlacedPageResponseJson.toDomain(days: String) = OrderPlacedPageResult(
    total = total,
    customerId = customerId,
    size = size,
    page = page,
    ordersPlaced = subOrders.mapNotNull { it.toDomain(days) },
)

fun OrderPlacedV2Json.toDomain(days: String): OrderPlacedV2? {
    val statusParsed = try {
        enumValueOf<OrderStatus>(status ?: "")
    } catch (e: IllegalArgumentException) {
        UNKNOWN
    }
    return if (statusParsed.minimumInfos) {
        OrderPlacedV2MinimInfo(id = id, status = statusParsed)
    } else {
        if (createdDate != null && seller != null && items != null && status != null && amount != null) {
            val createdDateFormatted = createdDate.toZonedDateTime()
            val shippingDetails = this.shippingDetailsJson?.toDomain(createdDateFormatted, days)
            val billingAddress = this.billingAddressJson?.toDomain("billing")
            val shippingAddress = this.shippingAddressJson?.toDomain("shipping")

            if (shippingDetails != null) {
                OrderPlacedV2Created(
                    id = id,
                    seller = CartSeller(id = seller.id, name = seller.name),
                    itemCount = items.size,
                    amount = amount,
                    createdDate = createdDateFormatted,
                    status = statusParsed,
                    shippingDetails = shippingDetails,
                    items = items.map { it.toItemMKP() },
                    billingAddress = billingAddress,
                    shippingAddress = shippingAddress,
                    invoices = invoiceList?.map { it.toDomain() } ?: emptyList(),
                    sellerRating = sellerRating?.grade,
                )
            } else {
                null
            }
        } else {
            null
        }
    }
}

internal fun OrderPlacedV2Json.ItemJson.toItemMKP(): OrderPlacedV2Created.Item {
    return OrderPlacedV2Created.Item(
        id = id,
        itemParentId = itemParentId,
        quantity = quantity,
        initialPrice = initialPrice,
        price = price,
        label = label,
        picture = picture,
        brandName = brandName,
        amount = amount,
        status = status,
    )
}

fun OrderPlacedSlotJson.toDomain() =
    OrderPlacedSlot(beginDate = beginDate.toZonedDateTime(), endDate = endDate.toZonedDateTime())

fun Neo9OrderAddressJson.toDomain(label: String): UserAddress? {
    return UserAddress(
        id = 1,
        label = label,
        isMainAddress = false,
        addressInfo = UserAddressInfo(
            mainAddress = street1,
            zipCode = zipCode ?: "",
            digiCode = digicode,
            country = Account.Country(countryIsoCode ?: "", label),
            cityName = city ?: "",
        ),
        userInfo = UserInfo(
            firstName = firstname ?: "",
            lastName = lastname ?: "",
            mobilePhoneNumber = mobile,
            homePhoneNumber = phone,
        ),
    )
}

fun InvoiceJson.toDomain(): OrderPlacedV2Created.Invoice =
    OrderPlacedV2Created.Invoice(id, filename, uploadDate.parseInstantDate())
