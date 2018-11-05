package com.intermarche.moninter.data.analytics

import com.intermarche.moninter.data.analytics.atinternet.AtTagManager
import com.intermarche.moninter.data.analytics.batch.BatchTagManager
import com.intermarche.moninter.data.analytics.dynatrace.DynatraceErrorName
import com.intermarche.moninter.data.analytics.dynatrace.DynatraceTagManager
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.CANCEL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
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
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus


class TagManager(private val tagLooper: TagLooper, private val batchTagManager: BatchTagManager, private val atTagManager: AtTagManager, private val dynatraceTagManager: DynatraceTagManager) {

    private fun withBatch(closure: BatchTagManager.() -> Unit) {
        tagLooper.sendTag { batchTagManager.closure() }
    }

    private fun withAT(closure: AtTagManager.() -> Unit) {
        tagLooper.sendTag { atTagManager.closure() }
    }

    private fun withDynatrace(closure: DynatraceTagManager.() -> Unit) {
        tagLooper.sendTag { dynatraceTagManager.closure() }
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

    fun logOrderRecap(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot, cartTotalQuantity: Int, totalPrice: Double, orderId: String) {
        withAT {
            orderRecap(timeSlot = timeSlot,
                       method = method,
                       orderId = orderId,
                       cartTotalQuantity = cartTotalQuantity,
                       totalPrice = totalPrice

            )
        }

        withBatch {
            orderRecap(timeSlot.start.toLocalDate(),
                       timeSlot.start.toLocalTime())
        }
    }

    fun sendOrderConfirmation(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot, orderId: String, orderPlacement: OrderPlacement, shippingFees: Double, cartItems: List<Item>, totalPrice: Double) {
        withAT {
            orderConfirmation(timeSlot = timeSlot,
                              method = method,
                              orderId = orderId,
                              orderPlacement = orderPlacement,
                              shippingFees = shippingFees,
                              cartItems = cartItems,
                              totalPrice = totalPrice)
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

    fun sendClickOnValidateCart() = withDynatrace {
        launchCheckout()
        launchCheckoutTimeSlot()
    }

    fun sendPlaceOrder(pickedDeliveryMethod: DeliveryMethod?) {
        // TODO check why this tag was never used
        withDynatrace {
            finishCheckoutPayment()
        }
    }

    fun sendPlaceOrderWithPayment() {
        withAT { placeOrderWithPayment() }
        withDynatrace {
            finishCheckoutPayment()
            launchCheckoutPaymentCB()
        }
    }

    fun sendOrderWithPaymentConfirmed() {
        withDynatrace {
            finishCheckoutPaymentCB()

        }
    }

    fun sendPaymentCBFail(errorType: CBPaymentStatus) {
        withDynatrace {
            when (errorType) {
                CANCEL -> errorCheckoutPaymentCB(DynatraceErrorName.PAYMENT_CANCELLED)
                FAIL -> errorCheckoutPaymentCB(DynatraceErrorName.KO_ERROR)
                FAIL_SECURITY -> errorCheckoutPaymentCB(DynatraceErrorName.KO_SECURITY_ERROR)
                TIMEOUT -> errorCheckoutPaymentCB(DynatraceErrorName.TIMEOUT_ERROR)
                ERROR -> errorCheckoutPaymentCB(DynatraceErrorName.UNKNOWN_ERROR)
                else -> errorCheckoutPaymentCB(DynatraceErrorName.UNKNOWN_ERROR)
            }
        }
    }


    fun sendSavedBillingAddress() = withBatch { saveBillingAddress() }

    fun sendSavedShippingAddress() = withBatch { saveShippingAddress() }

    fun sendSavedUserProfile() = withBatch { saveUserProfile() }

    fun sendSaveNewPassword() = withBatch { saveUserPassword() }

    fun sendSaveNewEmail() = withBatch { saveUserEmail() }

    fun sendShowProspectus(homeProspectus: HomeProspectus, position: Int) {
        withBatch { showProspectus(homeProspectus.name) }
        withAT {
            clickOnProspectus(homeProspectus, position + 1)
            prospectusView(homeProspectus)
        }
    }

    fun chooseProspectusDisplayType(homeProspectus: HomeProspectus, mode: String) =
            withAT { selectProspectusMode(homeProspectus, mode) }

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

    fun sendPaymentView(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot, isFollowingOrder: Boolean?) = withAT {
        paymentView(
                deliveryDate = timeSlot.start.toLocalDate(),
                startTimeSlot = timeSlot.start.toLocalTime(),
                endTimeSlot = timeSlot.end.toLocalTime(),
                pickupMode = method,
                isFollowingOrder = isFollowingOrder ?: false
        )
    }

    fun sendEditBillingAddressView() = withAT { editBillingAddress() }

    fun sendLoyaltyTermsConfirmed() = withBatch { loyaltyTermsConfirmed() }

    fun sendEnterCheckout(price: Double, itemCount: Int, cartItems: List<Item>) {
        withAT {
            val totalQuantityProducts = cartItems.sumBy { it.quantityIncrementCount }
            val hasSubstitutableItem = cartItems.any { it.acceptsSubstitution }
            enterCheckout(price, totalQuantityProducts, itemCount, hasSubstitutableItem, cartItems)
        }
    }

    fun sendShowTimeSlotsFromCheckout(deliveryMethod: DeliveryMethod) = withAT { showTimeSlots(deliveryMethod) }

    fun sendTerminate() = withAT { closeApp() }

    fun sendNoDeliveryAddressOnCheckoutSlots() = withAT { noDeliveryAddressOnTimeslots() }

    fun sendAddressNotServedOnCheckoutSlots() = withAT { addressNotServedOnTimeSlots() }

    fun sendCheckoutDeliveryAndSlot(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot) = withAT {
        checkoutModeAndSlots(timeSlot.start.toLocalDate(), timeSlot.start.toLocalTime(), timeSlot.end.toLocalTime(), method)
    }

    fun sendItineraryToStore(storeId: String) = withAT {
        itineraryToStore(storeId)
    }

    fun sendErrorLaunchCheckout(errorType: TagError, throwable: Throwable) = withDynatrace {
        withDynatrace {
            cancelCheckout(errorType.name, throwable)
            cancelCheckoutTimeSlot(errorType.name, throwable)
        }

    }

    fun sendTimeSlotChosen() {
        withDynatrace {
            finishCheckoutTimeSlot()
            launchCheckoutRecap()
        }
    }

    fun sendCancelTimeSlot() {
        withDynatrace {
            cancelCheckoutTimeSlot()
            abortCheckout()
        }
    }

    fun sendCancelValidationCheckout() {
        withDynatrace {
            cancelCheckoutRecap()
        }
    }

    fun sendAbortCheckout() {
        withDynatrace {
            cancelCheckoutRecap()
            cancelCheckoutPayment()
            abortCheckout()
        }
    }

    fun sendGoToPayment() {
        withDynatrace {
            finishCheckoutRecap()
            launchCheckoutPayment()
        }
    }

    fun sendCancelPaiement() {
        withDynatrace {
            cancelCheckoutPayment()
        }
    }


    fun closeOrderSummary() {
        withDynatrace {
            finishOrderRecap()
            finishCheckout()
        }
    }

    fun openOrderSummary() {
        withDynatrace {
            launchOrderRecap()
        }
    }

    fun sendStartDisplayProductsBySearch() {
        withDynatrace {
            cancelDisplayProductsByCategory(null)
            launchDisplayProductsBySearch()
        }
    }

    fun sendCancelDisplayProductsBySearch(t: Throwable? = null) {
        withDynatrace {
            cancelDisplayProductsBySearch(t)
        }
    }

    fun sendFinishDisplayProductsBySearch() {
        withDynatrace {
            finishDisplayProductsBySearch()
        }
    }

    fun sendErrorDisplayProductsBySearch(tagError: TagError) {
        withDynatrace {
            reportErrorDisplayProductsBySearch(tagError)
        }
    }

    fun sendStartDisplayProductsByCategory() {
        withDynatrace {
            launchDisplayProductsByCategory()
        }
    }

    fun sendCancelDisplayProductsByCategory(t: Throwable? = null) {
        withDynatrace {
            cancelDisplayProductsByCategory(t)
        }
    }

    fun sendFinishDisplayProductsByCategory() {
        withDynatrace {
            finishDisplayProductsByCategory()
        }
    }

    fun sendErrorDisplayProductsByCategory(tagError: TagError) {
        withDynatrace {
            reportErrorDisplayProductsByCategory(tagError)
        }
    }

    fun sendAddOneVoucher() = withAT { addOneVoucher() }

    fun sendTooManyVouchersAdded() = withAT {
        tooManyVouchersAdded()
    }

    fun sendHasNotConfirmedPreLoadedVouchers() = withAT { hasNotConfirmedPreLoadedVouchers() }

    fun sendHasNotConfirmedPreloadedVouchersAndQuit() = withAT { hasNotConfirmedPreLoadedVouchersAndQuit() }
}
