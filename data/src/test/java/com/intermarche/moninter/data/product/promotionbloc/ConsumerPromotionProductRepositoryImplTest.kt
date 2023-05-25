package com.intermarche.moninter.data.product.promotionbloc

import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProduct
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

class ConsumerPromotionProductRepositoryImplTest {

    private lateinit var repo: ConsumerPromotionProductRepositoryImpl

    @Mock
    private lateinit var api: ConsumerPromotionProductApi

    @Mock
    private lateinit var scoreLevelsRepository: ScoreLevelsRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        repo = ConsumerPromotionProductRepositoryImpl(api, scoreLevelsRepository)
    }

    @Test
    fun testGetConsumerPromotionProduct() = runTest {
        val customerId = "123"
        val fakeScoreLevels = listOf(
            ScoreLevel(null, "Label Header 1", "Label Description 1", "1", 100, 200),
            ScoreLevel(null, "Label Header 2", "Label Description 2", "2", 200, 300),
        )
        val consumerPromotionProductResponseList = emptyList<ProductJson>()
        val expectedConsumerPromotionProduct = ConsumerPromotionProduct(emptyList())

        given(scoreLevelsRepository.getScoreLevels())
            .willReturn(Single.just(fakeScoreLevels))
        given(api.fetchConsumerPromotionProduct(customerId))
            .willReturn(consumerPromotionProductResponseList)

        val result = repo.getConsumerPromotionProduct(customerId)

        verify(scoreLevelsRepository).getScoreLevels()
        verify(api).fetchConsumerPromotionProduct(customerId)
        assertEquals(Result.success(expectedConsumerPromotionProduct), result)
    }
}
