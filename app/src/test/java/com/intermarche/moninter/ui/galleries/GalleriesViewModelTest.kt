package com.intermarche.moninter.ui.galleries

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShop.ShopImages
import com.intermarche.moninter.domain.store.user.UserStoresManager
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
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class GalleriesViewModelTest {
    @Mock private lateinit var interactor: GetGalleryInteractor
    @Mock private lateinit var shoppingCart: ShoppingCart
    @Mock private lateinit var storesManager: UserStoresManager
    @Mock private var locale: Locale = Locale.getDefault()

    private val viewModel by lazy {
        GalleriesViewModel(interactor, shoppingCart, storesManager, locale)
    }

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_bind_galleries_when_have_galleries() {
        //Given
        given(interactor.execute(any(), any())).willReturn(Observable.just(gallery))

        //When
        viewModel.refreshData()

        //Then
        assertThat(viewModel.galleriesItems).isNotNull()
        assertThat(viewModel.galleriesItems).isNotEmpty()
        assertThat(viewModel.galleriesItems).hasSize(2)
        assertThat(viewModel.emptyState).isNull()
        assertThat(viewModel.loading).isFalse()

    }

    @Test
    fun should_show_empty_state_when_galleries_empty() {
        //Given

        val gallery = Gallery(id = "1234", title = "title", text = "fullText", imageUrl = "imageURL",
                              shops = emptyList())
        given(interactor.execute(any(), any())).willReturn(Observable.just(gallery))

        //When
        viewModel.refreshData()

        //Then
        assertThat(viewModel.emptyState).isNotNull()
        assertThat(viewModel.galleriesItems).isEmpty()
        assertThat(viewModel.loading).isFalse()

    }

    @Test
    fun should_show_erreur_state_when_interactor_error() {
        //Given
        given(interactor.execute(any(), any())).willReturn(Observable.error(Throwable()))

        //When
        viewModel.refreshData()

        //Then
        assertThat(viewModel.emptyState).isNotNull()
        assertThat(viewModel.galleriesItems).isEmpty()
        assertThat(viewModel.loading).isFalse()
    }

    val benefits = HomeShop(shopId = "PROMOTIONS",
                            title = "PROMOTIONS",
                            description = null,
                            images = ShopImages("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                                                "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header9725.png"))
    private val organic = HomeShop(shopId = "222",
                                   title = "Notre sélection Bio",
                                   description = null,
                                   images = HomeShop.ShopImages("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12477.png",
                                                                "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header12477.png"))


    val gallery = Gallery(id = "1234", title = "title", text = "fullText", imageUrl = "imageURL",
                          shops = listOf(benefits, organic))


}