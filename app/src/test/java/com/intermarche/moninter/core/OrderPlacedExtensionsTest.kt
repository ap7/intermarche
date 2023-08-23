package com.intermarche.moninter.core

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class OrderPlacedExtensionsTest {

    private var order: OrderPlaced = mock()
    private val androidResources = AndroidResources(RuntimeEnvironment.application)

    @Before
    fun setUp() {
        WordingService.init(mock())
    }

    @Test
    fun should_map_order_pending_validation_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.PENDING_VALIDATION)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("Enregistrée", "Registada"))
    }

    @Test
    fun should_map_order_confirmed_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.CONFIRMED)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("Confirmée", "Confirmada"))
    }

    @Test
    fun should_map_order_in_preparation_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.IN_PREPARATION)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("En préparation", "Em preparação"))
    }

    @Test
    fun should_map_order_ready_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.READY)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("Préparée", "Preparada"))
    }

    @Test
    fun should_map_order_in_delivery_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.IN_DELIVERY)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("En livraison", "Em distribuição"))
    }

    @Test
    fun should_map_order_delivered_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.DELIVERED)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("Livrée", "Entregue"))
    }

    @Test
    fun should_map_order_denied_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.DENIED)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("Refusée", "Recusada"))
    }

    @Test
    fun should_map_order_canceled_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.CANCELED)

        Truth.assertThat(order.toStatusLabel(null)).isIn(listOf("Annulée", "Cancelada"))
    }

    @Test
    fun should_map_order_contact_store_status_to_label() {
        given(order.status).willReturn(OrderPlaced.Status.CONTACT_STORE)

        Truth.assertThat(order.toStatusLabel(null))
            .isIn(listOf("Contactez votre magasin", "Contacte a sua loja"))
    }

    @Test
    fun should_map_order_pending_validation_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.PENDING_VALIDATION)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.warning_color),
            )
    }

    @Test
    fun should_map_order_confirmed_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.CONFIRMED)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.warning_color),
            )
    }

    @Test
    fun should_map_order_in_preparation_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.IN_PREPARATION)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.warning_color),
            )
    }

    @Test
    fun should_map_order_ready_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.READY)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.positive_color),
            )
    }

    @Test
    fun should_map_order_in_delivery_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.IN_DELIVERY)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.warning_color),
            )
    }

    @Test
    fun should_map_order_delivered_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.DELIVERED)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.positive_color),
            )
    }

    @Test
    fun should_map_order_denied_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.DENIED)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.grey400),
            )
    }

    @Test
    fun should_map_order_canceled_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.CANCELED)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.grey400),
            )
    }

    @Test
    fun should_map_order_contact_store_status_to_color() {
        given(order.status).willReturn(OrderPlaced.Status.CONTACT_STORE)

        Truth.assertThat(order.toStatusColorRes(androidResources, remoteOrderStatusConfig = null))
            .isEqualTo(
                androidResources.getColor(com.intermarche.moninter.design_system.R.color.primary),
            )
    }
}
