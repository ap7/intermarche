package com.intermarche.moninter.data.analytics.trackers.apptentive

import android.content.Context
import com.apptentive.android.sdk.Apptentive
import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.data.analytics.data.favourites.UsualProductsStats
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import timber.log.Timber

class ApptentiveTagManager(private val context: Context) {

    private fun sendEvent(eventName: String, extraParams: Map<String, Any> = emptyMap()) {
        if (BuildConfig.DEBUG) {
            Timber.v("Sending apptentive event [$eventName] with params : $extraParams")
        }
        Apptentive.engage(context, eventName, extraParams)
    }

    /* *********************************************
     * Tags
     * *********************************************/

    // Store

    fun storeSelectorWasLeft() = sendEvent("store_selector_back")

    fun storeWasChosenOnLocator() = sendEvent("store_selector_chosen")

    // Home
    fun homeShown() = sendEvent("home_shown")

    // Order
    fun orderRecap(cashbackWasUsed: Boolean, benefitCodeWasUsed: Boolean, couponWasUsed: Boolean, paymentMethod: PaymentOption?) =
            sendEvent("order_recap_shown",
                      mapOf(
                              "loyalty" to cashbackWasUsed,
                              "benefit" to benefitCodeWasUsed,
                              "coupon" to couponWasUsed,
                              "method" to paymentMethod?.method?.name.orEmpty()
                      )
            )

    // Checkout
    fun shelfVisited() = sendEvent("shelf_clicked")

    fun checkoutAborted() = sendEvent("checkout_aborted")

    fun substitutionShown() = sendEvent("cart_substitution_visited")

    fun productReplaced() = sendEvent("cart_product_replaced")

    fun ctaClearCartClicked() = sendEvent("cart_cleared")

    fun usedQuantityPickerOnShoppingCart() = sendEvent("cart_quantity_picked")

    fun swipedProductOnShoppingCart() = sendEvent("cart_product_swipe_deleted")

    fun searchResultShown() = sendEvent("search_result_shown")

    fun productAddedToCart(product: Product) {
        if (product.hasBenefit) {
            sendEvent("product_with_benefit_added")
        }
    }

    fun usedQuantityPicker() = sendEvent("product_quantity_picked")

    fun filtersUsed(usedTypes: Set<Filter>) {
        if (usedTypes.isNotEmpty()) {
            sendEvent("filters_used")
        }
    }

    fun filtersClosed() = sendEvent("filters_closed")

    // Favourites
    fun favouritesLeft(stats: UsualProductsStats) = sendEvent(
            eventName = "usual_products_seen",
            extraParams = mapOf("usual_products_present" to stats.productsArePresent)
    )

    // Account
    fun signupSuccess() = sendEvent("account_created")

    fun accountCreationAborted() = sendEvent("account_creation_aborted")

    fun accountCompletionAborted() = sendEvent("account_completion_aborted")

    fun accountHomeShown() = sendEvent("account_home_visited")

    // Feedback
    fun feedbackClicked() = sendEvent("feedback_clicked")

    // Prospectus
    fun prospectusPageSwiped() = sendEvent("prospectus_page_swiped")

    fun prospectusModeChanged() = sendEvent("prospectus_mode_changed")

    fun prospectusShown() = sendEvent("prospectus_shown")

    fun prospectusWasLeft() = sendEvent("prospectus_left")


    // Voucher
    fun vouchersVisited() = sendEvent("vouchers_shown")

    fun vouchersLoaded() = sendEvent("vouchers_added")

    fun vouchersLeft() = sendEvent("vouchers_left")

    // Loyalty
    fun loyaltyVisited() = sendEvent("loyalty_visited")

    fun loyaltyTermsConfirmed(isCreation: Boolean) = sendEvent(if (isCreation) "loyalty_card_created" else "loyalty_card_linked")

}