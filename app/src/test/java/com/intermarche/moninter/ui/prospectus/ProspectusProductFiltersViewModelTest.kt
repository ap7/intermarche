package com.intermarche.moninter.ui.prospectus

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.store.prospectus.ProspectusFilters
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.utils.argThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProspectusProductFiltersViewModelTest {

    @Mock
    lateinit var onFiltersChangeListener: (Set<String>, Set<ProspectusUniverse>) -> Unit

    val viewModel: ProspectusProductFiltersViewModel by lazy {
        ProspectusProductFiltersViewModel().apply {
            onFiltersChange = onFiltersChangeListener
        }
    }

    @Test
    fun should_keep_checked_state_when_checking_and_unchecking_brand_filters() {
        // Given
        viewModel.filters = ProspectusFilters(
            brands = listOf("Thomson", "Philips"),
            universes = listOf(
                ProspectusUniverse(1, "ElectroMénager"),
                ProspectusUniverse(2, "Cuisine")
            )
        )

        val brandViewModels = viewModel.brands
        brandViewModels[0].checked = true // Checking Thomson

        // When
        viewModel.filters = ProspectusFilters(
            brands = listOf("Thomson", "Philips", "Samsung"),
            universes = listOf(
                ProspectusUniverse(1, "ElectroMénager"),
                ProspectusUniverse(2, "Cuisine")
            )
        )

        // Then
        val newBrands = viewModel.brands
        assertThat(newBrands).hasSize(3)
        assertThat(newBrands[0].checked).isTrue()
        assertThat(newBrands[1].checked).isFalse()
        assertThat(newBrands[2].checked).isFalse()

        verify(onFiltersChangeListener).invoke(
            argThat { it.size == 1 && it.first() == "Thomson" },
            argThat { it.isEmpty() }
        )
    }

    @Test
    fun should_keep_checked_state_when_checking_and_unchecking_universe_filters() {
        // Given
        viewModel.filters = ProspectusFilters(
            brands = listOf("Thomson", "Philips"),
            universes = listOf(
                ProspectusUniverse(1, "ElectroMénager"),
                ProspectusUniverse(2, "Cuisine")
            )
        )

        val universeViewModels = viewModel.universes
        universeViewModels[0].checked = true // Checking ÉlectroMénager

        // When
        viewModel.filters = ProspectusFilters(
            brands = listOf("Thomson", "Philips"),
            universes = listOf(
                ProspectusUniverse(1, "ElectroMénager"),
                ProspectusUniverse(2, "Cuisine"),
                ProspectusUniverse(3, "Barbecues")
            )
        )

        // Then
        val newUniverses = viewModel.universes
        assertThat(newUniverses).hasSize(3)
        assertThat(newUniverses[0].checked).isTrue()
        assertThat(newUniverses[1].checked).isFalse()
        assertThat(newUniverses[2].checked).isFalse()

        verify(onFiltersChangeListener).invoke(
            argThat { it.isEmpty() },
            argThat { it.size == 1 && it.first().id == 1 }
        )
    }
}
