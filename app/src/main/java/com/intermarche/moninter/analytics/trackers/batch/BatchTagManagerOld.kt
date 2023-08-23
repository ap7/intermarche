package com.intermarche.moninter.analytics.trackers.batch

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.data.tag.BatchTagSender.Companion.saveAttribute
import com.intermarche.moninter.domain.utils.LocationSource
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import timber.log.Timber

class BatchTagManagerOld(
    private val sender: BatchTagSender,
    private val tagContext: TagContext,
    private val locationSource: LocationSource,
) {

    /* *********************************************
     * Common events (used on multiple tags)
     * *********************************************/
    private val accountChangedEvent = sender.logEvent(id = "saved_account_change")

    private fun otherPageView(pageName: String) =
        sender.logEvent(id = "visited_page", tagLabel = pageName)

    fun appLaunch() {
        locationSource
            .observeRawLocation()
            .subscribe(
                { sender.tagGeolocation(it) },
                Timber::w,
            )
        sender.logEvent(id = "app_launched")
    }

    /* *********************************************
     * Shopping
     * *********************************************/
    fun addToCartFromUniverse(
        universe: String,
        shelf: String,
        family: String,
        product: String,
        brand: String?,
    ) {
        sender.logEvent(
            id = "add_to_cart_univers",
            tagLabel = universe,
        )
        sender.logEvent(
            id = "add_to_cart_rayon",
            tagLabel = shelf,
        )
        sender.logEvent(
            id = "add_to_cart_family",
            tagLabel = family,
        )
        sender.logEvent(
            id = "add_to_cart_product",
            tagLabel = product,
        )
        sender.logEvent(
            id = "add_to_cart_brand",
            tagLabel = brand,
        )
        sender.logEvent(
            id = "add_to_cart_source",
            tagLabel = "navigation",
        )
    }

    fun addToCartFromSearch(product: String, brand: String?) {
        sender.logEvent(
            id = "add_to_cart_product",
            tagLabel = product,
        )
        sender.logEvent(
            id = "add_to_cart_brand",
            tagLabel = brand,
        )
        sender.logEvent(
            id = "add_to_cart_source",
            tagLabel = "recherche",
        )
    }

    fun addToCartFromShop(productName: String, productBrand: String?) {
        sender.logEvent(
            id = "add_to_cart_product",
            tagLabel = productName,
        )
        sender.logEvent(
            id = "add_to_cart_brand",
            tagLabel = productBrand,
        )
        sender.logEvent(
            id = "add_to_cart_source",
            tagLabel = "boutique",
        )
    }

    /**
     *     id = "visited_store_name",
     * labelParam = TagParam.SHOP_NAME
     */
    fun shopVisited(shopName: String) {
        sender.logEvent(
            id = "visited_store_name",
            tagLabel = shopName,
        )
    }

    fun showProspectus(prospectusName: String) {
        sender.logEvent(
            id = "selected_flyer",
            tagLabel = prospectusName,
        )
    }

    fun loyaltyTermsConfirmed() {
        sender.logEvent(id = "loyalty_terms_confirmed")
    }

    fun universeVisited(universeName: String) {
        sender.logEvent(
            id = "visited_univers",
            tagLabel = universeName,
        )
    }

    fun shelfVisited(shelfName: String) {
        sender.logEvent(
            id = "visited_rayon",
            tagLabel = shelfName,
        )
    }

    fun familyVisited(familyName: String) {
        sender.logEvent(
            id = "visited_family",
            tagLabel = familyName,
        )
    }

    fun quickViewVisited(productName: String, productBrand: String?) {
        sender.logEvent(
            id = "visited_product",
            tagLabel = productName,
        )
        sender.logEvent(
            id = "visited_product_brand",
            tagLabel = productBrand,
        )
    }

    fun usedQuantityPicker() {
        sender.logEvent(id = "used_quantity_picker")
    }

    fun addToCartFromFavourites(productName: String) {
        sender.logEvent(
            id = "added_favorite_product",
            tagLabel = productName,
        )
    }

    fun filterBrand(filterBrandName: String) {
        sender.logEvent(
            id = "filtered_marque",
            tagLabel = filterBrandName,
        )
    }

    fun filterCategory(filterCategoryName: String) {
        sender.logEvent(
            id = "filtered_sous_famille",
            tagLabel = filterCategoryName,
        )
    }

    fun filterCriteria(filterCriteriaName: String) {
        sender.logEvent(
            id = "filtered_critere",
            tagLabel = filterCriteriaName,
        )
    }

    fun filterPromo(filterPromoName: String) {
        sender.logEvent(
            id = "filtered_promos",
            tagLabel = filterPromoName,
        )
    }

    fun searchProduct() {
        sender.logEvent(id = "searched_product")
    }

    fun filterProducts() {
        sender.logEvent(id = "filtered_products")
    }

    /* *********************************************
     * Checkout
     * *********************************************/

    fun orderRecap(nextDeliveryDate: LocalDate, nextDeliveryTime: LocalTime) {
        val slot = when (nextDeliveryTime.hour) {
            in 0..7 -> "nuit" // 0:00 -> 7:59
            in 8..9 -> "debut_matinee" // 8:00 -> 9:59
            in 10..11 -> "fin_matinee" // 10:00 -> 11:59
            in 12..15 -> "debut_apres_midi" // 12:00 -> 15:59
            in 16..19 -> "fin_apres_midi" // 16:00 -> 19:59
            else -> "soiree" // 20:00 -> 0:00
        }

        saveAttribute(
            attributeId = "delivery_slot_order",
            value = slot,
        )

        saveAttribute(
            attributeId = "next_delivery_date",
            value = nextDeliveryDate,
        )
        otherPageView("order_summary")
    }

    /* *********************************************
     * Account
     * *********************************************/
    fun saveBillingAddress() = accountChangedEvent

    fun saveShippingAddress() = accountChangedEvent
    fun deleteShippingAddress() = accountChangedEvent
    fun saveUserEmail() = accountChangedEvent
    fun saveUserProfile() = accountChangedEvent
    fun saveUserPassword() = accountChangedEvent

    fun signupSuccessFromAccountCompletion() = otherPageView("account_confirmation")

    fun signupSuccessFromCheckout() = otherPageView("account_confirmation")

    fun favouriteQuickViewVisited(productName: String) {
        sender.logEvent(
            id = "visited_favorite_product",
            tagLabel = productName,
        )
    }

    /* *********************************************
     * Store
     * *********************************************/
    fun storeDetailView() = otherPageView("store_detail")

    fun currentActiveStore() {
        val storeId = tagContext.pdvId
            ?: return Unit.also { Timber.w("No store will be logged to Batch as it is empty.") }

        saveAttribute(attributeId = "my_active_store", value = storeId)

        sender.saveTag(attributeId = "my_stores", value = storeId)
    }

    fun userChoseAStore() {
        sender.logEvent(id = "store_drive_changed")
    }
}
