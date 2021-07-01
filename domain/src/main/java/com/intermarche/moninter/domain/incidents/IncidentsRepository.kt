package com.intermarche.moninter.domain.incidents

import io.reactivex.Single

interface IncidentsRepository {
    fun getIncidentByType(type: IncidentsType): Single<Incident>
    fun isIncidentHandledByType(type: IncidentsType): Boolean
    fun setIncidentHandledByType(type: IncidentsType)
    fun clearIncidentHandledByType(type: IncidentsType)
}


