package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class GetHomeGalleriesInteractorTest {

    @Mock lateinit var shopRepository: ShopRepository
    @Mock lateinit var storesManager: UserStoresManager

    private val interactor by lazy {
        GetHomeGalleriesInteractor(shopRepository = shopRepository,
                                   storesManager = storesManager)
    }

    @Test
    fun should_return_galleries_when_store_is_present() {
        //Given

        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(eCommerceStore)))
        given(shopRepository.getShopGalleries(eq("storeId"), any())).willReturn(Single.just(galleries))

        //When
        val test = interactor.execute(true).test()

        //Then
        test.assertNoErrors()
                .assertValueAt(0) {
                    it == galleries
                }
    }

    @Test
    fun should_dont_call_repo_when_store_is_not_present() {
        //Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StoreStatusUnknown(Throwable())))

        //When
        val test = interactor.execute(true).test()

        //Then
        Mockito.verify(shopRepository, never()).getHomeShops(any(), any())

    }

    val galleries = HomeGalleries(
            promoGallery = toGallery(id = "PROMOTIONS"),
            homeGallery = toGallery(id = "HOME")

    )

    fun toGallery(id: String) = Gallery(id = id, title = "title", text = "text", imageUrl = "imageURL",
                                        shops = emptyList())

    private val eCommerceStore = Store(id = "storeId",
                                       tradeNameLabel = "tradeNameLabel",
                                       modelLabel = "modelLabel",
                                       contact = Contact("tel", "mail", "fax", "mobile"),
                                       address = Address("address", null,
                                                         LatLon(0.0, 0.0),
                                                         "postCode",
                                                         "townLabel",
                                                         "region"),
                                       services = listOf(Service("serviceCode", "serviceName")),
                                       eCommerceServices = listOf(ECommerceService(DRIVE), ECommerceService(DRIVE24)),
                                       openingDays = emptyList(),
                                       distance = 1,
                                       exceptionalDates = emptyList())
}
