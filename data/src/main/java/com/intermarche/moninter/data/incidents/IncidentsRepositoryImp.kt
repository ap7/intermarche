package com.intermarche.moninter.data.incidents

import androidx.annotation.VisibleForTesting
import com.google.gson.Gson
import com.intermarche.moninter.data.remotedatabase.RemoteDataBaseContract
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.incidents.GlobalIncident
import com.intermarche.moninter.domain.incidents.GlobalIncidentSeverity
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsRepository
import com.intermarche.moninter.domain.incidents.IncidentsType
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.INCIDENTS_KEY
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.runSuspendCatching
import com.intermarche.moninter.utils.toCalendar
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class IncidentsRepositoryImp(
    private val remoteConfigApi: RemoteConfigContract,
    private val preferencesStorage: PreferencesStorage,
    private val gson: Gson,
    remoteDatabase: RemoteDataBaseContract,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : IncidentsRepository {

    companion object {
        @VisibleForTesting
        const val globalIncidentHandledIdKey = "GLOBAL_INCIDENT_HANDLED_KEY"
        const val globalIncidentRefKey = "incidents"
    }

    override val globalIncident: Flow<GlobalIncident?> =
        remoteDatabase.observeValue(globalIncidentRefKey).map { dataSnapshot ->
            dataSnapshot?.toGlobalIncident()?.let {
                if (isGlobalIncidentUserHandled(it.id)) null else it
            }
        }.catch {
            Timber.e(it.toString())
            emit(null)
        }.flowOn(Dispatchers.IO)

    override fun getIncidentByType(type: IncidentsType): Single<Incident> {
        return remoteConfigApi.getRemoteConfigString(INCIDENTS_KEY).map { json ->
            gson.fromJson(json, Array<IncidentJson>::class.java).toList()
        }.map { list ->
            list.map { it.toDomain() }
        }.flatMap {
            Observable.fromIterable(it)
        }.filter {
            it.incidentsType == type
        }.firstOrError()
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

    private fun isGlobalIncidentUserHandled(id: String): Boolean {
        return preferencesStorage.get(globalIncidentHandledIdKey)?.let {
            it == id
        } ?: false
    }

    override suspend fun setGlobalIncidentHandled(id: String) {
        withContext(backgroundDispatcher) {
            preferencesStorage.save(globalIncidentHandledIdKey, id)
        }
    }

    private fun getSharedPreferencesKey(type: IncidentsType): String = "Incidents_$type"
}

@Suppress("ReturnCount")
fun Map<*, *>.toGlobalIncident(): GlobalIncident? {
    return runSuspendCatching {
        val id = (this["id"] as? String) ?: return null
        val frontAffected = (this["devices"] as List<*>)
        val description = this["message"] as String
        val severity = GlobalIncidentSeverity.valueOf(this["severity"] as String)
        val endDate = (this["endDate"] as? String)
        if (endDate != null && endDate.isNotBlank() && ZonedDateTime.parse(endDate)
                .toCalendar().before(now().toCalendar())
        ) {
            return null
        }

        val startDate = this["startDate"] as? String

        if (startDate != null && startDate.isNotBlank() && ZonedDateTime.parse(startDate)
                .toCalendar()
                .after(ZonedDateTime.now().toCalendar())
        ) {
            return null
        }

        if (frontAffected.filterIsInstance<String>().map { it.uppercase() }.contains("ANDROID") &&
            description.isNotBlank()
        ) {
            GlobalIncident(
                message = description,
                id = id,
                severity = severity,
                title = this["title"] as? String,
                specificStores = (this["stores"] as? List<*>)?.filterIsInstance(String::class.java),
            )
        } else {
            null
        }
    }.getOrNull()
}
