package com.intermarche.moninter.ui.order

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.system.AndroidResources
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class OrderViewManagerTest {

    val data = Data()
    private val resources = AndroidResources(RuntimeEnvironment.application)

    @Test
    fun should_map_order_details_recap() {
        val order = data.domain.orders[0]
        val expected = UiOrderDetailsRecap(order,
                                           statusLabel = "Validée",
                                           statusColorRes = R.color.order_status_pending,
                                           pickUpDateTime = "Lundi 06/03 à 10:00",
                                           accessModeLabel = "Drive",
                                           accessModeImageRes = R.drawable.ic_drive,
                                           storeLabel = "Intermarché storeName",
                                           paymentLabel = "Paiement à la borne",
                                           cartDetails = "10 articles - 35,95 €",
                                           isCancelable = false)

        Truth.assertThat(order.toUiOrderDetailsRecap(resources, Locale.FRANCE)).isEqualTo(expected)
    }

    @Test
    fun should_format_creation_date_time_label() {
        val order = data.domain.orders[0]
        val expected = "04/03 à 10:30"

        Truth.assertThat(order.toCreationDateTimeLabel(Locale.FRANCE)).isEqualTo(expected)
    }
}