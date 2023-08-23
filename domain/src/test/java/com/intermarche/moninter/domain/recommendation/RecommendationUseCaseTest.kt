package com.intermarche.moninter.domain.recommendation

import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import com.intermarche.moninter.domain.store.Data.store as dummyStore

@RunWith(MockitoJUnitRunner::class)
class RecommendationUseCaseTest {
    @Mock
    lateinit var userStoresManager: UserStoresManager

    @Mock
    lateinit var recommendationRepository: RecommendationRepository

    @Mock
    lateinit var recommendationParamsRepository: RecommendationParamsRepository

    @Mock
    lateinit var shoppingCartRepository: ShoppingCartRepository

    lateinit var useCase: RecommendationUseCase

    @Before
    fun setup() {
        useCase = RecommendationUseCase(
            userStoresManager,
            recommendationRepository,
            recommendationParamsRepository,
            shoppingCartRepository,
        )
    }

    @Test
    fun should_use_current_store() {
        // Given
        given(userStoresManager.getStoreOrError()).willReturn(Single.just(dummyStore))
        val productId = "productId"
        val scope = RecommendationScope.PRODUCT
        val value = emptyList<Product>()
        given(
            recommendationRepository.getRecommendationByProduct(
                listOf(productId),
                scope,
                dummyStore.id,
                true,
                shoppingCartRepository.getAll(CartType.ITM).mapNotNull {
                    it.product.itemId
                },
            ),
        ).willReturn(Single.just(value))

        // When
        val res = useCase.getRecommendationByProduct(listOf(productId), scope, true).test()

        // Then
        res.assertValue(value)
    }

    @Test
    fun should_error_when_no_store() {
        // Given
        val productId = "productId"
        val scope = RecommendationScope.PRODUCT
        val error = Exception()
        given(userStoresManager.getStoreOrError()).willReturn(Single.error(error))

        // When
        val res = useCase.getRecommendationByProduct(listOf(productId), scope, true).test()

        // Then
        res.assertError(error)
    }

    @Test
    fun should_not_get_recommendation_cart_when_user_have_seen_it_before() {
        // given
        given(recommendationParamsRepository.isShouldShowCartRecommendation()).willReturn(false)
        // when
        val productId = "productId"
        val res = useCase.getRecommendationByProduct(
            listOf(productId),
            scope = RecommendationScope.CART,
            true,
        ).test()
        // Then
        res.assertOf {
            it.values().isEmpty()
        }
    }
}
