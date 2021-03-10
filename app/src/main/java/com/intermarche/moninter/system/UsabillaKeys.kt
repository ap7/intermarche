package com.intermarche.moninter.system

import android.content.Context
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.usabilla.sdk.ubform.Usabilla

const val USABILLA_EVENT_ID_ADD_TO_CART_PRODUCT_SCORE_INNIT: String = "add_to_cart_product_score_innit"
const val USABILLA_EVENT_ID_ADD_TO_CART_PRODUCT_SCORE_INNIT_CUSTOM: String = "add_to_cart_product_score_innit_custom"
const val USABILLA_EVENT_BACK_QUESTIONNAIRE_SCORE_INNIT: String = "back_questionnaire_innit"
const val USABILLA_EVENT_END_QUESTIONNAIRE: String = "fin_questionnaire"

const val USABILLA_FORM_CLICK_PRODUCT_UNAVAILABLE: String = "602a98c1db7a9040ad7ed46b"
const val USABILLA_FORM_CLICK_PRODUCT_NO_STOCK: String = "602e2f76c91e021a9c4eb03e"

const val USABILLA_FORM_ID_SES_SURVEY = "5f3fac3cd2746374e260094b"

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

