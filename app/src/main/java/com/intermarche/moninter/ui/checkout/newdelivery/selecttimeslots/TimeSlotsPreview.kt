package com.intermarche.moninter.ui.checkout.newdelivery.selecttimeslots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.checkout.newdelivery.Day
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Preview
@Composable
private fun DriveTimeSlotsPreview() {
    MonInterTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Day(
                modifier = Modifier.width(320.dp),
                state = DayUiState(
                    label = "Aujourd'hui",
                    timeSlots = listOf(
                        timeSlotFixture, timeSlotFixture.unavailableFixture(), timeSlotFixture,
                        timeSlotFixture, timeSlotFixture, timeSlotFixture.unavailableFixture(),
                        timeSlotFixture, timeSlotFixture, timeSlotFixture,
                        timeSlotFixture, timeSlotFixture, timeSlotFixture,
                    )
                ),
                accessMode = Store.AccessMode.DRIVE,
                onClickTimeSlot = {},
                initialExpandedState = true
            )

            Day(
                modifier = Modifier.width(380.dp),
                state = DayUiState(
                    label = "Aujourd'hui",
                    timeSlots = listOf(
                        timeSlotFixture, timeSlotFixture.unavailableFixture(), timeSlotFixture,
                        timeSlotFixture, timeSlotFixture, timeSlotFixture.unavailableFixture(),
                        timeSlotFixture, timeSlotFixture, timeSlotFixture,
                        timeSlotFixture, timeSlotFixture, timeSlotFixture,
                    )
                ),
                accessMode = Store.AccessMode.DRIVE,
                onClickTimeSlot = {},
                initialExpandedState = true
            )
        }
    }
}

@Preview
@Composable
private fun ShippingTimeSlotsPreview() {
    MonInterTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Day(
                modifier = Modifier.width(312.dp), // 360dp - 2 * 24dp padding
                state = DayUiState(
                    label = "Aujourd'hui",
                    timeSlots = listOf(
                        timeSlotFixture.priceFixture(), timeSlotFixture.unavailableFixture(),
                        timeSlotFixture.priceFixture(), timeSlotFixture.offeredFixture(),
                        timeSlotFixture.priceFixture(), timeSlotFixture.unavailableFixture(),
                        timeSlotFixture.priceFixture(cost = "dès 9,90 €"),
                        timeSlotFixture.priceFixture(),
                        timeSlotFixture.unavailableFixture(),
                    )
                ),
                accessMode = Store.AccessMode.SHIPPING,
                onClickTimeSlot = {},
                initialExpandedState = true
            )

            Day(
                modifier = Modifier.width(380.dp),
                state = DayUiState(
                    label = "Aujourd'hui",
                    timeSlots = listOf(
                        timeSlotFixture.priceFixture(), timeSlotFixture.unavailableFixture(),
                        timeSlotFixture.priceFixture(), timeSlotFixture.offeredFixture(),
                        timeSlotFixture.priceFixture(), timeSlotFixture.unavailableFixture(),
                        timeSlotFixture.priceFixture(cost = "dès 9,90 €"),
                        timeSlotFixture.priceFixture(),
                        timeSlotFixture.unavailableFixture(),
                    )
                ),
                accessMode = Store.AccessMode.SHIPPING,
                onClickTimeSlot = {},
                initialExpandedState = true
            )
        }
    }
}

@Preview
@Composable
private fun Drive24TimeSlotsPreview() {
    MonInterTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Day(
                modifier = Modifier.width(320.dp),
                state = DayUiState(
                    label = "Aujourd'hui",
                    timeSlots = listOf(
                        timeSlotFixture.drive24Fixture(),
                        timeSlotFixture.drive24Fixture().unavailableFixture(),
                        timeSlotFixture.drive24Fixture(
                            label = "Du mardi 14 décembre 19h00\nau Mercredi 15 décembre 09h00"
                        ).priceFixture(),
                    )
                ),
                accessMode = Store.AccessMode.DRIVE24,
                onClickTimeSlot = {},
                initialExpandedState = true
            )

            Day(
                modifier = Modifier.width(380.dp),
                state = DayUiState(
                    label = "Aujourd'hui",
                    timeSlots = listOf(
                        timeSlotFixture.drive24Fixture(),
                        timeSlotFixture.drive24Fixture().unavailableFixture(),
                        timeSlotFixture.drive24Fixture(
                            label = "Du mardi 14 décembre 19h00\nau Mercredi 15 décembre 09h00"
                        ).priceFixture(),
                    )
                ),
                accessMode = Store.AccessMode.DRIVE24,
                onClickTimeSlot = {},
                initialExpandedState = true
            )
        }
    }
}

private val timeSlotFixture = TimeSlotUiState(id = 1, label = LabelHolder.StringData("08:00 - 09:00"),)

private fun TimeSlotUiState.unavailableFixture() = copy(available = false)

private fun TimeSlotUiState.priceFixture(cost: String = "9,90 €") = copy(cost = LabelHolder.StringData(cost))

private fun TimeSlotUiState.offeredFixture() = copy(offered = true)

private fun TimeSlotUiState.drive24Fixture(label: String = "entre 09h00 et 14h00") = copy(
    label = LabelHolder.StringData(label)
)
