package com.intermarche.moninter.ui.checkout

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiPaymentOptionTest {

    private lateinit var androidResources: AndroidResources
    lateinit var locale: Locale

    @Before
    fun before() {
        androidResources = AndroidResources(RuntimeEnvironment.application)
        locale = Locale.FRANCE
    }

    @Test
    fun should_map_payment_option_terminal_to_model() {
        val paymentOption = mock<DeliveryMethod.PaymentOption>()
        given(paymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.TERMINAL }

        // when
        val model = paymentOption.toUiPaymentOption(androidResources)

        // then
        Truth.assertThat(model.value).isEqualTo(paymentOption)
        Truth.assertThat(model.label).isEqualTo("Paiement à la borne")
    }

    @Test
    fun should_map_payment_option_online_to_model() {
        val paymentOption = mock<DeliveryMethod.PaymentOption>()
        given(paymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.ONLINE }

        // when
        val model = paymentOption.toUiPaymentOption(androidResources)

        // then
        Truth.assertThat(model.value).isEqualTo(paymentOption)
        Truth.assertThat(model.label).isEqualTo("Paiement en ligne")
    }

    @Test
    fun should_map_payment_option_online_pickup_to_model() {
        val paymentOption = mock<DeliveryMethod.PaymentOption>()
        given(paymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.PICKUP }

        // when
        val model = paymentOption.toUiPaymentOption(androidResources)

        // then
        Truth.assertThat(model.value).isEqualTo(paymentOption)
        Truth.assertThat(model.label).isEqualTo("Paiement à la réception")
    }

    @Test
    fun should_map_payment_option_online_delivery_to_model() {
        val paymentOption = mock<DeliveryMethod.PaymentOption>()
        given(paymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.DELIVERY }

        // when
        val model = paymentOption.toUiPaymentOption(androidResources)

        // then
        Truth.assertThat(model.value).isEqualTo(paymentOption)
        Truth.assertThat(model.label).isEqualTo("Paiement à la livraison")
    }
}
