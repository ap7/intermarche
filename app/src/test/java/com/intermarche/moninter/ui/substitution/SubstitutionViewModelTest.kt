package com.intermarche.moninter.ui.substitution

import androidx.appcompat.widget.AppCompatCheckBox
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import io.reactivex.Observable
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

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class SubstitutionViewModelTest {

    @Mock private lateinit var productCategoryRepository: ProductCategoryRepository
    @Mock private lateinit var productLocalPreferences: ProductLocalPreferences

    private val locale = Locale.FRANCE

    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val context = RuntimeEnvironment.application
    @Mock lateinit var shoppingCart: ShoppingCart
    private val product = Data().domain.product


    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(productCategoryRepository.observeUniverses()).willReturn(Observable.just(emptyList()))
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(true)
        given(shoppingCart.observeItems()).willReturn(Observable.just(emptyList()))

    }

    @Test
    fun should_initialization_create_product_viewmodels() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true, pricePerUnit = 2.20, imageUrl = "url1")
        val product2 = product.copy(ean13 = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = product.copy(ean13 = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(product = product1,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = true,
                         isSynced = true)

        val item2 = Item(product = product2,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true)

        val item3 = Item(product = product3,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true)

        givenCart((listOf(item1, item2, item3)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat(viewModel.productsViewModel).hasSize(5)
        assertThat(viewModel.productsViewModel[2]).isInstanceOf(SubstituableProductViewModel::class.java)
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isSubstitutable).isTrue()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).description.toString()).isEqualTo("labeyrie - Saumon fumé BIO")
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).price.toString()).isEqualTo("7,43 €")
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).priceOrigin).isNull()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).pricePerUnit).isEqualTo("2,20 €/Kilo")
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).benefit).isNull()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).hasBenefit).isFalse()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).imageUrl).isEqualTo("url1")
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).volume).isNull()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).hasVolume).isFalse()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).conditioning).isEqualTo("La barquette de 4 tranches ")
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).importantPictoViewModel).isNull()
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_have_tutorial_view() {
        //given
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(false)

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)

        //then
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(TutorialViewModel::class.java)
    }

    @Test
    fun should_not_have_tutorial_when_already_dismissed() {
        //given
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(true)

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat(viewModel.productsViewModel[0]).isNotInstanceOf(TutorialViewModel::class.java)
    }

    @Test
    fun should_remove_tutorial_when_user_dismiss_it() {
        //given
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(false)
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val tutorial = viewModel.productsViewModel[0]
        assertThat(tutorial).isInstanceOf(TutorialViewModel::class.java)

        //when
        (tutorial as TutorialViewModel).onDismiss()

        //then
        assertThat(viewModel.productsViewModel).doesNotContain(tutorial)
        verify(productLocalPreferences).userHasClosedSubstitutionTutorial = eq(true)
    }

    @Test
    fun should_always_have_substitution_header() {
        //given
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(true)

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)

        //then
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(SubstitutionHeaderViewModel::class.java)
    }

    @Test
    fun should_substitute_all_in_header_be_true_when_all_items_accepts_substitution() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1, item2)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat((viewModel.productsViewModel[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()).isTrue()
    }

    @Test
    fun should_substitute_all_in_header_be_true_and_exclude_non_substitutable_products_form_calculation() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = false)
        val product2 = product.copy(ean13 = "2", isSubstitutable = false)
        val product3 = product.copy(ean13 = "3", isSubstitutable = false)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat((viewModel.productsViewModel[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()).isTrue()
    }

    @Test
    fun should_substitute_all_in_header_be_false_when_at_least_one_item_refuses_substitution() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)
        val product3 = product.copy(ean13 = "3", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1, item2, item3)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat((viewModel.productsViewModel[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()).isFalse()
    }

    @Test
    fun should_substitute_all_in_header_be_false_when_all_items_non_substitutable() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = false)
        val product2 = product.copy(ean13 = "2", isSubstitutable = false)
        val product3 = product.copy(ean13 = "3", isSubstitutable = false)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1, item2, item3)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat((viewModel.productsViewModel[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()).isFalse()
    }

    @Test
    fun should_header_title_display_substitutable_products_count_and_exclude_non_substitutable_ones() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = false)
        val product2 = product.copy(ean13 = "2", isSubstitutable = false)
        val product3 = product.copy(ean13 = "3", isSubstitutable = false)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat((viewModel.productsViewModel[0] as SubstitutionHeaderViewModel).title).isEqualTo("Produits remplaçables (1)")
    }

    @Test
    fun should_substitutable_all_click_update_all_items_to_true() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)
        val product3 = product.copy(ean13 = "3", isSubstitutable = true)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val substitutionHeader = viewModel.productsViewModel[0] as SubstitutionHeaderViewModel
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isFalse()
        assertThat((viewModel.productsViewModel[3] as SubstituableProductViewModel).isChecked.get()).isFalse()
        assertThat((viewModel.productsViewModel[4] as SubstituableProductViewModel).isChecked.get()).isFalse()
        assertThat((viewModel.productsViewModel[5] as SubstituableProductViewModel).isChecked.get()).isFalse()

        val checkBox = AppCompatCheckBox(context).apply { isChecked = true }
        //when
        substitutionHeader.onSubstitutionClick(checkBox)
        //then
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat((viewModel.productsViewModel[3] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat((viewModel.productsViewModel[4] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat((viewModel.productsViewModel[5] as SubstituableProductViewModel).isChecked.get()).isTrue()
    }

    @Test
    fun should_substitutable_all_click_update_all_items_to_false() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)
        val product3 = product.copy(ean13 = "3", isSubstitutable = true)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val substitutionHeader = viewModel.productsViewModel[0] as SubstitutionHeaderViewModel
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat((viewModel.productsViewModel[3] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat((viewModel.productsViewModel[4] as SubstituableProductViewModel).isChecked.get()).isTrue()
        assertThat((viewModel.productsViewModel[5] as SubstituableProductViewModel).isChecked.get()).isTrue()

        val checkBox = AppCompatCheckBox(context).apply { isChecked = false }
        //when
        substitutionHeader.onSubstitutionClick(checkBox)
        //then
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isFalse()
        assertThat((viewModel.productsViewModel[3] as SubstituableProductViewModel).isChecked.get()).isFalse()
        assertThat((viewModel.productsViewModel[4] as SubstituableProductViewModel).isChecked.get()).isFalse()
        assertThat((viewModel.productsViewModel[5] as SubstituableProductViewModel).isChecked.get()).isFalse()
    }

    @Test
    fun should_substitution_state_be_true_when_item_is_true() {
        //given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        //then
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isTrue()
    }

    @Test
    fun should_substitution_state_be_false_when_item_is_false() {
        //given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)

        //then
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isChecked.get()).isFalse()
    }

    @Test
    fun should_clicking_on_product_update_its_checked_state_to_true() {
        //given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val SubstituableProductViewModel = viewModel.productsViewModel[2] as SubstituableProductViewModel
        assertThat(SubstituableProductViewModel.isChecked.get()).isFalse()

        //when
        SubstituableProductViewModel.onProductClick()

        //then
        assertThat(SubstituableProductViewModel.isChecked.get()).isTrue()
    }

    @Test
    fun should_clicking_on_product_update_its_checked_state_to_false() {
        //given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val SubstituableProductViewModel = viewModel.productsViewModel[2] as SubstituableProductViewModel
        assertThat(SubstituableProductViewModel.isChecked.get()).isTrue()

        //when
        SubstituableProductViewModel.onProductClick()

        //then
        assertThat(SubstituableProductViewModel.isChecked.get()).isFalse()
    }

    @Test
    fun should_clicking_on_a_non_substitutable_product_do_nothing() {
        //given
        val product1 = product.copy(isSubstitutable = false)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart(listOf(item1))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val SubstituableProductViewModel = viewModel.productsViewModel[2] as SubstituableProductViewModel
        assertThat(SubstituableProductViewModel.isChecked.get()).isFalse()

        //when
        SubstituableProductViewModel.onProductClick()

        //then
        assertThat(SubstituableProductViewModel.isChecked.get()).isFalse()
    }

    @Test
    fun should_not_display_checkbox_for_a_non_substitutable_product() {
        //given
        val product1 = product.copy(isSubstitutable = false)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1)))

        //when
        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)

        //then
        assertThat((viewModel.productsViewModel[2] as SubstituableProductViewModel).isSubstitutable).isFalse()
    }

    @Test
    fun should_updating_last_item_to_true_update_substitute_all_to_true() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)
        val product3 = product.copy(ean13 = "3", isSubstitutable = true)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = false, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val substitutionHeader = viewModel.productsViewModel[0] as SubstitutionHeaderViewModel
        val SubstituableProductViewModel4 = viewModel.productsViewModel[5] as SubstituableProductViewModel
        assertThat(substitutionHeader.isSubstituteAll.get()).isFalse()
        assertThat(SubstituableProductViewModel4.isChecked.get()).isFalse()

        //when
        SubstituableProductViewModel4.onProductClick()

        //then
        assertThat(substitutionHeader.isSubstituteAll.get()).isTrue()
    }

    @Test
    fun should_updating_an_item_to_false_from_all_accepting_state_update_substitute_all_to_false() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)
        val product3 = product.copy(ean13 = "3", isSubstitutable = true)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        val substitutionHeader = viewModel.productsViewModel[0] as SubstitutionHeaderViewModel
        val SubstituableProductViewModel4 = viewModel.productsViewModel[5] as SubstituableProductViewModel
        assertThat(substitutionHeader.isSubstituteAll.get()).isTrue()
        assertThat(SubstituableProductViewModel4.isChecked.get()).isTrue()

        //when
        SubstituableProductViewModel4.onProductClick()

        //then
        assertThat(substitutionHeader.isSubstituteAll.get()).isFalse()
    }

    @Test
    fun should_saving_substitution_update_all_substitutable_states() {
        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true)
        val product2 = product.copy(ean13 = "2", isSubstitutable = true)
        val product3 = product.copy(ean13 = "3", isSubstitutable = true)
        val product4 = product.copy(ean13 = "4", isSubstitutable = true)

        val item1 = Item(product = product1, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item2 = Item(product = product2, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item3 = Item(product = product3, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)
        val item4 = Item(product = product4, quantityIncrementCount = 1, acceptsSubstitution = true, isSynced = true)

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
                resources = resources,
                productLocalPreferences = productLocalPreferences,
                shoppingCart = shoppingCart,
                productCategoryRepository = productCategoryRepository,
                locale = locale)
        (viewModel.productsViewModel[4] as SubstituableProductViewModel).onProductClick()
        (viewModel.productsViewModel[3] as SubstituableProductViewModel).onProductClick()

        val expected = listOf(product1.ean13 to true, product2.ean13 to false, product3.ean13 to false, product4.ean13 to true)

        //when
        viewModel.saveSubstitutionStatus()
        //then

        verify(shoppingCart, once()).updateSubstitutionStatus(expected)
    }


    /* *********************************************
     * Helper
     * *********************************************/
    private fun givenCart(items: List<Item>) {
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeItems()).willReturn(Observable.just(items))
    }

}