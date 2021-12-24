package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ALWAYS
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ONCE
import com.intermarche.moninter.domain.incidents.IncidentsRepository
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)

class IncidentUseCaseTest {
    @Mock
    lateinit var repository: IncidentsRepository

    @Test
    fun should_get_incident_when_freqency_always() {
        // given
        given(repository.getIncidentByType(PEL)).willReturn(
            Single.just(
                Incident(
                    frequency = ALWAYS,
                    statusIncidents = LIVE,
                    incidentsType = PEL
                )
            )
        )
        val useCase = IncidentsUseCase(repository)
        useCase.fetchIncidentByType(PEL).test()
            .assertNoErrors()
            .assertValue {
                Mockito.verify(repository).setIncidentHandledByType(eq(PEL))
                it.statusIncidents == LIVE &&
                    it.frequency == ALWAYS &&
                    it.incidentsType == PEL
            }
    }

    @Test
    fun should_get_incident_when_frequency_once_and_not_displayed() {
        // given
        given(repository.getIncidentByType(PEL)).willReturn(
            Single.just(
                Incident(
                    frequency = ONCE,
                    statusIncidents = LIVE,
                    incidentsType = PEL
                )
            )
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(false)
        val useCase = IncidentsUseCase(repository)
        useCase.fetchIncidentByType(PEL).test()
            .assertNoErrors()
            .assertValue {
                Mockito.verify(repository).setIncidentHandledByType(eq(PEL))
                it.statusIncidents == LIVE &&
                    it.frequency == ONCE &&
                    it.incidentsType == PEL
            }
    }

    @Test
    fun should_get_error_when_frequency_once_and_displayed() {
        // given
        given(repository.getIncidentByType(PEL)).willReturn(
            Single.just(
                Incident(
                    frequency = ONCE,
                    statusIncidents = LIVE,
                    incidentsType = PEL
                )
            )
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(true)
        val useCase = IncidentsUseCase(repository)
        useCase.fetchIncidentByType(PEL).test()
            .assertError {
                Mockito.verify(repository, never()).setIncidentHandledByType(eq(PEL))

                true
            }
    }

    @Test
    fun should_get_incident_closed_when_incident_displayed() {
        // given
        given(repository.getIncidentByType(PEL)).willReturn(
            Single.just(
                Incident(
                    frequency = ALWAYS,
                    statusIncidents = CLOSED,
                    incidentsType = PEL
                )
            )
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(true)
        val useCase = IncidentsUseCase(repository)
        useCase.fetchIncidentByType(PEL).test()
            .assertNoErrors()
            .assertValue {
                Mockito.verify(repository).clearIncidentHandledByType(eq(PEL))
                it.statusIncidents == CLOSED &&
                    it.incidentsType == PEL
            }
    }

    @Test
    fun should_get_incident_closed_error_when_incident_not_displayed() {
        // given
        given(repository.getIncidentByType(PEL)).willReturn(
            Single.just(
                Incident(
                    frequency = ALWAYS,
                    statusIncidents = CLOSED,
                    incidentsType = PEL
                )
            )
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(false)
        val useCase = IncidentsUseCase(repository)
        useCase.fetchIncidentByType(PEL).test()
            .assertError {
                Mockito.verify(repository, never()).clearIncidentHandledByType(eq(PEL))
                true
            }
    }
}
