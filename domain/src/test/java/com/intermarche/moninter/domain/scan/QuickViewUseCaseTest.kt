package com.intermarche.moninter.domain.scan

import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.scan.QuickViewUseCase
import com.intermarche.moninter.domain.product.scan.ScanInnitFeedbackRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class QuickViewUseCaseTest {

    @Mock
    lateinit var productDetails: ProductDetails

    @Mock
    lateinit var scoreInnit: ProductScoreInnit

    @Mock
    lateinit var repo: ScanInnitFeedbackRepository

    lateinit var useCase: QuickViewUseCase

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        useCase = QuickViewUseCase(repo)
    }

    @Test
    fun should_have_product_invalid() = runTest {
        // Given
        given(productDetails.getScoreInnit()).willReturn(null)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_product_invalid_scan_0() = runTest {
        // Given
        given(productDetails.getScoreInnit()).willReturn(scoreInnit)
        given(repo.getScanNumber()).willReturn(0)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_product_invalid_scan_1() = runTest {
        // Given
        given(productDetails.getScoreInnit()).willReturn(scoreInnit)
        given(repo.getScanNumber()).willReturn(1)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_product_valid_scan() = runTest {
        // Given
        given(productDetails.getScoreInnit()).willReturn(scoreInnit)
        given(repo.getScanNumber()).willReturn(2)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, true)
    }
}
