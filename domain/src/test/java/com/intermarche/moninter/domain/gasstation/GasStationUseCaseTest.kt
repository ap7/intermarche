package com.intermarche.moninter.domain.gasstation

import android.content.SharedPreferences
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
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
    @Mock lateinit var storeLocalRepository: UserLocalStoreRepository
    @Mock lateinit var sharedPreferences: SharedPreferences


    lateinit var useCase: GasStationUseCase

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getFicheCarburantId()), any())).willReturn(true)

        useCase = GasStationUseCase(gasStationRepository, storeLocalRepository)
    }

    @Test
    fun  should_have_absent_flag_when_ff_off() {
        // Given
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getFicheCarburantId()), any())).willReturn(false)
        val store = Data.store.copy(services = listOf(
                Service("ess", ""),
                Service("ess24", "")
        ))
        // When
        val res = useCase.isPresent(store)

        // Then
        assertFalse(res)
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
    fun should_have_flag_247_present_when_available_in_localstore() {
        // Given
        val storeId = "12345"
        val store = Data.store.copy(id = storeId,
                                    services = listOf(Service("ess24", "")))

        given(storeLocalRepository.getLocalStore()).willReturn(store)

        // When
        val res = useCase.getHours()

        // THen
        assertTrue(res)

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

    @Test
    fun should_fetch_prices_from_local_store() {
        // Given
        val storeId = "12345"
        val date = Date()
        val store = Data.store.copy(id = storeId,
                                    services = listOf(Service("ess", "")))

        given(storeLocalRepository.getLocalStore()).willReturn(store)
        given(gasStationRepository.getPrices(storeId)).willReturn(Single.just(listOf(
                GasPrice(SP95, "SP95", 1.2, date))))

        // When
        val res = useCase.getPrices().test()

        // Then
        res.assertValue {
            it == listOf(GasPrice(SP95, "SP95", 1.2, date))
        }
        verify(gasStationRepository).getPrices(eq(storeId))
    }

    @Test
    fun should_say_empty_when_no_store() {
        // Given
        given(storeLocalRepository.getLocalStore()).willReturn(null)

        // When
        val res = useCase.getPrices().test()

        // Then
        res.assertError(NoDataAvailableException::class.java)
    }
}