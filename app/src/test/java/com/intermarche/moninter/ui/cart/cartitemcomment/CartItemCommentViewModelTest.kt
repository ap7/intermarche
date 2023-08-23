package com.intermarche.moninter.ui.cart.cartitemcomment

import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CartItemCommentViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    private val shoppingCartUseCase: ShoppingCartsUseCase = mock()

    lateinit var viewModel: CartItemCommentViewModel

    @Before
    fun setup() {
        viewModel = CartItemCommentViewModel(
            shoppingCartsUseCase = shoppingCartUseCase,
            tagManager = mock(),
            backgroundDispatcher = testDispatcher,
        )
    }

    @Test
    fun should_update_comment() = runTest {
        // Given
        val product = Data().domain.product.copy(
            idProduit = "newProductId",
            initialPrice = 5.0,
            type = Product.ProductType.PU,
        )

        // When
        viewModel.addOrUpdateComment(product, "test")
        // Then
        Mockito.verify(shoppingCartUseCase).addOrUpdateComment(eq(product), comment = eq("test"))
    }
}
