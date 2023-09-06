package com.intermarche.moninter.ui.order

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Method
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Type
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.order.itm.canDisplayBarcode
import com.intermarche.moninter.ui.order.itm.getStoreLabel
import com.intermarche.moninter.ui.order.itm.toPaymentLabel
import com.intermarche.moninter.ui.order.itm.toPickUpDateTimeLabel
import com.intermarche.moninter.ui.order.itm.toUiOrderInformations
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiOrderDetailsRecapTest {

    private val data = Data()
    private val orderPlaced = data.domain.orders[0]
    private val resources = AndroidResources(RuntimeEnvironment.application)

    @Test
    fun should_format_pickup_date_time_label() {
        // given
        val order = orderPlaced
        val expected = "Lundi 06/03/2017 à 10:00"

        // then
        Truth.assertThat(order.toPickUpDateTimeLabel(Locale.FRANCE, "à")).isEqualTo(expected)
    }

    @Test
    fun should_format_store_name() {
        // given
        val order = orderPlaced.copy(
            store = data.domain.store.copy(
                tradeName = "Intermarché",
                model = "Express",
                city = "Paris",
            ),
        )
        // then
        Truth.assertThat(order.getStoreLabel(resources)).isEqualTo("Express Paris")
    }

    @Test
    fun should_format_terminal_payment_label() {
        // given
        val order = orderPlaced.copy(paymentOption = PaymentOption(Method.CARD, Type.TERMINAL))
        val expected =
            if (BuildConfig.FLAVOR == "fr") "Paiement à la borne" else "Pagamento no terminal"

        // then
        Truth.assertThat(order.toPaymentLabel(resources)).isEqualTo(expected)
    }

    @Test
    fun should_format_online_payment_label() {
        // given
        val order = orderPlaced.copy(paymentOption = PaymentOption(Method.CARD, Type.ONLINE))
        val expected = if (BuildConfig.FLAVOR == "fr") {
            "Paiement par carte bancaire"
        } else {
            "T_Paiement par carte bancaire"
        }

        // then
        Truth.assertThat(order.toPaymentLabel(resources)).isEqualTo(expected)
    }

    @Test
    fun should_format_pickup_payment_label() {
        // given
        val order = orderPlaced.copy(paymentOption = PaymentOption(Method.CARD, Type.PICKUP))
        val expected =
            if (BuildConfig.FLAVOR == "fr") "Paiement à la réception" else "Pagamento na receção"

        // then
        Truth.assertThat(order.toPaymentLabel(resources)).isEqualTo(expected)
    }

    @Test
    fun should_format_delivery_payment_label() {
        // given
        val order = orderPlaced.copy(paymentOption = PaymentOption(Method.CARD, Type.DELIVERY))
        val expected =
            if (BuildConfig.FLAVOR == "fr") "Paiement à la livraison" else "Pagamento na entrega"

        // then
        Truth.assertThat(order.toPaymentLabel(resources)).isEqualTo(expected)
    }

    @Test
    fun should_format_cart_details() {
        // given
        val order = orderPlaced
        val expected =
            if (BuildConfig.FLAVOR == "fr") "10 produits - 35,95 €" else "10 produtos - 35,95 €"

        // then
        Truth.assertThat(order.toUiOrderInformations(resources, Locale.FRANCE)).isEqualTo(expected)
    }

    @Test
    fun should_display_barcode_when_order_ready() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.READY)
        // then
        Truth.assertThat(order.canDisplayBarcode).isTrue()
    }

    @Test
    fun should_not_display_barcode_when_order_pending() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.PENDING_VALIDATION)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_confirmed() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.CONFIRMED)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_in_preparation() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.IN_PREPARATION)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_in_delivery() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.IN_DELIVERY)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_delivered() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.DELIVERED)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_denied() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.DENIED)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_canceled() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.CANCELED)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_when_order_in_contact_store_state() {
        // given
        val order = orderPlaced.copy(status = OrderPlaced.Status.CONTACT_STORE)
        // then
        Truth.assertThat(order.canDisplayBarcode).isFalse()
    }
}
