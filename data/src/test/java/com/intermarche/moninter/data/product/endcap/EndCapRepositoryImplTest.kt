package com.intermarche.moninter.data.product.endcap

import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

class EndCapRepositoryImplTest {

    private lateinit var endCapRepository: EndCapRepositoryImpl

    @Mock
    private lateinit var endCapApi: EndCapApi

    @Mock
    private lateinit var scoreLevelsRepository: ScoreLevelsRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        endCapRepository = EndCapRepositoryImpl(endCapApi, scoreLevelsRepository)
    }

    @Test
    fun testGetEndCapProducts() {
        val storeId = "01736"
        val familyId = 6865
        val eans = listOf("3250392589967", "3250392589936")
        val scoreLevels = emptyList<ScoreLevel>()
        val requestJson = EndCapRequestJson(familyId, eans)
        val endcapResponseList = emptyList<EndCapProductJson>()

        given(scoreLevelsRepository.getScoreLevels())
            .willReturn(Single.just(scoreLevels))

        given(endCapApi.fetchEndCapProducts(storeId, requestJson))
            .willReturn(Single.just(endcapResponseList))

        endCapRepository.getEndCapProducts(storeId, familyId, eans)
            .test()
            .assertComplete()

        verify(scoreLevelsRepository).getScoreLevels()
        verify(endCapApi).fetchEndCapProducts(storeId, requestJson)
    }
}
