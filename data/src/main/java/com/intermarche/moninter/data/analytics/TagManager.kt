package com.intermarche.moninter.data.analytics

import android.content.Context
import android.text.TextUtils
import com.intermarche.moninter.data.analytics.data.favourites.UsualProductsStats
import com.intermarche.moninter.data.analytics.trackers.adjust.AdjustTagManager
import com.intermarche.moninter.data.analytics.trackers.apptentive.ApptentiveTagManager
import com.intermarche.moninter.data.analytics.trackers.atinternet.AtTagManager
import com.intermarche.moninter.data.analytics.trackers.batch.BatchTagManager
import com.intermarche.moninter.data.analytics.trackers.contentsquare.ContentSquareTagManager
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceErrorName
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceTagManager
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson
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
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import org.json.JSONObject
import timber.log.Timber
import java.io.InputStream


class TagManager(private val tagLooper: TagLooper,
                 private val batchTagManager: BatchTagManager,
                 private val atTagManager: AtTagManager,
                 private val dynatraceTagManager: DynatraceTagManager,
                 private val apptentiveTagManager: ApptentiveTagManager,
                 private val adjustTagManager: AdjustTagManager,
                 private val contentSquareTagManager: ContentSquareTagManager,
                 private val isDynatraceEnabled: Boolean,
                 private val isApptentiveEnabled: Boolean) {

    private fun withBatch(closure: BatchTagManager.() -> Unit) {
        tagLooper.sendTag { batchTagManager.closure() }
    }

    private fun withAT(closure: AtTagManager.() -> Unit) {
        tagLooper.sendTag { atTagManager.closure() }
    }

    private fun withDynatrace(closure: DynatraceTagManager.() -> Unit) {
        if (!isDynatraceEnabled) return
        tagLooper.sendTag { dynatraceTagManager.closure() }
    }

    private fun withApptentive(closure: ApptentiveTagManager.() -> Unit) {
        if (!isApptentiveEnabled) return
        tagLooper.sendTag { apptentiveTagManager.closure() }
    }

    private fun withAdjust(closure: AdjustTagManager.() -> Unit) {
        tagLooper.sendTag { adjustTagManager.closure() }
    }

    private fun withContentSquare(closure: ContentSquareTagManager.() -> Unit) {
        tagLooper.sendTag { contentSquareTagManager.closure() }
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

    fun sendShowHome() {
        withApptentive {
            homeShown()
        }
    }

    fun sendAppGoesBackgroundTag() = withAT { appGoesBackground() }

    fun sendAppGoesForegroundTag() = withAT { appGoesForeground() }

    fun sendAccountAuthenticationViewTag() = withAT { accountAuthentication() }

    fun sendAuthenticationViewTag() = withAT { authentication() }

    fun sendAccountHomeViewTag() {
        withAT { accountHome() }
        withApptentive { accountHomeShown() }
    }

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

    fun sendAccountCreationAborted() = withApptentive { accountCreationAborted() }

    fun sendAccountCompletionAborted() = withApptentive { accountCompletionAborted() }

    fun sendCartViewTag() = withAT { cartDisplayed() }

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

    fun sendSignInSuccess() = withAdjust { signInSuccess() }

    fun sendUserActiveStore() = withBatch { currentActiveStore() }
    fun sendUserChoseAStore() = withBatch { userChoseAStore() }

    fun logOrderRecap(method: AccessMode,
                      timeSlot: TimeSlot,
                      cartTotalQuantity: Int,
                      totalPrice: Double,
                      orderId: String,
                      cashbackWasUsed: Boolean,
                      benefitCodeWasUsed: Boolean,
                      couponWasUsed: Boolean,
                      paymentMethod: PaymentOption?) {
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

        withApptentive {
            orderRecap(cashbackWasUsed, benefitCodeWasUsed, couponWasUsed, paymentMethod)
        }

        withAdjust {
            orderRecap(totalPrice, orderId)
        }

    }

    fun sendOrderConfirmation(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot, orderId: String, orderPlacement: OrderPlacement, shippingFees: Double, cartId: String, cartItems: List<Item>, totalPrice: Double) {
        withAT {
            orderConfirmation(timeSlot = timeSlot,
                    method = method,
                    orderId = orderId,
                    orderPlacement = orderPlacement,
                    shippingFees = shippingFees,
                    cartItems = cartItems,
                    cartId = cartId,
                    totalPrice = totalPrice)
        }

        withContentSquare {
            orderRecap(totalPrice.toFloat(), orderId)
        }
    }


    fun sendShopVisited(shopName: String) = withBatch { shopVisited(shopName) }

    fun sendUniverseVisited(universeName: String) = withBatch { universeVisited(universeName) }

    fun sendShelfVisited(shelfName: String) {
        withBatch { shelfVisited(shelfName) }
        withApptentive { shelfVisited() }
    }

    fun sendFamilyVisited(familyName: String) = withBatch { familyVisited(familyName) }

    fun sendQuickViewOpenedFromSearch(product: Product) {
        withBatch {
            quickViewVisited(product.label, product.brand)
        }

        withAT {
            showQuickViewFromSearch(product.idProduit, product.label)
        }
    }

    fun sendQuickViewOpenedFromFavourites(product: Product) = withBatch { favouriteQuickViewVisited(product.label) }

    fun sendFavouritesLeft(stats: UsualProductsStats) {
        withApptentive { favouritesLeft(stats) }
    }

    fun sendQuickViewOpenedFromFamily(product: Product, universe: String, shelf: String, family: String) {
        withBatch { quickViewVisited(product.label, product.brand) }
        withAT { showQuickViewFromFamily(product, universe, shelf, family) }
    }

    /**
     * default values used to send one time the event.
     */
    fun sendAdjustAddToCartEvent(oldQuantity: Int = 0, newQuantity: Int = 1) {
        if (newQuantity >= oldQuantity) {
            repeat(newQuantity - oldQuantity) {
                withAdjust { addToCart() }
            }
        }
    }

    fun sendAddToCartFromUniverses(product: Product,
                                   universeName: String,
                                   shelfName: String,
                                   familyName: String) {
        withBatch {
            addToCartFromUniverse(universeName, shelfName, familyName, product.label, product.brand)
        }
        withApptentive {
            productAddedToCart(product)
        }
    }

    fun sendAddToCartFromSearch(product: Product) {
        withBatch {
            addToCartFromSearch(product.label, product.brand)
        }
        withApptentive {
            productAddedToCart(product)
        }
    }

    fun sendAddToCartFromShop(product: Product) {
        withBatch {
            addToCartFromShop(product.label, product.brand)
        }
        withApptentive {
            productAddedToCart(product)
        }
    }

    fun sendUsedQuantityPicker() {
        withBatch {
            usedQuantityPicker()
        }
        withApptentive {
            usedQuantityPicker()
        }
    }

    fun sendClickOnValidateCart() = withDynatrace {
        launchCheckout()
        launchCheckoutTimeSlot()
    }

    fun sendPlaceOrder() {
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

    fun sendDeleteShippingAddress() = withBatch { deleteShippingAddress() }

    fun sendSavedUserProfile() = withBatch { saveUserProfile() }

    fun sendSaveNewPassword() = withBatch { saveUserPassword() }

    fun sendSaveNewEmail() = withBatch { saveUserEmail() }

    fun sendShowProspectus(homeProspectus: HomeProspectus, position: Int) {
        withBatch { showProspectus(homeProspectus.name) }
        withAT {
            clickOnProspectus(homeProspectus, position + 1)
            prospectusView(homeProspectus)
        }
        withApptentive {
            this.prospectusShown()
        }
    }

    fun sendProspectusLeft() {
        withApptentive {
            prospectusWasLeft()
        }
    }

    fun sendProspectusPageSwiped() {
        withApptentive {
            prospectusPageSwiped()
        }
    }


    fun chooseProspectusDisplayType(homeProspectus: HomeProspectus, mode: String) {
        withAT { selectProspectusMode(homeProspectus, mode) }
        withApptentive { prospectusModeChanged() }
    }

    fun sendSignupSuccessFromAccountCompletion() {
        withBatch { signupSuccessFromAccountCompletion() }
        withAT { signupSuccessFromAccountCompletion() }
        withApptentive { signupSuccess() }
        withAdjust { signUpSuccess() }
    }

    fun sendSignupSuccessFromCheckout() = withBatch { signupSuccessFromCheckout() }

    fun sendAddToCartFromFavourites(product: Product) {
        withBatch { addToCartFromFavourites(product.label) }
        withApptentive { productAddedToCart(product) }
    }

    fun sendFilterTypesUsage(usedTypes: Set<Filter>) {
        withBatch {
            usedTypes.forEach {
                when (it.type) {
                    BRAND -> filterBrand(it.name)
                    CRITERIA -> filterCriteria(it.name)
                    PROMO -> filterPromo(it.name)
                    CATEGORY -> filterCategory(it.name)
                }
            }
        }
        withApptentive {
            filtersUsed(usedTypes)
        }
    }

    fun sendFilterButtonPressed() {
        withBatch { filterProducts() }
        withApptentive { filtersClosed() }
    }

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

    fun sendLoyaltyTermsConfirmed(isCreation: Boolean) {
        withBatch { loyaltyTermsConfirmed() }
        withApptentive { loyaltyTermsConfirmed(isCreation) }
    }

    fun sendLeaveLoyalty() = withApptentive { loyaltyVisited() }

    fun sendLoyaltyVouchersZonePressed() {
        withAT { loyaltyVouchersZonePressed() }
    }


    fun sendEnterCheckout(price: Double, itemCount: Int, cartId: String, cartItems: List<Item>) {
        withAT {
            val totalQuantityProducts = cartItems.sumBy { it.quantityIncrementCount }
            val hasSubstitutableItem = cartItems.any { it.acceptsSubstitution }
            enterCheckout(price, totalQuantityProducts, itemCount, hasSubstitutableItem, cartItems, cartId)
        }
    }

    fun sendShowTimeSlotsFromCheckout(deliveryMethod: DeliveryMethod) = withAT { showTimeSlots(deliveryMethod) }

    fun sendTerminate() = withAT { closeApp() }

    fun sendNoDeliveryAddressOnCheckoutSlots() = withAT { noDeliveryAddressOnTimeslots() }

    fun sendAddressNotServedOnCheckoutSlots() = withAT { addressNotServedOnTimeSlots() }

    fun sendCumbersomeNotAvailableForDrive24() = withAT { cumbersomeNotAvailableForDrive24() }

    fun sendLoyaltyHomeScreenWhenUserIsPro() = withAT { loyaltyHomeWhenUserIsPro() }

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
        withApptentive {
            checkoutAborted()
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
        withApptentive {
            searchResultShown()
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

    fun sendStoreSelectorQuit() {
        withApptentive {
            storeSelectorWasLeft()
        }
    }

    fun sendStoreChosenFromLocator() {
        withApptentive {
            storeWasChosenOnLocator()
        }
    }

    fun sendSubstitutionScreen() {
        withApptentive {
            substitutionShown()
        }
    }

    fun sendProductReplaced() {
        withApptentive {
            productReplaced()
        }
    }

    fun sendClickOnCTAClearCart() {
        withApptentive {
            ctaClearCartClicked()
        }
    }

    fun sendUsedQuantityPickerOnShoppingCart() {
        withApptentive {
            usedQuantityPickerOnShoppingCart()
        }
    }

    fun sendSwipeDeleteProductOnShoppingCart() {
        withApptentive {
            this.swipedProductOnShoppingCart()
        }
    }

    fun sendVouchersShown() {
        withApptentive { vouchersVisited() }
    }

    fun sendLoadedVouchersShown(hasLoadedVouchers: Boolean) {
        withAT {
            if (hasLoadedVouchers) {
                loadedVouchersShown()
            } else {
                emptyLoadedVoucherShown()
            }
        }
    }

    fun sendAvailableVouchersShown(isFull: Boolean) {
        withAT {
            if (isFull) {
                maxVouchersDownloadedShown()
            } else {
                availableVouchersShown()
            }
        }
    }

    fun sendVoucherDetailsShown() {
        withAT { voucherDetails() }
    }

    fun sendVouchersLeft() {
        withApptentive { vouchersLeft() }
    }

    fun sendAddOneVoucher() {
        withAT { addOneVoucher() }
    }

    fun sendVouchersLoaded() {
        withApptentive { vouchersLoaded() }
        withAT { loadVouchersOnCard() }
    }

    fun sendTooManyVouchersAdded() = withAT {
        tooManyVouchersAdded()
    }

    fun sendHasNotConfirmedPreLoadedVouchers() = withAT { hasNotConfirmedPreLoadedVouchers() }

    fun sendHasNotConfirmedPreloadedVouchersAndQuit() = withAT { hasNotConfirmedPreLoadedVouchersAndQuit() }

    fun sendFeedbackVisited() {
        withApptentive {
            feedbackClicked()
        }
    }

    fun sendDownloadInfo(adjustData: JSONObject) = withAT { downloadInfo(adjustData) }

    fun sendOrderRecap(price: Float, orderNumber: String) = withContentSquare { orderRecap(price, orderNumber) }

    fun sendDelevrySlot() = withAT { hasOpenedDeleverySlots() }

    fun sendDeleveryOrWithdrawalSlots() = withAT { hasOpenedDeleveryOrWithdrawalSlots() }

    fun sendFavouriteProductsViewWhenUserNotConnected() = withAT { favouriteProductsViewWhenUserNotConnected() }

    fun sendFavouriteProductsViewWhenUserConnectedAndPdvWithoutEcommerce() = withAT { favouriteProductsViewWhenUserConnectedAndPdvWithoutEcommerce() }

    fun sendFavouriteProductsViewWhenUserConnectedAndListEmpty() = withAT { favouriteProductsViewWhenUserConnectedAndListEmpty() }

    fun sendFavouriteProductsViewWhenUserConnectedAndListNotEmpty() = withAT { favouriteProductsViewWhenUserConnectedAndListNotEmpty() }

    fun sendSecondViewCreateAccountParticular() = withAT { secondViewCreateAccountParticular() }

    fun sendProductDetailsOutOfAllPromotions() = withAT { productDetailsOutOfAllPromotions() }

    fun sendProductDetailsFromSearch() = withAT { productDetailsFromSearch() }

    fun sendProductListOfFamilyInAllProduct() = withAT { productListOfFamilyInAllProduct() }

    fun sendProductDetailsFromProductsListInPromotion() = withAT { productDetailsFromProductsListInPromotion() }

    fun sendProductDetailsFromProductsListOfStore(idPDV: String) = withAT { productDetailsFromProductsListOfStore(idPDV) }

    fun sendStoreSelector() = withAT { storeSelector() }

    fun sendFilterStoreSelector() = withAT { FilterStoreSelector() }

    fun sendStoreSelectorWithoutSearch() = withAT { storeSelectorWithoutSearch() }

    fun sendListProductsOfStore(idPDV: String) = withAT { listProductsOfStore(idPDV) }

    fun tagScreenView(appellant: String) {
        val screenName = getScreenName(appellant)
        withContentSquare {
            sendScreenView(screenName)
        }
    }

    companion object PDMData {
        lateinit var screenMap: Map<String, TagAnalyticsResponseJson.ValueJson>

        fun updatePDMScreens(map: Map<String, TagAnalyticsResponseJson.ValueJson>) {
            screenMap = map
        }

        fun getScreenName(name: String): String? {

            var screenName = screenMap.get(name)?.name
            if (TextUtils.isEmpty(screenName)) {
                screenName = name
                Timber.e("No screen name found in PDM for " + name)
            }

            return screenName
        }
    }

}
