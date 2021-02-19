package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.data.network.order.OrdersPlacedResponse.OrderPlacedJson
import com.intermarche.moninter.data.network.order.OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toType
import com.intermarche.moninter.data.network.store.firstWord
import com.intermarche.moninter.domain.cart.CatalogType.MKP
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.order.OrderPlacedItem
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedSlot
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.ShippingDetails
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.formatDeliveryDatePackages
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency


private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun OrdersPlacedResponse.toOrders(): List<OrderPlaced> = orders.map { it.toOrderPlaced() }

fun OrderPlacedJson.toOrderPlaced() = OrderPlaced(
        orderNumber = orderNumber,
        storeName = storeName,
        store = store?.toStoreInfo(),
        deliveryMethod = deliveryMethod.toAccessMode(),
        status = orderStatus.toStatus(),
        creationDateTime = creationDateTime,
        itemCount = itemCount,
        pickupTimeSlot = pickupTimeSlot.toTimeSlot(),
        deliveryDateTime = deliveryDateTime,
        paymentOption = PaymentOption(paymentMethod.toPaymentMethod(), paymentType.toPaymentType()),
        totalPayable = totalPayable - totalBri - totalBonsAchat - totalCodeReduction,
        isCancelable = isCancelable,
        items = items.map { it.toItem() },
        currency = Currency.getInstance(currency),
        invoiceUrl = invoiceUrl)

fun OrderPlacedJson.StoreInfoJson.toStoreInfo() = OrderPlaced.StoreInfo(
        storeId = storeId,
        address = address,
        zipCode = zipCode,
        city = city,
        region = region,
        tradeName = tradeName.firstWord().toLowerCase().capitalize(),
        model = model?.firstWord()?.toLowerCase()?.capitalize() ?: "")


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
            amountPaid = amountPaid
    )
}

internal fun TimeSlotJson.toTimeSlot(): TimeSlot {
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return TimeSlot(ZonedDateTime.of(date, LocalTime.parse(start, timeFormatter), ZONE_ID_PARIS).withFixedOffsetZone(),
                    ZonedDateTime.of(date, LocalTime.parse(end, timeFormatter), ZONE_ID_PARIS).withFixedOffsetZone())
}

internal fun String?.toAccessMode(): AccessMode = when (this) {
    "DRIVE" -> AccessMode.DRIVE
    "DRIVESOLO" -> AccessMode.DRIVE
    "DRIVELIGHT" -> AccessMode.DRIVE
    "DRIVE24" -> AccessMode.DRIVE24
    "DRIVEPIETON" -> AccessMode.PICKUP
    "DOMICILE" -> AccessMode.SHIPPING
    else -> throw IllegalArgumentException("Access mode not known $this")
}

internal fun String?.toPaymentMethod(): PaymentOption.Method = when (this) {
    "CB" -> PaymentOption.Method.CARD
    "CHEQUE" -> PaymentOption.Method.CHECK
    "AUCUN" -> PaymentOption.Method.NONE
    else -> throw IllegalArgumentException("payment method not known $this")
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

val orderPlacedSlotDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmZ")
fun ShippingDetailsJson.toDomain() =ShippingDetails(label = selectedShippingTypeName,price = selectedShippingTypePrice,shippingTypeEnum = selectedShippingTypeId,leadTimeToShipDate = formatDeliveryDatePackages(leadTimeToShip,true)!!)
fun OrderPlacedPageResponseJson.toDomain() =OrderPlacedPageResult(total=total,customerId = customerId,size = size,page = page,ordersPlaced = subOrders.map { it.toDomain() })
fun OrderPlacedV2Json.toDomain()=OrderPlacedV2(id=id,
                                               seller = CartSeller(id=seller.id,name = seller.name),
                                               items = items.map { it.toDomain() },
                                               amount = amount,
                                               shippingAddress = shippingAddress.toString(),
                                               billingAddress = billingAddress.toString(),
                                               slot = slot.toDomain(),
                                               catalog = catalog,
                                               createdDate = createdDate.toZonedDateTime(),
                                               statusDate = statusDate.toZonedDateTime(),
                                               storeId = storeId,
                                               status = try {
                                                   enumValueOf<ORDER_STATUS>(status)
                                               }catch (e:IllegalArgumentException){
                                                   ORDER_STATUS.UNKNOWN
                                               },
                                               shippingDetails = shippingDetailsJson?.toDomain())
fun OrderPlacedSlotJson.toDomain()=OrderPlacedSlot(beginDate = beginDate.toZonedDateTime(),endDate = endDate.toZonedDateTime())

fun OrderPlacedItemJson.toDomain()= OrderPlacedItem(id=id,itemParentId = itemParentId,label = label,price = price,picture = picture,quantity = quantity)