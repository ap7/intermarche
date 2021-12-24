package com.intermarche.moninter.domain.smartconso

import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import io.reactivex.Completable
import io.reactivex.Single

interface SmartConsoPreferencesRepository {

    fun getSmartConsoPreferencesResponse(
        accountId: String,
        questionnaireId: Int
    ): Single<SmartConsoPreferences>

    fun insertNewAnswersInDb(
        synced: Boolean,
        items: List<SmartConsoPreferencesAnsweredValue>,
        accountId: String
    ): Completable

    fun sendStoredSmartConsoPreferencesResponses(
        accountId: String,
        questionnaireId: Int
    ): Single<Boolean>

    fun sendSmartConsoPreferencesResponse(
        accountId: String,
        questionnaireId: Int,
        questionnaireAnsweredValue: List<SmartConsoPreferencesAnsweredValue>
    ): Single<SmartConsoPreferences>

    fun deletePreferences(accountId: String, questionnaireId: Int): Completable
    fun deleteSyncedPreferences(accountId: String)
}
