package com.intermarche.moninter.ui.favourite

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as ProductData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class FavouriteProductsItemViewModelTest {

    @Mock
    private lateinit var listener: FavouriteProductsViewModel.FavouriteProductsListener
    private val product = ProductData().domain.product
    private val productCellModel: CellProductModel = product.toCellModel(
        locale = Locale.FRANCE,
        resources = AndroidResources(RuntimeEnvironment.application),
    )
    private lateinit var viewModel: ProductItemViewModel
    private lateinit var resources: AndroidResources

    @Mock
    private lateinit var mockPrefrences: SharedPreferences

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPrefrences)
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
    }

    @Test
    fun should_product_be_in_cart() {
        // given
        val productCellModel = productCellModel.copy(quantity = 2)
        // when
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
        // then
        assertThat(viewModel.isProductInCart.get()).isTrue()
    }

    @Test
    fun should_product_not_be_in_cart() {
        // given
        val productCellModel = productCellModel.copy(quantity = 0)

        // when
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
        // then
        assertThat(viewModel.isProductInCart.get()).isFalse()
    }

    @Test
    fun should_have_a_volume() {
        // given
        val productCellModel =
            productCellModel.copy(product = product.copy(volume = 200, type = PVI))
        // when
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
        // then
        assertThat(viewModel.hasVolume).isTrue()
    }

    @Test
    fun should_not_have_a_volume() {
        // given
        val productCellModel = productCellModel.copy(product = product.copy(volume = 0))
        // when
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
        // then
        assertThat(viewModel.hasVolume).isFalse()
    }

    @Test
    fun should_shopping_cart_click_delegate_to_listener() {
        // given
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
        // when
        viewModel.onShoppingCartClick()
        // then
        verify(listener, once()).onShoppingCartClick(productCellModel, null)
    }

    @Test
    fun should_shopping_cart_quantity_click_delegate_to_listener() {
        // given
        viewModel = ProductItemViewModel(
            cellModel = productCellModel,
            resources = resources,
            listener = listener,
        )
        // when
        viewModel.onShoppingCartQuantityClick()
        // then
        verify(listener, once()).onShoppingCartQuantityClick(productCellModel, null)
    }

    @Test
    fun should_fill_url_and_shown_if_has_1picto_and_extends() {
        // given
        val qualityPictogram = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png",
            1,
            "100% Lait Français",
        )
        val notQualityPictogram = Product.Pictogram(
            11377,
            26,
            "Capacité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png",
            1,
            "",
        )
        val productWithPictoQuality =
            product.copy(pictograms = listOf(qualityPictogram, notQualityPictogram))
        val productCellModelWithQuality: CellProductModel = productWithPictoQuality.toCellModel(
            locale = Locale.FRANCE,
            resources = AndroidResources(RuntimeEnvironment.application),
        )

        viewModel = ProductItemViewModel(
            cellModel = productCellModelWithQuality,
            resources = resources,
            listener = listener,
        )

        // when
        viewModel.onProductClicked(mock())

        // then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto1).isNotEqualTo(notQualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
    }

    @Test
    fun should_fill_url_if_has_2picto_quantity() {
        // given
        val qualityPictogram = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png",
            1,
            "100% Lait Français",
        )
        val qualityPictogram2 = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/abcde.png",
            1,
            "100% Lait Français",
        )

        val notQualityPictogram = Product.Pictogram(
            11377,
            26,
            "Capacité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png",
            1,
            "",
        )
        val productWithPictoQuality = product.copy(
            pictograms = listOf(
                qualityPictogram,
                notQualityPictogram,
                qualityPictogram2,
            ),
        )
        val productCellModelWithQuality: CellProductModel = productWithPictoQuality.toCellModel(
            locale = Locale.FRANCE,
            resources = AndroidResources(RuntimeEnvironment.application),
        )

        viewModel = ProductItemViewModel(
            cellModel = productCellModelWithQuality,
            resources = resources,
            listener = listener,
        )

        // when

        // then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
    }

    @Test
    fun should_fill_url_if_has_3picto_quantity() {
        // given
        val qualityPictogram = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png",
            1,
            "100% Lait Français",
        )
        val qualityPictogram2 = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/abcde.png",
            1,
            "100% Lait Français",
        )
        val qualityPictogram3 = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/12345.png",
            1,
            "100% Lait Français",
        )

        val notQualityPictogram = Product.Pictogram(
            11377,
            26,
            "Capacité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png",
            1,
            "",
        )
        val productWithPictoQuality = product.copy(
            pictograms = listOf(
                qualityPictogram,
                notQualityPictogram,
                qualityPictogram2,
                qualityPictogram3,
            ),
        )
        val productCellModelWithQuality: CellProductModel = productWithPictoQuality.toCellModel(
            locale = Locale.FRANCE,
            resources = AndroidResources(RuntimeEnvironment.application),
        )

        viewModel = ProductItemViewModel(
            cellModel = productCellModelWithQuality,
            resources = resources,
            listener = listener,
        )

        // when

        // then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
    }

    @Test
    fun should_fill_url_if_has_4picto_quantity() {
        // given
        val qualityPictogram = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png",
            1,
            "100% Lait Français",
        )
        val qualityPictogram2 = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/abcde.png",
            1,
            "100% Lait Français",
        )
        val qualityPictogram3 = Product.Pictogram(
            10946,
            6,
            "Qualité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/12345.png",
            1,
            "100% Lait Français",
        )

        val notQualityPictogram = Product.Pictogram(
            11377,
            26,
            "Capacité",
            "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png",
            1,
            "",
        )
        val productWithPictoQuality = product.copy(
            pictograms = listOf(
                qualityPictogram,
                notQualityPictogram,
                qualityPictogram2,
                qualityPictogram3,
            ),
        )
        val productCellModelWithQuality: CellProductModel = productWithPictoQuality.toCellModel(
            locale = Locale.FRANCE,
            resources = AndroidResources(RuntimeEnvironment.application),
        )

        viewModel = ProductItemViewModel(
            cellModel = productCellModelWithQuality,
            resources = resources,
            listener = listener,
        )

        // when

        // then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
    }
}
