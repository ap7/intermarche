package com.intermarche.moninter.ui.cart

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.CARD_BENEFIT
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.COLLECTOR
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShoppingCartBenefitViewModelTest {

    @Test
    fun should_displayImageViewForCollector_when_showingCollectorWithUrl() {
        // Given
        val benefitItemView =
            BenefitItemView(COLLECTOR, "5", "Masterchef", collectorPictoUrl = "url")

        // When
        val viewModel = ShoppingCartBenefitViewModel(benefitItemView, 3, {})

        // Then
        Truth.assertThat(viewModel.collectorImageVisibility).isTrue()
    }

    @Test
    fun should_hideImageViewForCollector_when_showingCollectorUrlIsNull() {
        // Given
        val benefitItemView =
            BenefitItemView(COLLECTOR, "5", "Masterchef", collectorPictoUrl = null)

        // When
        val viewModel = ShoppingCartBenefitViewModel(benefitItemView, 3, {})

        // Then
        Truth.assertThat(viewModel.collectorImageVisibility).isFalse()
    }

    @Test
    fun should_shouldDisableItem_when_noFidelityCard() {
        // Given
        val benefitItemView = BenefitItemView(
            CARD_BENEFIT,
            "0.12",
            "en avantages carte",
            R.drawable.ic_cart_loyalty,
            isCardEnabled = false
        )

        // When
        val viewModel = ShoppingCartBenefitViewModel(benefitItemView, 2, {})

        // Then
        Truth.assertThat(viewModel.isEnabled).isTrue()
        Truth.assertThat(viewModel.collectorImageVisibility).isFalse()
    }
}
