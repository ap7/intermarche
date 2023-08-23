package com.intermarche.moninter.ui.shared.dialog

import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.unsafeLazy
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.verify

class QuantityPickerViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val viewModel: QuantityUpdateViewModel by unsafeLazy {
        QuantityUpdateViewModel(
            quantityUpdateUseCase = quantityUpdateUseCase,
            tagContext = mock(),
            backgroundDispatcher = testDispatcher,
        )
    }
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase

    private val product = Data().domain.product.copy(shelveId = 15, familyId = 18)

    @Before
    fun setUp() {
        quantityUpdateUseCase = mock()
    }

    @Test
    fun should_update_with_quantity_diff_when_change_quantity() = runTest(testDispatcher) {
        // Given
        val newQuantity = 5
        val oldQuantity = 1
        val expectedQuantity = 4
        // When
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
        // Then
        verify(quantityUpdateUseCase).addToCart(
            eq(product),
            eq(expectedQuantity),
            offerId = ArgumentMatchers.isNull(),
        )
    }

    @Test
    fun should_update_with_negative_quantity_diff_when_change_with_low_quantity() =
        runTest(testDispatcher) {
            // Given
            val newQuantity = 1
            val oldQuantity = 5
            val expectedQuantity = -4
            // When
            viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
            // Then
            verify(quantityUpdateUseCase).addToCart(
                eq(product),
                eq(expectedQuantity),
                offerId = ArgumentMatchers.isNull(),
            )
        }
}
