package com.intermarche.moninter.ui.cart

import android.os.Build
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.COLLECTOR
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShoppingCartBenefitsViewModelTest {

    @Test
    fun should_useGridLayoutManager_when_twoBenefits() {
        // Given
        val benefitItemView =
            BenefitItemView(COLLECTOR, "5", "Masterchef", collectorPictoUrl = "url")
        val benefitsList = listOf(benefitItemView, benefitItemView)
        // When
        val viewModel = ShoppingCartBenefitsViewModel(benefitsList)
        // Then
        assertThat(viewModel.getAvailableLayoutManager(context = RuntimeEnvironment.application)).isInstanceOf(
            GridLayoutManager::class.java
        )
    }

    @Test
    fun should_useLinearLayoutManager_when_differentThanTwoBenefits() {
        // Given
        val benefitItemView =
            BenefitItemView(COLLECTOR, "5", "Masterchef", collectorPictoUrl = "url")
        val benefitsList = listOf(benefitItemView, benefitItemView, benefitItemView)
        // When
        val viewModel = ShoppingCartBenefitsViewModel(benefitsList)
        // Then
        assertThat(viewModel.getAvailableLayoutManager(context = RuntimeEnvironment.application)).isInstanceOf(
            LinearLayoutManager::class.java
        )
    }
}
