package com.intermarche.moninter.ui.checkout

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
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
class UiFeeTest {

    lateinit var androidResources: AndroidResources
    lateinit var locale: Locale

    @Before
    fun before() {
        androidResources = AndroidResources(RuntimeEnvironment.application)
        locale = Locale.FRANCE
        FeatureFlippingLocal.init(mock())
    }

    @Test
    fun should_have_legend() {
        Truth.assertThat(UiFee("", "", "").hasLegend()).isTrue()
    }

    @Test
    fun should_have_not_legend() {
        Truth.assertThat(UiFee("", "", null).hasLegend()).isFalse()
    }

    @Test
    fun should_amount_be_free() {
        Truth.assertThat(Amount(2.2, isFree = true).toLabel(androidResources, locale = locale))
            .isEqualTo(if (BuildConfig.FLAVOR == "fr") "Offerts" else "Oferecidos")
    }

    @Test
    fun should_amount_be_zero() {
        Truth.assertThat(Amount(0.0, isFree = false).toLabel(androidResources, locale = locale))
            .isEqualTo("+0,00 €")
    }

    @Test
    fun should_amount_be_non_zero() {
        Truth.assertThat(Amount(2.2, isFree = false).toLabel(androidResources, locale = locale))
            .isEqualTo("+2,20 €")
    }

    @Test
    fun should_amount_be_zero_without_prefix() {
        Truth.assertThat(
            Amount(0.0, isFree = false).toLabel(
                androidResources,
                hasPlusPrefix = false,
                locale = locale,
            ),
        ).isEqualTo("0,00 €")
    }

    @Test
    fun should_amount_be_non_zero_without_prefix() {
        Truth.assertThat(
            Amount(2.2, isFree = false).toLabel(
                androidResources,
                hasPlusPrefix = false,
                locale = locale,
            ),
        ).isEqualTo("2,20 €")
    }

    @Test
    fun should_be_delivery_fee() {
        // Given
        val fee = Fee(DELIVERY, Amount(1.0))
        val expected = UiFee(if (BuildConfig.FLAVOR == "fr") "Frais de livraison" else "Taxa de entrega", "+1,00 €")
        // Then
        Truth.assertThat(fee.toUiFee(androidResources, locale)).isEqualTo(expected)
    }

    @Test
    fun should_be_volume_fee() {
        // Given
        val fee = Fee(VOLUME, Amount(1.0))
        val expected = UiFee(
            "Liquides lourds",
            "+1,00 €",
            "Parce que plus une commande est lourde, plus on met de temps à la livrer.",
        )
        val expectedPt = UiFee(
            "Líquidos pesados",
            "+1,00 €",
            "Porque quanto mais pesada é uma encomenda, mais tempo levamos a entregá-la.",
        )
        // Then
        Truth.assertThat(fee.toUiFee(androidResources, locale)).isIn(listOf(expected, expectedPt))
    }

    @Test
    fun should_be_preparation_fee() {
        // Given
        val fee = Fee(PREPARATION, Amount(1.0, isFree = true))
        val expected = UiFee("Préparation", "Offerts")
        val expectedPt = UiFee("Preparação", "Oferecidos")
        // Then
        Truth.assertThat(fee.toUiFee(androidResources, locale)).isIn(listOf(expected, expectedPt))
    }

    @Test
    fun should_be_location_fee() {
        // Given
        val fee = Fee(LOCATION, Amount(1.0))
        val expected = UiFee(
            "Étages",
            "+1,00 €",
            "Parce que nos livreurs sont à la hauteur, même sans ascenseur.",
        )
        val expectedPt = UiFee(
            "Andares",
            "+1,00 €",
            "Porque as nossas transportadoras estão à altura, mesmo sem elevador.",
        )
        // Then
        Truth.assertThat(fee.toUiFee(androidResources, locale)).isIn(listOf(expected, expectedPt))
    }

    @Test
    fun should_be_delivery_payment_fee() {
        // Given
        val fee = Fee(DELIVERY, Amount(1.0))
        val expected = UiPaymentFee(fee.type, "1,00 €")
        // Then
        Truth.assertThat(fee.toUiPaymentFee(androidResources, locale)).isEqualTo(expected)
    }

    @Test
    fun should_be_volume_payment_fee() {
        // Given
        val fee = Fee(VOLUME, Amount(21.0))
        val expected = UiPaymentFee(fee.type, "21,00 €")
        // Then
        Truth.assertThat(fee.toUiPaymentFee(androidResources, locale)).isEqualTo(expected)
    }

    @Test
    fun should_be_preparation_payment_fee() {
        // Given
        val fee = Fee(PREPARATION, Amount(1.0, isFree = true))
        val expectedFr = UiPaymentFee(fee.type, "Offerts")
        val expectedPT = UiPaymentFee(fee.type, "Oferecidos")
        // Then
        Truth.assertThat(fee.toUiPaymentFee(androidResources, locale))
            .isIn(listOf(expectedFr, expectedPT))
    }

    @Test
    fun should_be_location_payment_fee() {
        // Given
        val fee = Fee(LOCATION, Amount(1.0))
        val expected = UiPaymentFee(fee.type, "1,00 €")
        // Then
        Truth.assertThat(fee.toUiPaymentFee(androidResources, locale)).isEqualTo(expected)
    }
}
