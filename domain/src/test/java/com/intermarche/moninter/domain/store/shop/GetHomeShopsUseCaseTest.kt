package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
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
    lateinit var storesManager: UserStoresManager

    lateinit var useCase: GetHomeShopsUseCase

    @Test
    fun should_return_not_empty_home_shops() {
        // given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore
                )
            )
        )
        given(shopRepository.getHomeShops("storeId")).willReturn(Single.just(homeShops))
        useCase = GetHomeShopsUseCase(shopRepository, storesManager)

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
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore
                )
            )
        )
        useCase = GetHomeShopsUseCase(shopRepository, storesManager)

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
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        useCase = GetHomeShopsUseCase(shopRepository, storesManager)

        // when
        val testObserver = useCase.execute().test()

        // then
        testObserver.assertNoErrors()
            .assertComplete()
            .assertValue { homeShops -> homeShops.regularShops.isEmpty() }
            .assertValue { homeShops -> homeShops.promotionShop == null }
    }

    @Test
    fun should_notReturn_regular_shops_when_image_is_null() {
        // given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    eCommerceStore
                )
            )
        )
        val currentHomeShops = HomeShops(
            listOf(
                HomeShop(
                    "PROMOTIONS",
                    "PROMOTIONS",
                    "C'est bon les pommes",
                    HomeShop.ShopImages("http://image.org", "header.png")
                ),
                HomeShop(
                    "01",
                    "Mangez des pommes",
                    "C'est bon les pommes",
                    HomeShop.ShopImages(null, null)
                )
            )
        )
        given(shopRepository.getHomeShops("storeId")).willReturn(Single.just(currentHomeShops))
        useCase = GetHomeShopsUseCase(shopRepository, storesManager)

        // when
        val testObserver = useCase.execute().test()

        // then
        testObserver.assertNoErrors()
            .assertComplete()
            .assertValue { homeShops -> homeShops.regularShops.isEmpty() }
            .assertValue { homeShops -> homeShops.promotionShop != null }
    }

    private val homeShops =
        HomeShops(
            listOf(
                HomeShop(
                    "PROMOTIONS",
                    "PROMOTIONS",
                    "C'est bon les pommes",
                    HomeShop.ShopImages("http://image.org", "header.png")
                ),
                HomeShop(
                    "01",
                    "Mangez des pommes",
                    "C'est bon les pommes",
                    HomeShop.ShopImages("http://image1.org", "header1.png")
                )
            )
        )

    private val eCommerceStore = Store(
        id = "storeId",
        storeCode = "storeCode",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = Store.Contact("tel", "mail", "fax", "mobile"),
        address = Store.Address(
            "address", null,
            LatLon(0.0, 0.0),
            "postCode",
            "townLabel",
            "region"
        ),
        services = listOf(Store.Service("serviceCode", "serviceName")),
        eCommerceServices = listOf(
            Store.ECommerceService(Store.AccessMode.DRIVE),
            Store.ECommerceService(Store.AccessMode.DRIVE24)
        ),
        openingDays = emptyList(),
        distance = 1,
        exceptionalDates = emptyList()
    )

    private val noECommerceStore = eCommerceStore.copy(eCommerceServices = emptyList())
}
