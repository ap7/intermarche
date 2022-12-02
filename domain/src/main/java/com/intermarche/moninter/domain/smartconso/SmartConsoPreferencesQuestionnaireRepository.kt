package com.intermarche.moninter.domain.smartconso

import com.intermarche.moninter.domain.score.ConsoMieuxForm
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import io.reactivex.Single

interface SmartConsoPreferencesQuestionnaireRepository {
    fun getQuestionnaire(): Single<SmartConsoPreferencesQuestionnaire>
    fun getForm(): Single<ConsoMieuxForm>
}
