package com.intermarche.moninter.ui.home.view

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class HomeGalleryViewModelTest {

    @Mock private lateinit var interactor: GetHomeGalleriesInteractor
    private val viewModel by lazy {
        HomeGalleryViewModel(interactor = interactor)
    }
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun before() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_display_home_galleries_when_returned() {
        //Given
        given(interactor.execute(any())).willReturn(Observable.just(galleries))

        //When
        viewModel.loadGalleries()

        //Then
        val galleriesList = viewModel.homeGalleryList.map {
            (it as HomeGalleryItemViewModel)
        }.toList()
        assertThat(galleriesList[0].imageUrl).isEqualTo(galleries.homeGallery!!.shops.first().images.mainImageUrl)
        assertThat(galleriesList[0].gallery.title).isEqualTo(galleries.homeGallery!!.shops.first().title)
        assertThat(viewModel.displayHomeGallery.get()).isTrue()
    }


    val galleries = HomeGalleries(
            promoGallery = toGallery(id = "PROMOTIONS"),
            homeGallery = toGallery(id = "HOME", shops = listOf(toHomeShop()))

    )

    fun toGallery(id: String, shops: List<HomeShop> = emptyList()) = Gallery(id = id, title = "title", text = "text", imageUrl = "imageURL",
                                                                             shops = shops)

    fun toHomeShop() = HomeShop(shopId = "PROMOTIONS",
                                title = "PROMOTIONS",
                                description = null,
                                images = HomeShop.ShopImages("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                                                             "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header9725.png"))


}