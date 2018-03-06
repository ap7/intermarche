package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Method
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Type
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Domain {

        private val order1 = OrderPlaced("storeName",
                                         Store.AccessMode.DRIVE,
                                         Status.CONFIRMED,
                                         ZonedDateTime.parse("2017-03-04T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         10,
                                         TimeSlot(ZonedDateTime.parse("2017-03-06T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                  ZonedDateTime.parse("2017-03-06T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         PaymentOption(Method.CARD, Type.TERMINAL),
                                         35.95,
                                         false,
                                         listOf(),
                                         Currency.getInstance("EUR"))

        private val order2 = OrderPlaced("storeName",
                                         Store.AccessMode.DRIVE,
                                         Status.CONFIRMED,
                                         ZonedDateTime.parse("2017-03-05T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         15,
                                         TimeSlot(ZonedDateTime.parse("2017-03-09T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                  ZonedDateTime.parse("2017-03-09T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         ZonedDateTime.parse("2017-03-09T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         PaymentOption(Method.CARD, Type.TERMINAL),
                                         86.24,
                                         false,
                                         listOf(),
                                         Currency.getInstance("EUR"))

        private val order3 = OrderPlaced("storeName",
                                         Store.AccessMode.DRIVE,
                                         Status.CONFIRMED,
                                         ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         12,
                                         TimeSlot(ZonedDateTime.parse("2017-03-11T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                  ZonedDateTime.parse("2017-03-11T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         ZonedDateTime.parse("2017-03-11T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         PaymentOption(Method.CARD, Type.TERMINAL),
                                         65.67,
                                         false,
                                         listOf(),
                                         Currency.getInstance("EUR"))

        val orders = listOf<OrderPlaced>(order1, order2, order3)
    }

    class Json {

        private val orderJson1 = OrdersPlacedResponse.OrderPlacedJson("storeName",
                                                                      "DRIVE",
                                                                      "Validée",
                                                                      ZonedDateTime.parse("2017-03-04T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                      10,
                                                                      OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson("2017-03-06", "10:00", "12:00"),
                                                                      ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                      "CB",
                                                                      "BORNE",
                                                                      35.95,
                                                                      false,
                                                                      listOf(),
                                                                      "EUR")

        private val orderJson2 = OrdersPlacedResponse.OrderPlacedJson("storeName",
                                                                      "DRIVE",
                                                                      "Validée",
                                                                      ZonedDateTime.parse("2017-03-05T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                      15,
                                                                      OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson("2017-03-09", "10:00", "12:00"),
                                                                      ZonedDateTime.parse("2017-03-09T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                      "CB",
                                                                      "BORNE",
                                                                      86.24,
                                                                      false,
                                                                      listOf(),
                                                                      "EUR")

        private val orderJson3 = OrdersPlacedResponse.OrderPlacedJson("storeName",
                                                                      "DRIVE",
                                                                      "Validée",
                                                                      ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                      12,
                                                                      OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson("2017-03-11", "10:00", "12:00"),
                                                                      ZonedDateTime.parse("2017-03-11T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                      "CB",
                                                                      "BORNE",
                                                                      65.67,
                                                                      false,
                                                                      listOf(),
                                                                      "EUR")


        val response = OrdersPlacedResponse(orders = listOf(orderJson1, orderJson2, orderJson3))
    }
}