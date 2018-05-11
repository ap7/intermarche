package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.given
import io.reactivex.Single

import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetHomeShopsUseCaseTest {

    @Mock
    lateinit var shopRepository: ShopRepository
    @Mock
    lateinit var localPreferences: LocalPreferences

    lateinit var useCase: GetHomeShopsUseCase

    @Test
    fun should_return_not_empty_home_shops() {
        // given
        given(localPreferences.getDriveStore()).willReturn(eCommerceStore)
        given(shopRepository.getHomeShops("storeId")).willReturn(Single.just(homeShops))
        useCase = GetHomeShopsUseCase(shopRepository, localPreferences)

        // when
        val testObserver = useCase.execute().test()

        // then
        testObserver.assertNoErrors()
                .assertComplete()
                .assertValue { homeShops -> !homeShops.regularShops.isEmpty() }
                .assertValue { homeShops -> homeShops.promotionShop != null }
    }

    @Test
    fun should_return_empty_home_shops() {
        // given
        given(localPreferences.getDriveStore()).willReturn(noECommerceStore)
        useCase = GetHomeShopsUseCase(shopRepository, localPreferences)

        // when
        val testObserver = useCase.execute().test()

        // then
        testObserver.assertNoErrors()
                .assertComplete()
                .assertValue { homeShops -> homeShops.regularShops.isEmpty() }
                .assertValue { homeShops -> homeShops.promotionShop == null }
    }

    @Test
    fun should_return_empty_home_shops_when_store_is_not_given() {
        // given
        given(localPreferences.getDriveStore()).willReturn(null)
        useCase = GetHomeShopsUseCase(shopRepository, localPreferences)

        // when
        val testObserver = useCase.execute().test()

        // then
        testObserver.assertNoErrors()
                .assertComplete()
                .assertValue { homeShops -> homeShops.regularShops.isEmpty() }
                .assertValue { homeShops -> homeShops.promotionShop == null }
    }

    private val homeShops =
            HomeShops(listOf(HomeShop("PROMOTIONS", "Promotions", "C'est bon les pommes", "http://image.jpg"),
                             HomeShop("01", "Mangez des pommes", "C'est bon les pommes", "http://image.jpg")))

    private val eCommerceStore = Store(id = "storeId",
                                       tradeNameLabel = "tradeNameLabel",
                                       modelLabel = "modelLabel",
                                       contact = Store.Contact("tel", "mail", "fax", "mobile"),
                                       address = Store.Address("address", null,
                                                               LatLon(0.0, 0.0),
                                                               "postCode",
                                                               "townLabel",
                                                               "region"),
                                       services = listOf(Store.Service("serviceCode", "serviceName")),
                                       eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                                       openingDays = emptyList(),
                                       distance = 1)

    private val noECommerceStore = eCommerceStore.copy(eCommerceServices = emptyList())
}
