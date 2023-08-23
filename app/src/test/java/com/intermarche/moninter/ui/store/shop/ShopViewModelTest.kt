package com.intermarche.moninter.ui.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.verify
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ShopViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var useCase: GetShopUseCase
    private lateinit var prospectusUseCase: ProspectusProviderUseCase
    private lateinit var viewModel: ShopViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var localPreferences: LocalPreferences
    private lateinit var storesManager: UserStoresManager
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        productData = productData()
        storeData = storeData()
        useCase = mock()
        prospectusUseCase = mock()
        locale = Locale.FRANCE
        shoppingCart = mock()
        localPreferences = mock()
        storesManager = mock()
        quantityUpdateUseCase = mock()
        viewModel = ShopViewModel(
            prospectusUseCase = prospectusUseCase,
            getShopUseCase = useCase,
            storesManager = storesManager,
            luckyCartUseCase = mock(),
            tagContext = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase,
            backgroundDispatcher = testDispatcher,
            retailMediaUseCase = mock(),
            consentManager = mock(),
        )
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_observe_shop() {
        // Given
        runTest {
            given(localPreferences.getOnlyItmProductOptin()).willReturn(false)
            given(useCase.execute(any(), any())).willReturn(Single.create(mock()))
            // When
            val observer = viewModel.observeShop("shopId", "imageUrl").test()
            // Then
            observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
        }
    }

    @Test
    fun should_add_or_update_shopping_cart_item() = runTest(testDispatcher) {
        // Given
        val product = productData.domain.product

        // When
        viewModel.updateItemQuantity(product, 2)

        // Then
        verify(quantityUpdateUseCase).addToCart(
            eq(product),
            eq(2),
            ArgumentMatchers.isNull(),
        )
    }
}
