package com.intermarche.moninter.analytics.trackers.batch

import com.batch.android.Batch
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.data.batch.BatchTagSender
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.utils.DivideOperatorHundred

@Suppress("TooManyFunctions")
class BatchTagManager(private val sender: BatchTagSender) {

    fun sendSmartConsoOptin(optin: Boolean?) {
        optin?.let {
            sender.sendSmartConsoOptin(optin)
        } ?: kotlin.run {
            sender.sendSmartConsoOptin(null)
        }
    }

    private val batchDebug = object : TagDebug<Pair<String, String>>() {
        override val debugger: String = "BATCH"
        override fun Pair<String, String>.format(): Pair<String, List<String>> =
            first to listOf(second)
    }

    fun getDebugger() = batchDebug

    fun appLaunch(isNotificationEnabled: Boolean) {
        sender.sendUserPushOptin(isNotificationEnabled)
    }

    fun resetAppData() {
        sender.resetAppData()
    }

    private fun otherPageView(pageName: String) {
        val id = "visited_page"
        batchDebug.addTag(id to pageName)
        return sender.logEvent(id = id, tagLabel = pageName)
    }

    /* *********************************************
     * Checkout
     * *********************************************/

    fun orderRecap() {
        otherPageView("page_confirmation_commande")
    }

    fun scanFeedback() {
        otherPageView("scan_smart_conso")
    }

    /* *********************************************
     * Account
     * *********************************************/

    fun sendStickersBalance(stickersBalance: StickersBalance) {
        val id = buildStickersId(stickersBalance)
        val value = stickersBalance.balance.toString()
        BatchTagSender.saveAttribute(id, value)
    }

    fun removeStickersBalance(stickersBalance: StickersBalance) {
        val id = buildStickersId(stickersBalance)
        BatchTagSender.removeAttribute(id)
    }

    private fun buildStickersId(stickersBalance: StickersBalance) =
        "fid_stickers_nb_${stickersBalance.code.lowercase()}"

    @Suppress("MagicNumber")
    fun updateLoyaltyInfos(infos: LoyaltyState.Infos?) {
        infos?.apply {
            sender.sendUsersCard(true)
            sender.sendUsersCardAmount((balance / DivideOperatorHundred))
            sender.sendUsersCardAmountTemp(
                ((balanceReset?.amount ?: 0) / DivideOperatorHundred),
            )
            sender.sendUsersCardVisits(visitsInProgress)
        } ?: kotlin.run {
            sender.resetLoyaltyAmount()
        }
    }

    fun updateConsoMieuxInfos(nbQuestions: Int, finished: Boolean) {
        sender.sendUserQuestionsAnswered(nbQuestions)
        sender.sendUserQuestionsFinished(finished)
    }

    /* *********************************************
     * Store
     * *********************************************/

    fun setBatchDoNotDisturbMode(isActivated: Boolean) {
        Batch.Messaging.setDoNotDisturbEnabled(isActivated)
    }
}
