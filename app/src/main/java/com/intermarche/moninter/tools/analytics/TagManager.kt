package com.intermarche.moninter.tools.analytics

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
import com.intermarche.moninter.tools.analytics.atinternet.AtTagManager
import com.intermarche.moninter.tools.analytics.batch.BatchTagManager
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.TimeSlotInfo


class TagManager(private val tagLooper: TagLooper, private val batchTagManager: BatchTagManager, private val atTagManager: AtTagManager) {

    fun withBatch(closure: BatchTagManager.() -> Unit) {
        tagLooper.sendTag { batchTagManager.closure() }
    }

    fun withAT(closure: AtTagManager.() -> Unit) {
        tagLooper.sendTag { atTagManager.closure() }
    }

}

//================================================
// Tags sending extensions
//================================================

fun TagManager.sendAppLaunchTag() {
    withAT {
        appLaunch()
    }
    withBatch {
        appLaunch()
    }
}

fun TagManager.sendAppGoesBackgroundTag() = withAT { appGoesBackground() }

fun TagManager.sendAppGoesForegroundTag() = withAT { appGoesForeground() }

fun TagManager.sendAccountAuthenticationViewTag() = withAT { accountAuthentication() }

fun TagManager.sendAuthenticationViewTag() = withAT { authentication() }

fun TagManager.sendAccountHomeViewTag() = withAT { accountHome() }

fun TagManager.sendAccountAuthenticationTouchTag() = withAT { accountAuthenticationConnectTouch() }

fun TagManager.sendAccountLogOutTouchTag() = withAT { accountLogOutTouch() }

fun TagManager.sendAccountInfoViewTag() = withAT { accountInfo() }

fun TagManager.sendAccountProfileViewTag() = withAT { accountProfile() }

fun TagManager.sendAccountAddressesViewTag() = withAT { accountAddresses() }

fun TagManager.sendAccountCredentialsViewTag() = withAT { accountCredentials() }

fun TagManager.sendAccountOrdersViewTag() = withAT { accountOrders() }

fun TagManager.sendAccountOrdersEmptyViewTag() = withAT { accountOrdersEmpty() }

fun TagManager.sendAccountOrderDetailViewTag() = withAT { accountOrdersDetail() }

fun TagManager.sendAccountHelpAndContactViewTag() = withAT { accountHelpContact() }

fun TagManager.sendPartAccountCreationPartViewTag() = withAT { partAccountCreation() }

fun TagManager.sendStep1ProAccountCreationViewTag() = withAT { accountSignupProStep1() }
fun TagManager.sendStep2ProAccountCreationViewTag() = withAT { accountSignupProStep2() }
fun TagManager.sendEmptyCartViewTag() = withAT { cartEmptyView() }

fun TagManager.sendStoreDetailViewTag(id: String,
                                      name: String,
                                      zipCode: String?,
                                      pickupModes: List<Store.AccessMode>) {
    withAT { storeDetailView(id, name, zipCode, pickupModes) }
    withBatch { storeDetailView() }
}

fun TagManager.sendStoreBottomBarNavigationTag() = withAT { bottomBarStoreNavigation() }
fun TagManager.sendShelvesBottomBarNavigationTag() = withAT { bottomBarShelvesNavigation() }
fun TagManager.sendFavouritesBottomBarNavigationTag() = withAT { bottomBarFavouritesNavigation() }
fun TagManager.sendLoyaltyBottomBarNavigationTag() = withAT { bottomBarLoyaltyNavigation() }
fun TagManager.sendAccountBottomBarNavigationTag() = withAT { bottomBarAccountNavigation() }
fun TagManager.sendFirstSignUpCredentialsViewTag() = withAT { accountSignupCredentialsFirst() }
fun TagManager.sendSignUpCredentialsViewTag() = withAT { accountSignupCredentials() }
fun TagManager.sendExistingSignUpCredentialsViewTag() = withAT { accountSignupCredentialsExisting() }
fun TagManager.sendFirstValidSignUpCredentialsViewTag() = withAT { accountSignupCredentialsValidFirst() }
fun TagManager.sendValidSignUpCredentialsViewTag() = withAT { accountSignupCredentialsValid() }

fun TagManager.sendUserActiveStore() = withBatch { currentActiveStore() }
fun TagManager.sendUserChoseAStore() = withBatch { userChoseAStore() }

fun TagManager.logOrderRecap(timeslotInfo: TimeSlotInfo) {
    withAT {
        orderRecap(timeslotInfo.timeSlot.start.toLocalDate(),
                   timeslotInfo.timeSlot.start.toLocalTime(),
                   timeslotInfo.timeSlot.end.toLocalTime())
    }

    withBatch {
        orderRecap(timeslotInfo.timeSlot.start.toLocalDate(),
                   timeslotInfo.timeSlot.start.toLocalTime())
    }
}


fun TagManager.sendShopVisited(shopName: String) = withBatch { shopVisited(shopName) }

fun TagManager.sendUniverseVisited(universeName: String) = withBatch { universeVisited(universeName) }

fun TagManager.sendShelfVisited(shelfName: String) = withBatch { shelfVisited(shelfName) }

fun TagManager.sendFamilyVisited(familyName: String) = withBatch { familyVisited(familyName) }

fun TagManager.sendQuickViewOpened(product: Product) {
    withBatch {
        quickViewVisited(product.label, product.brand ?: "")
    }

    withAT {
        showQuickViewFromSearch(product.ean13, product.label)
    }
}

fun TagManager.sendAddToCartFromUniverses(product: Product,
                                          universeName: String,
                                          shelfName: String,
                                          familyName: String) = withBatch {
    addToCartFromUniverse(universeName, shelfName, familyName, product.label, product.brand)
}

fun TagManager.sendAddToCartFromSearch(product: Product) = withBatch {
    addToCartFromSearch(product.label, product.brand)
}

fun TagManager.sendAddToCartFromShop(product: Product) = withBatch {
    addToCartFromShop(product.label, product.brand)
}

fun TagManager.sendUsedQuantityPicker() = withBatch {
    usedQuantityPicker()
}

fun TagManager.sendPlaceOrder(pickedDeliveryMethod: DeliveryMethod?) {
    // TODO check why this tag was never used
}

fun TagManager.sendSavedBillingAddress() = withBatch { saveBillingAddress() }

fun TagManager.sendSavedShippingAddress() = withBatch { saveShippingAddress() }

fun TagManager.sendSavedUserProfile() = withBatch { saveUserProfile() }

fun TagManager.sendSaveNewPassword() = withBatch { saveUserPassword() }

fun TagManager.sendSaveNewEmail() = withBatch { saveUserEmail() }

fun TagManager.sendShowProspectus(name: String) = withBatch { showProspectus(name) }

fun TagManager.sendSignupSuccessFromAccountCompletion() {
    withBatch { signupSuccessFromAccountCompletion() }
    withAT { signupSuccessFromAccountCompletion() }
}

fun TagManager.sendSignupSuccessFromCheckout() = withBatch { signupSuccessFromCheckout() }

fun TagManager.sendAddToCartFromFavourites(product: Product) = withBatch { addToCartFromFavourites(product.label) }

fun TagManager.sendQuickViewOpenedFromFavourites(product: Product) = withBatch { favouriteQuickViewVisited(product.label) }

fun TagManager.sendFilterTypesUsage(usedTypes: Set<Filter>) = withBatch {
    usedTypes.forEach {
        when (it.type) {
            BRAND -> filterBrand(it.name)
            CRITERIA -> filterCriteria(it.name)
            PROMO -> filterPromo(it.name)
            CATEGORY -> filterCategory(it.name)
        }
    }
}

fun TagManager.sendFilterButtonPressed() = withBatch { filterProducts() }

fun TagManager.sendProductSearch() = withBatch { searchProduct() }

fun TagManager.sendMinimumOrderDeliveryMethodMessageView(deliveryMethod: DeliveryMethod?, message: String) =
        withAT {
            when (deliveryMethod?.accessMode) {
                SHIPPING -> shippingMinimumOrderMessage(message)
                DRIVE -> driveMinimumOrderMessage(message)
                DRIVE24 -> drive24MinimumOrderMessage(message)
                PICKUP -> pickupMinimumOrderMessage(message)
            }
        }

fun TagManager.sendShippingAddressSelectionView() = withAT { shippingAddressSelection() }

fun TagManager.sendPaymentView() = withAT { paymentView() }

fun TagManager.sendEditBillingAddressView() = withAT { editBillingAddress() }

fun TagManager.sendLoyaltyTermsConfirmed() = withBatch { loyaltyTermsConfirmed() }

fun TagManager.sendEnterCheckout(cartSummary: ShoppingCartSummary, cartItems: List<Item>) = withAT {
    val totalQuantityProducts = cartItems.sumBy { it.quantityIncrementCount }
    val countDistinctItems = cartSummary.itemCount
    val hasSubstitutableItem = cartItems.any { it.acceptsSubstitution }
    val price = cartSummary.price
    enterCheckout(price, totalQuantityProducts, countDistinctItems, hasSubstitutableItem)
}

fun TagManager.sendTerminate() {
    withAT { closeApp() }
}
