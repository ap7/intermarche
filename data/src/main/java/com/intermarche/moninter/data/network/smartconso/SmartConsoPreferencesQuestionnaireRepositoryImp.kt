package com.intermarche.moninter.data.network.smartconso

import com.google.gson.GsonBuilder
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireJson
import com.intermarche.moninter.data.network.account.score.toQuestionnaire
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.featureflipping.QUESTIONNAIRE_REMOTE_KEY
import io.reactivex.Single

class SmartConsoPreferencesQuestionnaireRepositoryImp(
    private val remoteConfigContract: RemoteConfigContract
) :
    SmartConsoPreferencesQuestionnaireRepository {
    override fun getQuestionnaire(): Single<SmartConsoPreferencesQuestionnaire> {
        return remoteConfigContract.getRemoteConfigString(QUESTIONNAIRE_REMOTE_KEY)
            .first("")
            .map {
                GsonBuilder().create()
                    .fromJson(it, SmartConsoPreferencesQuestionnaireJson::class.java)
            }
            .map {
                it.toQuestionnaire()
            }
    }
}
