package com.intermarche.moninter.domain

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.incidents.GlobalIncident
import com.intermarche.moninter.domain.incidents.GlobalIncidentSeverity
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ALWAYS
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ONCE
import com.intermarche.moninter.domain.incidents.IncidentsRepository
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class IncidentUseCaseTest {
    @Mock
    lateinit var repository: IncidentsRepository

    @Mock
    lateinit var userStoresManager: UserStoresManager

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Test
    fun `test global incident flow with specific stores`() = runTest {
        // mock the IncidentsRepository
        val mockRepository = mock<IncidentsRepository>()
        given(mockRepository.globalIncident).willAnswer {
            flowOf(
                GlobalIncident(
                    id = "123",
                    specificStores = listOf("store1"),
                    message = "fake",
                    title = "",
                    severity = GlobalIncidentSeverity.WARNING,
                ),
            )

            // mock the UserStoresManager
            val mockUserStoresManager = mock<UserStoresManager>()
            given(mockUserStoresManager.getStoreOrError()).willReturn(
                Single.just(Data.store.copy(id = "store1")),
            )

            val useCase = IncidentsUseCase(mockRepository, mockUserStoresManager)

            // Subscribe to the global incident flow and assert the received value
            launch {
                useCase.globalIncident.collect {
                    Truth.assertThat(it).isNotNull()
                    Truth.assertThat(it).isEqualTo(
                        GlobalIncident(
                            id = "123",
                            specificStores = listOf("store1"),
                            message = "fake",
                            title = "",
                            severity = GlobalIncidentSeverity.WARNING,
                        ),
                    )
                }
            }
        }
    }

    @Test
    fun should_pass_incident_when_specifics_stores_empty() = runTest {
        // mock the IncidentsRepository
        val mockRepository = mock<IncidentsRepository>()
        given(mockRepository.globalIncident).willAnswer {
            flowOf(
                GlobalIncident(
                    id = "123",
                    specificStores = emptyList(),
                    message = "fake",
                    title = "",
                    severity = GlobalIncidentSeverity.WARNING,
                ),
            )

            // mock the UserStoresManager
            val mockUserStoresManager = mock<UserStoresManager>()
            given(mockUserStoresManager.getStoreOrError()).willReturn(
                Single.just(Data.store.copy(id = "store1")),
            )

            val useCase = IncidentsUseCase(mockRepository, mockUserStoresManager)

            // Subscribe to the global incident flow and assert the received value
            launch {
                useCase.globalIncident.collect {
                    Truth.assertThat(it).isNotNull()
                    Truth.assertThat(it).isEqualTo(
                        GlobalIncident(
                            id = "123",
                            specificStores = listOf("store1"),
                            message = "fake",
                            title = "",
                            severity = GlobalIncidentSeverity.WARNING,
                        ),
                    )
                }
            }
        }
    }

    @Test
    fun should_pass_incident_when_specifics_stores_null() = runTest {
        // mock the IncidentsRepository
        val mockRepository = mock<IncidentsRepository>()
        given(mockRepository.globalIncident).willAnswer {
            flowOf(
                GlobalIncident(
                    id = "123",
                    specificStores = null,
                    message = "fake",
                    title = "",
                    severity = GlobalIncidentSeverity.WARNING,
                ),
            )

            // mock the UserStoresManager
            val mockUserStoresManager = mock<UserStoresManager>()
            given(mockUserStoresManager.getStoreOrError()).willReturn(
                Single.just(Data.store.copy(id = "store1")),
            )

            val useCase = IncidentsUseCase(mockRepository, mockUserStoresManager)

            // Subscribe to the global incident flow and assert the received value
            launch {
                useCase.globalIncident.collect {
                    Truth.assertThat(it).isNotNull()
                    Truth.assertThat(it).isEqualTo(
                        GlobalIncident(
                            id = "123",
                            specificStores = listOf("store1"),
                            message = "fake",
                            title = "",
                            severity = GlobalIncidentSeverity.WARNING,
                        ),
                    )
                }
            }
        }
    }

    @Test
    fun should_drop_global_incident_when_store_is_not_concerned() = runTest {
        // mock the IncidentsRepository
        val mockRepository = mock<IncidentsRepository>()
        given(mockRepository.globalIncident).willAnswer {
            flowOf(
                GlobalIncident(
                    id = "123",
                    specificStores = listOf("store1"),
                    message = "fake",
                    title = "",
                    severity = GlobalIncidentSeverity.WARNING,
                ),
            )

            // mock the UserStoresManager
            val mockUserStoresManager = mock<UserStoresManager>()
            given(mockUserStoresManager.getStoreOrError()).willReturn(
                Single.just(Data.store.copy(id = "store2")),
            )

            val useCase = IncidentsUseCase(mockRepository, mockUserStoresManager)

            // Subscribe to the global incident flow and assert the received value
            launch {
                useCase.globalIncident.collect {
                    Truth.assertThat(it).isNull()
                }
            }
        }
    }

    @Test
    fun `test onUserActionGlobalIncident`() = runTest {
        // mock the IncidentsRepository
        val mockRepository = mock(IncidentsRepository::class.java)

        val useCase = IncidentsUseCase(mockRepository, mock(UserStoresManager::class.java))

        // Call the onUserActionGlobalIncident method
        useCase.onUserActionGlobalIncident(
            GlobalIncident(
                id = "123",
                specificStores = listOf("store1"),
                message = "fake",
                title = "",
                severity = GlobalIncidentSeverity.WARNING,
            ),
        )

        // Verify that the setGlobalIncidentHandled method of the mock repository was called with the correct argument
        Mockito.verify(mockRepository).setGlobalIncidentHandled(eq("123"))
    }

    @Test
    fun should_get_incident_when_freqency_always() {
        // given
        given(repository.getIncidentByType(PEL)).willReturn(
            Single.just(
                Incident(
                    frequency = ALWAYS,
                    statusIncidents = LIVE,
                    incidentsType = PEL,
                ),
            ),
        )
        val useCase = IncidentsUseCase(repository, userStoresManager = userStoresManager)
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
                    incidentsType = PEL,
                ),
            ),
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(false)
        val useCase = IncidentsUseCase(repository, userStoresManager)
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
                    incidentsType = PEL,
                ),
            ),
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(true)
        val useCase = IncidentsUseCase(repository, userStoresManager)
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
                    incidentsType = PEL,
                ),
            ),
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(true)
        val useCase = IncidentsUseCase(repository, userStoresManager)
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
                    incidentsType = PEL,
                ),
            ),
        )
        given(repository.isIncidentHandledByType(PEL)).willReturn(false)
        val useCase = IncidentsUseCase(repository, userStoresManager)
        useCase.fetchIncidentByType(PEL).test()
            .assertError {
                Mockito.verify(repository, never()).clearIncidentHandledByType(eq(PEL))
                true
            }
    }
}
