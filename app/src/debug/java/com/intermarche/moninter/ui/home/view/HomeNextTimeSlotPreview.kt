package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.core.StoreState
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.jakewharton.threetenabp.AndroidThreeTen
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime

val storeFixtureMin by lazy {
    Store(
        id = "09562",
        storeCode = "07655",
        tradeNameLabel = "INTERMARCHE",
        modelLabel = "EXPRESS",
        contact = null,
        address = Store.Address(
            additionalAddress = null,
            address = "44 Rue Lepic",
            latLon = LatLon(48.886161, 2.334435),
            postCode = "75018",
            townLabel = "Paris",
            region = null
        ),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        exceptionalDates = null,
        distance = null,
    )
}

fun Store.fixtureLabel(modelLabel: String, townLabel: String) = copy(
    modelLabel = modelLabel,
    address = address.copy(townLabel = townLabel)
)

fun Store.fixtureNotECommerce() = copy(
    eCommerceServices = emptyList()
)

fun Store.fixtureECommerce() = copy(
    eCommerceServices = eCommerceServices.toMutableList().apply {
        add(Store.ECommerceService(accessMode = Store.AccessMode.DRIVE))
    }
)

fun Store.fixtureStoreState(storeState: StoreState = StoreState.OPEN): Store {
    val now = LocalDateTime.now()
    val open = when (storeState) {
        StoreState.OPEN -> now
        StoreState.CLOSED_WILL_OPEN_SAME_DAY -> now.plusHours(2)
        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS -> now.plusDays(1)
        StoreState.UNDEFINED -> now.minusDays(2)
    }

    return copy(
        openingDays = listOf(
            Store.OpeningDay(
                dayOfWeek = open.dayOfWeek,
                slots = listOf(
                    Store.TimeSlot(
                        from = open.minusHours(1).toLocalTime(),
                        to = open.plusHours(1).toLocalTime()
                    )
                )
            )
        )
    )
}

fun Store.fixtureExceptionalDate(open: Boolean = true): Store {
    val exceptionnal = LocalDateTime.now().plusDays(10)
    return copy(
        exceptionalDates = listOf(
            Store.ExceptionalDate(
                type = if (open) Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING
                else Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING,
                date = Store.DateSlot(from = exceptionnal.toLocalDate(), to = exceptionnal.toLocalDate()),
                slots = listOf(),
                isRecurring = false
            )
        )
    )
}

val timeSlotFixture by lazy {
    DeliveryMethod.TimeSlot(
        start = ZonedDateTime.now().plusDays(1),
        end = ZonedDateTime.now().plusDays(1).plusHours(1),
        id = 1,
        fees = 0.0,
        minFees = null,
        serviceProviders = emptyList(),
        type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
        status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
        rayonTimeSlots = emptyList(),
        freeShipping = false
    )
}

val nextTimeSlotFixtureMin by lazy {
    NextTimeSlot(
        timeSlot = timeSlotFixture,
        accessMode = Store.AccessMode.DRIVE
    )
}

fun NextTimeSlot.fixtureLAD() = copy(
    accessMode = Store.AccessMode.SHIPPING
)

fun NextTimeSlot.fixture1stFreeShipping() = copy(
    freeDeliveryThresholdAmount = 150.0,
    firstOrderFreeDelivery = true
)

fun NextTimeSlot.fixtureFreeShipping(
    existExtraCost: Boolean = true,
    existIncreasedPricing: Boolean = true,
) = copy(
    freeDeliveryThresholdAmount = 150.0,
    firstOrderFreeDelivery = false,
    existExtraCost = existExtraCost,
    existIncreasedPricing = existIncreasedPricing
)

// NextTimeSlot fixture.
// storeFixture.
@Composable
@Preview
private fun PreviewNextTimeSlot() {
    AndroidThreeTen.init(LocalContext.current)
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Not ecommerce
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureNotECommerce(),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // ecomm + Err
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("ECommerce", "Erreur livraison"),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
            // ecom drive
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("ECommerce", "Drive"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
            // ecom drive + lad
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("ECommerce", "Drive et LAD"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD(),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // ecom lad
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("ECommerce", "LAD"),
                driveTimeSlot = null,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD(),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
        }
    }
}

@Composable
@Preview
private fun PreviewNextTimeSlotFreeShip() {
    AndroidThreeTen.init(LocalContext.current)
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            // Free Shipping (drive + lad)
            // No
            // 1st command

            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("Free shipping", "1e commande"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD().fixture1stFreeShipping(),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // other
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("Free shipping", "si commande > 150e"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD().fixtureFreeShipping(
                    existExtraCost = false,
                    existIncreasedPricing = false
                ),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
            // other extra
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("Free shipping", "+ extra cost"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD().fixtureFreeShipping(
                    existExtraCost = true,
                    existIncreasedPricing = false
                ),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // other check timelsout
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("Free shipping", "+ condition selon TS"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD().fixtureFreeShipping(
                    existExtraCost = false,
                    existIncreasedPricing = true
                ),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
            // other extra, timeslot
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState().fixtureECommerce()
                    .fixtureLabel("Free shipping", "+ extra cost et selon TS"),
                driveTimeSlot = nextTimeSlotFixtureMin,
                ladTimeSlot = nextTimeSlotFixtureMin.fixtureLAD().fixtureFreeShipping(
                    existExtraCost = true,
                    existIncreasedPricing = true
                ),
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
        }
    }
}

@Composable
@Preview
private fun PreviewNextTimeSlotStoreState() {
    AndroidThreeTen.init(LocalContext.current)
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Cas

            // Store state OPEN
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState(StoreState.OPEN)
                    .fixtureLabel("Le magasin est :", "ouvert"),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // Store state
            NextTimeSlotView(
                store = storeFixtureMin
                    .fixtureStoreState(StoreState.CLOSED_WILL_OPEN_SAME_DAY)
                    .fixtureLabel("Le magasin est :", "bientot ouvert"),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // Store state
            NextTimeSlotView(
                store = storeFixtureMin
                    .fixtureStoreState(StoreState.CLOSED_WILL_OPEN_NEXT_DAYS)
                    .fixtureLabel("Le magasin est :", "ouvert demain"),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // Store state
            NextTimeSlotView(
                store = storeFixtureMin.fixtureStoreState(StoreState.UNDEFINED)
                    .fixtureLabel("Le magasin est :", "---"),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )
        }
    }
}

@Composable
@Preview
private fun PreviewNextTimeSlotExceptionalDate() {
    AndroidThreeTen.init(LocalContext.current)
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Store exceptional open date
            NextTimeSlotView(
                store = storeFixtureMin
                    .fixtureStoreState(StoreState.OPEN)
                    .fixtureExceptionalDate(open = true)
                    .fixtureLabel("Ouverture exceptionelle", ""),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

            // Store exceptional close date
            NextTimeSlotView(
                store = storeFixtureMin
                    .fixtureStoreState(StoreState.OPEN)
                    .fixtureExceptionalDate(open = false)
                    .fixtureLabel("Fermeture exceptionelle", ""),
                driveTimeSlot = null,
                ladTimeSlot = null,
                onClick = { },
                onClickChangeStore = { },
                onClickTimeSlots = {}
            )

// exceptionnal openning, closing
        }
    }
}
