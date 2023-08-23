package com.intermarche.moninter.data.network.remoteconfig

import com.google.common.truth.Truth
import com.intermarche.moninter.data.incidents.IncidentsRepositoryImp
import com.intermarche.moninter.data.incidents.IncidentsRepositoryImp.Companion.globalIncidentHandledIdKey
import com.intermarche.moninter.data.incidents.IncidentsRepositoryImp.Companion.globalIncidentRefKey
import com.intermarche.moninter.data.incidents.toGlobalIncident
import com.intermarche.moninter.data.remotedatabase.RemoteDataBaseContract
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.incidents.GlobalIncident
import com.intermarche.moninter.domain.incidents.GlobalIncidentSeverity
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ALWAYS
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ONCE
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.INCIDENTS_KEY
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class IncidentsRepositoryImpTest {
    @Mock
    lateinit var remoteConfigContract: RemoteConfigContract

    @Mock
    lateinit var preferencesStorage: PreferencesStorage
    val gson = buildGson()

    @Mock
    lateinit var remoteDataBaseContract: RemoteDataBaseContract

    lateinit var repositoryImp: IncidentsRepositoryImp

    private val testDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    val testMapGlobalIncident: MutableSharedFlow<Map<*, *>?> = MutableSharedFlow(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    fun buildRepo(): IncidentsRepositoryImp {
        return IncidentsRepositoryImp(
            remoteConfigContract,
            preferencesStorage,
            gson,
            remoteDataBaseContract,
            testDispatcher,
        )
    }

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        given(remoteDataBaseContract.observeValue(globalIncidentRefKey)).willReturn(
            testMapGlobalIncident,
        )
        repositoryImp = buildRepo()
    }

    @Test
    fun should_get_no_incident_when_empty_from_remote_config() {
        given(remoteConfigContract.getRemoteConfigString(INCIDENTS_KEY)).willReturn(
            Observable.just(
                "",
            ),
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
                "[{\"frequency\":\"always\",\"type\":\"PEL\",\"status\":\"open\"}]",
            ),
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
                "[{\"frequency\":\"always\",\"type\":\"PEL\",\"status\":\"live\"}]",
            ),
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
                "[{\"frequency\":\"once\",\"type\":\"PEL\",\"status\":\"live\"}]",
            ),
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
                "[{\"frequency\":\"once\",\"type\":\"PEL\",\"status\":\"closed\"}]",
            ),
        )
        repositoryImp.getIncidentByType(PEL)
            .test()
            .assertNoErrors()
            .assertValue {
                it == Incident(frequency = ONCE, incidentsType = PEL, statusIncidents = CLOSED)
            }
    }

    @Test
    fun should_get_incident_from_data_snapshop() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        testMap["stores"] = listOf("01039")
        runTest {
            Truth.assertThat(testMap.toGlobalIncident()).isEqualTo(
                GlobalIncident(
                    message = "message",
                    severity = GlobalIncidentSeverity.CRITICAL,
                    title = null,
                    id = "1234",
                    specificStores = listOf("01039"),
                ),
            )
        }
    }

    @Test
    fun should_drop_incidents_when_message_is_blank() {
        val input = mapOf(
            "id" to "123",
            "devices" to listOf("ANDROID"),
            "message" to "",
            "severity" to "WARNING",
            "title" to "Test title",
            "stores" to listOf("store1", "store2"),
        )

        val globalIncident = input.toGlobalIncident()

        Truth.assertThat(globalIncident).isNull()
    }

    @Test
    fun should_get_incident_from_data_snapshop_when_stores_are_options() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        runTest {
            Truth.assertThat(testMap.toGlobalIncident()).isEqualTo(
                GlobalIncident(
                    message = "message",
                    severity = GlobalIncidentSeverity.CRITICAL,
                    title = null,
                    id = "1234",
                    specificStores = null,
                ),
            )
        }
    }

    @Test
    fun should_drop_incident_when_no_severity_data_snapshop() {
        val testMap = mutableMapOf<String, Any?>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["devices"] = mutableListOf("Android")
        runTest {
            Truth.assertThat(testMap.toGlobalIncident()).isNull()
        }
    }

    @Test
    fun should_drop_incident_when_no_message_data_snapshop() {
        val testMap = mutableMapOf<String, Any?>()
        testMap["id"] = "1234"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("Android")
        runTest {
            Truth.assertThat(testMap.toGlobalIncident()).isNull()
        }
    }

    @Test
    fun should_drop_incident_when_no_id_data_snapshop() {
        val testMap = mutableMapOf<String, Any?>()
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        runTest {
            Truth.assertThat(testMap.toGlobalIncident()).isNull()
        }
    }

    @Test
    fun should_drop_incident_from_data_snapshop_when_devices_not_have_Android() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("iOS")
        runTest {
            Truth.assertThat(testMap.toGlobalIncident()).isNull()
        }
    }

    @Test
    fun should_drop_incident_when_end_date_is_in_the_past() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        testMap["endDate"] = "2022-12-22T13:24:06.134Z"

        Truth.assertThat(testMap.toGlobalIncident()).isNull()
    }

    @Test
    fun should_accept_incident_when_end_date_is_in_the_future() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        testMap["endDate"] = "2050-12-26T13:24:06.134Z"

        Truth.assertThat(testMap.toGlobalIncident())
            .isEqualTo(
                GlobalIncident(
                    id = "1234",
                    message = "message",
                    severity = GlobalIncidentSeverity.CRITICAL,
                    specificStores = null,
                    title = null,
                ),
            )
    }

    @Test
    fun should_accept_incident_when_start_date_is_in_the_past() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        testMap["endDate"] = "2050-12-22T14:22:06.134Z"
        testMap["startDate"] = "2020-12-22T14:22:06.134Z"

        Truth.assertThat(testMap.toGlobalIncident())
            .isEqualTo(
                GlobalIncident(
                    id = "1234",
                    message = "message",
                    severity = GlobalIncidentSeverity.CRITICAL,
                    specificStores = null,
                    title = null,
                ),
            )
    }

    @Test
    fun should_drop_incident_when_start_date_is_in_the_futur() {
        val testMap = mutableMapOf<String, Any>()
        testMap["id"] = "1234"
        testMap["message"] = "message"
        testMap["severity"] = "CRITICAL"
        testMap["devices"] = mutableListOf("ANDROID")
        testMap["endDate"] = "2050-12-22T14:22:06.134Z"
        testMap["startDate"] = "2050-12-21T14:22:06.134Z"

        Truth.assertThat(testMap.toGlobalIncident())
            .isNull()
    }

    @Test
    fun should_accept_incident_not_seen_by_user() {
        runTest {
            val testMap = mutableMapOf<String, Any>()
            testMap["id"] = "1234"
            testMap["message"] = "message"
            testMap["severity"] = "CRITICAL"
            testMap["devices"] = mutableListOf("ANDROID")
            testMapGlobalIncident.emit(testMap)
            given(preferencesStorage.get(globalIncidentHandledIdKey)).willReturn("123")
            Truth.assertThat(buildRepo().globalIncident.firstOrNull()).isEqualTo(
                GlobalIncident(
                    id = "1234",
                    message = "message",
                    severity = GlobalIncidentSeverity.CRITICAL,
                    specificStores = null,
                    title = null,
                ),
            )
        }
    }

    @Test
    fun should_drop_incident_already_seen_by_user() {
        runTest {
            val testMap = mutableMapOf<String, Any>()
            testMap["id"] = "1234"
            testMap["message"] = "message"
            testMap["severity"] = "CRITICAL"
            testMap["devices"] = mutableListOf("ANDROID")
            testMapGlobalIncident.emit(testMap)
            given(preferencesStorage.get(globalIncidentHandledIdKey)).willReturn("1234")

            Truth.assertThat(buildRepo().globalIncident.firstOrNull()).isNull()
        }
    }
}
