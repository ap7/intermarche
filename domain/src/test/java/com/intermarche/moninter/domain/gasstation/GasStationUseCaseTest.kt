package com.intermarche.moninter.domain.gasstation

import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import java.util.Date

@RunWith(MockitoJUnitRunner::class)
class GasStationUseCaseTest {
    @Mock lateinit var gasStationRepository: GasStationRepository

    lateinit var useCase: GasStationUseCase

    @Before
    fun setup() {
        ItmSchedulers.initForTests()

        useCase = GasStationUseCase((gasStationRepository))
    }

    @Test
    fun should_have_flag_present_when_services_availables_in_store() {
        // Given
        val store1 = Data.store.copy(services = listOf(
                Service("ess", ""),
                Service("ess24", "")
        ))

        val store2 = Data.store.copy(services = listOf(Service("ess24", "")))

        val store3 = Data.store.copy(services = listOf(Service("ess", "")))

        val store4 = Data.store.copy(services = emptyList())

        // When
        val res1 = useCase.isPresent(store1)
        val res2 = useCase.isPresent(store2)
        val res3 = useCase.isPresent(store3)
        val res4 = useCase.isPresent(store4)

        // Then
        assertTrue(res1)
        assertTrue(res2)
        assertTrue(res3)
        assertFalse(res4)
    }

    @Test
    fun should_have_flag_247_present_when_available_in_store() {
        // Given
        val store1 = Data.store.copy(services = listOf(
                Service("ess", ""),
                Service("ess24", "")
        ))

        val store2 = Data.store.copy(services = listOf(Service("ess24", "")))

        val store3 = Data.store.copy(services = listOf(Service("ess", "")))

        val store4 = Data.store.copy(services = emptyList())

        // When
        val res1 = useCase.getHours(store1)
        val res2 = useCase.getHours(store2)
        val res3 = useCase.getHours(store3)
        val res4 = useCase.getHours(store4)

        // Then
        assertTrue(res1)
        assertTrue(res2)
        assertFalse(res3)
        assertFalse(res4)
    }

    @Test
    fun should_fetch_prices() {
        // Given
        val storeId = "12345"
        val date = Date()
        val store = Data.store.copy(id = storeId,
            services = listOf(Service("ess", "")))
        given(gasStationRepository.getPrices(storeId)).willReturn(Single.just(listOf(
                GasPrice(SP95, "SP95", 1.2, date))))

        // When
        val res = useCase.getPrices(store).test()

        // Then
        res.assertValue {
            it == listOf(GasPrice(SP95, "SP95", 1.2, date))
        }
        verify(gasStationRepository).getPrices(eq(storeId))

    }

}