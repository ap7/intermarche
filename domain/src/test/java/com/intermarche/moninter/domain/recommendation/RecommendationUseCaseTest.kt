package com.intermarche.moninter.domain.recommendation

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Data.store as dummyStore
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import java.lang.Exception

@RunWith(MockitoJUnitRunner::class)
class RecommendationUseCaseTest {
    @Mock lateinit var userStoresManager: UserStoresManager
    @Mock lateinit var recommendationRepository: RecommendationRepository

    lateinit var useCase: RecommendationUseCase

    @Before
    fun setup() {
        useCase = RecommendationUseCase(userStoresManager, recommendationRepository)
    }

    @Test
    fun should_use_current_store() {
        // Given
        given(userStoresManager.getStoreOrError()).willReturn(Single.just(dummyStore))
        val productId = "productId"
        val scope = RecommendationScope.PRODUCT
        val value = emptyList<Product>()
        given(recommendationRepository.getRecommendationByProduct(listOf(productId), scope, dummyStore.id)).willReturn(Single.just(value))

        // When
        val res = useCase.getRecommendationByProduct(listOf(productId), scope).test()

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
        val res = useCase.getRecommendationByProduct(listOf(productId), scope).test()

        // Then
        res.assertError(error)

    }

}
