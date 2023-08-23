package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.anyBoolean
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class QuantityUpdateUseCaseTest {
    @Mock
    lateinit var shoppingCartRepository: ShoppingCartRepository

    @Mock
    lateinit var userSession: UserSession

    @Mock
    lateinit var cartSyncerJobRepository: CartsSyncerJobsRepository

    lateinit var useCase: QuantityUpdateUseCase

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setUp() {
        given(shoppingCartRepository.addToCartEvent)
            .willReturn(MutableSharedFlow<Pair<Product, Int>>())
        useCase = QuantityUpdateUseCase(shoppingCartRepository, userSession, cartSyncerJobRepository)
    }

    @Test
    fun should_addToCart_add_and_sync_PDV_product() {
        // Given
        val product = Data().puProduct.copy(
            typeLot = null,
            productsLotList = null,
            isMarketPlace = false,
        )

        val quantity = 3

        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any())).thenAnswer {
            assertEquals(product, it.getArgument<Product>(0))
            assertEquals(quantity, it.getArgument<Int>(1))
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        runTest {
            useCase.addToCart(product, quantity)

            // Then
            verify(cartSyncerJobRepository).runSync()
        }
    }

    @Test(expected = RuntimeException::class)
    fun should_throw_error_on_repository_error() {
        // Given
        val product = Data().puProduct.copy(
            typeLot = null,
            productsLotList = null,
            isMarketPlace = false,
        )

        val quantity = 3

        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any()))
            .thenThrow(RuntimeException("Error in repository"))

        // When
        runTest {
            useCase.addToCart(product, quantity)
        }
    }

    @Test
    fun should_addToCart_add_and_sync_MKP_product() {
        // Given
        val offerId = "12345"
        val product = Data().puProduct.copy(
            typeLot = null,
            productsLotList = null,
            isMarketPlace = true,
            itemId = offerId,
        )

        val quantity = 3

        given(userSession.isSignedIn()).willReturn(true)

        `when`(
            shoppingCartRepository.addMkpProductToCart(
                any(),
                anyString(),
                anyInt(),
                any(),
                anyBoolean(),
            ),
        ).thenAnswer {
            assertEquals(product, it.getArgument<Product>(0))
            assertEquals(offerId, it.getArgument<Product>(1))
            assertEquals(quantity, it.getArgument<Int>(2))
            it.getArgument<() -> Unit>(3).invoke()
            assertEquals(true, it.getArgument<Int>(4))
            mock(ShoppingCart.Item::class.java)
        }

        // When
        runTest {
            useCase.addToCart(product, quantity)

            // Then
            verify(cartSyncerJobRepository).runSync()
        }
    }

    @Test
    fun should_addToCart_remove_items_and_sync_PDV_product() {
        // Given
        val product = Data().puProduct.copy(
            typeLot = null,
            productsLotList = null,
            isMarketPlace = false,
        )

        val quantity = -2

        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any())).thenAnswer {
            assertEquals(product, it.getArgument<Product>(0))
            assertEquals(quantity, it.getArgument<Int>(1))
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        runTest {
            useCase.addToCart(product, quantity)

            // Then
            verify(cartSyncerJobRepository).runSync()
        }
    }

    fun Product.fixtureLotPICNIC() = copy(
        idProduit = "2070000002128",
        idProduitNtf = "109662",
        itemId = "109662",
        typeLot = Product.LotType.PICNIC,
        productsLotList = listOf(
            copy(
                itemId = "2060",
                itemParentId = "109662",
                idProduit = "3250390207467",
                lotItemQuantity = 2,
            ),
            copy(
                itemId = "27207",
                itemParentId = "109662",
                idProduit = "3229820019307",
                lotItemQuantity = 1,
            ),
            copy(
                itemId = "75527",
                itemParentId = "109662",
                idProduit = "3254691586085",
                lotItemQuantity = 1,
            ),
        ),
    )

    // Cas produits lot
    @Test
    fun should_addToCart_add_lot_PICNIC_products_and_sync() {
        // Given
        val product = Data().puProduct.fixtureLotPICNIC()

        val quantity = 2

        val productsCount = mutableMapOf<String, Int>()
        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any())).thenAnswer {
            productsCount[it.getArgument<Product>(0).itemId!!] = it.getArgument<Int>(1)
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        val lotListProducts = mutableListOf<SynchronizedItems.LotProductItem>()
        given(shoppingCartRepository.lotListProducts).willReturn(lotListProducts)

        // When
        runTest {
            useCase.addToCart(product, quantity)

            // Then
            verify(cartSyncerJobRepository).runSync()
            assertEquals(4, productsCount["2060"])
            assertEquals(2, productsCount["27207"])
            assertEquals(2, productsCount["75527"])

            assertEquals(quantity, lotListProducts[0].quantity)
            assertEquals(product.idProduit, lotListProducts[0].productId)
            assertEquals(Product.LotType.PICNIC, lotListProducts[0].lotType)
        }
    }

    @Test
    fun should_addToCart_lot_PICNIC_trac_lot_list() {
        // Given
        val product = Data().puProduct.fixtureLotPICNIC()

        val quantity1 = 5
        val quantity2 = -2
        val quantity3 = 1

        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any())).thenAnswer {
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        val lotListProducts = mutableListOf<SynchronizedItems.LotProductItem>()
        given(shoppingCartRepository.lotListProducts).willReturn(lotListProducts)

        // When // Then
        runTest {
            useCase.addToCart(product, quantity1)
            assertEquals(quantity1, lotListProducts[0].quantity)

            useCase.addToCart(product, quantity2)
            assertEquals(3, lotListProducts[0].quantity)

            useCase.addToCart(product, quantity3)
            assertEquals(4, lotListProducts[0].quantity)
        }
    }

    // Add alltocart :
    @Test
    fun should_addAllToCart_PDV_items() {
        // Given
        val baseProduct = Data().puProduct.copy(
            typeLot = null,
            productsLotList = null,
            isMarketPlace = false,
        )

        val allProducts = listOf(
            baseProduct.copy(itemId = "1") to 2,
            baseProduct.copy(itemId = "2") to 4,
            baseProduct.copy(itemId = "3") to 5,
        )

        val productsCount = mutableMapOf<String, Int>()

        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any())).thenAnswer {
            productsCount[it.getArgument<Product>(0).itemId!!] = it.getArgument<Int>(1)
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        runTest {
            useCase.addAllToCart(allProducts)

            // Then
            verify(cartSyncerJobRepository).runSync()
            assertEquals(2, productsCount["1"])
            assertEquals(4, productsCount["2"])
            assertEquals(5, productsCount["3"])
        }
    }

    @Test
    fun should_removeItemProductFromCart_when_present() {
        // Given
        val itemId = "itemId"
        val quantity = 3
        val product = Data().puProduct.copy(itemId = itemId)
        val item = ShoppingCart.Item(
            product,
            quantityIncrementCount = quantity,
            acceptsSubstitution = true,
            isSynced = true,
        )

        given(shoppingCartRepository.get(itemId)).willReturn(item)

        `when`(shoppingCartRepository.addProductToCart(any(), anyInt(), any())).thenAnswer {
            assertEquals(product, it.getArgument<Product>(0))
            assertEquals(-quantity, it.getArgument<Int>(1))
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        runTest {
            useCase.removeItemFromCart(itemId)

            // Then
            verify(cartSyncerJobRepository).runSync()
        }
    }

    @Test
    fun should_do_nothing_when_not_in_cart() {
        // Given
        val itemId = "itemId"

        given(shoppingCartRepository.get(itemId)).willReturn(null)

        // When
        runTest {
            useCase.removeItemFromCart(itemId)

            // Then
            verify(cartSyncerJobRepository, times(0)).runSync()
        }
    }

    @Test
    fun should_item_product_exceed() {
        // Given
        val product = Data().puProduct

        val items: List<ShoppingCart.Item> = MutableList<ShoppingCart.Item>(244) {
            ShoppingCart.Item(
                product.copy(idProduit = "456"),
                quantityIncrementCount = 2,
                acceptsSubstitution = true,
                isSynced = true,
            )
        }
        given(shoppingCartRepository.getAll(CartType.ITM)).willReturn(items)

        // When
        val result = useCase.willITMProductCountExceed(product)

        // Then
        assertTrue(result)
    }

    @Test
    fun should_item_update_quantity_product_not_exceed() {
        // Given
        val product = Data().puProduct

        val items: List<ShoppingCart.Item> = MutableList<ShoppingCart.Item>(244) {
            ShoppingCart.Item(
                product,
                quantityIncrementCount = 2,
                acceptsSubstitution = true,
                isSynced = true,
            )
        }
        given(shoppingCartRepository.getAll(CartType.ITM)).willReturn(items)

        // When
        val result = useCase.willITMProductCountExceed(product)

        // Then
        assertFalse(result)
    }

    @Test
    fun should_mkp_item_product_not_exceed() {
        // Given
        val product = Data().puProduct.copy(
            typeLot = null,
            productsLotList = null,
            isMarketPlace = true,
            itemId = "1234",
        )

        // When
        val result = useCase.willITMProductCountExceed(product)

        // Then
        assertFalse(result)
    }

    @Test
    fun should_return_item_quantity() {
        // Given
        val itemId = "itemId"
        val product = Data().puProduct.copy(itemId = itemId)
        val quantity = 3
        val item = ShoppingCart.Item(
            product,
            quantityIncrementCount = quantity,
            acceptsSubstitution = true,
            isSynced = true,
        )
        val lotListProducts = mutableListOf<SynchronizedItems.LotProductItem>()

        given(shoppingCartRepository.lotListProducts).willReturn(lotListProducts)
        given(shoppingCartRepository.get(itemId)).willReturn(item)

        // When
        val res = useCase.getShoppingCartItemQuantity(product)

        // Then
        assertEquals(3, res)
    }

    @Test
    fun should_return_item_quantity_lot() {
        // Given
        val product = Data().puProduct.fixtureLotPICNIC()
        val quantity = 3
        val item = SynchronizedItems.LotProductItem(
            quantity = quantity,
            productId = product.idProduit,
            lotType = Product.LotType.PICNIC,
        )

        val lotListProducts = mutableListOf<SynchronizedItems.LotProductItem>(item)

        given(shoppingCartRepository.lotListProducts).willReturn(lotListProducts)

        // When
        val res = useCase.getShoppingCartItemQuantity(product)

        // Then
        assertEquals(3, res)
    }
}
