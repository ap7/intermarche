package com.intermarche.moninter.ui.home

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.system.AndroidResources
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class UiPendingOrderTest {

    private val androidResources = AndroidResources(RuntimeEnvironment.application)

    private val data = Data()

    @Test
    fun should_format_pickup_time() {

        val order = data.domain.orders[0]
        val expected = UiPendingOrder(order,
                                      pickUpDateTime = "Lundi 06/03 à 10:00",
                                      accessModeImageRes = R.drawable.ic_drive,
                                      status = "Validée")
        Truth.assertThat(order.toUiPendingOrder(androidResources)).isEqualTo(expected)
    }
}