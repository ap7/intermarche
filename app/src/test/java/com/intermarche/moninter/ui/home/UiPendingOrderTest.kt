package com.intermarche.moninter.ui.home

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.order.Data
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class UiPendingOrderTest {

    private val androidResources = AndroidResources(RuntimeEnvironment.application)

    private val data = Data()

    @Test
    fun should_map_pending_order() {
        val order = data.domain.orders[0]
        val expected = UiPendingOrder(order,
                                      title = "Bonjour Jean Michel",
                                      pickUpDateTime = "vous avez une commande à retirer le 06/03 à 10:00",
                                      accessModeImageRes = R.drawable.ic_drive,
                                      status = "Validée",
                                      statusColorRes = R.color.order_status_pending)
        Truth.assertThat(order.toUiPendingOrder(androidResources, "Jean Michel", Locale.FRANCE)).isEqualTo(expected)
    }
}