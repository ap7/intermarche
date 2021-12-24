package com.intermarche.moninter.data.network.smartconso

import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireAnsweredJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SmartConsoPreferencesApi {
    @GET("{accountId}/questionnaires/{questionnaireId}/preferences")
    fun getSmartConsoPreferences(
        @Path("accountId") accountId: String,
        @Path("questionnaireId") questionnaireId: Int
    ): Single<SmartConsoPreferencesQuestionnaireAnsweredJson>

    @POST("{accountId}/preferences")
    fun sendSmartConsoPreferences(
        @Path("accountId") accountId: String,
        @Body preferences: SmartConsoPreferencesQuestionnaireAnsweredJson
    ): Single<SmartConsoPreferencesQuestionnaireAnsweredJson>

    @DELETE("{accountId}/questionnaires/{questionnaireId}/preferences")
    fun deletSmartConsoPreferences(
        @Path("accountId") accountId: String,
        @Path("questionnaireId") questionnaireId: Int
    ): Completable
}
