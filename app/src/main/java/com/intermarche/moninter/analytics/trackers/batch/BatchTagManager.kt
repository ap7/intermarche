package com.intermarche.moninter.analytics.trackers.batch

import com.batch.android.Batch
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.utils.DivideOperatorHundred
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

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

    fun appLaunch() {
        sender.sendUserPushOptin()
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
     * Shopping
     * *********************************************/
    fun addToCartFromUniverse(
        universe: String,
        shelf: String,
        family: String,
        product: String,
        brand: String?
    ) {
    }

    fun addToCartFromSearch(product: String, brand: String?) {
    }

    fun addToCartFromShop(productName: String, productBrand: String?) {
    }

    /**
     *     id = "visited_store_name",
     * labelParam = TagParam.SHOP_NAME
     */
    fun shopVisited(shopName: String) {
    }

    fun showProspectus(prospectusName: String) {
    }

    fun loyaltyTermsConfirmed() {
    }

    fun universeVisited(universeName: String) {
    }

    fun shelfVisited(shelfName: String) {
    }

    fun familyVisited(familyName: String) {
    }

    fun quickViewVisited(productName: String, productBrand: String?) {
    }

    fun usedQuantityPicker() {
    }

    fun addToCartFromFavourites(productName: String) {
    }

    fun filterBrand(filterBrandName: String) {
    }

    fun filterCategory(filterCategoryName: String) {
    }

    fun filterCriteria(filterCriteriaName: String) {
    }

    fun filterPromo(filterPromoName: String) {
    }

    fun searchProduct() {
    }

    fun filterProducts() {
    }

    /* *********************************************
     * Checkout
     * *********************************************/

    fun orderRecap(nextDeliveryDate: LocalDate, nextDeliveryTime: LocalTime) {
        otherPageView("page_confirmation_commande")
    }

    fun scanFeedback() {
        otherPageView("scan_smart_conso")
    }

    /* *********************************************
     * Account
     * *********************************************/
    fun saveBillingAddress() = {}

    fun saveShippingAddress() = {}
    fun deleteShippingAddress() = {}
    fun saveUserEmail() = {}
    fun saveUserProfile() = {}
    fun saveUserPassword() = {}

    fun signupSuccessFromAccountCompletion() = {}

    fun signupSuccessFromCheckout() = {}

    fun favouriteQuickViewVisited(productName: String) {
    }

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

    fun updateLoyaltyInfos(infos: LoyaltyState.Infos?) {
        infos?.apply {
            sender.sendUsersCard(true)
            sender.sendUsersCardAmount((balance / DivideOperatorHundred).toInt())
            sender.sendUsersCardAmountTemp(
                ((balanceReset?.amount ?: 0) / DivideOperatorHundred).toInt()
            )
            sender.sendUsersCardVisits(visitsInProgress)
        } ?: kotlin.run {
            sender.resetLoyaltyAmount()
        }
    }

    /* *********************************************
     * Store
     * *********************************************/
    fun storeDetailView() = {}

    fun currentActiveStore() {
    }

    fun userChoseAStore() {
    }

    fun setBatchDoNotDisturbMode(isActivated: Boolean) {
        Batch.Messaging.setDoNotDisturbEnabled(isActivated)
    }
}
