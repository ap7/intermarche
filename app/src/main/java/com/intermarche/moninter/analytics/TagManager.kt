package com.intermarche.moninter.analytics

import android.annotation.SuppressLint
import android.content.Context
import com.intermarche.moninter.analytics.TagContext.Companion.PAGE_NAME_KEY
import com.intermarche.moninter.analytics.data.favourites.UsualProductsStats
import com.intermarche.moninter.analytics.trackers.adjust.AdjustTagManager
import com.intermarche.moninter.analytics.trackers.apptentive.ApptentiveTagManager
import com.intermarche.moninter.analytics.trackers.batch.BatchTagManager
import com.intermarche.moninter.analytics.trackers.contentsquare.ContentSquareTagManager
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceErrorName
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceTagManager
import com.intermarche.moninter.analytics.trackers.google.FireBaseTagManager
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.EventTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.FieldJson
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ValueJson
import com.intermarche.moninter.data.util.parsePDM
import com.intermarche.moninter.data.util.readFileFromAssets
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
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import org.json.JSONObject
import timber.log.Timber


class TagManager(private val tagLooper: TagLooper,
                 private val batchTagManager: BatchTagManager,
                 private val dynatraceTagManager: DynatraceTagManager,
                 private val apptentiveTagManager: ApptentiveTagManager,
                 private val adjustTagManager: AdjustTagManager,
                 private val contentSquareTagManager: ContentSquareTagManager,
                 private val isDynatraceEnabled: Boolean,
                 private val isApptentiveEnabled: Boolean,
                 private val fireBaseTagManager: FireBaseTagManager,
                 private val tagContext: TagContext) {


    private fun withBatch(closure: BatchTagManager.() -> Unit) {
        tagLooper.sendTag { batchTagManager.closure() }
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

    private fun withFireBaseAnalytics(closure: FireBaseTagManager.() -> Unit) {
        tagLooper.sendTag { fireBaseTagManager.closure() }
    }

    //================================================
    // Tags sending
    //================================================

    fun sendAppLaunchTag() {

        withBatch {
            appLaunch()
        }
    }

    fun sendShowHome() {
        withApptentive {
            homeShown()
        }
    }

    fun sendAppGoesBackgroundTag() = {}

    fun sendAppGoesForegroundTag() = {}

    fun sendAccountAuthenticationViewTag() = {}

    fun sendAuthenticationViewTag() = {}

    fun sendAccountHomeViewTag() {
        withApptentive { accountHomeShown() }
    }

    fun sendAccountAuthenticationTouchTag() = {}
    fun sendAccountLogOutTouchTag() = {}

    fun sendAccountInfoViewTag() = {}

    fun sendAccountProfileViewTag() = {}

    fun sendAccountAddressesViewTag() = {}
    fun sendAccountCredentialsViewTag() = {}
    fun sendAccountOrdersViewTag() = {}

    fun sendAccountOrdersEmptyViewTag() = {}

    fun sendAccountOrderDetailViewTag() = {}

    fun sendAccountHelpAndContactViewTag() = {}

    fun sendPartAccountCreationPartViewTag() = {}

    fun sendStep1ProAccountCreationViewTag() = {}

    fun sendStep2ProAccountCreationViewTag() = {}

    fun sendAccountCreationAborted() = withApptentive { accountCreationAborted() }

    fun sendAccountCompletionAborted() = withApptentive { accountCompletionAborted() }

    fun sendCartViewTag() = {}

    fun sendEmptyCartViewTag() = {}

    fun sendStoreDetailViewTag(id: String,
                               name: String,
                               zipCode: String?,
                               pickupModes: List<Store.AccessMode>) {

        withBatch { storeDetailView() }
    }

    fun sendStoreBottomBarNavigationTag() {

    }

    fun sendShelvesBottomBarNavigationTag() {

    }

    fun sendFavouritesBottomBarNavigationTag() {

    }

    fun sendLoyaltyBottomBarNavigationTag() {

    }

    fun sendAccountBottomBarNavigationTag() {

    }

    fun sendFirstSignUpCredentialsViewTag() {

    }

    fun sendSignUpCredentialsViewTag() {

    }

    fun sendExistingSignUpCredentialsViewTag() {

    }

    fun sendFirstValidSignUpCredentialsViewTag() {

    }

    fun sendValidSignUpCredentialsViewTag() {

    }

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

    fun sendOrderConfirmation(orderId: String, totalPrice: Double) {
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

    }

    fun sendQuickViewOpenedFromFavourites(product: Product) = withBatch { favouriteQuickViewVisited(product.label) }

    fun sendFavouritesLeft(stats: UsualProductsStats) {
        withApptentive { favouritesLeft(stats) }
    }

    fun sendQuickViewOpenedFromFamily(product: Product, universe: String, shelf: String, family: String) {
        withBatch { quickViewVisited(product.label, product.brand) }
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
        withApptentive { prospectusModeChanged() }
    }

    fun sendSignupSuccessFromAccountCompletion() {
        withBatch { signupSuccessFromAccountCompletion() }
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

    fun sendMinimumOrderDeliveryMethodMessageView(deliveryMethod: DeliveryMethod?, message: String) {

    }

    fun sendShippingAddressSelectionView() {

    }

    fun sendPaymentView(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot, isFollowingOrder: Boolean?) {

    }

    fun sendEditBillingAddressView() {

    }

    fun sendLoyaltyTermsConfirmed(isCreation: Boolean) {
        withBatch { loyaltyTermsConfirmed() }
        withApptentive { loyaltyTermsConfirmed(isCreation) }
    }

    fun sendLeaveLoyalty() = withApptentive { loyaltyVisited() }

    fun sendLoyaltyVouchersZonePressed() {
    }


    fun sendEnterCheckout(price: Double, itemCount: Int, cartId: String?, cartItems: List<Item>) {

    }

    fun sendShowTimeSlotsFromCheckout(deliveryMethod: DeliveryMethod) {
    }

    fun sendTerminate() {
    }

    fun sendNoDeliveryAddressOnCheckoutSlots() {

    }

    fun sendAddressNotServedOnCheckoutSlots() {

    }

    fun sendCumbersomeNotAvailableForDrive24() {

    }

    fun sendLoyaltyHomeScreenWhenUserIsPro() {

    }

    fun sendCheckoutDeliveryAndSlot(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot) {

    }

    fun sendItineraryToStore(storeId: String) {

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
    }

    fun sendAvailableVouchersShown(isFull: Boolean) {
    }

    fun sendVoucherDetailsShown() {
    }

    fun sendVouchersLeft() {
        withApptentive { vouchersLeft() }
    }

    fun sendAddOneVoucher() {
    }

    fun sendVouchersLoaded() {
        withApptentive { vouchersLoaded() }
    }

    fun sendTooManyVouchersAdded() {

    }

    fun sendHasNotConfirmedPreLoadedVouchers() {

    }

    fun sendHasNotConfirmedPreloadedVouchersAndQuit() {

    }

    fun sendFeedbackVisited() {
        withApptentive {
            feedbackClicked()
        }
    }

    fun sendDownloadInfo(adjustData: JSONObject) {

    }

    fun sendOrderRecap(price: Float, orderNumber: String) = withContentSquare { orderRecap(price, orderNumber) }

    fun sendDelevrySlot() {

    }

    fun sendDeleveryOrWithdrawalSlots() {

    }

    fun sendFavouriteProductsViewWhenUserNotConnected() {

    }

    fun sendFavouriteProductsViewWhenUserConnectedAndPdvWithoutEcommerce() {

    }

    fun sendFavouriteProductsViewWhenUserConnectedAndListEmpty() {

    }

    fun sendFavouriteProductsViewWhenUserConnectedAndListNotEmpty() {

    }

    fun sendSecondViewCreateAccountParticular() {

    }

    fun sendProductDetailsOutOfAllPromotions() {

    }

    fun sendProductDetailsFromSearch() {

    }

    fun sendProductListOfFamilyInAllProduct() {

    }

    fun sendProductDetailsFromProductsListInPromotion() {

    }

    fun sendProductDetailsFromProductsListOfStore(idPDV: String) {

    }

    fun sendStoreSelector() {

    }

    fun sendFilterStoreSelector() {

    }

    fun sendStoreSelectorWithoutSearch() {

    }

    fun sendListProductsOfStore(idPDV: String) {

    }

    private fun sendEventTag(appellant: String, eventLabel: String?) {
        val eventTag = getEventTag(appellant, eventLabel)
        withFireBaseAnalytics {
            eventTag?.let {
                fireBaseTagManager.sendEventTag(it)
            }
        }
    }

    private fun sendScreenNameTag(appellant: String) {
        val screenTAG = getScreenTAG(appellant)
        screenTAG?.name?.let {
            tagContext.updateEventScreen(it)
        }
        withContentSquare {
            contentSquareTagManager.sendScreenView(screenName = screenTAG?.name, technicalName = appellant)
        }
        withFireBaseAnalytics {
            screenTAG?.let {
                fireBaseTagManager.sendScreenTag(it)
            }
        }
    }

    @SuppressLint("CheckResult")
    fun tagScreenView(context: Context, appellant: String) {
        tagContext.updateEventScreen(appellant)
        if (screenList.isEmpty()) {
            initPDMData(context)
                    .subscribe({
                                   sendScreenNameTag(appellant)
                               }, {
                                   Timber.e(it.toString())
                               })
        } else {
            sendScreenNameTag(appellant)
        }

    }


    @SuppressLint("CheckResult")
    fun tagEvent(context: Context, appellant: String, eventLabel: String?) {
        if (eventsTagList.isEmpty()) {
            initPDMData(context)
                    .subscribe({
                                   sendEventTag(appellant, eventLabel)
                               }, {
                                   Timber.e(it.toString())
                               })
        } else {
            sendEventTag(appellant, eventLabel)
        }

    }


    private fun initPDMData(context: Context): Observable<Unit> {
        return Observable.fromCallable {
            readFileFromAssets(context, PDM_FILE_NAME)
        }.subscribeOn(ItmSchedulers.io())
                .flatMap {
                    parsePDM(it)
                }
                .observeOn(ItmSchedulers.mainThread())
                .map {
                    screenList = it.screens
                    eventsTagList = it.events

                }
    }

    private var screenList: List<ScreenTAG> = emptyList()
    private var eventsTagList: List<EventTag> = emptyList()

    private fun getEventTag(name: String, eventLabel: String?): EventTag? {
        val eventTag = eventsTagList.firstOrNull {
            it.technicalName == name
        }
        eventTag?.let { tag ->
            val newParams: ArrayList<FieldJson> = ArrayList()
            tag.value.params.forEach {
                val value = it.value
                when {
                    it.key == EVENT_LABEL_KEY -> newParams.add(FieldJson(it.key,
                                                                         value = if (value is String) {
                                                                             if (value.startsWith("%")) {
                                                                                 eventLabel
                                                                                         ?: "undefined"
                                                                             } else {
                                                                                 value
                                                                             }
                                                                         } else {
                                                                             "undefined"
                                                                         }, values = null))
                    it.key == EVENT_SCREEN_KEY -> newParams.add(FieldJson(it.key, value = tagContext.screensVariables[EVENT_SCREEN_KEY]
                            ?: "undefined", values = null))
                    else -> newParams.add(FieldJson(key = it.key, value = it.value, values = null))
                }

            }
            val newValue = tag.value.copy(params = newParams)
            return tag.copy(value = newValue)
        } ?: kotlin.run {
            return null
        }
    }

    private fun getScreenTAG(name: String): ScreenTAG? {
        val screenTAG = screenList.firstOrNull {
            it.technicalName == name
        }
        screenTAG?.let { tag ->
            val newParams: ArrayList<FieldJson> = ArrayList()
            tag.value.params.forEach {
                val value = it.value
                if (value is String && value.startsWith("%")) {
                    newParams.add(FieldJson(key = it.key, value = tagContext.screensVariables[it.key]
                            ?: "undefined", values = null))
                } else {
                    newParams.add(FieldJson(key = it.key, value = it.value, values = null))
                }
            }

            return ScreenTAG(name = tag.name, technicalName = tag.technicalName, value = ValueJson(name = tag.value.name, params = newParams))

        } ?: kotlin.run {
            return null
        }

    }

    companion object PDMData {
        const val PDM_FILE_NAME = "pdm.json"
        const val SCREEN_EVENT_PROFESSIONAL_STEP = "creation_compte_identifiants_professionnel"
        const val SCREEN_EVENT_PARTICULAR_STEP = "creation_compte_identifiants_particulier"
        const val SCREEN_EVENT_CONFIRMATION = "creation_compte_confirmation"
        const val SCREEN_EVENT_SUCCESS = "creation_compte_activation"
        const val SCREEN_EVENT_ALREADY_ACTIVATED = "creation_compte_error_already_activated"
        const val SCREEN_EVENT_DRIVE_STEP = "screen_drive_timeslot"
        const val SCREEN_EVENT_LIVRAISON_STEP = "screen_livraison_timeslot"
        const val SCREEN_EVENT_CHECKOUT_DRIVE_STEP = "screen_payment_drive_timeslot"
        const val SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP = "screen_payment_livraison_timeslot"
        const val SCREEN_EVENT_STEP_ONE = "onboarding_bienvenue"
        const val SCREEN_EVENT_STEP_TWO = "onboarding_prospectus"
        const val SCREEN_EVENT_STEP_THREE = "onboarding_fid"
        const val EVENT_LABEL_KEY = "event_label"
        const val EVENT_SCREEN_KEY = "event_screen"
    }
}
