package com.intermarche.moninter.data.scan

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.once
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import java.util.*

@RunWith(MockitoJUnitRunner::class)
class ScanQuickViewRepositoryTest {

    @Mock lateinit var prefs: LocalPreferences

    lateinit var useCase: ScanInnitFeedbackRepositoryImp

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        useCase = ScanInnitFeedbackRepositoryImp(prefs)
    }

    @Test
    fun should_store_latest_display_date() {
        // When
        useCase.storeLatestDisplayDate(100L)

        // Then
        Mockito.verify(prefs, once()).storeInnitFeedbackLatestDisplayDate(100L)
    }

    @Test
    fun should_increase_scan_number() {
        // When
        useCase.increaseScanNumber()

        // Then
        Mockito.verify(prefs, once()).increaseInnitFeedbackScanNumber()
    }

    @Test
    fun should_clear_scan_number() {
        // When
        useCase.clearScanNumber()

        // Then
        Mockito.verify(prefs, once()).clearInnitFeedbackScanNumber()
    }

    @Test
    fun should_get_latest_display_date() {
        // Given
        given(prefs.getInnitFeedbackLatestDisplayDate()).willReturn(100L)

        // When
        val res = useCase.getLatestDisplayDate()

        // Then
        Assert.assertEquals(res, 100L)
        Mockito.verify(prefs, once()).getInnitFeedbackLatestDisplayDate()
    }

    @Test
    fun should_get_scan_number() {
        // Given
        given(prefs.getInnitFeedbackScanNumber()).willReturn(3)

        // When
        val res = useCase.getScanNumber()

        // Then
        Assert.assertEquals(res, 3)
        Mockito.verify(prefs, once()).getInnitFeedbackScanNumber()
    }
}
