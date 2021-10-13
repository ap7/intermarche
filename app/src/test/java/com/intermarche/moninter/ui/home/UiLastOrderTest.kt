package com.intermarche.moninter.ui.home

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.order.Data
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiLastOrderTest {
    val mockPrefs: SharedPreferences = mock()

    private val androidResources = AndroidResources(RuntimeEnvironment.application)

    @Before
    fun setUp() {
        FeatureFlippingLocal.init(mockPrefs)
        WordingServiceImp.wordingRepository = mock()
    }

    private val data = Data()

    @Test
    fun should_map_pending_order_for_drive() {
        val order = data.domain.orders[0]
        val expected = UiLastOrder(order,
                                        title = "Bonjour Jean Michel",
                                        pickUpDateTime = "À retirer le 06/03 à 10:00",
                                        accessModeImageRes = R.drawable.ic_drive,
                                        status = "Confirmée",
                                        statusColorRes = androidResources.getColor(R.color.order_status_pending))
        Truth.assertThat(order.toUiLastOrder(androidResources, "Jean Michel", Locale.FRANCE, null)).isEqualTo(expected)
    }

    @Test
    fun should_map_pending_order_for_LAD() {
        val order = data.domain.orders[0].copy(deliveryMethod = SHIPPING)
        val expected = UiLastOrder(order,
                                        title = "Bonjour Jean Michel",
                                        pickUpDateTime = "En livraison le 06/03 à 10:00",
                                        accessModeImageRes = R.drawable.ic_shipping,
                                        status = "Confirmée",
                                        statusColorRes = androidResources.getColor(R.color.order_status_pending))
        Truth.assertThat(order.toUiLastOrder(androidResources, "Jean Michel", Locale.FRANCE, null)).isEqualTo(expected)
    }
}