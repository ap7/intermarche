package com.intermarche.moninter.ui.home

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.ui.order.Data
import com.intermarche.moninter.utils.BuildConfig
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
        WordingService.init(mock())
    }

    private val data = Data()

    @Test
    fun should_map_pending_order_for_drive() {
        val order = data.domain.orders[0]
        val expected = UiLastOrder(
            order,
            title = if (BuildConfig.FLAVOR == "fr") "Bonjour Jean Michel" else "Olá, Jean Michel",
            pickUpDateTime = if (BuildConfig.FLAVOR == "fr") {
                "À retirer le 06/03 à 10:00"
            } else {
                "A recolher a 06/03 às 10:00"
            },
            accessModeImageRes = R.drawable.ic_drive,
            status = if (BuildConfig.FLAVOR == "fr") "Confirmée" else "Confirmada",
            statusColorRes = androidResources.getColor(
                com.intermarche.moninter.design_system.R.color.warning_color,
            ),
        )
        Truth.assertThat(order.toUiLastOrder(androidResources, "Jean Michel", Locale.FRANCE, null))
            .isEqualTo(expected)
    }

    @Test
    fun should_map_pending_order_for_LAD() {
        val order = data.domain.orders[0].copy(deliveryMethod = SHIPPING)
        val expected = UiLastOrder(
            order,
            title = if (BuildConfig.FLAVOR == "fr") "Bonjour Jean Michel" else "Olá, Jean Michel",
            pickUpDateTime = if (BuildConfig.FLAVOR == "fr") {
                "En livraison le 06/03 à 10:00"
            } else {
                "Em distribuição a 06/03 às 10:00"
            },
            accessModeImageRes = R.drawable.ic_mode_de_livraison,
            status = if (BuildConfig.FLAVOR == "fr") "Confirmée" else "Confirmada",
            statusColorRes = androidResources.getColor(
                com.intermarche.moninter.design_system.R.color.warning_color,
            ),
        )
        Truth.assertThat(order.toUiLastOrder(androidResources, "Jean Michel", Locale.FRANCE, null))
            .isEqualTo(expected)
    }
}
