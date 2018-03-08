package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

class Data {

    val domain by lazy { Domain() }

    class Domain {

        private val orderProductItem = OrderPlaced.Item(
                isProductReplacementOn = true,
                clientInstructions = "inst",
                productId = "id",
                imageUrl = "http://www.imageHere.com/",
                product = null,
                label = "A long long label",
                brand = "ABrand",
                price = 43.23,
                quantityIncrementCount = 5)

        private val order1 = OrderPlaced("storeName",
                                         Store.AccessMode.DRIVE,
                                         Status.CONFIRMED,
                                         ZonedDateTime.parse("2017-03-04T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         10,
                                         OrderPlaced.TimeSlot(ZonedDateTime.parse("2017-03-06T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                              ZonedDateTime.parse("2017-03-06T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         OrderPlaced.PaymentOption(OrderPlaced.PaymentOption.Method.CARD, OrderPlaced.PaymentOption.Type.TERMINAL),
                                         35.95,
                                         false,
                                         listOf(orderProductItem),
                                         Currency.getInstance("EUR"))

        private val order2 = OrderPlaced("storeName",
                                         Store.AccessMode.DRIVE,
                                         Status.CONFIRMED,
                                         ZonedDateTime.parse("2017-03-05T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         15,
                                         OrderPlaced.TimeSlot(ZonedDateTime.parse("2017-03-09T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                              ZonedDateTime.parse("2017-03-09T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         ZonedDateTime.parse("2017-03-09T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         OrderPlaced.PaymentOption(OrderPlaced.PaymentOption.Method.CARD, OrderPlaced.PaymentOption.Type.TERMINAL),
                                         86.24,
                                         false,
                                         listOf(),
                                         Currency.getInstance("EUR"))

        private val order3 = OrderPlaced("storeName",
                                         Store.AccessMode.DRIVE,
                                         Status.CONFIRMED,
                                         ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         12,
                                         OrderPlaced.TimeSlot(ZonedDateTime.parse("2017-03-11T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                              ZonedDateTime.parse("2017-03-11T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         ZonedDateTime.parse("2017-03-11T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         OrderPlaced.PaymentOption(OrderPlaced.PaymentOption.Method.CARD, OrderPlaced.PaymentOption.Type.TERMINAL),
                                         65.67,
                                         false,
                                         listOf(),
                                         Currency.getInstance("EUR"))

        val orders = listOf(order1, order2, order3)
    }

}

