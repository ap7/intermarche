package com.intermarche.moninter.data.network.smartconso

import com.google.gson.GsonBuilder
import com.intermarche.moninter.data.network.account.score.ConsoMieuxPrefsFormJson
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireJson
import com.intermarche.moninter.data.network.account.score.toForm
import com.intermarche.moninter.data.network.account.score.toQuestionnaire
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.featureflipping.FORM_REMOTE_KEY
import com.intermarche.moninter.featureflipping.FORM_REMOTE_KEY_LEGACY
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.QUESTIONNAIRE_REMOTE_KEY
import io.reactivex.Single

class SmartConsoPreferencesQuestionnaireRepositoryImp(
    private val remoteConfigContract: RemoteConfigContract,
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

    override fun getForm(): Single<ConsoMieuxForm> {
        val firebaseKey = if (FeatureFlippingConfig.isConsomieuxDataLegacyEnabled()) {
            FORM_REMOTE_KEY_LEGACY
        } else {
            FORM_REMOTE_KEY
        }
        return remoteConfigContract.getRemoteConfigString(firebaseKey)
            .first("")
            .map {
                GsonBuilder().create()
                    .fromJson(it, ConsoMieuxPrefsFormJson::class.java)
            }
            .map {
                it.toForm()
            }
    }
}
