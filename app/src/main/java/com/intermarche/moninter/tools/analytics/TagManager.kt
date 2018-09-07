package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CRITERIA
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.PROMO
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.tools.analytics.TagParam.CART_AMOUNT
import com.intermarche.moninter.tools.analytics.TagParam.CART_DISTINCT_PRODUCTS_COUNT
import com.intermarche.moninter.tools.analytics.TagParam.CART_TOTAL_QUANTITY_PRODUCTS
import com.intermarche.moninter.tools.analytics.TagParam.ITM_PRODUCT_SUBSTITUTION
import com.intermarche.moninter.tools.analytics.TagParam.PICKUP_MODE_MINIMUM_MESSAGE
import com.intermarche.moninter.tools.analytics.TagReference.ENTER_CHECKOUT
import com.intermarche.moninter.tools.analytics.TagReference.LOYALTY_TERMS_CONFIRMED
import com.intermarche.moninter.tools.analytics.TagReference.PAYMENT_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.SHIPPING_ADDRESS_SELECTION_VIEW
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.TimeSlotInfo
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.concat
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale


class TagManager(private val tagSender: TagSender, private val tagContext: TagContext, internal val dateFormatter: DateTimeFormatter) {

    fun send(reference: TagReference, params: Map<TagParam, String>? = null) {
        tagSender.sendTag(reference, tagContext.capture().run { if (params != null) concat(params) else this })
    }

}

//================================================
// Tags sending extensions
//================================================

fun TagManager.sendAppLaunchTag() = this.send(TagReference.APP_LAUNCH)
fun TagManager.sendAppGoesBackgroundTag() = this.send(TagReference.APP_GOES_BACKGROUND)
fun TagManager.sendAppGoesForegroundTag() = this.send(TagReference.APP_GOES_FOREGROUND)
fun TagManager.sendAccountAuthenticationViewTag() = this.send(TagReference.ACCOUNT_AUTHENTICATION_VIEW)
fun TagManager.sendAuthenticationViewTag() = this.send(TagReference.AUTHENTICATION_VIEW)
fun TagManager.sendAccountHomeViewTag() = this.send(TagReference.ACCOUNT_HOME_VIEW)
fun TagManager.sendAccountAuthenticationTouchTag() = this.send(TagReference.ACCOUNT_AUTHENTICATION_CONNECT_TOUCH)
fun TagManager.sendAccountLogOutTouchTag() = this.send(TagReference.ACCOUNT_LOG_OUT_TOUCH)
fun TagManager.sendAccountInfoViewTag() = this.send(TagReference.ACCOUNT_INFO_VIEW)
fun TagManager.sendAccountProfileViewTag() = this.send(TagReference.ACCOUNT_PROFILE_VIEW)
fun TagManager.sendAccountAddressesViewTag() = this.send(TagReference.ACCOUNT_ADDRESSES_VIEW)
fun TagManager.sendAccountCredentialsViewTag() = this.send(TagReference.ACCOUNT_CREDENTIALS_VIEW)
fun TagManager.sendAccountOrdersViewTag() = this.send(TagReference.ACCOUNT_ORDERS_VIEW)
fun TagManager.sendAccountOrdersEmptyViewTag() = this.send(TagReference.ACCOUNT_ORDERS_EMPTY_VIEW)
fun TagManager.sendAccountOrderDetailViewTag() = this.send(TagReference.ACCOUNT_ORDER_DETAIL_VIEW)
fun TagManager.sendAccountHelpAndContactViewTag() = this.send(TagReference.ACCOUNT_HELP_CONTACT_VIEW)
fun TagManager.sendPartAccountCreationPartViewTag() = this.send(TagReference.PART_ACCOUNT_CREATION_VIEW)
fun TagManager.sendStep1ProAccountCreationViewTag() = send(TagReference.ACCOUNT_SIGN_UP_PRO_STEP1_VIEW)
fun TagManager.sendStep2ProAccountCreationViewTag() = send(TagReference.ACCOUNT_SIGN_UP_PRO_STEP2_VIEW)
fun TagManager.sendEmptyCartViewTag() = this.send(TagReference.CART_EMPTY_VIEW)
fun TagManager.sendStoreDetailViewTag(id: String,
                                      name: String,
                                      zipCode: String?,
                                      pickupModes: List<Store.AccessMode>) = send(TagReference.STORE_DETAIL_VIEW,
                                                                                  mapOf(TagParam.SELECTED_STORE_ID to id,
                                                                                        TagParam.SELECTED_STORE_NAME to name,
                                                                                        TagParam.SELECTED_STORE_ZIP_CODE to (zipCode
                                                                                                ?: ""),
                                                                                        TagParam.SELECTED_STORE_PICKUP_MODES to pickupModes.joinToString(",") {
                                                                                            when (it) {
                                                                                                Store.AccessMode.PICKUP -> "drive_pieton"
                                                                                                Store.AccessMode.DRIVE -> "drive"
                                                                                                Store.AccessMode.DRIVE24 -> "drive_24"
                                                                                                Store.AccessMode.SHIPPING -> "livraison"
                                                                                            }
                                                                                        }
                                                                                  ))

fun TagManager.sendStoreBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_STORE_NAVIGATION)
fun TagManager.sendShelvesBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_SHELVES_NAVIGATION)
fun TagManager.sendFavouritesBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_FAVOURITES_NAVIGATION)
fun TagManager.sendLoyaltyBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_LOYALTY_NAVIGATION)
fun TagManager.sendAccountBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_ACCOUNT_NAVIGATION)
fun TagManager.sendFirstSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_FIRST_VIEW)
fun TagManager.sendSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VIEW)
fun TagManager.sendExistingSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_EXISTING_VIEW)
fun TagManager.sendFirstValidSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VALID_FIRST_VIEW)
fun TagManager.sendValidSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VALID_VIEW)

fun TagManager.sendUserActiveStore() = send(TagReference.CURRENT_ACTIVE_STORE)
fun TagManager.sendUserChoseAStore() = send(TagReference.USER_CHOSE_A_STORE)
fun TagManager.logOrderRecap(timeslotInfo: TimeSlotInfo,
                             driveStore: Store,
                             hasLoyaltyCard: Boolean) = send(TagReference.ORDER_RECAP,
                                                             mapOf(
                                                                     TagParam.NEXT_DELIVERY_DATE to timeslotInfo.timeSlot.start.format(dateFormatter),
                                                                     TagParam.NEXT_DELIVERY_SLOT_PERIOD to timeslotInfo.timeSlot.start.toLocalTime().let {
                                                                         when (it.hour) {
                                                                             in 0..7 -> "nuit" // 0:00 -> 7:59
                                                                             in 8..9 -> "debut_matinee" // 8:00 -> 9:59
                                                                             in 10..11 -> "fin_matinee" // 10:00 -> 11:59
                                                                             in 12..15 -> "debut_apres_midi" // 12:00 -> 15:59
                                                                             in 16..19 -> "fin_apres_midi" // 16:00 -> 19:59
                                                                             else -> "soiree" // 20:00 -> 0:00
                                                                         }
                                                                     },
                                                                     TagParam.PDV_ID to driveStore.id,
                                                                     TagParam.PDV_NAME to driveStore.fullStoreName.toLowerCase().replace(" ", "_"),
                                                                     TagParam.PDV_CP to (driveStore.address.postCode?.let { it }
                                                                             ?: ""),
                                                                     TagParam.HAS_LOYALTY to if (hasLoyaltyCard) "1" else "0",
                                                                     TagParam.ITM_DELIVERY_DATE to timeslotInfo.timeSlot.formatDateForTag(),
                                                                     TagParam.ITM_DELIVERY_SLOT to timeslotInfo.timeSlot.formatSlotForTag()

                                                             ))

private fun TimeSlot.formatDateForTag(): String {
    val tagDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    return start.format(tagDateFormatter)
}

private fun TimeSlot.formatSlotForTag(): String {
    val tagTimeFormatter = DateTimeFormatter.ofPattern("HHmm")
    return "${start.format(tagTimeFormatter)}-${end.format(tagTimeFormatter)}"
}

fun TagManager.sendStoreVisited(shopName: String) = send(TagReference.SHOP_VISITED, mapOf(
        TagParam.SHOP_NAME to shopName
))

fun TagManager.sendUniverseVisited(universeName: String) = send(TagReference.UNIVERSE_VISITED, mapOf(
        TagParam.UNIVERSE_NAME to universeName
))

fun TagManager.sendShelfVisited(shelfName: String) = send(TagReference.SHELF_VISITED, mapOf(
        TagParam.SHELF_NAME to shelfName
))

fun TagManager.sendFamilyVisited(familyName: String) = send(TagReference.FAMILY_VISITED, mapOf(
        TagParam.FAMILY_NAME to familyName
))

fun TagManager.sendQuickViewOpened(product: Product) = send(TagReference.QUICK_VIEW_VISITED, mapOf(
        TagParam.PRODUCT_BRAND to (product.brand ?: ""),
        TagParam.PRODUCT_NAME to product.label
))

fun TagManager.sendAddToCartFromUniverses(product: Product,
                                          universeName: String,
                                          shelfName: String,
                                          familyName: String) = send(TagReference.ADD_TO_CART_FROM_UNIVERSE, mapOf(
        TagParam.PRODUCT_BRAND to (product.brand ?: ""),
        TagParam.PRODUCT_NAME to product.label,
        TagParam.UNIVERSE_NAME to universeName,
        TagParam.SHELF_NAME to shelfName,
        TagParam.FAMILY_NAME to familyName
))

fun TagManager.sendAddToCartFromSearch(product: Product) = send(TagReference.ADD_TO_CART_FROM_SEARCH, mapOf(
        TagParam.PRODUCT_BRAND to (product.brand ?: ""),
        TagParam.PRODUCT_NAME to product.label
))

fun TagManager.sendAddToCartFromShop(product: Product) = send(TagReference.ADD_TO_CART_FROM_SHOP, mapOf(
        TagParam.PRODUCT_BRAND to (product.brand ?: ""),
        TagParam.PRODUCT_NAME to product.label
))

fun TagManager.sendUsedQuantityPicker() = send(TagReference.USED_QUANTITY_PICKER)

fun TagManager.sendPlaceOrder(pickedDeliveryMethod: DeliveryMethod?) = pickedDeliveryMethod?.let {
    send(TagReference.PLACE_ORDER, mapOf(
            TagParam.DELIVERY_METHOD to when (it.accessMode) {
                DRIVE -> "drive"
                DRIVE24 -> "drive_24"
                PICKUP -> "drive_pieton"
                SHIPPING -> "livraison"
            }
    ))
}

fun TagManager.sendSavedBillingAddress() = send(TagReference.SAVE_BILLING_ADDRESS)
fun TagManager.sendSavedShippingAddress() = send(TagReference.SAVE_SHIPPING_ADDRESS)
fun TagManager.sendSavedUserProfile() = send(TagReference.SAVE_USER_PROFILE)
fun TagManager.sendSaveNewPassword() = send(TagReference.SAVE_USER_PASSWORD)
fun TagManager.sendSaveNewEmail() = send(TagReference.SAVE_USER_EMAIL)

fun TagManager.sendShowProspectus(name: String) = send(TagReference.SHOW_PROSPECTUS, mapOf(
        TagParam.PROSPECTUS_NAME to name
))

fun TagManager.sendSignupSuccessFromAccountCompletion() = send(TagReference.SIGNUP_SUCCESS_FROM_ACCOUNT_COMPLETION)
fun TagManager.sendSignupSuccessFromCheckout() = send(TagReference.SIGNUP_SUCCESS_FROM_CHECKOUT)

fun TagManager.sendAddToCartFromFavourites(product: Product) = send(TagReference.ADD_TO_CART_FROM_FAVOURITES, mapOf(
        TagParam.PRODUCT_BRAND to (product.brand ?: ""),
        TagParam.PRODUCT_NAME to product.label
))

fun TagManager.sendQuickViewOpenedFromFavourites(product: Product) = send(TagReference.FAVOURITE_QUICK_VIEW_VISITED, mapOf(
        TagParam.PRODUCT_BRAND to (product.brand ?: ""),
        TagParam.PRODUCT_NAME to product.label
))

fun TagManager.sendFilterTypesUsage(usedTypes: Set<Filter>) {
    usedTypes.forEach {
        when (it.type) {
            BRAND -> send(TagReference.FILTER_BRAND, mapOf(TagParam.FILTER_BRAND_NAME to it.name))
            CRITERIA -> send(TagReference.FILTER_CRITERIA, mapOf(TagParam.FILTER_CRITERIA_NAME to it.name))
            PROMO -> send(TagReference.FILTER_PROMO, mapOf(TagParam.FILTER_PROMO_NAME to it.name))
            CATEGORY -> send(TagReference.FILTER_CATEGORY, mapOf(TagParam.FILTER_CATEGORY_NAME to it.name))
        }
    }
}

fun TagManager.sendFilterButtonPressed() = send(TagReference.FILTER_PRODUCTS)

fun TagManager.sendProductSearch() = send(TagReference.SEARCH_PRODUCT)

fun TagManager.sendMinimumOrderDeliveryMethodMessageView(deliveryMethod: DeliveryMethod?, message: String) = deliveryMethod?.let {
    val messageParam = mapOf(PICKUP_MODE_MINIMUM_MESSAGE to message)
    when (it.accessMode) {
        DRIVE -> send(TagReference.DRIVE_MINIMUM_ORDER_MESSAGE_VIEW, messageParam)
        DRIVE24 -> send(TagReference.DRIVE_24_MINIMUM_ORDER_MESSAGE_VIEW, messageParam)
        PICKUP -> send(TagReference.PICKUP_MINIMUM_ORDER_MESSAGE_VIEW, messageParam)
        SHIPPING -> send(TagReference.SHIPPING_MINIMUM_ORDER_MESSAGE_VIEW, messageParam)
    }
}

fun TagManager.sendShippingAddressSelectionView() = send(SHIPPING_ADDRESS_SELECTION_VIEW)

fun TagManager.sendPaymentView() = send(PAYMENT_VIEW)

fun TagManager.sendEditBillingAddressView() = send(TagReference.EDIT_BILLING_ADDRESS_VIEW)

fun TagManager.sendLoyaltyTermsConfirmed() = send(LOYALTY_TERMS_CONFIRMED)

fun TagManager.sendEnterCheckout(cartSummary: ShoppingCartSummary, cartItems: List<Item>) {


    val totalQuantityProducts = cartItems.sumBy { it.quantityIncrementCount }
    val countDistinctItems = cartSummary.itemCount
    val hasSubstitutableItem = cartItems.any { it.acceptsSubstitution }
    val price = cartSummary.price

    send(ENTER_CHECKOUT, mapOf(CART_AMOUNT to PriceFormatter.format(Locale.FRANCE, price),
                               CART_TOTAL_QUANTITY_PRODUCTS to totalQuantityProducts.toString(),
                               CART_DISTINCT_PRODUCTS_COUNT to countDistinctItems.toString(),
                               ITM_PRODUCT_SUBSTITUTION to if (hasSubstitutableItem) "1" else "0"))
}