package com.intermarche.moninter.ui.favourite

import androidx.databinding.ObservableBoolean
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.any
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
@Config(application = TestApplication::class)
class UsualProductViewModelTest {

    @Mock private lateinit var listener: UsualProductsViewModel.UsualProductsListener
    private val product = ProductData().domain.product
    private val productCellModel: ProductCellLayout.Model = product.toCellModel(locale = Locale.FRANCE,
                                                                                resources = AndroidResources(RuntimeEnvironment.application))
    private lateinit var viewModel: UsualProductViewModel

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))

    }

    @Test
    fun should_product_be_in_cart() {
        //given
        val productCellModel = productCellModel.copy(quantity = 2)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //then
        assertThat(viewModel.isProductInCart.get()).isTrue()
    }

    @Test
    fun should_product_not_be_in_cart() {
        //given
        val productCellModel = productCellModel.copy(quantity = 0)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //then
        assertThat(viewModel.isProductInCart.get()).isFalse()
    }

    @Test
    fun should_benefit_description_be_visible_when_present_and_expanded() {
        //given
        val isExpandedTrue = ObservableBoolean(true)
        val productCellModel = productCellModel.copy(benefitDescription = "description")
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = isExpandedTrue)
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isTrue()
    }

    @Test
    fun should_benefit_description_be_invisible_when_present_and_collapsed() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = "description")
        val isExpandedFalse = ObservableBoolean(false)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = isExpandedFalse)
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_benefit_description_be_invisible_when_not_present_and_collapsed() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = null)
        val isExpandedFalse = ObservableBoolean(false)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = isExpandedFalse)
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_benefit_description_be_invisible_when_empty_and_expanded() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = "")
        val isExpandedTrue = ObservableBoolean(true)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = isExpandedTrue)
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_benefit_description_be_invisible_when_null_and_expanded() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = null)
        val isExpandedTrue = ObservableBoolean(true)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = isExpandedTrue)
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_benefit_description_be_invisible_when_blank_and_expanded() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = "    ")
        val isExpandedTrue = ObservableBoolean(true)
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = isExpandedTrue)
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_have_a_volume() {
        //given
        val productCellModel = productCellModel.copy(product = product.copy(volume = 200, type = PVI))
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))
        //then
        assertThat(viewModel.hasVolume).isTrue()
    }

    @Test
    fun should_not_have_a_volume() {
        //given
        val productCellModel = productCellModel.copy(product = product.copy(volume = 0))
        //when
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))
        //then
        assertThat(viewModel.hasVolume).isFalse()
    }

    @Test
    fun should_shopping_cart_click_delegate_to_listener() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onShoppingCartClick()
        //then
        verify(listener, once()).onShoppingCartClick(productCellModel)
    }

    @Test
    fun should_shopping_cart_quantity_click_delegate_to_listener() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onShoppingCartQuantityClick()
        //then
        verify(listener, once()).onShoppingCartQuantityClick(productCellModel)
    }

    @Test
    fun should_quick_view_open_delegate_to_listener() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewOpen(mock())
        //then
        verify(listener, once()).onQuickViewOpen(productCellModel.product)
    }

    @Test
    fun should_quick_view_close_delegate_to_listener() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewClose()
        //then
        verify(listener, once()).onQuickViewClose(productCellModel.product.ean13)
    }

    @Test
    fun should_quick_view_open_set_benefit_description_visibility_to_true_when_present() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = "description")
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewOpen(mock())
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isTrue()
    }

    @Test
    fun should_quick_view_open_set_benefit_description_visibility_to_false_when_empty() {
        //given
        val productCellModel = productCellModel.copy(benefitDescription = "")
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewOpen(mock())
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_quick_view_open_set_benefit_description_visibility_to_false() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewClose()
        //then
        assertThat(viewModel.isBenefitDescriptionVisible.get()).isFalse()
    }

    @Test
    fun should_quick_view_open_set_is_expanded_to_true() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewOpen(mock())
        //then
        assertThat(viewModel.isExpanded.get()).isTrue()
    }

    @Test
    fun should_quick_view_open_set_is_expanded_to_false() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewClose()
        //then
        assertThat(viewModel.isExpanded.get()).isFalse()
    }

    @Test
    fun should_show_details_when_quickView_was_already_open() {
        // Given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewOpen(mock<ProductCellLayout>())
        viewModel.onQuickViewOpen(mock<ProductCellLayout>())

        //then
        assertThat(viewModel.isExpanded.get()).isTrue()
        verify(listener, once()).onQuickViewOpen(any())
        verify(listener, once()).onShowDetails(any(), any())
    }

    //Test if url are filled
    @Test
    fun should_not_shown_picto_because_none_on_expands() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))
        //when
        viewModel.onQuickViewOpen(mock<ProductCellLayout>())

        //then
        assertThat(viewModel.urlPicto1).isEqualTo("")
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
        assertThat(viewModel.hasPictogramsShown.get()).isEqualTo(false)
    }

    //Test if url are filled
    @Test
    fun should_not_fill_url_and_not_shown_picto() {
        //given
        viewModel = UsualProductViewModel(cellModel = productCellModel,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))
        //when
        viewModel.onQuickViewClose(mock<ProductCellLayout>())

        //then
        assertThat(viewModel.urlPicto1).isEqualTo("")
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
        assertThat(viewModel.hasPictogramsShown.get()).isEqualTo(false)
    }

    @Test
    fun should_fill_url_and_shown_if_has_1picto_and_extends() {
        //given
        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val notQualityPictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")
        val productWithPictoQuality = product.copy(pictograms = listOf(qualityPictogram, notQualityPictogram))
        val productCellModelWithQuality: ProductCellLayout.Model = productWithPictoQuality.toCellModel(locale = Locale.FRANCE,
                                                                                                       resources = AndroidResources(RuntimeEnvironment.application))

        viewModel = UsualProductViewModel(cellModel = productCellModelWithQuality,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))

        //when
        viewModel.onQuickViewOpen(mock<ProductCellLayout>())

        //then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto1).isNotEqualTo(notQualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
        assertThat(viewModel.hasPictogramsShown.get()).isEqualTo(true)
    }

    @Test
    fun should_fill_url_and_not_shown_if_has_1picto_and_not_extands() {
        //given
        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val notQualityPictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")
        val productWithPictoQuality = product.copy(pictograms = listOf(qualityPictogram, notQualityPictogram))
        val productCellModelWithQuality: ProductCellLayout.Model = productWithPictoQuality.toCellModel(locale = Locale.FRANCE,
                                                                                                       resources = AndroidResources(RuntimeEnvironment.application))

        viewModel = UsualProductViewModel(cellModel = productCellModelWithQuality,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(false))

        //when
        viewModel.onQuickViewClose(mock<ProductCellLayout>())

        //then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto1).isNotEqualTo(notQualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo("")
        assertThat(viewModel.urlPicto3).isEqualTo("")
        assertThat(viewModel.hasPictogramsShown.get()).isEqualTo(false)
    }

    @Test
    fun should_fill_url_if_has_2picto_quantity() {
        //given
        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val qualityPictogram2 = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/abcde.png", 1, "100% Lait Français")

        val notQualityPictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")
        val productWithPictoQuality = product.copy(pictograms = listOf(qualityPictogram, notQualityPictogram, qualityPictogram2))
        val productCellModelWithQuality: ProductCellLayout.Model = productWithPictoQuality.toCellModel(locale = Locale.FRANCE,
                                                                                                       resources = AndroidResources(RuntimeEnvironment.application))

        viewModel = UsualProductViewModel(cellModel = productCellModelWithQuality,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))

        //when


        //then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo(qualityPictogram2.imageUrl)
        assertThat(viewModel.urlPicto3).isEqualTo("")

    }

    @Test
    fun should_fill_url_if_has_3picto_quantity() {
        //given
        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val qualityPictogram2 = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/abcde.png", 1, "100% Lait Français")
        val qualityPictogram3 = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/12345.png", 1, "100% Lait Français")


        val notQualityPictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")
        val productWithPictoQuality = product.copy(pictograms = listOf(qualityPictogram, notQualityPictogram, qualityPictogram2, qualityPictogram3))
        val productCellModelWithQuality: ProductCellLayout.Model = productWithPictoQuality.toCellModel(locale = Locale.FRANCE,
                                                                                                       resources = AndroidResources(RuntimeEnvironment.application))

        viewModel = UsualProductViewModel(cellModel = productCellModelWithQuality,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))

        //when


        //then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo(qualityPictogram2.imageUrl)
        assertThat(viewModel.urlPicto3).isEqualTo(qualityPictogram3.imageUrl)

    }

    @Test
    fun should_fill_url_if_has_4picto_quantity() {
        //given
        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val qualityPictogram2 = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/abcde.png", 1, "100% Lait Français")
        val qualityPictogram3 = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/12345.png", 1, "100% Lait Français")

        val notQualityPictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")
        val productWithPictoQuality = product.copy(pictograms = listOf(qualityPictogram, notQualityPictogram, qualityPictogram2, qualityPictogram3))
        val productCellModelWithQuality: ProductCellLayout.Model = productWithPictoQuality.toCellModel(locale = Locale.FRANCE,
                                                                                                       resources = AndroidResources(RuntimeEnvironment.application))

        viewModel = UsualProductViewModel(cellModel = productCellModelWithQuality,
                                          listener = listener,
                                          isExpanded = ObservableBoolean(true))

        //when


        //then
        assertThat(viewModel.urlPicto1).isEqualTo(qualityPictogram.imageUrl)
        assertThat(viewModel.urlPicto2).isEqualTo(qualityPictogram2.imageUrl)
        assertThat(viewModel.urlPicto3).isEqualTo(qualityPictogram3.imageUrl)

    }
}
