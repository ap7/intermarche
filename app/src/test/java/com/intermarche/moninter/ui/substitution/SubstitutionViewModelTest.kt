package com.intermarche.moninter.ui.substitution

import android.os.Build
import android.os.Looper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Observable
import java.util.Locale
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class SubstitutionViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var productCategoryRepository: ProductCategoryRepository

    @Mock
    private lateinit var productLocalPreferences: ProductLocalPreferences

    private val locale = Locale.FRANCE

    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val context = RuntimeEnvironment.application

    @Mock
    lateinit var shoppingCart: ShoppingCart
    private val product = Data().domain.product

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.openMocks(this)

        given(productCategoryRepository.observeUniverses()).willReturn(Observable.just(emptyList()))
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(true)
        given(shoppingCart.isCartSubtitutionAccepted()).willReturn(Optional(true))
        given(shoppingCart.observeItems(ITM)).willReturn(Observable.just(emptyList()))
    }

    @Test
    fun should_initialization_create_product_viewmodels() {
        // given
        val product1 = product.copy(
            idProduit = "1",
            isSubstitutable = true,
            pricePerUnit = 2.20,
            imageUrl = "url1"
        )
        val product2 = product.copy(idProduit = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = product.copy(idProduit = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,
            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(viewModel.viewModels[0]).isInstanceOf(SubstitutionHeaderViewModel::class.java)
        assertThat(
            (viewModel.viewModels[0] as SubstitutionHeaderViewModel).isAuthorisedToReplacedOn.get()
        ).isTrue()
        assertThat(viewModel.viewModels).hasSize(5)
        assertThat(viewModel.viewModels[2]).isInstanceOf(SubstitutableProductViewModel::class.java)
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isSubstitutable
        ).isTrue()
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).description.toString()
        ).isEqualTo(
            "labeyrie - Saumon fumé BIO"
        )
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).price.toString()
        ).isEqualTo(
            "7,43 €"
        )
        assertThat((viewModel.viewModels[2] as SubstitutableProductViewModel).priceOrigin).isNull()
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).pricePerUnit
        ).isEqualTo(
            "2,20 €/Kilo"
        )
        assertThat((viewModel.viewModels[2] as SubstitutableProductViewModel).benefit).isNull()
        assertThat((viewModel.viewModels[2] as SubstitutableProductViewModel).hasBenefit).isFalse()
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).imageUrl
        ).isEqualTo("url1")
        assertThat((viewModel.viewModels[2] as SubstitutableProductViewModel).volume).isNull()
        assertThat((viewModel.viewModels[2] as SubstitutableProductViewModel).hasVolume).isFalse()
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).conditioning
        ).isEqualTo("La barquette de 4 tranches ")
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).importantPictoViewModel
        ).isNull()
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_always_have_substitution_header() {
        // given
        given(productLocalPreferences.userHasClosedSubstitutionTutorial).willReturn(true)

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(viewModel.viewModels[0]).isInstanceOf(SubstitutionHeaderViewModel::class.java)
    }

    @Test
    fun should_substitute_all_in_header_be_true_when_all_items_accepts_substitution() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat((viewModel.viewModels[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()).isTrue()
    }

    @Test
    fun should_substitute_all_in_header_be_true_and_exclude_non_substitutable_products_form_calculation() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = false)
        val product2 = product.copy(idProduit = "2", isSubstitutable = false)
        val product3 = product.copy(idProduit = "3", isSubstitutable = false)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,
            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(
            (viewModel.viewModels[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()
        ).isTrue()
    }

    @Test
    fun should_substitute_all_in_header_be_false_when_at_least_one_item_refuses_substitution() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(
            (viewModel.viewModels[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()
        ).isFalse()
    }

    @Test
    fun should_substitute_all_in_header_be_false_when_all_items_non_substitutable() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = false)
        val product2 = product.copy(idProduit = "2", isSubstitutable = false)
        val product3 = product.copy(idProduit = "3", isSubstitutable = false)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()
        // then
        assertThat(
            (viewModel.viewModels[0] as SubstitutionHeaderViewModel).isSubstituteAll.get()
        ).isFalse()
    }

    @Test
    fun should_header_title_display_substitutable_products_count_and_exclude_non_substitutable_ones() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = false)
        val product2 = product.copy(idProduit = "2", isSubstitutable = false)
        val product3 = product.copy(idProduit = "3", isSubstitutable = false)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(
            (viewModel.viewModels[0] as SubstitutionHeaderViewModel).productNumber.get()
        ).contains("1")
    }

    @Test
    fun should_substitutable_all_click_update_all_items_to_true() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        val substitutionHeader = viewModel.viewModels[0] as SubstitutionHeaderViewModel
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.viewModels[3] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.viewModels[4] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.viewModels[5] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()

        substitutionHeader.isSubstituteAll.set(true)

        substitutionHeader.onCheckAllClicked()
        shadowOf(Looper.getMainLooper()).idle()
        // then
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(
            (viewModel.viewModels[3] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(
            (viewModel.viewModels[4] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(
            (viewModel.viewModels[5] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
    }

    @Test
    fun should_substitutable_all_click_update_all_items_to_false() {
        // given

        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
            resources = resources,
            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        val substitutionHeader = viewModel.viewModels[0] as SubstitutionHeaderViewModel
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(
            (viewModel.viewModels[3] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(
            (viewModel.viewModels[4] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        assertThat(
            (viewModel.viewModels[5] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
        // when
        substitutionHeader.isSubstituteAll.set(false)

        substitutionHeader.onCheckAllClicked()
        shadowOf(Looper.getMainLooper()).idle()

        // then
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.viewModels[3] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.viewModels[4] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.viewModels[5] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
        assertThat(
            (viewModel.headerViewModel).isAuthorisedToReplacedOn.get()
        ).isTrue()
    }

    @Test
    fun should_substitution_state_be_true_when_item_is_true() {
        // given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isTrue()
    }

    @Test
    fun should_substitution_state_be_false_when_item_is_false() {
        // given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1)))

        // when
        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        // then
        assertThat(
            (viewModel.viewModels[2] as SubstitutableProductViewModel).isChecked.get()
        ).isFalse()
    }

    @Test
    fun should_clicking_on_product_update_its_checked_state_to_true() {
        // given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1)))

        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        val substituableProductViewModel = viewModel.viewModels[2] as SubstitutableProductViewModel
        assertThat(substituableProductViewModel.isChecked.get()).isFalse()

        // when
        substituableProductViewModel.onProductClick()

        // then
        assertThat(substituableProductViewModel.isChecked.get()).isTrue()
    }

    @Test
    fun should_clicking_on_product_update_its_checked_state_to_false() {
        // given
        val product1 = product.copy(isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1)))

        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        val substituableProductViewModel = viewModel.viewModels[2] as SubstitutableProductViewModel
        assertThat(substituableProductViewModel.isChecked.get()).isTrue()

        // when
        substituableProductViewModel.onProductClick()

        // then
        assertThat(substituableProductViewModel.isChecked.get()).isFalse()
    }

    @Test
    fun should_updating_last_item_to_true_update_substitute_all_to_true() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        val substitutionHeader = viewModel.viewModels[0] as SubstitutionHeaderViewModel
        val substituableProductViewModel4 = viewModel.viewModels[5] as SubstitutableProductViewModel
        assertThat(substitutionHeader.isSubstituteAll.get()).isFalse()
        assertThat(substituableProductViewModel4.isChecked.get()).isFalse()

        // when
        substituableProductViewModel4.onProductClick()

        // then
        assertThat(substitutionHeader.isSubstituteAll.get()).isTrue()
    }

    @Test
    fun should_updating_an_item_to_false_from_all_accepting_state_update_substitute_all_to_false() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        val substitutionHeader = viewModel.viewModels[0] as SubstitutionHeaderViewModel
        val substituableProductViewModel4 = viewModel.viewModels[5] as SubstitutableProductViewModel
        assertThat(substitutionHeader.isSubstituteAll.get()).isTrue()
        assertThat(substituableProductViewModel4.isChecked.get()).isTrue()

        // when
        substituableProductViewModel4.onProductClick()

        // then
        assertThat(substitutionHeader.isSubstituteAll.get()).isFalse()
    }

    @Test
    fun should_saving_substitution_update_all_substitutable_states() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
            resources = resources,

            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        (viewModel.viewModels[4] as SubstitutableProductViewModel).onProductClick()
        (viewModel.viewModels[3] as SubstitutableProductViewModel).onProductClick()

        val expected = listOf(
            product1.idProduit to true,
            product2.idProduit to false,
            product3.idProduit to false,
            product4.idProduit to true
        )

        // when
        viewModel.saveSubstitutionStatus {}
        // then
        verify(shoppingCart).updateSubstitutionStatus(eq(expected), any())
    }

    @Test
    fun should_saving_substitution_send_only_cart_substituion_not_product_when_change_cart_substitution_off() {
        // given
        val product1 = product.copy(idProduit = "1", isSubstitutable = true)
        val product2 = product.copy(idProduit = "2", isSubstitutable = true)
        val product3 = product.copy(idProduit = "3", isSubstitutable = true)
        val product4 = product.copy(idProduit = "4", isSubstitutable = true)

        val item1 = Item(
            product = product1,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item2 = Item(
            product = product2,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item3 = Item(
            product = product3,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )
        val item4 = Item(
            product = product4,
            quantityIncrementCount = 1,
            acceptsSubstitution = true,
            isSynced = true
        )

        givenCart((listOf(item1, item2, item3, item4)))

        val viewModel = SubstitutionViewModel(
            resources = resources,
            shoppingCart = shoppingCart,
            productCategoryRepository = productCategoryRepository,
            locale = locale
        )
        viewModel.observeShoppingCart()

        (viewModel.viewModels[4] as SubstitutableProductViewModel).onProductClick()
        (viewModel.viewModels[3] as SubstitutableProductViewModel).onProductClick()
        viewModel.headerViewModel.isAuthorisedToReplacedOn.set(false)

        // when
        viewModel.saveSubstitutionStatus {}
        // then

        verify(shoppingCart, once()).updateCartSubstitution(false)
        verify(shoppingCart, never()).updateSubstitutionStatus(any(), any())
    }

    /* *********************************************
     * Helper
     * *********************************************/
    private fun givenCart(items: List<Item>) {
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeItems(ITM)).willReturn(Observable.just(items))
    }
}
