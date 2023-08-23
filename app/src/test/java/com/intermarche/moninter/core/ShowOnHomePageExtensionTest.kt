package com.intermarche.moninter.core

import com.google.common.truth.Truth
import com.intermarche.moninter.core.DataFixture.currentDate
import com.intermarche.moninter.core.DataFixture.currentDateTime
import com.intermarche.moninter.core.DataFixture.orderFixture
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Method.CARD
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Type.TERMINAL
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CANCELED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CONFIRMED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CONTACT_STORE
import com.intermarche.moninter.domain.order.OrderPlaced.Status.DELIVERED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.DENIED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.IN_DELIVERY
import com.intermarche.moninter.domain.order.OrderPlaced.Status.IN_PREPARATION
import com.intermarche.moninter.domain.order.OrderPlaced.Status.PENDING_VALIDATION
import com.intermarche.moninter.domain.order.OrderPlaced.Status.READY
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Currency

private object DataFixture {

    val currentDate: LocalDate = LocalDate.parse("2023-05-24")
    val currentDateTime: ZonedDateTime = currentDate.atStartOfDay(ZONE_ID_PARIS).plusHours(10)
    val storeFixture = OrderPlaced.StoreInfo(
        storeId = "storeId",
        address = "34 rue du chemin pourpre",
        zipCode = "75011",
        city = "Bastille",
        region = "region",
        tradeName = "Intermarché",
        model = "Express",
    )
    val orderFixture = OrderPlaced(
        orderNumber = "orderNumber",
        storeName = "storeName",
        store = storeFixture,
        deliveryMethod = Store.AccessMode.DRIVE,
        status = CONFIRMED,
        creationDateTime = ZonedDateTime.parse(
            "2023-05-24T10:30:00+01:00",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        ),
        itemCount = 10,
        pickupTimeSlot = TimeSlot(
            ZonedDateTime.parse(
                "2023-05-24T10:00:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
            ZonedDateTime.parse(
                "2023-05-24T12:00:00+01:00",
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
            ),
        ),
        deliveryDateTime = ZonedDateTime.parse(
            "2023-05-24T10:30:00+01:00",
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        ),
        paymentOption = PaymentOption(CARD, TERMINAL),
        totalPayable = 35.95,
        isCancelable = false,
        items = listOf(),
        currency = Currency.getInstance("EUR"),
        invoiceUrl = null,
        totalPaid = 35.95,
    )
}

@RunWith(Parameterized::class)
class ShowOnHomePageExtensionTestForStatusWithoutDelay(val status: Status) {

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{index}: for Status {0} ")
        fun data() = listOf(
            PENDING_VALIDATION,
            CONFIRMED,
            IN_PREPARATION,
            READY,
            IN_DELIVERY,
        )
    }

    @Test
    fun shouldShowOnHomePageWhenOrderInStatus() {
        // GIVEN
        val order = orderFixture.copy(status = status)
        // WHEN
        val willShowOnHomeToday = order.showOnHomePage(
            showDelayOnDays = 1,
            currentDate = currentDate,
        )
        val willBeShowingRegardlessCurrentDate = order.showOnHomePage(
            showDelayOnDays = 1,
            currentDate = currentDate.plusMonths(1),
        )
        // THEN
        Truth.assertThat(willShowOnHomeToday).isTrue()
        Truth.assertThat(willBeShowingRegardlessCurrentDate).isTrue()
    }
}

@RunWith(Parameterized::class)
class ShowOnHomePageExtensionTestForStatusWithDelay(val status: Status, val order: OrderPlaced) {

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{index}: for Status {0} ")
        fun data() = listOf(
            listOf(
                DELIVERED,
                orderFixture.copy(
                    status = DELIVERED,
                    deliveryDateTime = currentDateTime,
                ),
            ).toTypedArray(),
            listOf(
                CANCELED,
                orderFixture.copy(
                    status = CANCELED,
                    isCancelable = true,
                    cancellationDateTime = currentDateTime,
                ),
            ).toTypedArray(),
            listOf(
                DENIED,
                orderFixture.copy(
                    status = DENIED,
                    isCancelable = true,
                    cancellationDateTime = currentDateTime,
                ),
            ).toTypedArray(),
            listOf(
                CONTACT_STORE,
                orderFixture.copy(
                    status = CANCELED,
                    isCancelable = true,
                    cancellationDateTime = currentDateTime,
                ),
            ).toTypedArray(),
        )
    }

    @Test
    fun shouldShowOnHomePageWhenOrderIsDeliveredOnTheTimeRange() {
        // WHEN
        val willShowOnHome = order.showOnHomePage(showDelayOnDays = 1, currentDate = currentDate)
        val willShowOnHomeAfterDelay = order.showOnHomePage(
            showDelayOnDays = 1,
            currentDate = currentDate.plusDays(1),
        )
        val willHideOnHomeAfterDelay = order.showOnHomePage(
            showDelayOnDays = 1,
            currentDate = currentDate.plusDays(2),
        )
        // THEN
        Truth.assertThat(willShowOnHome).isTrue()
        Truth.assertThat(willShowOnHomeAfterDelay).isTrue()
        Truth.assertThat(willHideOnHomeAfterDelay).isFalse()
    }
}
