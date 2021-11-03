package com.intermarche.moninter.domain.scan

import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.scan.QuickViewUseCase
import com.intermarche.moninter.domain.product.scan.ScanInnitFeedbackRepository
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.once
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Instant
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class QuickViewUseCaseTest {

    @Mock lateinit var repository: ScanInnitFeedbackRepository
    @Mock lateinit var now: Now
    @Mock lateinit var productDetails: ProductDetails
    @Mock lateinit var scoreInnit: ProductScoreInnit

    lateinit var useCase: QuickViewUseCase

    val nowLocal = LocalDateTime.ofInstant(Instant.ofEpochMilli(1635521050000), ZoneId.systemDefault())
    val nowZoned = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1635521050000), ZoneId.systemDefault())
    val recentScanMs = 1632929050000L
    val oldScanMs = 1624980250000L

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        useCase = QuickViewUseCase(repository, now)
        given(now.zonedDateTime()).willReturn(nowZoned)
    }

    @Test
    fun should_have_everything_valid() {
        // Given
        given(productDetails.getScoreInnit()).willReturn(scoreInnit)
        given(repository.getLatestDisplayDate()).willReturn(0L)
        given(repository.getScanNumber()).willReturn(2)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, true)
        Mockito.verify(repository, once()).increaseScanNumber()
    }

    @Test
    fun should_have_product_invalid_date_valid() {
        // Given
        given(productDetails.getScoreInnit()).willReturn(null)
        given(repository.getLatestDisplayDate()).willReturn(0L)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_product_valid_date_invalid() {
        // Given
        given(repository.getLatestDisplayDate()).willReturn(recentScanMs)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_product_valid_date_valid_scan_invalid() {
        // Given
        given(repository.getLatestDisplayDate()).willReturn(oldScanMs)
        given(productDetails.getScoreInnit()).willReturn(scoreInnit)
        given(repository.getScanNumber()).willReturn(1)

        // When
        val res = useCase.canAskForFeedback(productDetails)

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_date_valid_first_time() {
        // Given
        given(repository.getLatestDisplayDate()).willReturn(0L)

        // When
        val res = useCase.isDateValid()

        // Then
        Assert.assertEquals(res, true)
    }

    @Test
    fun should_have_date_invalid_recent() {
        // Given
        given(repository.getLatestDisplayDate()).willReturn(recentScanMs)

        // When
        val res = useCase.isDateValid()

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_date_valid_old() {
        // Given
        given(repository.getLatestDisplayDate()).willReturn(oldScanMs)

        // When
        val res = useCase.isDateValid()

        // Then
        Assert.assertEquals(res, true)
    }

    @Test
    fun should_have_scan_invalid_none() {
        // Given
        given(repository.getScanNumber()).willReturn(0)

        // When
        val res = useCase.isNumberValid()

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_scan_invalid_once() {
        // Given
        given(repository.getScanNumber()).willReturn(1)

        // When
        val res = useCase.isNumberValid()

        // Then
        Assert.assertEquals(res, false)
    }

    @Test
    fun should_have_scan_valid_twice() {
        // Given
        given(repository.getScanNumber()).willReturn(2)

        // When
        val res = useCase.isNumberValid()

        // Then
        Assert.assertEquals(res, true)
    }
}
