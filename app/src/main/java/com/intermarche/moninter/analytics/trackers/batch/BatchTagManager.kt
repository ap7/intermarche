package com.intermarche.moninter.analytics.trackers.batch

import com.batch.android.Batch
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.product.Product
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import timber.log.Timber

class BatchTagManager(private val sender: BatchTagSender, val tagContext: TagContext) {


    /* *********************************************
     * Common events (used on multiple tags)
     * *********************************************/
    private val accountChangedEvent = sender.logEvent(id = "saved_account_change")

    private fun tagDisplayedView(pageName: String) = sender.logEvent(id = "visited_page", tagLabel = pageName)

    fun appLaunch() {
        sender.tagGeolocation()
        sender.logEvent(id = "app_launched")
    }

    /* *********************************************
     * Shopping
     * *********************************************/
    fun addToCartFromUniverse(universe: String, shelf: String, family: String, product: Product) {
        sender.logEvent(
                id = "add_to_cart_univers",
                tagLabel = universe
        )

        sender.logEvent(
                id = "add_to_cart_rayon",
                tagLabel = shelf
        )

        sender.logEvent(
                id = "add_to_cart_family",
                tagLabel = family
        )

        sender.logEvent(
                id = "add_to_cart_product",
                tagLabel = product.label
        )

        sender.logEvent(
                id = "add_to_cart_brand",
                tagLabel = product.brand
        )

        sender.logEvent(
                id = "add_to_cart_source",
                tagLabel = if (product.isMarketPlace) "marketplace" else "navigation"
        )

    }

    fun addToCartFromSearch(product: Product) {
        sender.logEvent(
                id = "add_to_cart_product",
                tagLabel = product.label
        )
        sender.logEvent(
                id = "add_to_cart_brand",
                tagLabel = product.brand
        )
        sender.logEvent(
                id = "add_to_cart_source",
                tagLabel = if (product.isMarketPlace) "marketplace" else "recherche"
        )
    }

    fun addToCartFromShop(product: Product) {
        sender.logEvent(
                id = "add_to_cart_product",
                tagLabel = product.label
        )
        sender.logEvent(
                id = "add_to_cart_brand",
                tagLabel = product.brand
        )
        sender.logEvent(
                id = "add_to_cart_source",
                tagLabel = if (product.isMarketPlace) "marketplace" else "boutique"
        )
    }

    fun addToCartFromProductDetails(product: Product) {
        if (product.isMarketPlace) {
            tagAddMarketPlaceProductToCart()
        }
    }

    fun tagShoppingCartView(cartType: CartType) {
        when (cartType) {
            MKP -> tagDisplayedView(pageName = "panier_marketplace")
            else -> Timber.i("itm cart")
        }
    }

    //Shopping List
    fun tagShoppingListView() = tagDisplayedView(pageName = "liste_courses")

    fun addToCartFromShoppingList(productName: String, productBrand: String?) {
        sender.logEvent(
                id = "add_to_cart_product",
                tagLabel = productName
        )
        sender.logEvent(
                id = "add_to_cart_brand",
                tagLabel = productBrand
        )
        sender.logEvent(
                id = "add_to_cart_source",
                tagLabel = "liste_de_courses"
        )
    }

    /**
     *     id = "visited_store_name",
     * labelParam = TagParam.SHOP_NAME
     */
    fun shopVisited(shopName: String) {
        sender.logEvent(id = "visited_store_name",
                        tagLabel = shopName
        )
    }

    fun showProspectus(prospectusName: String) {
        sender.logEvent(id = "selected_flyer",
                        tagLabel = prospectusName)
    }

    fun loyaltyTermsConfirmed() {
        sender.logEvent(id = "loyalty_terms_confirmed")
    }

    fun universeVisited(universeName: String) {
        sender.logEvent(id = "visited_univers",
                        tagLabel = universeName)
    }

    fun shelfVisited(shelfName: String) {
        sender.logEvent(id = "visited_rayon",
                        tagLabel = shelfName)
    }


    fun familyVisited(familyName: String) {
        sender.logEvent(id = "visited_family",
                        tagLabel = familyName)
    }


    fun quickViewVisited(productName: String, productBrand: String?) {
        sender.logEvent(id = "visited_product",
                        tagLabel = productName)
        sender.logEvent(id = "visited_product_brand",
                        tagLabel = productBrand)

    }

    fun usedQuantityPicker() {
        sender.logEvent(id = "used_quantity_picker")
    }

    fun addToCartFromFavourites(product: Product) {
        sender.logEvent(id = "added_favorite_product",
                        tagLabel = product.label)

        if (product.isMarketPlace) {
            tagAddMarketPlaceProductToCart()
        }
    }

    private fun tagAddMarketPlaceProductToCart() {
        sender.logEvent(
                id = "add_to_cart_source",
                tagLabel = "marketplace"
        )
    }

    fun marketPlaceTunnelView() = tagDisplayedView(pageName = "tunnel_marketplace")

    fun recapMkpView() = tagDisplayedView(pageName = "recap_commande_marketplace")

    fun filterBrand(filterBrandName: String) {
        sender.logEvent(id = "filtered_marque",
                        tagLabel = filterBrandName)
    }

    fun filterCategory(filterCategoryName: String) {
        sender.logEvent(id = "filtered_sous_famille",
                        tagLabel = filterCategoryName)
    }

    fun filterCriteria(filterCriteriaName: String) {
        sender.logEvent(id = "filtered_critere",
                        tagLabel = filterCriteriaName)
    }

    fun filterPromo(filterPromoName: String) {
        sender.logEvent(id = "filtered_promos",
                        tagLabel = filterPromoName)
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

        sender.saveAttribute(attributeId = "delivery_slot_order",
                             value = slot)

        sender.saveAttribute(attributeId = "next_delivery_date",
                             value = nextDeliveryDate)
        tagDisplayedView("order_summary")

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

    fun signupSuccessFromAccountCompletion() = tagDisplayedView("account_confirmation")

    fun signupSuccessFromCheckout() = tagDisplayedView("account_confirmation")

    fun favouriteQuickViewVisited(productName: String) {
        sender.logEvent(id = "visited_favorite_product",
                        tagLabel = productName)
    }


    /* *********************************************
     * Store
     * *********************************************/
    fun storeDetailView() = tagDisplayedView("store_detail")

    fun currentActiveStore() {
        val storeId = tagContext.pdvId
                ?: return Unit.also { Timber.w("No store will be logged to Batch as it is empty.") }

        sender.saveAttribute(attributeId = "my_active_store", value = storeId)

        sender.saveTag(attributeId = "my_stores", value = storeId)
    }

    fun userChoseAStore() {
        sender.logEvent(id = "store_drive_changed")
    }

    fun logout() {
        Batch.User.editor().setIdentifier(null).save()
    }

    fun setBatchDoNotDisturbMode(isActivated: Boolean) {
        Batch.Messaging.setDoNotDisturbEnabled(isActivated)
    }
}
