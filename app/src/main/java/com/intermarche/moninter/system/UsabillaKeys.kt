package com.intermarche.moninter.system

import android.content.Context
import com.intermarche.moninter.feature_flipping.FeatureFlippingConfig
import com.usabilla.sdk.ubform.Usabilla


const val USABILLA_EVENT_ID_ADD_TO_CART_PRODUCT_SCORE_INNIT: String = "add_to_cart_product_score_innit"
const val USABILLA_EVENT_ID_ADD_TO_CART_PRODUCT_SCORE_INNIT_CUSTOM: String = "add_to_cart_product_score_innit_custom"
const val USABILLA_EVENT_BACK_QUESTIONNAIRE_SCORE_INNIT: String = "back_questionnaire_innit"

const val USABILLA_FORM_ID_SES_SURVEY = "5f3fac3cd2746374e260094b"

const val USABILLA_FORM_FEEDBACK_ISSUE_SES_SURVEY = "5f75954937010176bf327b4e"

const val USABILLA_FORM_50_PERCENT_ID_SES_SURVEY = "5f7594fa42a423747474fa4f"

const val USABILLA_FORM_100_PERCENT_ID_SES_SURVEY_A_WITH_50_PERCENT = "5f75952f3701017c85476d4c"
const val USABILLA_FORM_100_PERCENT_ID_SES_SURVEY_B_WITHOUT_50_PERCENT = "5f7c7b1106078158d7025c54"

object UsabillaKeysUtils {

    private var nextEventToBeSent: String? = null

    fun getQuestionnaireFeedbackKey(): String {
        return if (FeatureFlippingConfig.isSmartconso50percentEnabled()) {
            USABILLA_FORM_100_PERCENT_ID_SES_SURVEY_A_WITH_50_PERCENT
        } else {
            USABILLA_FORM_100_PERCENT_ID_SES_SURVEY_B_WITHOUT_50_PERCENT
        }
    }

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

