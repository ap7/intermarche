package com.intermarche.moninter.domain.stickers

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.utils.any
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StickersUseCaseTest {

    @Mock lateinit var pdvPilotRepo: RemotePilotPdvRepo
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var mobileLandingRepository: MobileLandingRepository
    @Mock lateinit var stickersOperationsRepository: StickersOperationsRepository
    @Mock lateinit var loyaltyRepository: LoyaltyRepository

    lateinit var useCase: StickersUseCase
    
    @Before
    fun setup() {
        useCase = StickersUseCase(pdvPilotRepo, onlinePreferences, mobileLandingRepository, stickersOperationsRepository, loyaltyRepository)
    }

    @Test
    fun should_get_pilote_landing_on_pilote_pdv() {
        // Given
        val storeId = "012345"
        val pilotList = listOf("012345", "112345", "212345")

        val piloteManualContent = emptyList<MobileLandingItem>()
        val noPiloteManualContent = emptyList<MobileLandingItem>()

        given(pdvPilotRepo.getPilotPdvList()).willReturn(Single.just(PilotPdv(
                cacomPilotPdvList = emptyList(),
                fullInvestiPilotPdvList = pilotList)))
        given(onlinePreferences.getAccount()).willReturn(
                com.intermarche.moninter.domain.account.Data.partAccount.copy(storeId = storeId))

        given(mobileLandingRepository.getMobileLanding()).willReturn(Single.just(mapOf(
                "fullinvesti_instructions_pilote" to piloteManualContent,
                "fullinvesti_instructions_nopilote" to noPiloteManualContent
        )))

        // When
        val res = useCase.getManualContent().test()

        // Then
        res.assertValue(piloteManualContent)
    }

    @Test
    fun should_get_nonpilote_landing_on_nonpilote_pdv() {
        // Given
        val storeId = "012345"
        val pilotList = listOf("112345", "212345")

        val piloteManualContent = emptyList<MobileLandingItem>()
        val noPiloteManualContent = emptyList<MobileLandingItem>()

        given(pdvPilotRepo.getPilotPdvList()).willReturn(Single.just(PilotPdv(
                cacomPilotPdvList = emptyList(),
                fullInvestiPilotPdvList = pilotList)))
        given(onlinePreferences.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.Data.partAccount.copy(storeId = storeId))

        given(mobileLandingRepository.getMobileLanding()).willReturn(Single.just(mapOf(
                "fullinvesti_instructions_pilote" to piloteManualContent,
                "fullinvesti_instructions_nopilote" to noPiloteManualContent
        )))

        // When
        val res = useCase.getManualContent().test()

        // Then
        res.assertValue(noPiloteManualContent)

    }

    @Test
    fun should_get_operations() {
        // Given
        val operations = listOf(Data.stickersOperation.copy(code = "OP1"))
        given(stickersOperationsRepository.getOperations()).willReturn(Single.just(operations))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(), any()))
                .willReturn(Single.just(Data.loyaltyState.copy(infos = Data.loyaltyInfos.copy(stickersBalances = listOf(
                        Data.stickersBalance.copy(code = "OP1", balance = 12)
                )))))

        given(onlinePreferences.getAccount()).willReturn(
                com.intermarche.moninter.domain.account.Data.partAccount.copy(
                        loyaltyCard = com.intermarche.moninter.domain.account.Data.loyaltyCard))

        // When
        val res = useCase.getOperations().test()

        // Then
        res.assertValue {
            it.size == 1
            && it[0].balance == 12
        }
    }
}