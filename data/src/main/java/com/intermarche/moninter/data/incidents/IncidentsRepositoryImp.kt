package com.intermarche.moninter.data.incidents

import com.google.gson.Gson
import com.intermarche.moninter.data.network.remoteconfig.RemoteConfigApi
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsRepository
import com.intermarche.moninter.domain.incidents.IncidentsType
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.INCIDENTS_KEY
import io.reactivex.Observable
import io.reactivex.Single

class IncidentsRepositoryImp(private val remoteConfigApi: RemoteConfigContract, private val preferencesStorage: PreferencesStorage, private val gson: Gson) : IncidentsRepository {
    override fun getIncidentByType(type: IncidentsType): Single<Incident> {
        return remoteConfigApi.getRemoteConfigString(INCIDENTS_KEY)
                .map { json ->
                    gson.fromJson(json, Array<IncidentJson>::class.java).toList()
                }
                .map { list ->
                    list.map { it.toDomain() }
                }
                .flatMap {
                    Observable.fromIterable(it)
                }
                .filter {
                    it.incidentsType == type
                }
                .firstOrError()


    }

    override fun isIncidentHandledByType(type: IncidentsType): Boolean {
        return preferencesStorage.getBoolean(getSharedPreferencesKey(type))
    }

    override fun setIncidentHandledByType(type: IncidentsType) {
        preferencesStorage.save(getSharedPreferencesKey(type), true)
    }

    override fun clearIncidentHandledByType(type: IncidentsType) {
        preferencesStorage.remove(getSharedPreferencesKey(type))
    }

    private fun getSharedPreferencesKey(type: IncidentsType): String = "Incidents_${type}"
}