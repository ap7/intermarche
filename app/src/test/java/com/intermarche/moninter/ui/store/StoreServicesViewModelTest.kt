package com.intermarche.moninter.ui.st

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.StoreServicesViewModel
import org.junit.Test

class StoreServicesViewModelTest {

    @Test
    fun should_ui_be_shown_when_services_exist() {
        // Given
        val service = Store.Service("serviceCode", "serviceName")
        val viewModel = StoreServicesViewModel(listOf(service))

        // When
        val isShown = viewModel.isShown
        val services = viewModel.services

        // Then
        assertThat(isShown).isTrue()
        assertThat(services).isNotNull()
        assertThat(services).hasSize(1)
        assertThat(services[0].serviceName).isEqualTo("serviceName")
    }

    @Test
    fun should_ui_not_be_shown_when_services_do_not_exist() {
        // Given
        val viewModel = StoreServicesViewModel(emptyList())

        // When
        val isShown = viewModel.isShown

        // Then
        assertThat(isShown).isFalse()
    }
}
