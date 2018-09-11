package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.OrderPlacement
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

    private fun withBatch(closure: BatchTagManager.() -> Unit) {
        tagLooper.sendTag { batchTagManager.closure() }
    }

    private fun withAT(closure: AtTagManager.() -> Unit) {
        tagLooper.sendTag { atTagManager.closure() }
    }


    //================================================
    // Tags sending
    //================================================

    fun sendAppLaunchTag() {
        withAT {
            appLaunch()
        }
        withBatch {
            appLaunch()
        }
    }

    fun sendAppGoesBackgroundTag() = withAT { appGoesBackground() }

    fun sendAppGoesForegroundTag() = withAT { appGoesForeground() }

    fun sendAccountAuthenticationViewTag() = withAT { accountAuthentication() }

    fun sendAuthenticationViewTag() = withAT { authentication() }

    fun sendAccountHomeViewTag() = withAT { accountHome() }

    fun sendAccountAuthenticationTouchTag() = withAT { accountAuthenticationConnectTouch() }

    fun sendAccountLogOutTouchTag() = withAT { accountLogOutTouch() }

    fun sendAccountInfoViewTag() = withAT { accountInfo() }

    fun sendAccountProfileViewTag() = withAT { accountProfile() }

    fun sendAccountAddressesViewTag() = withAT { accountAddresses() }

    fun sendAccountCredentialsViewTag() = withAT { accountCredentials() }

    fun sendAccountOrdersViewTag() = withAT { accountOrders() }

    fun sendAccountOrdersEmptyViewTag() = withAT { accountOrdersEmpty() }

    fun sendAccountOrderDetailViewTag() = withAT { accountOrdersDetail() }

    fun sendAccountHelpAndContactViewTag() = withAT { accountHelpContact() }

    fun sendPartAccountCreationPartViewTag() = withAT { partAccountCreation() }

    fun sendStep1ProAccountCreationViewTag() = withAT { accountSignupProStep1() }
    fun sendStep2ProAccountCreationViewTag() = withAT { accountSignupProStep2() }
    fun sendEmptyCartViewTag() = withAT { cartEmptyView() }

    fun sendStoreDetailViewTag(id: String,
                               name: String,
                               zipCode: String?,
                               pickupModes: List<Store.AccessMode>) {
        withAT { storeDetailView(id, name, zipCode, pickupModes) }
        withBatch { storeDetailView() }
    }

    fun sendStoreBottomBarNavigationTag() = withAT { bottomBarStoreNavigation() }
    fun sendShelvesBottomBarNavigationTag() = withAT { bottomBarShelvesNavigation() }
    fun sendFavouritesBottomBarNavigationTag() = withAT { bottomBarFavouritesNavigation() }
    fun sendLoyaltyBottomBarNavigationTag() = withAT { bottomBarLoyaltyNavigation() }
    fun sendAccountBottomBarNavigationTag() = withAT { bottomBarAccountNavigation() }
    fun sendFirstSignUpCredentialsViewTag() = withAT { accountSignupCredentialsFirst() }
    fun sendSignUpCredentialsViewTag() = withAT { accountSignupCredentials() }
    fun sendExistingSignUpCredentialsViewTag() = withAT { accountSignupCredentialsExisting() }
    fun sendFirstValidSignUpCredentialsViewTag() = withAT { accountSignupCredentialsValidFirst() }
    fun sendValidSignUpCredentialsViewTag() = withAT { accountSignupCredentialsValid() }

    fun sendUserActiveStore() = withBatch { currentActiveStore() }
    fun sendUserChoseAStore() = withBatch { userChoseAStore() }

    fun logOrderRecap(timeslotInfo: TimeSlotInfo) {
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

    fun sendOrderRecapv2(timeslotInfo: TimeSlotInfo, orderId: String, orderPlacement: OrderPlacement, shippingFees: Double, shoppingCart: ShoppingCart) {
        withAT {
            orderRecapV2(deliveryDate = timeslotInfo.timeSlot.start.toLocalDate(),
                         timeSlotStart = timeslotInfo.timeSlot.start.toLocalTime(),
                         timeSlotEnd = timeslotInfo.timeSlot.end.toLocalTime(),
                         orderId = orderId,
                         orderPlacement = orderPlacement,
                         shippingFees = shippingFees,
                         cart = shoppingCart)
        }
    }


    fun sendShopVisited(shopName: String) = withBatch { shopVisited(shopName) }

    fun sendUniverseVisited(universeName: String) = withBatch { universeVisited(universeName) }

    fun sendShelfVisited(shelfName: String) = withBatch { shelfVisited(shelfName) }

    fun sendFamilyVisited(familyName: String) = withBatch { familyVisited(familyName) }

    fun sendQuickViewOpenedFromSearch(product: Product) {
        withBatch {
            quickViewVisited(product.label, product.brand)
        }

        withAT {
            showQuickViewFromSearch(product.ean13, product.label)
        }
    }

    fun sendQuickViewOpenedFromFavourites(product: Product) = withBatch { favouriteQuickViewVisited(product.label) }

    fun sendQuickViewOpenedFromFamily(product: Product, universe: String, shelf: String, family: String) {
        withBatch { quickViewVisited(product.label, product.brand) }
        withAT { showQuickViewFromFamily(product, universe, shelf, family) }
    }

    fun sendAddToCartFromUniverses(product: Product,
                                   universeName: String,
                                   shelfName: String,
                                   familyName: String) = withBatch {
        addToCartFromUniverse(universeName, shelfName, familyName, product.label, product.brand)
    }

    fun sendAddToCartFromSearch(product: Product) = withBatch {
        addToCartFromSearch(product.label, product.brand)
    }

    fun sendAddToCartFromShop(product: Product) = withBatch {
        addToCartFromShop(product.label, product.brand)
    }

    fun sendUsedQuantityPicker() = withBatch {
        usedQuantityPicker()
    }

    fun sendPlaceOrder(pickedDeliveryMethod: DeliveryMethod?) {
        // TODO check why this tag was never used
    }

    fun sendPlaceOrderWithPayment() {
        withAT { placeOrderWithPayment() }
    }

    fun sendSavedBillingAddress() = withBatch { saveBillingAddress() }

    fun sendSavedShippingAddress() = withBatch { saveShippingAddress() }

    fun sendSavedUserProfile() = withBatch { saveUserProfile() }

    fun sendSaveNewPassword() = withBatch { saveUserPassword() }

    fun sendSaveNewEmail() = withBatch { saveUserEmail() }

    fun sendShowProspectus(name: String) = withBatch { showProspectus(name) }

    fun sendSignupSuccessFromAccountCompletion() {
        withBatch { signupSuccessFromAccountCompletion() }
        withAT { signupSuccessFromAccountCompletion() }
    }

    fun sendSignupSuccessFromCheckout() = withBatch { signupSuccessFromCheckout() }

    fun sendAddToCartFromFavourites(product: Product) = withBatch { addToCartFromFavourites(product.label) }

    fun sendFilterTypesUsage(usedTypes: Set<Filter>) = withBatch {
        usedTypes.forEach {
            when (it.type) {
                BRAND -> filterBrand(it.name)
                CRITERIA -> filterCriteria(it.name)
                PROMO -> filterPromo(it.name)
                CATEGORY -> filterCategory(it.name)
            }
        }
    }

    fun sendFilterButtonPressed() = withBatch { filterProducts() }

    fun sendProductSearch() = withBatch { searchProduct() }

    fun sendMinimumOrderDeliveryMethodMessageView(deliveryMethod: DeliveryMethod?, message: String) =
            withAT {
                when (deliveryMethod?.accessMode) {
                    SHIPPING -> shippingMinimumOrderMessage(message)
                    DRIVE -> driveMinimumOrderMessage(message)
                    DRIVE24 -> drive24MinimumOrderMessage(message)
                    PICKUP -> pickupMinimumOrderMessage(message)
                }
            }

    fun sendShippingAddressSelectionView() = withAT { shippingAddressSelection() }

    fun sendPaymentView(timeSlotInfo: TimeSlotInfo, isFollowingOrder: Boolean?) = withAT {
        paymentView(
                deliveryDate = timeSlotInfo.timeSlot.start.toLocalDate(),
                startTimeSlot = timeSlotInfo.timeSlot.start.toLocalTime(),
                endTimeSlot = timeSlotInfo.timeSlot.end.toLocalTime(),
                pickupMode = timeSlotInfo.method,
                isFollowingOrder = isFollowingOrder ?: false
        )
    }

    fun sendEditBillingAddressView() = withAT { editBillingAddress() }

    fun sendLoyaltyTermsConfirmed() = withBatch { loyaltyTermsConfirmed() }

    fun sendEnterCheckout(cartSummary: ShoppingCartSummary, cartItems: List<Item>) = withAT {
        val totalQuantityProducts = cartItems.sumBy { it.quantityIncrementCount }
        val countDistinctItems = cartSummary.itemCount
        val hasSubstitutableItem = cartItems.any { it.acceptsSubstitution }
        val price = cartSummary.price
        enterCheckout(price, totalQuantityProducts, countDistinctItems, hasSubstitutableItem)
    }

    fun sendShowTimeSlotsFromCheckout(deliveryMethod: DeliveryMethod) = withAT { showTimeSlots(deliveryMethod) }

    fun sendTerminate() = withAT { closeApp() }

    fun sendNoDeliveryAddressOnCheckoutSlots() = withAT { noDeliveryAddressOnTimeslots() }

    fun sendAddressNotServedOnCheckoutSlots() = withAT { addressNotServedOnTimeSlots() }

    fun sendCheckoutDeliveryAndSlot(timeslotInfo: TimeSlotInfo) = withAT {
        checkoutModeAndSlots(timeslotInfo.timeSlot.start.toLocalDate(), timeslotInfo.timeSlot.start.toLocalTime(), timeslotInfo.timeSlot.end.toLocalTime(), timeslotInfo.method)
    }

    fun sendItineraryToStore(storeId:String) = withAT {
        itineraryToStore(storeId)
    }
}