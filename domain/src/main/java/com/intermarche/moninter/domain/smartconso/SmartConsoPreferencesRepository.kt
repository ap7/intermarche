package com.intermarche.moninter.domain.smartconso

import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import io.reactivex.Completable
import io.reactivex.Single

interface SmartConsoPreferencesRepository {

    /**
     * Fetch the answers of the user
     * Returns the answers from either the cache or the network,
     * and a boolean that represents a network failure, if there was any
     */
    fun getSmartConsoPreferencesResponse(
        accountId: String,
        questionnaireId: Int,
    ): Single<Pair<SmartConsoPreferences, Boolean>>

    fun insertNewAnswersInDb(
        synced: Boolean,
        items: List<SmartConsoPreferencesAnsweredValue>,
        accountId: String,
    ): Completable

    fun sendStoredSmartConsoPreferencesResponses(
        accountId: String,
        questionnaireId: Int,
    ): Single<Boolean>

    fun sendSmartConsoPreferencesResponse(
        accountId: String,
        questionnaireId: Int,
        questionnaireAnsweredValue: List<SmartConsoPreferencesAnsweredValue>,
    ): Single<SmartConsoPreferences>

    fun deletePreferences(accountId: String, questionnaireId: Int): Completable
    fun deleteSyncedPreferences(accountId: String)
}
