package com.intermarche.moninter.ui.favourite

import android.databinding.ObservableBoolean
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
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

}