package com.intermarche.moninter.domain.scan

import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.scan.QuickViewUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class QuickViewUseCaseTest {

    @Mock
    lateinit var productDetails: ProductDetails

    @Mock
    lateinit var scoreInnit: ProductScoreInnit

    lateinit var useCase: QuickViewUseCase

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        useCase = QuickViewUseCase()
    }

    @Test
    fun should_have_product_invalid() {
        // Given
        given(productDetails.getScoreInnit()).willReturn(null)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_product_valid() {
        // Given
        given(productDetails.getScoreInnit()).willReturn(scoreInnit)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, true)
    }
}
