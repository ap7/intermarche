package com.intermarche.moninter.domain.store.prospectus

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class ProspectusProviderUseCaseTest {

    @Mock
    private lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    private lateinit var prospectusRepository: ProspectusRepository

    private lateinit var useCase: ProspectusProviderUseCase
    val prospectus by lazy {
        ProspectusSummary(
            name = "name",
            thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3255/images/3/0.jpg",
            validityStartDate = ZonedDateTime.of(2018, 1, 16, 0, 0, 6, 0, ZoneId.of("+01:00")),
            validityEndDate = ZonedDateTime.of(2018, 1, 21, 23, 55, 6, 0, ZoneId.of("+01:00")),
            catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
            catalogId = 3255,
        )
    }

    @Before
    fun setup() {
        useCase = ProspectusProviderUseCase(
            prospectusRepository = prospectusRepository,
            userLocalStoreRepository = userLocalStoreRepository,
        )
    }

    @Test
    fun should_call_ipaper_when_ff_on() {
        runTest {
            // given
            given(prospectusRepository.getProspectusIpaperSummaryList(any()))
                .willReturn(Result.success(listOf(prospectus)))
            // when
            val result = useCase.getProspectusSummaryList(isIpaperEnabled = true)
            // then
            Truth.assertThat(result.getOrNull()).isEqualTo(listOf(prospectus))
            verify(prospectusRepository).getProspectusIpaperSummaryList(any())
            verify(prospectusRepository, never()).getProspectusSummaryListByStore(any(), any())
        }
    }

    @Test
    fun should_call_getProspectusSummaryListByStore_when_ff_ipaper_off() {
        runTest {
            given(userLocalStoreRepository.getLocalStore()).willReturn(Data.store.copy(id = "storeId"))
            given(prospectusRepository.getProspectusSummaryListByStore(eq("storeId"), any()))
                .willReturn(Result.success(listOf(prospectus)))
            // when
            val result = useCase.getProspectusSummaryList()
            // then
            Truth.assertThat(result.getOrNull()).isEqualTo(listOf(prospectus))
            verify(prospectusRepository, never()).getProspectusIpaperSummaryList(any())
            verify(prospectusRepository, once()).getProspectusSummaryListByStore(
                eq("storeId"),
                any(),
            )
        }
    }
}
