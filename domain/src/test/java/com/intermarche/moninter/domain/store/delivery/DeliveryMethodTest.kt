package com.intermarche.moninter.domain.store.delivery

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.Day
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.RayonTimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

class ClosedRayonTest {
    private lateinit var day: Day
    private lateinit var closedRayons: List<RayonTimeSlot>
    private lateinit var fishRayon: DeliveryMethod.RayonTimeSlot
    private lateinit var meatRayon: DeliveryMethod.RayonTimeSlot

    @Before
    fun setup() {
        fishRayon = RayonTimeSlot(id = 1,
                                  open = false,
                                  labelRayon = "poisson",
                                  productsIds = emptyList()

        )
        meatRayon = RayonTimeSlot(id = 2,
                                  open = false,
                                  labelRayon = "viande",
                                  productsIds = emptyList())
        closedRayons = listOf<RayonTimeSlot>(fishRayon, meatRayon)
        val timeSlot1 = TimeSlot(start = ZonedDateTime.from(now()),
                                 end = ZonedDateTime.from(now()),
                                 id = 1,
                                 fees = 0.0,
                                 freeShipping = true,
                                 status = mock(),
                                 type = mock(),
                                 rayonTimeSlots = closedRayons,
                                 minFees = null)
        val timeSlot2 = TimeSlot(start = ZonedDateTime.from(now()),
                                 end = ZonedDateTime.from(now()),
                                 id = 2,
                                 fees = 0.0,
                                 freeShipping = true,
                                 status = mock(),
                                 type = mock(),
                                 rayonTimeSlots = closedRayons,
                                 minFees = null)
        val timeSlot3 = TimeSlot(start = ZonedDateTime.from(now()),
                                 end = ZonedDateTime.from(now()),
                                 id = 2,
                                 fees = 0.0,
                                 freeShipping = true,
                                 status = mock(),
                                 type = mock(),
                                 rayonTimeSlots = listOf(fishRayon),
                                 minFees = null)
        day = Day(date = LocalDate.now(), timeSlots = listOf(timeSlot1, timeSlot2, timeSlot3))


    }

    @Test
    fun should_get_closed_rayon_for_a_day() {

        // When
        val closedRayonsReturn = day.getClosedRayons()
        // Then
        Truth.assertThat(closedRayonsReturn.size).isEqualTo(2)
        Truth.assertThat(closedRayonsReturn).isEqualTo(closedRayons)
    }

}