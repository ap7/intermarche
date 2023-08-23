package com.intermarche.moninter.domain.incidents

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito

class IncidentsUseCaseTest {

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
}
