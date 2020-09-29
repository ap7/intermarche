package com.intermarche.moninter.analytics.trackers.batch

import com.batch.android.Batch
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

    fun appLaunch() {
        sender.sendUserPushOptin()
    }


    private fun otherPageView(pageName: String) = sender.logEvent(id = "visited_page", tagLabel = pageName)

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
