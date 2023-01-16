package com.intermarche.moninter.domain.incidents

import io.reactivex.Single
import kotlinx.coroutines.flow.Flow

interface IncidentsRepository {
    fun getIncidentByType(type: IncidentsType): Single<Incident>
    fun isIncidentHandledByType(type: IncidentsType): Boolean
    fun setIncidentHandledByType(type: IncidentsType)
    fun clearIncidentHandledByType(type: IncidentsType)
    val globalIncident: Flow<GlobalIncident?>
    suspend fun setGlobalIncidentHandled(id: String)
}
