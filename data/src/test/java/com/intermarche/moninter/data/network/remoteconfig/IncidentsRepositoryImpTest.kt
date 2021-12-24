package com.intermarche.moninter.data.network.remoteconfig

import com.intermarche.moninter.data.incidents.IncidentsRepositoryImp
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ALWAYS
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ONCE
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.INCIDENTS_KEY
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)

class IncidentsRepositoryImpTest {
    @Mock
    lateinit var remoteConfigContract: RemoteConfigContract

    @Mock
    lateinit var preferencesStorage: PreferencesStorage
    val gson = buildGson()

    lateinit var repositoryImp: IncidentsRepositoryImp

    @Before
    fun setup() {
        repositoryImp = IncidentsRepositoryImp(remoteConfigContract, preferencesStorage, gson)
    }

    @Test
    fun should_get_no_incident_when_empty_from_remote_config() {
        given(remoteConfigContract.getRemoteConfigString(INCIDENTS_KEY)).willReturn(
            Observable.just(
                ""
            )
        )
        repositoryImp.getIncidentByType(PEL)
            .test()
            .assertError {
                true
            }
    }

    @Test
    fun should_get_no_incident_when_not_formated_data_from_remote_config() {
        given(remoteConfigContract.getRemoteConfigString(INCIDENTS_KEY)).willReturn(
            Observable.just(
                "[{\"frequency\":\"always\",\"type\":\"PEL\",\"status\":\"open\"}]"
            )
        )
        repositoryImp.getIncidentByType(PEL)
            .test()
            .assertError {
                it is NoSuchElementException
            }
    }

    @Test
    fun should_get_incident_when_formated_data_from_remote_config() {
        given(remoteConfigContract.getRemoteConfigString(INCIDENTS_KEY)).willReturn(
            Observable.just(
                "[{\"frequency\":\"always\",\"type\":\"PEL\",\"status\":\"live\"}]"
            )
        )
        repositoryImp.getIncidentByType(PEL)
            .test()
            .assertNoErrors()
            .assertValue {
                it == Incident(frequency = ALWAYS, incidentsType = PEL, statusIncidents = LIVE)
            }
    }

    @Test
    fun should_get_incident_when_formated_data_from_remote_config_2() {
        given(remoteConfigContract.getRemoteConfigString(INCIDENTS_KEY)).willReturn(
            Observable.just(
                "[{\"frequency\":\"once\",\"type\":\"PEL\",\"status\":\"live\"}]"
            )
        )
        repositoryImp.getIncidentByType(PEL)
            .test()
            .assertNoErrors()
            .assertValue {
                it == Incident(frequency = ONCE, incidentsType = PEL, statusIncidents = LIVE)
            }
    }

    @Test
    fun should_get_incident_when_formated_data_from_remote_config_3() {
        given(remoteConfigContract.getRemoteConfigString(INCIDENTS_KEY)).willReturn(
            Observable.just(
                "[{\"frequency\":\"once\",\"type\":\"PEL\",\"status\":\"closed\"}]"
            )
        )
        repositoryImp.getIncidentByType(PEL)
            .test()
            .assertNoErrors()
            .assertValue {
                it == Incident(frequency = ONCE, incidentsType = PEL, statusIncidents = CLOSED)
            }
    }
}
