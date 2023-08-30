package com.intermarche.moninter.core.analytics.data.batch

import android.location.Location
import com.batch.android.Batch
import com.intermarche.moninter.core.analytics.BuildConfig
import com.intermarche.moninter.toSlugify
import com.intermarche.moninter.utils.toDate
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Date

@Suppress("TooManyFunctions")
class BatchTagSender {
    companion object {
        const val BATCH_PUSH_OPTIN = "is_optin_push"
        const val BATCH_ECOM_ATTRIBUTE_NAME = "magasin_ecommerce"
        const val BATCH_SMART_CONSO_IN = "consentement_smartconso"
        const val BATCH_RC_ID = "rc_id"
        const val BATCH_USER_LOGGED_IN = "utilisateur_connecte"
        const val BATCH_USER_LAST_ORDER_DATE = "date_derniere_commande"
        const val BATCH_ORDERS_IN_MONTH = "nb_commandes_mois"
        const val BATCH_FORM_CONSOMIEUX_QUESTIONS = "nb_question_smartconso"
        const val BATCH_CHOSEN_STORE_ID = "id_magasin_choisi"
        const val BATCH_USER_FIRSTNAME = "prenom"
        const val BATCH_USER_BIRTHDATE = "date_anniversaire"
        const val BATCH_USER_LOYALTY_CARD = "a_carte_fidelite"
        const val BATCH_FORM_CONSOMIEUX_FILLED = "question_conso_complet"
        const val BATCH_USER_LOYALTY_AMOUNT = "montant_solde"
        const val BATCH_USER_LOYALTY_AMOUNT_TEMP = "montant_fin_validite_solde"
        const val BATCH_USER_LOYALTY_VISITS = "nbe_visite_pour_bonus"

        @Suppress("TooGenericExceptionCaught")
        fun saveAttribute(
            attributeId: String,
            value: Any,
        ) {
            if (BuildConfig.DEBUG) {
                Timber.d("Saving Batch attribute [$attributeId]=[$value]")
            }

            try {
                Batch.User.editor().apply {
                    when (value) {
                        is Boolean -> setAttribute(attributeId, value)
                        is String -> setAttribute(attributeId, value)
                        is Int -> setAttribute(attributeId, value.toLong())
                        is Double -> setAttribute(attributeId, value)
                        is Long -> setAttribute(attributeId, value)
                        is Date -> setAttribute(attributeId, value)
                        is LocalDate -> setAttribute(attributeId, value.toDate())
                        is ZonedDateTime -> setAttribute(attributeId, value.toDate())
                    }
                }.save()
            } catch (e: Exception) {
                Timber.e(e, "Error while parsing tagParam value for Batch")
            }
        }

        fun removeAttribute(attributeId: String) {
            Batch.User.editor().removeAttribute(attributeId).save()
        }
    }

    fun resetAppData() {
        val attributesList = listOf(
            BATCH_RC_ID,
            BATCH_USER_LAST_ORDER_DATE,
            BATCH_ORDERS_IN_MONTH,
            BATCH_USER_FIRSTNAME,
            BATCH_USER_BIRTHDATE,
            BATCH_USER_LOYALTY_AMOUNT,
            BATCH_USER_LOYALTY_VISITS,
            BATCH_USER_LOYALTY_AMOUNT_TEMP,
        )
        attributesList.forEach {
            removeAttribute(it)
        }
    }

    fun sendUserPushOptin(isNotificationEnabled: Boolean) {
        saveAttribute(BATCH_PUSH_OPTIN, isNotificationEnabled)
    }

    fun sendSmartConsoOptin(isOptin: Boolean?) {
        isOptin?.let {
            saveAttribute(BATCH_SMART_CONSO_IN, isOptin)
        } ?: Batch.User.editor().removeAttribute(BATCH_SMART_CONSO_IN).save()
    }

    fun sendClientIdentifier(rcuId: String) {
        Batch.User.editor().setIdentifier(rcuId).save()
    }

    fun sendRcId(rcId: String) {
        saveAttribute(BATCH_RC_ID, rcId)
    }

    fun sendUserIsLoggedIn(isLoggedIn: Boolean) {
        saveAttribute(BATCH_USER_LOGGED_IN, isLoggedIn)
    }

    fun sendUserLastOrderDate(date: Date) {
        saveAttribute(BATCH_USER_LAST_ORDER_DATE, date)
    }

    fun sendUserOrdersInMonth(number: Int) {
        saveAttribute(BATCH_ORDERS_IN_MONTH, number)
    }

    fun sendUserQuestionsAnswered(number: Int) {
        saveAttribute(BATCH_FORM_CONSOMIEUX_QUESTIONS, number)
    }

    fun sendUserQuestionsFinished(finished: Boolean) {
        saveAttribute(BATCH_FORM_CONSOMIEUX_FILLED, finished)
    }

    fun sendUserChosenStoreId(storeId: String) {
        saveAttribute(BATCH_CHOSEN_STORE_ID, storeId)
    }

    fun sendUserFirstname(firstname: String) {
        saveAttribute(BATCH_USER_FIRSTNAME, firstname)
    }

    fun sendUsersBirthdate(date: Date) {
        saveAttribute(BATCH_USER_BIRTHDATE, date)
    }

    fun sendUsersCard(card: Boolean) {
        saveAttribute(BATCH_USER_LOYALTY_CARD, card)
    }

    fun sendUsersCardAmount(amount: Double) {
        saveAttribute(BATCH_USER_LOYALTY_AMOUNT, amount)
    }

    fun sendUsersCardVisits(visits: Int) {
        saveAttribute(BATCH_USER_LOYALTY_VISITS, visits)
    }

    fun sendUsersCardAmountTemp(amountTemp: Double) {
        saveAttribute(BATCH_USER_LOYALTY_AMOUNT_TEMP, amountTemp)
    }

    fun resetLoyaltyAmount() {
        val attributesList = listOf(
            BATCH_USER_LOYALTY_CARD,
            BATCH_USER_LOYALTY_AMOUNT,
            BATCH_USER_LOYALTY_VISITS,
            BATCH_USER_LOYALTY_AMOUNT_TEMP,
        )
        attributesList.forEach {
            removeAttribute(it)
        }
    }

    /**
     * Save a tag (a string attribute to be saved into a collection)
     */
    fun saveTag(attributeId: String, value: String) {
        if (BuildConfig.DEBUG) {
            Timber.d("Adding Batch tag attr [$attributeId]=[$value]")
        }

        Batch.User.editor()
            .addTag(attributeId, value)
            .save()
    }

    /**
     * Log an event
     */
    fun logEvent(id: String, tagLabel: String? = null) {
        val label = tagLabel?.toSlugify(false)

        if (BuildConfig.DEBUG) {
            Timber.d("Logging Batch event [$id] with label='$label'")
        }

        Batch.User.trackEvent(id, label)
    }

    fun tagGeolocation(location: Location) {
        Timber.d("Logging batch location $location")
        Batch.User.trackLocation(location)
    }
}
