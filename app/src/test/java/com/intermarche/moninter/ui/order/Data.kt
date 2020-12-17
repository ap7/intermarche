package com.intermarche.moninter.ui.order

import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

class Data {

    val domain by lazy { Domain() }

    class Domain {

        val orderProductItem = OrderPlaced.Item(
                isProductReplacementOn = true,
                clientInstructions = "inst",
                productId = "id",
                imageUrl = "http://www.imageHere.com/",
                product = null,
                label = "A long long label",
                brand = "ABrand",
                type = Product.ProductType.PU,
                price = 43.23,
                firstQuantityIncrement = 1,
                quantityIncrement = 1,
                quantityIncrementCount = 5,
                amountPaid = 216.15)

        val orderProductItemWithAvailableProduct = OrderPlaced.Item(
                isProductReplacementOn = true,
                clientInstructions = "inst",
                productId = "id",
                imageUrl = "http://www.imageHere.com/",
                product = Product(idProduit = "3571492480009",
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  conditioning = "La barquette de 4 tranches ",
                                  volume = 130,
                                  initialPrice = 7.43,
                                  pricePerUnit = 7.43,
                                  firstQuantityIncrement = 1,
                                  quantityIncrement = 1,
                                  maxQuantityIncrementCount = 99,
                                  stock = 500,
                                  isSubstitutable = true,
                                  type = Product.ProductType.PU,
                                  priceUnitLabel = "€/Kilo",
                                  isCumbersome = false,
                                  imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                  privateData = "private data",
                                  benefits = emptyList(),
                                  universeId = 12,
                                  pictograms = emptyList(),
                                  familyId = 1,
                                  shelveId = 35,
                                  isAvailableInStore = true,
                                  collector = null,
                                  imageUrls = emptyList(),
                                  idProduitNtf = "",
                                  isPresentAlcoholProduct = false),
                label = "A long long label",
                brand = "ABrand",
                type = Product.ProductType.PU,
                price = 43.23,
                firstQuantityIncrement = 1,
                quantityIncrement = 1,
                quantityIncrementCount = 5,
                amountPaid = 216.15)

        val store = OrderPlaced.StoreInfo(storeId = "storeId",
                                          address = "34 rue du chemin pourpre",
                                          zipCode = "75011",
                                          city = "Bastille",
                                          region = "region",
                                          tradeName = "Intermarché",
                                          model = "Express")

        private val order1 = OrderPlaced(orderNumber = "orderNumber",
                                         storeName = "storeName",
                                         store = store,
                                         deliveryMethod = Store.AccessMode.DRIVE,
                                         status = Status.CONFIRMED,
                                         creationDateTime = ZonedDateTime.parse("2017-03-04T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         itemCount = 10,
                                         pickupTimeSlot = OrderPlaced.TimeSlot(ZonedDateTime.parse("2017-03-06T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                               ZonedDateTime.parse("2017-03-06T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         deliveryDateTime = ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         paymentOption = OrderPlaced.PaymentOption(OrderPlaced.PaymentOption.Method.CARD, OrderPlaced.PaymentOption.Type.TERMINAL),
                                         totalPayable = 35.95,
                                         isCancelable = false,
                                         items = listOf(orderProductItem),
                                         currency = Currency.getInstance("EUR"),
                                         invoiceUrl = null)

        private val order2 = OrderPlaced(orderNumber = "orderNumber",
                                         storeName = "storeName",
                                         store = store,
                                         deliveryMethod = Store.AccessMode.DRIVE,
                                         status = Status.CONFIRMED,
                                         creationDateTime = ZonedDateTime.parse("2017-03-05T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         itemCount = 15,
                                         pickupTimeSlot = OrderPlaced.TimeSlot(ZonedDateTime.parse("2017-03-09T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                               ZonedDateTime.parse("2017-03-09T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         deliveryDateTime = ZonedDateTime.parse("2017-03-09T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         paymentOption = OrderPlaced.PaymentOption(OrderPlaced.PaymentOption.Method.CARD, OrderPlaced.PaymentOption.Type.TERMINAL),
                                         totalPayable = 86.24,
                                         isCancelable = false,
                                         items = listOf(orderProductItemWithAvailableProduct),
                                         currency = Currency.getInstance("EUR"),
                                         invoiceUrl = null)

        private val order3 = OrderPlaced(orderNumber = "orderNumber",
                                         storeName = "storeName",
                                         store = store,
                                         deliveryMethod = Store.AccessMode.DRIVE,
                                         status = Status.CONFIRMED,
                                         creationDateTime = ZonedDateTime.parse("2017-03-06T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         itemCount = 12,
                                         pickupTimeSlot = OrderPlaced.TimeSlot(ZonedDateTime.parse("2017-03-11T10:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                                                               ZonedDateTime.parse("2017-03-11T12:00:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                                         deliveryDateTime = ZonedDateTime.parse("2017-03-11T10:30:00+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                         paymentOption = OrderPlaced.PaymentOption(OrderPlaced.PaymentOption.Method.CARD, OrderPlaced.PaymentOption.Type.TERMINAL),
                                         totalPayable = 65.67,
                                         isCancelable = false,
                                         items = listOf(),
                                         currency = Currency.getInstance("EUR"),
                                         invoiceUrl = null)

        val orders = listOf(order1, order2, order3)
    }

}

