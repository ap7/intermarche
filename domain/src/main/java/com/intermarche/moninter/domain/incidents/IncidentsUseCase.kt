package com.intermarche.moninter.domain.incidents

import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ALWAYS
import com.intermarche.moninter.domain.incidents.IncidentsFrequency.ONCE
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.rx2.await

class IncidentsUseCase(
    private val repository: IncidentsRepository,
    val userStoresManager: UserStoresManager,
    // FIXME to move to repo with refacto getStore
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    val globalIncident: Flow<GlobalIncident?> = repository.globalIncident.map { globalIncident ->
        if (globalIncident != null) {
            if (!globalIncident.specificStores.isNullOrEmpty()) {
                runSuspendCatching {
                    val storeId = userStoresManager.getStoreOrError().await().id
                    if (globalIncident.specificStores?.contains(storeId) == true) globalIncident else null
                }.getOrNull()
            } else {
                globalIncident
            }
        } else {
            null
        }
    }.flowOn(backgroundDispatcher)

    suspend fun onUserActionGlobalIncident(globalIncident: GlobalIncident) {
        repository.setGlobalIncidentHandled(globalIncident.id)
    }

    fun fetchIncidentByType(type: IncidentsType): Single<Incident> {
        return repository.getIncidentByType(type)
            .map {
                when (it.statusIncidents) {
                    LIVE -> {
                        when (it.frequency) {
                            ALWAYS -> {
                                repository.setIncidentHandledByType(type)
                                it
                            }
                            ONCE -> {
                                if (!repository.isIncidentHandledByType(type)) {
                                    repository.setIncidentHandledByType(type)
                                    it
                                } else {
                                    throw Throwable("Incident already handled ")
                                }
                            }
                        }
                    }
                    CLOSED -> {
                        if (repository.isIncidentHandledByType(type)) {
                            repository.clearIncidentHandledByType(type)
                            it
                        } else {
                            throw Throwable("Incident already handled ")
                        }
                    }
                }
            }
    }
}
