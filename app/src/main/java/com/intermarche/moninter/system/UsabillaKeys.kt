package com.intermarche.moninter.system

import android.content.Context
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.usabilla.sdk.ubform.Usabilla

const val USABILLA_EVENT_BACK_QUESTIONNAIRE_SCORE_INNIT: String = "back_questionnaire_innit"

const val USABILLA_FORM_ID_SES_SURVEY = "5f3fac3cd2746374e260094b"
const val USABILLA_FORM_ID_BILANCONSO = "61378e7c750f7a5ac150f25e"

const val USABILLA_FORM_ID_SCAN_INNIT = "61379200b9777c5b4b4fe846"

const val USABILLA_FORM_FEEDBACK_ISSUE_SES_SURVEY = "5f75954937010176bf327b4e"

object UsabillaKeysUtils {

    private var nextEventToBeSent: String? = null

    fun prepareNextEventToBeSent(value: String) {
        nextEventToBeSent = value
    }

    fun displayUsabillaEventIfNeeded(context: Context) {
        nextEventToBeSent?.let {
            if (FeatureFlippingConfig.isUsabillaIdEnabled()) {
                Usabilla.sendEvent(context, it)
                nextEventToBeSent = null
            }
        }
    }
}

