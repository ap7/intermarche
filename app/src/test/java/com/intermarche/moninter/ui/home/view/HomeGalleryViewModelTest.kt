package com.intermarche.moninter.ui.home.view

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
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class HomeGalleryViewModelTest {

    @Mock private lateinit var interactor: GetHomeGalleriesInteractor
    private val viewModel by lazy {
        HomeGalleryViewModelLegacy(interactor = interactor)
    }

    @Before
    fun before() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_display_promotion_and_home_galleries_when_returned() {
        //Given
        given(interactor.execute(any())).willReturn(Observable.just(galleries))

        //When
        viewModel.loadGalleries()

        //Then
        assertThat(viewModel.promoImage).isEqualTo(galleries.promoGallery!!.imageUrl)
        assertThat(viewModel.promoTitle).isEqualTo(galleries.promoGallery!!.title)
        assertThat(viewModel.displayPromoGallery).isTrue()

        assertThat(viewModel.displayHomeGallery).isTrue()
        assertThat(viewModel.homeGalleryList.size).isEqualTo(galleries.homeGallery!!.shops.size)

        assertThat(viewModel.loading).isFalse()
        assertThat(viewModel.error.get()).isFalse()
    }

    @Test
    fun should_display_promotion_when_returned_and_home_null() {
        //Given
        val galleries = HomeGalleries(
                promoGallery = toGallery(id = "PROMOTIONS"),
                homeGallery = null)

        given(interactor.execute(any())).willReturn(Observable.just(galleries))

        //When
        viewModel.loadGalleries()

        //Then
        assertThat(viewModel.promoImage).isEqualTo(galleries.promoGallery!!.imageUrl)
        assertThat(viewModel.promoTitle).isEqualTo(galleries.promoGallery!!.title)
        assertThat(viewModel.displayPromoGallery).isTrue()

        assertThat(viewModel.displayHomeGallery).isFalse()

        assertThat(viewModel.loading).isFalse()
        assertThat(viewModel.error.get()).isFalse()
    }

    @Test
    fun should_display_home_when_returned_and_promotions_null() {
        //Given
        val galleries = HomeGalleries(
                promoGallery = null,
                homeGallery = toGallery(id = "HOME", shops = listOf(toHomeShop())))

        given(interactor.execute(any())).willReturn(Observable.just(galleries))

        //When
        viewModel.loadGalleries()

        //Then
        assertThat(viewModel.displayPromoGallery).isFalse()

        assertThat(viewModel.displayHomeGallery).isTrue()
        assertThat(viewModel.homeGalleryList.size).isEqualTo(galleries.homeGallery!!.shops.size)


        assertThat(viewModel.loading).isFalse()
        assertThat(viewModel.error.get()).isFalse()
    }


    @Test
    fun should_not_display_block_when_home_and_promotions_null() {
        //Given
        val galleries = HomeGalleries(
                promoGallery = null,
                homeGallery = null)

        given(interactor.execute(any())).willReturn(Observable.just(galleries))

        //When
        viewModel.loadGalleries()

        //Then
        assertThat(viewModel.displayPromoGallery).isFalse()

        assertThat(viewModel.displayHomeGallery).isFalse()


        assertThat(viewModel.loading).isFalse()
        assertThat(viewModel.error.get()).isTrue()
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