package com.intermarche.moninter.ui.store

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.Companion
import com.intermarche.moninter.ui.store.UIStoreType.BOTH
import com.intermarche.moninter.ui.store.UIStoreType.PHYSICAL
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StoreDetailViewModelTest {

    @Mock lateinit var listener: StoreDetailViewModel.Listener
    @Mock lateinit var locationSource: LocationSource
    @Mock lateinit var userProfile: UserProfile

    val store = Store(
            id = "id",
            tradeNameLabel = "tradeName",
            modelLabel = "model",
            contact = Contact("tel", "mail", "fax", "mobile"),
            address = Address("address", null, LatLon(1.0, 1.0), "postCode", "town", "region"),
            services = null,
            eCommerceServices = null,
            distance = 0,
            openingDays = null)

    @Test
    fun should_store_not_be_chooseable_when_store_already_is_drive_store() {
        // Given
        given(userProfile.getDriveStore()).willReturn(store)

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.DRIVE)

        // Then
        Truth.assertThat(viewModel.canChoose).isEqualTo(false)
    }

    @Test
    fun should_store_not_be_chooseable_when_store_already_is_loyalty_store() {
        // Given
        given(userProfile.getLoyaltyStore()).willReturn(store)

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.LOYALTY)

        // Then
        Truth.assertThat(viewModel.canChoose).isEqualTo(false)
    }

    @Test
    fun should_store_be_chooseable_when_current_user_store_is_different() {
        // Given
        given(userProfile.getLoyaltyStore()).willReturn(store.copy(id = "someOtherId"))

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.LOYALTY)

        // Then
        Truth.assertThat(viewModel.canChoose).isEqualTo(true)
    }

    @Test
    fun should_store_be_chooseable_when_current_user_drive_store_is_different() {
        // Given
        given(userProfile.getDriveStore()).willReturn(store.copy(id = "someOtherId"))

        // When
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.DRIVE)

        // Then
        Truth.assertThat(viewModel.canChoose).isEqualTo(true)
    }

    @Test
    fun should_invoke_save_then_invoke_listener_when_user_requested_save() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.DRIVE)
        viewModel.listener = listener

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(userProfile, listener) {
            verify(userProfile).saveDriveStore(eq(store))
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_not_crash_when_user_requested_save_but_no_listener_present() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.DRIVE)
        viewModel.listener = listener

        // When
        viewModel.onChoose(mock())

        // Then
        inOrder(userProfile, listener) {
            verify(userProfile).saveDriveStore(eq(store))
            verify(listener).onStoreChosen(eq(store))
        }
    }

    @Test
    fun should_be_my_fidelity_store_when_id_matches_my_fidelity_store() {
        // Given
        given(userProfile.getLoyaltyStore()).willReturn(store)
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store, StoreType.DRIVE)

        // When
        val isFidStore = viewModel.isMyFidelityStore

        // Then
        Truth.assertThat(isFidStore).isTrue()
    }

    @Test
    fun should_get_type_BOTH_when_store_has_both_ecommerce_and_physical() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store.copy(eCommerceServices = listOf(ECommerceService(DRIVE24))), StoreType.DRIVE)

        // When
        val storeCategory = viewModel.storeCategory

        // Then
        Truth.assertThat(storeCategory).isEqualTo(BOTH)
    }

    @Test
    fun should_get_type_PHYSICAL_when_store_has_no_ecommerce() {
        // Given
        val viewModel = StoreDetailViewModel(locationSource, userProfile, store.copy(eCommerceServices = emptyList()), StoreType.DRIVE)

        // When
        val storeCategory = viewModel.storeCategory

        // Then
        Truth.assertThat(storeCategory).isEqualTo(PHYSICAL)
    }
}