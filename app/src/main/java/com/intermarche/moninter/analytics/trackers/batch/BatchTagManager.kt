package com.intermarche.moninter.analytics.trackers.batch

import com.batch.android.Batch
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.domain.OnlinePreferences
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import timber.log.Timber

class BatchTagManager(private val sender: BatchTagSender, private val onlinePreferences: OnlinePreferences) {
    init {
        onlinePreferences.observeAccount()
                .subscribe({
                               Timber.d("Send SmartConso Optin")
                               it.value?.let {
                                   sender.sendSmartConsoOptin(it.optins?.smartConso ?: false)
                               } ?: kotlin.run {
                                   sender.sendSmartConsoOptin(null)
                               }
                           }, {

                           })
    }


    private val batchDebug = object : TagDebug<Pair<String, String>>() {
        override val debugger: String = "BATCH"
        override fun Pair<String, String>.format(): Pair<String, List<String>> = first to listOf(second)
    }

    fun getDebugger() = batchDebug

    fun appLaunch() {
        sender.sendUserPushOptin()
    }


    private fun otherPageView(pageName: String) {
        val id = "visited_page"
        batchDebug.addTag(id to pageName)
        return sender.logEvent(id = id , tagLabel = pageName)
    }

    /* *********************************************
     * Shopping
     * *********************************************/
    fun addToCartFromUniverse(universe: String, shelf: String, family: String, product: String, brand: String?) {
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


    /* *********************************************
     * Store
     * *********************************************/
    fun storeDetailView() = {}

    fun currentActiveStore() {
    }

    fun userChoseAStore() {
    }

    fun logout() {
        Batch.User.editor().setIdentifier(null).save()
    }

    fun setBatchDoNotDisturbMode(isActivated: Boolean) {
        Batch.Messaging.setDoNotDisturbEnabled(isActivated)
    }
}
