package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Method
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Type
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Domain {

        val store = OrderPlaced.StoreInfo(
            storeId = "storeId",
            address = "34 rue du chemin pourpre",
            zipCode = "75011",
            city = "Bastille",
            region = "region",
            tradeName = "Intermarché",
            model = "Express",
        )

        private val order1 = OrderPlaced(
            orderNumber = "orderNumber",
            storeName = "storeName",
            store = store,
            deliveryMethod = Store.AccessMode.DRIVE,
            status = Status.CONFIRMED,
            creationDateTime = ZonedDateTime.parse(
                "2017-03-04T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            itemCount = 10,
            pickupTimeSlot = TimeSlot(
                ZonedDateTime.parse(
                    "2017-03-06T10:00:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
                ZonedDateTime.parse(
                    "2017-03-06T12:00:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
            ),
            deliveryDateTime = ZonedDateTime.parse(
                "2017-03-06T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            paymentOption = PaymentOption(Method.CARD, Type.TERMINAL),
            totalPayable = 35.95,
            isCancelable = false,
            items = listOf(),
            currency = Currency.getInstance("EUR"),
            invoiceUrl = null,
            totalPaid = 35.95,
        )

        private val order2 = OrderPlaced(
            orderNumber = "orderNumber",
            storeName = "storeName",
            store = store,
            deliveryMethod = Store.AccessMode.DRIVE,
            status = Status.CONFIRMED,
            creationDateTime = ZonedDateTime.parse(
                "2017-03-05T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            itemCount = 15,
            pickupTimeSlot = TimeSlot(
                ZonedDateTime.parse(
                    "2017-03-09T10:00:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
                ZonedDateTime.parse(
                    "2017-03-09T12:00:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
            ),
            deliveryDateTime = ZonedDateTime.parse(
                "2017-03-09T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            paymentOption = PaymentOption(Method.CARD, Type.TERMINAL),
            totalPayable = 86.24,
            isCancelable = false,
            items = listOf(),
            currency = Currency.getInstance("EUR"),
            invoiceUrl = null,
            totalPaid = 86.24,
        )

        private val order3 = OrderPlaced(
            orderNumber = "orderNumber",
            storeName = "storeName",
            store = store,
            deliveryMethod = Store.AccessMode.DRIVE,
            status = Status.CONFIRMED,
            creationDateTime = ZonedDateTime.parse(
                "2017-03-06T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            itemCount = 12,
            pickupTimeSlot = TimeSlot(
                ZonedDateTime.parse(
                    "2017-03-11T10:00:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
                ZonedDateTime.parse(
                    "2017-03-11T12:00:00+01:00",
                    DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                ),
            ),
            deliveryDateTime = ZonedDateTime.parse(
                "2017-03-11T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            paymentOption = PaymentOption(Method.CARD, Type.TERMINAL),
            totalPayable = 65.67,
            isCancelable = false,
            items = listOf(),
            currency = Currency.getInstance("EUR"),
            invoiceUrl = null,
            totalPaid = 65.67,
        )

        val orders = listOf(order1, order2, order3)
    }

    class Json {

        val store = OrdersPlacedResponse.OrderPlacedJson.StoreInfoJson(
            storeId = "storeId",
            address = "34 rue du chemin pourpre",
            zipCode = "75011",
            city = "Bastille",
            region = "region",
            tradeName = "Intermarché",
            model = "Express",
        )

        private val orderJson1 = OrdersPlacedResponse.OrderPlacedJson(
            orderNumber = "orderNumber",
            storeName = "storeName",
            store = store,
            deliveryType = DeliveryType.DRIVE,
            orderStatus = "VALIDEE",
            creationDateTime = ZonedDateTime.parse(
                "2017-03-04T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            itemCount = 10,
            pickupTimeSlot = OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson(
                "2017-03-06",
                "10:00",
                "12:00",
            ),
            deliveryDateTime = ZonedDateTime.parse(
                "2017-03-06T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            paymentMethod = "CB",
            paymentType = "BORNE",
            totalPayable = 35.95,
            isCancelable = false,
            items = listOf(),
            currency = "EUR",
            invoiceUrl = null,
            totalBonsAchat = 0.0,
            totalBri = 0.0,
            totalCodeReduction = 0.0,
            totalPaid = 35.95,
        )

        private val orderJson2 = OrdersPlacedResponse.OrderPlacedJson(
            orderNumber = "orderNumber",
            storeName = "storeName",
            store = store,
            deliveryType = DeliveryType.DRIVE,
            orderStatus = "VALIDEE",
            creationDateTime = ZonedDateTime.parse(
                "2017-03-05T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            itemCount = 15,
            pickupTimeSlot = OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson(
                "2017-03-09",
                "10:00",
                "12:00",
            ),
            deliveryDateTime = ZonedDateTime.parse(
                "2017-03-09T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            paymentMethod = "CB",
            paymentType = "BORNE",
            totalPayable = 86.24,
            isCancelable = false,
            items = listOf(),
            currency = "EUR",
            invoiceUrl = null,
            totalBri = 0.0,
            totalCodeReduction = 0.0,
            totalBonsAchat = 0.0,
            totalPaid = 86.24,
        )

        private val orderJson3 = OrdersPlacedResponse.OrderPlacedJson(
            orderNumber = "orderNumber",
            storeName = "storeName",
            store = store,
            deliveryType = DeliveryType.DRIVE,
            orderStatus = "VALIDEE",
            creationDateTime = ZonedDateTime.parse(
                "2017-03-06T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            itemCount = 12,
            pickupTimeSlot = OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson(
                "2017-03-11",
                "10:00",
                "12:00",
            ),
            deliveryDateTime = ZonedDateTime.parse(
                "2017-03-11T10:30:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            paymentMethod = "CB",
            paymentType = "BORNE",
            totalPayable = 65.67,
            isCancelable = false,
            items = listOf(),
            currency = "EUR",
            invoiceUrl = null,
            totalCodeReduction = 0.0,
            totalBonsAchat = 0.0,
            totalBri = 0.0,
            totalPaid = 65.67,
        )

        val response = OrdersPlacedResponse(orders = listOf(orderJson1, orderJson2, orderJson3))
    }
}
