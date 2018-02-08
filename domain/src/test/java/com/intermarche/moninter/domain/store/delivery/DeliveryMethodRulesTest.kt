package com.intermarche.moninter.domain.store.delivery

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

class DeliveryMethodRulesTest {

    val date1 = LocalDate.parse("2017-11-22", DateTimeFormatter.ISO_LOCAL_DATE)
    val date2 = LocalDate.parse("2017-11-24", DateTimeFormatter.ISO_LOCAL_DATE)
    val date3 = LocalDate.parse("2017-11-23", DateTimeFormatter.ISO_LOCAL_DATE)

    private val fullSlotsDay1 by lazy {
        DeliveryMethod.Day(date = date1,
                           timeSlots = listOf(unavailableSlot1, fullSlot1, unavailableSlot2))
    }

    private val fullSlotsDay2 by lazy {
        DeliveryMethod.Day(date = date2,
                           timeSlots = listOf(fullSlot2, fullSlot3, fullSlot4, fullSlot5))
    }

    private val availableSlotsDay by lazy {
        DeliveryMethod.Day(date = date3,
                           timeSlots = listOf(availableSlot1, availableSlot2, availableSlot3))
    }

    private val mixedAvailabilitySlotsDay by lazy {
        DeliveryMethod.Day(date = date3,
                           timeSlots = listOf(fullSlot2, fullSlot3, availableSlot2, fullSlot4, fullSlot5, availableSlot3))
    }

    private val unavailableSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                id = 40010,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                freeShipping = true)
    }

    private val fullSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                id = 40011,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = true)
    }

    private val unavailableSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date1, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date1, LocalTime.of(14, 30), ZONE_ID_PARIS),
                                id = 40012,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                freeShipping = true)
    }

    private val availableSlot1 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date3, LocalTime.of(8, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                id = 40056,
                                fees = 3.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                freeShipping = true)
    }

    private val availableSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date3, LocalTime.of(10, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date3, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                id = 40057,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                freeShipping = true)
    }

    private val availableSlot3 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date3, LocalTime.of(12, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date3, LocalTime.of(14, 30), ZONE_ID_PARIS),
                                id = 40058,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                freeShipping = true)
    }

    private val fullSlot2 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(9, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                id = 23008784,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                freeShipping = false)
    }
    private val fullSlot3 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(11, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                id = 23008251,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false)
    }
    private val fullSlot4 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(13, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                id = 23008252,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false)
    }

    private val fullSlot5 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(17, 30), ZONE_ID_PARIS),
                                id = 23008253,
                                fees = 0.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false)
    }

    private val fullSlot6 by lazy {
        DeliveryMethod.TimeSlot(start = ZonedDateTime.of(date2, LocalTime.of(15, 30), ZONE_ID_PARIS),
                                end = ZonedDateTime.of(date2, LocalTime.of(17, 30), ZONE_ID_PARIS),
                                id = 23008254,
                                fees = 5.0,
                                type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                status = DeliveryMethod.TimeSlot.Status.FULL,
                                freeShipping = false)
    }

    private lateinit var deliveryMethod: DeliveryMethod

    @Before
    fun before() {
        deliveryMethod = mock()
    }


    @Test
    fun should_extract_day_with_available_slots() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, availableSlotsDay) }
        // When
        val availableSlotsDays = deliveryMethod.dayWithAvailableSlotsList
        // Then
        Truth.assertThat(availableSlotsDays.size).isEqualTo(1)
        Truth.assertThat(availableSlotsDays[0]).isEqualTo(availableSlotsDay)
    }

    @Test
    fun should_extract_an_empty_day_list_when_no_slot_available() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, fullSlotsDay2) }
        // When
        val availableSlotsDays = deliveryMethod.dayWithAvailableSlotsList
        // Then
        Truth.assertThat(availableSlotsDays.isEmpty())
    }

    @Test
    fun should_extract_first_available_slot() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(mixedAvailabilitySlotsDay, availableSlotsDay) }
        // When
        val availableSlot = deliveryMethod.firstAvailableSlot
        // Then
        Truth.assertThat(availableSlot).isEqualTo(availableSlot2)
    }

    @Test
    fun should_extract_null_first_when_no_slot_available() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, fullSlotsDay2) }
        // When
        val availableSlot = deliveryMethod.firstAvailableSlot
        // Then
        Truth.assertThat(availableSlot).isNull()
    }

    @Test
    fun should_format_first_available_slot_date() {
        // Given
        given(deliveryMethod.daysList).willAnswer { listOf(fullSlotsDay1, availableSlotsDay) }
        // When
        val availableSlotString = deliveryMethod.firstSlotFormattedDay(Locale.FRANCE)
        // Then
        Truth.assertThat(availableSlotString).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_time_slot_to_begin_dash_end() {
        // Given
        val timeSlot = availableSlot1
        // When
        val timeSlotFormatted = timeSlot.formattedSlot
        // Then
        Truth.assertThat(timeSlotFormatted).isEqualTo("08:30 - 10:30")
    }

    @Test
    fun should_format_date_to_full_day_label() {
        // Given
        val date = availableSlot1.start
        // When
        val dayFormatted = date.formatDay(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_day_to_full_day_label() {
        // When
        val dayFormatted = availableSlotsDay.format(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_localdate_to_full_day_label() {
        // When
        val dayFormatted = availableSlotsDay.date.formatDay(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_format_zoned_date_time_to_full_day_label() {
        // When
        val dayFormatted = availableSlot1.start.formatDay(Locale.FRANCE)
        // Then
        Truth.assertThat(dayFormatted).isEqualTo("jeudi 23 novembre 2017")
    }

    @Test
    fun should_extract_day_available_slots() {
        // When
        val availableSlots = mixedAvailabilitySlotsDay.availableSlots
        // Then
        Truth.assertThat(availableSlots.size).isEqualTo(2)
        Truth.assertThat(availableSlots[0]).isEqualTo(availableSlot2)
        Truth.assertThat(availableSlots[1]).isEqualTo(availableSlot3)
    }

    @Test
    fun should_extract_0_day_available_slots() {
        // When
        val availableSlots = fullSlotsDay2.availableSlots
        // Then
        Truth.assertThat(availableSlots.size).isEqualTo(0)
    }

    @Test
    fun should_only_have_delivery_fee() {
        //Given
        val deliveryMethod = createDeliveryMethod(SHIPPING)
        val expected = listOf(Fee(DELIVERY, Amount(0.0, isFree = true)))
        //Then
        Truth.assertThat(deliveryMethod.getFees(fullSlot1)).isEqualTo(expected)
    }

    @Test
    fun should_only_have_preparation_fee() {
        //Given
        val deliveryMethod = createDeliveryMethod(DRIVE)
        val expected = listOf(Fee(PREPARATION, Amount(0.0, isFree = true)))
        //Then
        Truth.assertThat(deliveryMethod.getFees(fullSlot1)).isEqualTo(expected)
    }

    @Test
    fun should_have_free_delivery() {
        //Given
        val deliveryMethod = createDeliveryMethod(SHIPPING)
        val expected = listOf(Fee(DELIVERY, Amount(3.0, isFree = true)))
        //Then
        Truth.assertThat(deliveryMethod.getFees(availableSlot1)).isEqualTo(expected)
    }

    @Test
    fun should_have_not_free_delivery() {
        //Given
        val deliveryMethod = createDeliveryMethod(SHIPPING)
        val expected = listOf(Fee(DELIVERY, Amount(5.0, isFree = false)))
        //Then
        Truth.assertThat(deliveryMethod.getFees(fullSlot6)).isEqualTo(expected)
    }

    @Test
    fun should_have_volume_fee() {
        //Given
        val deliveryMethod = createDeliveryMethod(SHIPPING, volumeFees = 2.0)
        val expected = listOf(Fee(DELIVERY, Amount(5.0, isFree = false)),
                              Fee(VOLUME, Amount(2.0)))
        //Then
        Truth.assertThat(deliveryMethod.getFees(fullSlot6)).isEqualTo(expected)
    }

    @Test
    fun should_have_location_fee() {
        //Given
        val deliveryMethod = createDeliveryMethod(SHIPPING, locationFees = 2.0)
        val expected = listOf(Fee(DELIVERY, Amount(5.0, isFree = false)),
                              Fee(LOCATION, Amount(2.0)))
        //Then
        Truth.assertThat(deliveryMethod.getFees(fullSlot6)).isEqualTo(expected)
    }

    @Test
    fun should_shipping_be_delivery_type() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toFeeType()).isEqualTo(Fee.Type.DELIVERY)
    }

    @Test
    fun should_drive_be_preparation_type() {
        Truth.assertThat(Store.AccessMode.DRIVE.toFeeType()).isEqualTo(Fee.Type.PREPARATION)
    }

    @Test
    fun should_drive24_be_preparation_type() {
        Truth.assertThat(Store.AccessMode.DRIVE24.toFeeType()).isEqualTo(Fee.Type.PREPARATION)
    }

    @Test
    fun should_pickup_be_preparation_type() {
        Truth.assertThat(Store.AccessMode.PICKUP.toFeeType()).isEqualTo(Fee.Type.PREPARATION)
    }

}

private fun createDeliveryMethod(accessMode: Store.AccessMode,
                                 volumeFees: Double = 0.0,
                                 locationFees: Double = 0.0) = DeliveryMethod(accessMode = accessMode,
                                                                                                                             serviceStatus = null,
                                                                                                                             volumeFees = volumeFees,
                                                                                                                             locationFees = locationFees,
                                                                                                                             minAmount = 0.0,
                                                                                                                             firstDeliveryMsg = null,
                                                                                                                             smallCartThreshold = 0,
                                                                                                                             bigCartThreshold = 0,
                                                                                                                             smallCartNormalPricing = 0.0,
                                                                                                                             normalCartNormalPricing = 0.0,
                                                                                                                             bigCartNormalPricing = 0.0,
                                                                                                                             smallCartIncreasedPricing = 0.0,
                                                                                                                             normalCartIncreasedPricing = 0.0,
                                                                                                                             bigCartIncreasedPricing = 0.0,
                                                                                                                             smallCartPromoPricing = 0.0,
                                                                                                                             normalCartPromoPricing = 0.0,
                                                                                                                             bigCartPromoPricing = 0.0,
                                                                                                                             hasLocationExtraCost = false,
                                                                                                                             locationExtraCostAmount = 0.0,
                                                                                                                             floorType = null,
                                                                                                                             hasVolumeExtraCost = false,
                                                                                                                             volumeExtraCostAmount = 0.0,
                                                                                                                             daysList = listOf(),
                                                                                                                             paymentsList = listOf(),
                                                                                                                             hasMobileParking = false)
