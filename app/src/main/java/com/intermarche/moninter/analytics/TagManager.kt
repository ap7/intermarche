@file:Suppress("ImportOrdering")

package com.intermarche.moninter.analytics

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.data.OrderHistoryAnalyticsKeys.INTERACTION_MORE_MENU_MON_COMPTE
import com.intermarche.moninter.analytics.data.OrderHistoryAnalyticsKeys.MoreMenuAction
import com.intermarche.moninter.analytics.trackers.adjust.AdjustTagManager
import com.intermarche.moninter.analytics.trackers.batch.BatchTagManager
import com.intermarche.moninter.analytics.trackers.contentsquare.ContentSquareTagManager
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceErrorName
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceTagManager
import com.intermarche.moninter.analytics.trackers.google.FireBaseTagManager
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager.Direction
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.EventTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.FieldJson
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ValueJson
import com.intermarche.moninter.data.util.parsePDM
import com.intermarche.moninter.data.util.readFileFromAssets
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.tickets.detail.ReceiptType
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.CANCEL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.statup.RxStartAppWorker
import com.intermarche.moninter.tools.isFrFlavor
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorViewModel.GATagTemplate
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorViewModel.GATagTemplate.ECOM
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorViewModel.GATagTemplate.INTERACTION
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorViewModel.GATagTemplate.SCREEN
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity.Companion.ITM_PRODUCT_DETAILS_SCREEN_NAME
import com.intermarche.moninter.ui.product.shelves.view.ContributionTileUi
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.utils.toJavaArrayList
import com.usabilla.sdk.ubform.Usabilla
import io.reactivex.Observable
import io.reactivex.rxkotlin.plusAssign
import java.util.Collections
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.awaitFirst
import kotlinx.coroutines.withContext
import timber.log.Timber

@OptIn(DelicateCoroutinesApi::class)
@Suppress("LargeClass", "TooManyFunctions", "LongParameterList")
class TagManager(
    private val tagLooper: TagLooper,
    private val batchTagManager: BatchTagManager,
    private val dynatraceTagManager: DynatraceTagManager,
    private val adjustTagManager: AdjustTagManager,
    private val contentSquareTagManager: ContentSquareTagManager,
    private val isDynatraceEnabled: Boolean,
    private val fireBaseTagManager: FireBaseTagManager,
    private val onlinePreferences: OnlinePreferences,
    private val userProfile: UserProfile,
    val tagContext: TagContext,
    private val retailMediaUseCase: RetailMediaUseCase,
    private val pixieTagManager: PixieTagManager,
    private val context: Context,
    private val winePartnerProvider: WinePartnerProvider,
    private val coroutineScope: CoroutineScope = GlobalScope,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : UpdateUserPropertiesListener, RxStartAppWorker() {

    private var startTimeChatBot: Long? = null

    fun setStartTimeChatBot() {
        startTimeChatBot = System.currentTimeMillis()
    }

    fun isUserInChatBot(): Boolean = startTimeChatBot != null
    fun getDurationChatBot(): Long {
        return startTimeChatBot?.let {
            val duration = (System.currentTimeMillis() - it) / 1000
            startTimeChatBot = null
            return duration
        } ?: 0
    }

    fun getDataLayerDebugger(): TagDebug<out Any> {
        return object : TagDebug<Pair<String, Any?>>() {
            override val debugger: String = "DATA LAYER"
            override fun Pair<String, Any?>.format(): Pair<String, List<String>> {
                return first to listOf(second.toString())
            }
        }.apply {
            tagContext.screensVariables.entries.forEach {
                addTag(it.key to it.value)
            }

            tagContext.userProperties.entries.forEach {
                addTag(it.key to it.value)
            }
        }
    }

    fun getAdjustDebugger(): TagDebug<out Any> {
        return adjustTagManager.getDebugger()
    }

    fun getContentSquareDebugger(): TagDebug<out Any> {
        return contentSquareTagManager.getDebugger()
    }

    fun getFirebaseDebuggers(): List<TagDebug<out Any>> {
        return ArrayList<TagDebug<out Any>>().apply {
            add(fireBaseTagManager.getScreenDebug())
            add(fireBaseTagManager.getInteractionDebug())
            add(fireBaseTagManager.getPurchaseDebug())
            add(fireBaseTagManager.getEcomDebug())
            add(fireBaseTagManager.getUserDebug())
        }
    }

    private val screenQueue: MutableList<Triple<String, String?, String?>> =
        Collections.synchronizedList(mutableListOf())
    private val screenBlocImpressionQueue: MutableList<Pair<String, String?>> =
        Collections.synchronizedList(mutableListOf())

    init {
        tagContext.fetchDataLayerFinished.onEach {
            screenQueue.forEach {
                tagScreenView(it.first, it.second, it.third)
            }
            screenQueue.clear()
            screenBlocImpressionQueue.forEach {
                tagScreenBlocView(it.first, it.second)
            }
            screenBlocImpressionQueue.clear()
        }.flowOn(backgroundDispatcher).launchIn(ProcessLifecycleOwner.get().lifecycleScope)
    }

    fun getDynatraceDebugger(): TagDebug<out Any> {
        return dynatraceTagManager.getDebugger()
    }

    private fun withBatch(closure: BatchTagManager.() -> Unit) {
        tagLooper.sendTag { batchTagManager.closure() }
    }

    private fun withDynatrace(closure: DynatraceTagManager.() -> Unit) {
        if (!isDynatraceEnabled) return
        tagLooper.sendTag { dynatraceTagManager.closure() }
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

    fun getDebuggerEvents(type: GATagTemplate): List<Pair<String, Pair<String, Bundle>>> {
        return when (type) {
            SCREEN -> fireBaseTagManager.getScreenDebug().getTagsForPdm()
            ECOM -> fireBaseTagManager.getEcomDebug().getTagsForPdm()
            INTERACTION -> fireBaseTagManager.getInteractionDebug().getTagsForPdm()
        }
    }

    // ================================================
    // Tags sending
    // ================================================

    fun sendAppLaunchTag() {
        withBatch {
            appLaunch()
        }
    }

    fun sendSignInSuccess() = withAdjust { signInSuccess() }

    fun sendUserActiveStore() = withBatch { currentActiveStore() }
    fun sendUserChoseAStore() = withBatch { userChoseAStore() }

    fun logOrderRecap(
        timeSlot: TimeSlot,
        totalPrice: Double,
        orderId: String,
        productIds: List<String>
    ) {
        withBatch {
            orderRecap(
                timeSlot.start.toLocalDate(),
                timeSlot.start.toLocalTime()
            )
        }

        withAdjust {
            orderRecap(totalPrice, orderId, productIds)
        }
    }

    fun logScanSmartConso() {
        withBatch {
            scanFeedback()
        }
    }

    @DelicateCoroutinesApi
    fun sendOrderConfirmation(
        orderId: String,
        totalPrice: Double,
        orderType: String,
        itmOrderValue: Double,
        itmOrderId: String,
        items: List<Item>
    ) {
        withContentSquare {
            orderRecap(
                totalPrice.toFloat(),
                orderId,
                orderType,
                itmOrderValue.toString(),
                itmOrderId
            )
        }
        if (items.isNotEmpty()) {
            sendOrderFloodlight(orderId, totalPrice = itmOrderValue, items)
        }
        pixieTagManager.sendPurchase(orderId = orderId, items = items)
    }

    @SuppressLint("CheckResult")
    private fun sendOrderFloodlight(orderId: String, totalPrice: Double, items: List<Item>) {
        if (isFrFlavor()) {
            retailMediaUseCase.sendOrderTag(
                BuildConfig.DEBUG,
                orderId = orderId,
                orderAmount = totalPrice,
                items = items
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    Timber.d("Floodlight sent")
                }, {
                    Timber.e("Floodlight error $it")
                })
        }
    }

    fun sendRetailMediaImpression(
        retailMediaAd: RetailMediaAd,
        from: RetailMediaFromCalled
    ) {
        sendRetailMediaUrlTags(retailMediaAd.impressionTrackers)
        sendRetailMediaPrintEcom(
            retailMediaPlacement = retailMediaAd,
            from = from
        )
    }

    fun sendRetailMediaInteraction(
        auctionId: String,
        direction: Direction
    ) {
        pixieTagManager.sendUserAdsInteraction(auctionId, direction)
    }

    fun sendRetailMediaClick(
        retailMediaAd: RetailMediaAd,
        from: RetailMediaFromCalled,
        enableRetailMediaTags: Boolean = true
    ) {
        if (enableRetailMediaTags) {
            sendRetailMediaUrlTags(retailMediaAd.clickTrackers)
        }
        sendRetailMediaClickEcom(
            retailMediaPlacement = retailMediaAd,
            from = from
        )
        sendRetailMediaClickInteraction(
            retailMediaPlacement = retailMediaAd,
            from = from
        )
    }

    fun updateLoyaltyInfos(infos: LoyaltyState.Infos?) {
        batchTagManager.updateLoyaltyInfos(infos)
    }

    fun updateConsoMieuxInfos(nbQuestion: Int, finished: Boolean) {
        batchTagManager.updateConsoMieuxInfos(nbQuestion, finished)
    }

    @SuppressLint("CheckResult")
    private fun sendRetailMediaUrlTags(urls: List<String>?) {
        if (urls.isNullOrEmpty()) return
        retailMediaUseCase.sendUrlsTag(urls)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.io())
            .subscribe({
                Timber.d("retail media url sent")
            }, {
                Timber.e("retail media url $it")
            })
    }

    fun sendShopVisited(shop: Shop) {
        withBatch {
            shopVisited(shop.title)
        }
        tagContext.updateBoutiquePageName(shop.title)
        tagContext.updateBoutiquePageId(shop.shopId)
        tagScreenView(SCREEN_SHOP)
    }

    fun sendUniverseVisited(universeName: String) = withBatch { universeVisited(universeName) }

    fun sendShelfVisited(shelfName: String) {
        withBatch { shelfVisited(shelfName) }
    }

    fun sendFamilyVisited(familyName: String) = withBatch { familyVisited(familyName) }

    fun sendQuickViewOpenedFromSearch(product: Product) {
        withBatch {
            quickViewVisited(product.label, product.brand)
        }
    }

    fun sendQuickViewOpenedFromFavourites(product: Product) =
        withBatch { favouriteQuickViewVisited(product.label) }

    fun sendStickersBalances(stickersBalances: List<StickersBalance>) {
        stickersBalances.forEach {
            withBatch { sendStickersBalance(it) }
        }
    }

    fun removeStickersBalances(stickersBalances: List<StickersBalance>?) {
        stickersBalances?.forEach {
            withBatch { removeStickersBalance(it) }
        }
    }

    /**
     * default values used to send one time the event.
     */
    private fun sendAdjustAddToCartEvent(
        oldQuantity: Int = 0,
        newQuantity: Int = 1,
        isMarketPlace: Boolean,
        productId: String
    ) {
        if (newQuantity >= oldQuantity) {
            repeat(newQuantity - oldQuantity) {
                withAdjust {
                    if (isMarketPlace) addToMKPCart() else addToCart(productId)
                }
            }
        }
    }

    fun sendAdjustProspectusEvent() {
        withAdjust { adjustProspectusTag() }
    }

    fun sendAdjustFidCreationEvent() {
        withAdjust { adjustFidCreationTag() }
    }

    fun sendAdjustFidLinkingEvent() {
        withAdjust { adjustFidLinkingTag() }
    }

    fun sendAdjustFirstOrderEvent() {
        withAdjust { adjustFirstOrderTag() }
    }

    fun sendPlaceOrder() {
        // TODO check why this tag was never used
        withDynatrace {
            finishCheckoutPayment()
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

    fun sendSignupSuccessFromAccountCompletion() {
        withAdjust { signUpSuccess() }
    }

    fun sendFilterTypesUsage(usedTypes: Set<Filter>) {
        tagContext.updatePageFilter(usedTypes)
        if (usedTypes.isNotEmpty()) {
            val eventLabel = usedTypes.joinToString("::") { it.name.toSlugify() }
            tagEvent(INTERACTION_FILTER, eventLabel)
        }
    }

    fun sendFilterButtonPressed() {
        withBatch { filterProducts() }
    }

    fun sendCumbersomeNotAvailableForDrive24() {
        tagEvent(INTERACTION_PRODUCT_CUMBERSOME)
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
        tagEvent(INTERACTION_CHECKOUT_LEAVE)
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

    private fun sendEComTag(
        appellant: String,
        eventLabel: String?,
        extra: ArrayList<Bundle>?,
        singleElement: Boolean = false
    ) {
        val eComTag = getEComTag(appellant, extra, eventLabel, singleElement)
        if (eComTag != null) {
            withFireBaseAnalytics {
                fireBaseTagManager.sendEcomTag(eComTag)
            }
        }
    }

    private fun sendEventTag(
        appellant: String,
        eventLabel: String?,
        eventPageName: String? = null
    ) {
        val eventTag = getEventTag(appellant, eventLabel, eventPageName)
        withFireBaseAnalytics {
            eventTag?.let {
                fireBaseTagManager.sendEventTag(it)
            }
        }
    }

    fun tagScreenBlocView(
        technicalLabel: String,
        overrideTagName: String? = null
    ) {
        coroutineScope.launch(backgroundDispatcher) {
            if (!isPdmParsed) {
                kotlin.runCatching {
                    initPDMData().awaitFirst()
                }
            }
            sendScreenBlocTagName(
                technicalLabel = technicalLabel,
                overrideTagName = overrideTagName
            )
        }
    }

    private fun sendScreenBlocTagName(
        technicalLabel: String,
        overrideTagName: String? = null
    ) {
        if (tagContext.isFetchingDataLayer()) {
            screenBlocImpressionQueue.add(Pair(technicalLabel, overrideTagName))
        } else {
            val screenTAG = getScreenTAG(technicalLabel)
            overrideTagName?.takeIf { it.isNotBlank() }?.let { tagName ->
                screenTAG?.value?.params?.firstOrNull { it.key == PAGE_NAME_KEY }?.value = tagName
            }
            screenTAG?.name =
                screenTAG?.value?.params?.firstOrNull { it.key == PAGE_NAME_KEY }?.value.toString()
            screenTAG?.let { tag ->
                withFireBaseAnalytics {
                    fireBaseTagManager.sendScreenTag(tag)
                }
            }
        }
    }

    private fun sendScreenNameTag(
        appellant: String,
        contentSquareScreenName: String?,
        overrideTagName: String? = null
    ) {
        Timber.e("appellant $appellant")
        if (tagContext.isFetchingDataLayer()) {
            screenQueue.add(Triple(appellant, contentSquareScreenName, overrideTagName))
        } else {
            val screenTAG = getScreenTAG(appellant)
            if (screenTAG != null) {
                val pageName = getPageNameValue(screenTAG, appellant)
                tagContext.updatePageName(pageName = pageName)
            }

            val computedScreenTag = if (overrideTagName.isNullOrBlank()) {
                tagContext.screensVariables[PAGE_NAME_KEY]
            } else {
                overrideTagName
            }
            computedScreenTag.toString().apply {
                tagContext.updateEventScreen(screenName = this)
                screenTAG?.name = this
                screenTAG?.value?.params?.firstOrNull { it.key == PAGE_NAME_KEY }?.value = this
            }
            screenTAG?.let { tag ->
                tag.value.params.firstOrNull { fieldJson ->
                    fieldJson.key == PAGE_TYPE_KEY
                }?.value.toString().let {
                    tagContext.updatePageType(it)
                }
                withContentSquare {
                    contentSquareTagManager.sendScreenView(
                        screenName = contentSquareScreenName ?: tag.name,
                        technicalName = appellant
                    )
                }
                withFireBaseAnalytics {
                    fireBaseTagManager.sendScreenTag(tag)
                }
            }
        }
    }

    private fun getPageNameValue(screenTag: ScreenTAG?, appellant: String): String {
        // We stop using the screen.name value as a page_name since it is now only the
        // business name (column B of the PDM)
        // We fetch the value.params.page_name value as it is now the only correct source (column AA)
        val pageName = screenTag?.value?.params?.firstOrNull {
            it.key == PAGE_NAME_KEY
        }?.value

        return pageName?.toString() ?: appellant
    }

    override fun onUpdateUserProperties() {
        coroutineScope.launch(backgroundDispatcher) {
            fireBaseTagManager.sendUserPropriety(tagContext.userProperties)
        }
    }

    @SuppressLint("CheckResult")
    fun tagScreenView(
        appellant: String,
        contentSquareScreenName: String? = null,
        overrideTagName: String? = null
    ) {
        coroutineScope.launch(backgroundDispatcher) {
            if (!isPdmParsed) {
                kotlin.runCatching {
                    initPDMData().awaitFirst()
                }
            }
            sendScreenNameTag(
                appellant = appellant,
                contentSquareScreenName = contentSquareScreenName,
                overrideTagName = overrideTagName
            )
        }
    }

    @SuppressLint("CheckResult")
    fun tagEvent(
        appellant: String,
        eventLabel: String? = null,
        eventPageName: String? = null
    ) {
        if (!isPdmParsed) {
            initPDMData()
                .subscribe({
                    sendEventTag(appellant, eventLabel, eventPageName)
                }, {
                    Timber.e(it.toString())
                })
        } else {
            sendEventTag(appellant, eventLabel, eventPageName)
        }
    }

    @SuppressLint("CheckResult")
    private fun tagEComEvent(
        appellant: String,
        extraBundle: ArrayList<Bundle>?,
        eventLabel: String? = null,
        singleElement: Boolean = false
    ) {
        if (!isPdmParsed) {
            initPDMData()
                .subscribe({
                    sendEComTag(
                        appellant,
                        extra = extraBundle,
                        eventLabel = eventLabel,
                        singleElement = singleElement
                    )
                }, {
                    Timber.e(it.toString())
                })
        } else {
            sendEComTag(
                appellant,
                extra = extraBundle,
                eventLabel = eventLabel,
                singleElement = singleElement
            )
        }
    }

    private fun initPDMData(): Observable<Unit> {
        return Observable.fromCallable {
            readFileFromAssets(context, PDM_FILE_NAME)
        }.subscribeOn(ItmSchedulers.io())
            .flatMap {
                parsePDM(it)
            }
            .map {
                screenList = it.screens ?: emptyList()
                eventsTagList = it.events ?: emptyList()
                eComTagList = it.eComTag ?: emptyList()
                purchaseTagList = it.purchases ?: emptyList()
                isPdmParsed = true
            }
    }

    private var screenList: List<ScreenTAG> = emptyList()
    private var eventsTagList: List<EventTag> = emptyList()
    private var eComTagList: List<EventTag> = emptyList()
    private var purchaseTagList: List<EventTag> = emptyList()
    private var isPdmParsed = false

    data class EComTag(val eComBundle: Bundle, val name: String)

    private fun getEComTag(
        appellant: String,
        extra: ArrayList<Bundle>?,
        eventLabel: String?,
        singleElement: Boolean = false
    ): EComTag? {
        val eComTag = eComTagList.firstOrNull {
            it.technicalName == appellant
        }
        return eComTag?.value?.let { valueJson ->
            val name = valueJson.name.toSlugify()
            val ecomBundleJson = valueJson.params.firstOrNull {
                it.key == ECOM_BUNDLE_KEY
            }
            val eComBundle = Bundle()
            ecomBundleJson?.values?.forEach { json ->
                if (json.key?.uppercase() == EVENT_LABEL_KEY.uppercase()) {
                    if (eventLabel != null) {
                        eComBundle.putString(json.key, eventLabel.toSlugify())
                    } else {
                        eComBundle.putString(json.key, defineValue(json.value))
                    }
                } else {
                    if (json.key == "checkout_step") {
                        eComBundle.putInt(json.key, defineValue(json.value).toIntOrNull() ?: 0)
                    } else {
                        eComBundle.putString(json.key, defineValue(json.value))
                    }
                }
            }
            val extraJson = valueJson.params.firstOrNull {
                it.key != ECOM_BUNDLE_KEY
            }
            extraJson?.key?.let { key ->
                extra?.let {
                    if (extra.isNotEmpty()) {
                        if (!singleElement) {
                            eComBundle.putParcelableArrayList(key, extra)
                        } else {
                            eComBundle.putBundle(key, extra.first())
                        }
                    }
                }
            }
            EComTag(eComBundle = eComBundle, name = name)
        }
    }

    private fun defineValue(value: String): String {
        return if (value.startsWith(PREFIX_GA) && value.endsWith(PREFIX_GA)) {
            val keyLocal = value.replace("%", "")
            tagContext.getScreenVariable(keyLocal)?.toString()?.toSlugify() ?: UNDEFINED
        } else {
            value
        }
    }

    @Suppress("NestedBlockDepth")
    private fun getEventTag(
        name: String,
        eventLabel: String?,
        eventPageName: String?
    ): EventTag? {
        val eventTag = eventsTagList.firstOrNull {
            it.technicalName == name
        }
        eventTag?.let { tag ->
            val newParams: ArrayList<FieldJson> = ArrayList()
            tag.value.params.forEach {
                when (it.key) {
                    EVENT_LABEL_KEY -> newParams.add(
                        FieldJson(
                            it.key,
                            value = eventLabel?.toSlugify() ?: defineValue(it.value as String),
                            values = null
                        )
                    )

                    EVENT_SCREEN_KEY -> if (eventPageName != null) {
                        newParams.add(FieldJson(it.key, value = eventPageName, values = null))
                    } else {
                        newParams.add(
                            FieldJson(
                                it.key,
                                value = if (it.value.toString().startsWith(PREFIX_GA)) {
                                    tagContext.screensVariables[EVENT_SCREEN_KEY] ?: UNDEFINED
                                } else {
                                    it.value
                                },
                                values = null
                            )
                        )
                    }

                    else -> newParams.add(
                        FieldJson(
                            key = it.key,
                            value = it.value,
                            values = null
                        )
                    )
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
            it.technicalName.trim() == name.trim() || it.name.trim() == name.trim()
        }
        screenTAG?.let { tag ->
            val newParams: ArrayList<FieldJson> = ArrayList()
            tag.value.params.forEach {
                val value = it.value
                if (value is String && value.startsWith(PREFIX_GA)) {
                    val screenVariable = tagContext.getScreenVariable(it.key)
                    // check for nonNull values before sending them
                    // if they are null, don't send the tag -> they should never be null
                    // reproductible in edge cases such as doing a search, doing something else and doing another search
                    if (tagContext.nonNullKeys.contains(it.key) && screenVariable == null) {
                        return@let null
                    }
                    val v = screenVariable.toString().toSlugify()

                    newParams.add(FieldJson(key = it.key, value = v, values = null))
                } else {
                    newParams.add(FieldJson(key = it.key, value = it.value, values = null))
                }
            }

            return ScreenTAG(
                name = tag.name,
                technicalName = tag.technicalName,
                value = ValueJson(name = tag.value.name, params = newParams)
            )
        } ?: kotlin.run {
            return null
        }
    }

    @DelicateCoroutinesApi
    @Suppress("CyclomaticComplexMethod")
    fun tagAddToCart(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        from: ADD_TO_CART_FROM = ADD_TO_CART_FROM.CLASSIC,
        isInDetails: Boolean = false,
        productNutrition: ProductNutrition? = null,
        searchProductData: SearchProductData? = null,
        auctionId: String? = null
    ) {
        sendAdjustAddToCartEvent(
            oldQuantity = oldQuantity,
            newQuantity = newQuantity,
            isMarketPlace = product.isMarketPlace,
            productId = product.ean13.orEmpty()
        )
        if (auctionId != null && newQuantity > 0) {
            pixieTagManager.sendAddToCart(product, auctionId, newQuantity)
        }
        if (newQuantity > oldQuantity) {
            val bundleArray = ArrayList<Bundle>()
            bundleArray.add(
                product.toBundle(
                    newQuantity - oldQuantity,
                    index = searchProductData?.position,
                    productNutrition = productNutrition,
                    isInDetails = isInDetails,
                    keyword = searchProductData?.searchKeyword
                )
            )
            updatePageProperties()
            tagEComEvent(
                appellant = from.tagEcomEvent,
                extraBundle = bundleArray,
                singleElement = true
            )
        } else {
            sendRemoveFromCartECom(
                product,
                quantityToRemove = oldQuantity - newQuantity,
                appellant = if (from == ADD_TO_CART_FROM.AUTO_COMPLETE) {
                    ECOM_REMOVE_FROM_CART_COMPLETION
                } else {
                    "ecom_remove_from_cart"
                }
            )
        }
    }

    data class SearchProductData(val searchKeyword: String?, val position: Int?)

    fun sendRemoveFromCartECom(
        product: Product,
        quantityToRemove: Int,
        appellant: String = "ecom_remove_from_cart"
    ) {
        val bundleArray = ArrayList<Bundle>()
        bundleArray.add(
            product.toBundle(
                quantityToRemove,
                productNutrition = null,
                isInDetails = false
            )
        )
        updatePageProperties()
        tagEComEvent(
            appellant = appellant,
            extraBundle = bundleArray,
            singleElement = true
        )
    }

    fun sendClearCartECOM(items: List<Item>) {
        items.forEach {
            updatePageProperties()
            sendRemoveFromCartECom(
                product = it.product,
                quantityToRemove = it.quantityIncrementCount,
                appellant = "ecom_clear_cart"
            )
        }
    }

    fun sendEditorialTilesImpression(editorialTile: ContributionTileUi) {
        tagScreenBlocView(
            technicalLabel = IMPRESSION_EDITORIAL_TILES,
            overrideTagName = "tuile_edito_${editorialTile.computeTrackingEventLabel()}"
        )
    }

    fun sendEditorialTileClick(editorialTile: ContributionTileUi) {
        tagEvent(
            appellant = INTERACTION_EDITORIAL_TILES,
            eventLabel = editorialTile.computeTrackingEventLabel()
        )
    }

    fun sendGalleriesECom(homeShop: List<HomeShop>, from: GalleriesFromCalled) {
        homeShop.map {
            tagEComEvent(
                appellant = "ecom_autopromo_print",
                extraBundle = arrayListOf(it.toBundle(from)),
                eventLabel = it.title.toSlugify()
            )
        }
    }

    fun sendGallerieClickECom(homeShop: HomeShop, from: GalleriesFromCalled) {
        updatePageProperties()
        tagEComEvent(
            appellant = "ecom_autopromo_selected",
            extraBundle = arrayListOf(homeShop.toBundle(from)),
            eventLabel = homeShop.title
        )
    }

    private fun sendRetailMediaClickInteraction(
        retailMediaPlacement: RetailMediaAd,
        from: RetailMediaFromCalled
    ) {
        retailMediaPlacement.callToAction?.shopId?.let {
            tagEvent("interaction_helena_shop", it, from.value)
        }
    }

    private fun sendRetailMediaPrintEcom(
        retailMediaPlacement: RetailMediaAd,
        from: RetailMediaFromCalled
    ) {
        val bundle = retailMediaPlacement.toBundle(from)
        bundle?.let {
            tagEComEvent(
                appellant = "ecom_autopromo_print",
                extraBundle = arrayListOf(bundle),
                eventLabel = retailMediaPlacement.toItemName(from)
            )
        }
    }

    private fun sendRetailMediaClickEcom(
        retailMediaPlacement: RetailMediaAd,
        from: RetailMediaFromCalled
    ) {
        val bundle = retailMediaPlacement.toBundle(from)
        bundle?.let {
            tagEComEvent(
                appellant = "ecom_autopromo_selected",
                extraBundle = arrayListOf(bundle),
                eventLabel = retailMediaPlacement.toItemName(from)
            )
        }
    }

    fun sendProductClickECom(product: Product, quantity: Int) {
        updatePageProperties()
        tagEComEvent(
            appellant = "ecom_product_selected",
            extraBundle = arrayListOf(
                product.toBundle(
                    quantity,
                    productNutrition = null,
                    isInDetails = false
                )
            ),
            singleElement = true
        )
    }

    fun sendProductDetailECom(
        product: Product,
        quantity: Int,
        productNutrition: ProductNutrition?,
        technicalName: String = "ecom_product_detail"
    ) {
        tagEComEvent(
            appellant = technicalName,
            extraBundle = arrayListOf(
                product.toBundle(
                    quantity,
                    productNutrition = productNutrition,
                    isInDetails = true
                )
            ),
            singleElement = true
        )
    }

    fun sendProductScanECom(
        product: Product,
        productNutrition: ProductNutrition?
    ) {
        tagEComEvent(
            appellant = "ecom_scan_product",
            extraBundle = arrayListOf(
                product.toBundle(
                    0,
                    productNutrition = productNutrition,
                    isInDetails = true
                )
            ),
            singleElement = true
        )
    }

    fun sendSelectedProductSearchAutoCompleteECom(
        product: Product,
        searchProductData: SearchProductData? = null
    ) {
        product.familyId?.toString()?.let {
            tagContext.screensVariables[PRODUCT_CATEGORY_ID_KEY] = it
        }

        searchProductData?.searchKeyword?.let {
            tagContext.screensVariables[LIST_NAME_KEY] = it
        }

        val bundle = product.toBundle(
            index = searchProductData?.position,
            productNutrition = null,
            isInDetails = false,
            acceptSubstitution = product.isSubstitutable,
            quantity = product.quantityIncrement,
            keyword = searchProductData?.searchKeyword
        )
        tagEComEvent(
            appellant = "interaction_search_sponsored_cell",
            extraBundle = arrayListOf(bundle)
        )
    }

    fun sendAddToSHoppingListInteractionEvent(productId: String) {
        tagEvent(
            appellant = context.getString(R.string.produt_add_to_list),
            eventLabel = productId
        )
    }

    fun setBatchDoNotDisturbMode(isActivated: Boolean) {
        batchTagManager.setBatchDoNotDisturbMode(isActivated)
    }

    fun sendDisplayCartECom(items: List<Item>) {
        tagEComEvent(
            appellant = "ecom_cart_display",
            extraBundle = items.map {
                it.product.toBundle(
                    quantity = it.product.getQuantity(it.quantityIncrementCount),
                    productNutrition = null,
                    isInDetails = false
                )
            }.toJavaArrayList()
        )
    }

    fun sendCheckoutStepECom(items: List<Item>) {
        tagEComEvent(
            appellant = "ecom_checkout_step",
            extraBundle = items.map {
                it.product.toBundle(
                    quantity = it.quantityIncrementCount,
                    productNutrition = null,
                    isInDetails = false
                )
            }.toJavaArrayList()
        )
    }

    fun sendCheckoutNext(screenTechnicalName: String? = null) {
        val doSend = {
            val pageName = resolveScreenName(screenTechnicalName)

            tagEvent(
                INTERACTION_CHECKOUT_NEXT,
                pageName,
                pageName
            )
        }

        if (!isPdmParsed) {
            initPDMData().subscribe({ doSend() })
        } else {
            doSend()
        }
    }

    fun resolveScreenName(screenTechnicalName: String?): String? =
        screenTechnicalName?.let { technicalName ->
            screenList.firstOrNull { tag ->
                tag.technicalName.trim().equals(technicalName.trim(), true) ||
                    tag.name.trim() == technicalName.trim()
            }?.name?.trim()
        }

    fun sendOrderPurchaseTag(orderPurchaseTag: OrderPurchaseTag, isMkpOrder: Boolean = false) {
        if (!isMkpOrder) {
            winePartnerProvider.trackPurchaseEnds(orderPurchaseTag)
        }

        val orderBundle = orderPurchaseTag.toBundlePurchase()
        val purchaseTagName = "purchase"
        val mkpPurchaseTagName = "ecommerce_mkp_confirmation_commande"
        val purchaseTag = eComTagList.firstOrNull {
            it.technicalName == if (isMkpOrder) mkpPurchaseTagName else purchaseTagName
        }
        val bundleToSend = Bundle()
        if (purchaseTag != null) {
            purchaseTag.value.params.forEach {
                if (it.key == ECOM_BUNDLE_KEY) {
                    it.values?.forEach {
                        if (it.value.startsWith(PREFIX_GA)) {
                            bundleToSend.putString(it.key, defineValue(it.value, orderBundle))
                        } else {
                            bundleToSend.putString(it.key, it.value)
                        }
                    }
                }
            }
            fireBaseTagManager.sendPurchaseTag(
                name = purchaseTag.value.name,
                orderBundle = bundleToSend
            )
        }
    }

    private fun defineValue(value: String, bundle: Bundle): String {
        return if (value.startsWith(PREFIX_GA) && value.endsWith(PREFIX_GA)) {
            val keyLocal = value.replace("%", "")
            tagContext.getScreenVariable(keyLocal)?.toString()?.toSlugify()
                ?: bundle[keyLocal]?.toString() ?: UNDEFINED
        } else {
            value
        }
    }

    fun sendAlertTag(alertName: String) {
        val eventTag = getEventTag(INTERACTION_ALERT, alertName, eventPageName = null)
        eventTag?.let {
            fireBaseTagManager.sendEventTag(eventTag)
        }
    }

    fun sendOrderRecapECom(orderTag: OrderTag) {
        val orderBundle = orderTag.toBundle(tagContext.screensVariables[PAGE_NAME_KEY].toString())
        eComTagList.firstOrNull {
            it.technicalName == "ecom_checkout_complete"
        }?.let { eventTag ->
            val name = eventTag.value.name
            withFireBaseAnalytics {
                fireBaseTagManager.sendEcomTag(EComTag(name = name, eComBundle = orderBundle))
            }
        }
    }

    fun sendQuestionnaireFinished() {
        fireBaseTagManager.sendEventName(SCREEN_RECAP_SMART_CONSO_QUESTIONNAIRE_FINISHED_EVENT)
    }

    fun sendAlternativeProductsInteraction() {
        fireBaseTagManager.sendEventName(INTERACT_ALTERNATIVE_PRODUCTS_SECTION_EVENT)
    }

    fun tagUsabillaAcccount() {
        onlinePreferences.getAccount()?.email?.let {
            Usabilla.customVariables["user_email"] = it
        }

        userProfile.getAuthProfile()?.accountId?.let {
            Usabilla.customVariables["user_id"] = it
        }

        tagContext.dataLayer?.let { dataLayer ->
            dataLayer.storeCity?.let {
                Usabilla.customVariables["store_city"] = it
            }

            dataLayer.storeEcommerceStatus?.let {
                Usabilla.customVariables["store_ecommerce_status"] = it
            }

            dataLayer.storeIdITM?.let {
                Usabilla.customVariables["store_id_ITM"] = it
            }

            dataLayer.storeName?.let {
                Usabilla.customVariables["store_name"] = it
            }

            dataLayer.storeItmRegion?.let {
                Usabilla.customVariables["store_itm_region"] = it
            }

            dataLayer.storePostalcode?.let {
                Usabilla.customVariables["store_postalcode"] = it
            }

            dataLayer.storeVocation?.let {
                Usabilla.customVariables["store_vocation"] = it
            }

            dataLayer.userAccountType?.let {
                Usabilla.customVariables["user_account_type"] = it
            }

            dataLayer.rcuId?.let {
                Usabilla.customVariables["rcu_id"] = it
            }
        }
        Usabilla.customVariables["device_os"] = "Android"
    }

    fun resetUsabillaCustomVariables() {
        Usabilla.customVariables.clear()
    }

    private fun updatePageProperties() {
        if (context is Activity) {
            val screenTAG = screenList.firstOrNull {
                it.technicalName == context.javaClass.simpleName
            }
            screenTAG?.value?.params?.firstOrNull {
                it.key == PAGE_NAME_KEY
            }?.value?.let {
                tagContext.updatePageName(it.toString())
            }
            screenTAG?.value?.params?.firstOrNull {
                it.key == PAGE_TYPE_KEY
            }?.value?.let {
                tagContext.updatePageType(it.toString())
            }
        }
    }

    fun sendOptinItmProductOnly(optin: Boolean) {
        sendEventTag(
            if (optin) "optin_filtre_produit_itm" else "optout_filtre_produit_itm",
            null
        )
    }

    fun sendFavOfferClick(fav: Boolean, brand: String) {
        if (fav) {
            sendEventTag("interaction_custom_offer_favorite_add", brand)
        } else {
            sendEventTag("interaction_custom_offer_favorite_remove", brand)
        }
    }

    fun sendOfferDetailClick(brand: String) {
        sendEventTag("interaction_custom_offer_details", brand)
    }

    fun sendOffersCount(count: String) {
        sendEventTag("interaction_custom_offers_count", count)
    }

    fun resetAppData() {
        batchTagManager.resetAppData()
    }

    // Contact seller tags
    fun tagContactSellerButtonClick() {
        tagEvent(INTERACTION_CONTACT_SELLER)
    }

    fun tagReplyToSellerMessage() {
        tagEvent(INTERACTION_CONTACT_SELLER_REPLY)
    }

    fun tagSendMessageToSeller() {
        tagEvent(INTERACTION_CONTACT_SELLER_SEND_MESSAGE)
    }

    fun tagErrorFetchDiscussions() {
        tagScreenView(SCREEN_FETCH_DISCUSSIONS_ERROR)
    }

    fun tagSearchAutoCompleteOverLay() {
        val sourcePageType = tagContext.screensVariables[PAGE_TYPE_KEY]
        tagScreenView(
            appellant = SCREEN_OVERLAY_SEARCH_TECHNICAL_NAME,
            overrideTagName = SCREEN_OVERLAY_SEARCH_PREFIX + sourcePageType
        )
    }

    fun tagSendMessageError() {
        tagScreenView(SCREEN_SEND_MESSAGE_ERROR)
    }

    fun tagQuitContactFormDialog() {
        tagScreenView(SCREEN_QUIT_FORM_MESSAGE)
    }

    // Account tags
    fun tagAccountProfileScreen() {
        tagScreenView(SCREEN_ACCOUNT_PROFILE)
    }

    fun tagAccountProfileModificationScreen() {
        tagScreenView(SCREEN_ACCOUNT_PROFILE_MODIFICATION)
    }

    fun tagGoToPromosFromEmptyOrderHistory() {
        coroutineScope.launch(backgroundDispatcher) {
            tagEvent(INTERACTION_ORDER_HISTORY_GO_TO_ALL_PROMO)
        }
    }

    fun tagOrderHistoryMoreMenuActionClicked(action: MoreMenuAction) {
        coroutineScope.launch(backgroundDispatcher) {
            tagEvent(INTERACTION_MORE_MENU_MON_COMPTE, action.key)
        }
    }

    fun sendSeeAllLocalProductClick(productId: String) {
        tagEvent(
            INTERACTION_LOCAL_PRODUCER,
            eventLabel = productId,
            eventPageName = ITM_PRODUCT_DETAILS_SCREEN_NAME
        )
    }

    fun sendScreenStoreDetail(localStore: Boolean) {
        tagScreenView(if (localStore) SCREEN_STORE_DETAIL else SCREEN_STORE_DETAIL_CHANGE)
    }

    fun tagclickLocalProducerLandingPage() {
        tagEvent(
            INTERACTION_LOCAL_PRODUCER_LANDING_PAGE,
            eventPageName = ITM_PRODUCT_DETAILS_SCREEN_NAME
        )
    }

    fun tagProductList(
        products: List<Product>,
        firstIndex: Int = 1,
        shoppingCart: ShoppingCart
    ) {
        tagEcommerceProductListImpression(
            products,
            firstIndex,
            shoppingCart,
            ECOMMERCE_PRODUCT_IMPRESSION
        )
    }

    fun tagEcommerceMarronniersProductImpression(
        products: List<Product>,
        firstIndex: Int = 1,
        shoppingCart: ShoppingCart
    ) {
        tagEcommerceProductListImpression(
            products = products,
            firstIndex = firstIndex,
            shoppingCart = shoppingCart,
            eventAction = ECOMMERCE_PRODUCT_IMPRESSION_MARRONNIERS
        )
    }

    fun tagEcommerceMarronniersProductSelection(
        product: Product,
        position: Int
    ) {
        tagEcommerceProductSelection(product, position, "ecom_select_item_from_marronniers")
    }

    fun tagEcommerceEndCapProductImpression(
        products: List<Product>,
        firstIndex: Int = 1,
        shoppingCart: ShoppingCart
    ) {
        tagEcommerceProductListImpression(
            products = products,
            firstIndex = firstIndex,
            shoppingCart = shoppingCart,
            eventAction = ECOMMERCE_PRODUCT_IMPRESSION_END_CAP
        )
    }

    fun tagEcommerceConsumerPromotionProductImpression(
        products: List<Product>,
        firstIndex: Int = 1,
        shoppingCart: ShoppingCart
    ) {
        tagEcommerceProductListImpression(
            products = products,
            firstIndex = firstIndex,
            shoppingCart = shoppingCart,
            eventAction = ECOMMERCE_PRODUCT_IMPRESSION_CONSUMER_PRODUCT
        )
    }

    fun tagEcommerceConsumerPromotionProductSelection(
        product: Product,
        position: Int
    ) {
        tagEcommerceProductSelection(product, position, "ecom_select_item_from_bottomsheet")
    }

    fun tagEcommerceEndCapProductSelection(
        product: Product,
        position: Int
    ) {
        tagEcommerceProductSelection(product, position, "ecom_select_item_from_endcap")
    }

    private fun tagEcommerceProductSelection(
        product: Product,
        position: Int,
        tagTechnicalName: String
    ) {
        product.familyId?.toString()?.let {
            tagContext.screensVariables[PRODUCT_CATEGORY_ID_KEY] = it
        }
        val bundle = product.toBundle(
            index = position + 1,
            productNutrition = null,
            isInDetails = false,
            acceptSubstitution = product.isSubstitutable,
            quantity = product.quantityIncrement
        )
        tagEComEvent(
            appellant = tagTechnicalName,
            extraBundle = arrayListOf(bundle)
        )
    }

    fun tagEcommerceAutoCompleteProductImpression(
        products: List<Product>,
        firstIndex: Int = 1,
        shoppingCart: ShoppingCart
    ) {
        tagEcommerceProductListImpression(
            products = products,
            firstIndex = firstIndex,
            shoppingCart = shoppingCart,
            eventAction = ECOMMERCE_PRODUCT_IMPRESSION_AUTOCOMPLETE
        )
    }

    fun tagEcommerceLuckyCartProductImpression(items: List<Item>) {
        tagEcommerceProductListImpression(
            items = items,
            eventAction = ECOMMERCE_PRODUCT_IMPRESSION_LUCKYCART
        )
    }

    fun tagClickProductDetailsFromLuckyCart(item: Item) {
        sendProductDetailECom(
            product = item.product,
            quantity = item.quantityIncrementCount,
            productNutrition = null,
            technicalName = "interaction_product_details_from_luckycart"
        )
    }

    private fun tagEcommerceProductListImpression(
        products: List<Product>,
        firstIndex: Int = 1,
        shoppingCart: ShoppingCart,
        eventAction: String
    ) {
        coroutineScope.launch {
            withContext(backgroundDispatcher) {
                tagEcommerceProductListImpression(
                    items = products.map { product ->
                        shoppingCart[product.getIdProduct()] ?: Item(
                            product = product,
                            quantityIncrementCount = 0,
                            acceptsSubstitution = true,
                            isSynced = false,
                            price = product.price
                        )
                    },
                    firstIndex = firstIndex,
                    eventAction = eventAction
                )
            }
        }
    }

    private fun tagEcommerceProductListImpression(
        items: List<Item>,
        firstIndex: Int = 1,
        eventAction: String
    ) {
        coroutineScope.launch {
            withContext(backgroundDispatcher) {
                val eComBundle = Bundle()
                eComBundle.putString(
                    EVENT_LABEL_KEY,
                    tagContext.getScreenVariable(PAGE_TYPE_KEY).toString()
                )
                eComBundle.putString(
                    EVENT_ACTION_KEY,
                    eventAction
                )
                eComBundle.putString(
                    EVENT_CATEGORY_KEY,
                    "ecommerce"
                )
                eComBundle.putString(
                    EVENT_SCREEN_KEY,
                    tagContext.getScreenVariable(PAGE_NAME_KEY).toString()
                )
                eComBundle.putParcelableArrayList(
                    FirebaseAnalytics.Param.ITEMS,
                    items.mapIndexed { index, item ->
                        item.product.toBundle(
                            quantity = item.quantityIncrementCount,
                            index = firstIndex + index + 1,
                            keyword = tagContext.getSearchQuery(),
                            isInDetails = false,
                            productNutrition = null
                        )
                    }.toJavaArrayList()
                )
                fireBaseTagManager.sendEcomTag(EComTag(eComBundle, "view_item"))
            }
        }
    }

    fun tagScreenAccountCompletionFlowLauncherPopup() {
        tagScreenView(SCREEN_ACCOUNT_COMPLETION_POPUP_LAUNCHER)
    }

    fun tagScreenAccountCompletionFlowQuitPopup() {
        tagScreenView(SCREEN_ACCOUNT_COMPLETION_POPUP_FORM_QUIT)
    }

    fun tagInteractionAccountCompletionFlowLauncherPopup(actionClose: Boolean) {
        tagEvent(
            INTERACTION_ACCOUNT_COMPLETION_POPUP_LAUNCHER,
            if (actionClose) "fermer" else "verifier"
        )
    }

    fun tagInteractionAccountCompletionFlowQuitPopup(actionQuit: Boolean) {
        tagEvent(
            INTERACTION_ACCOUNT_COMPLETION_POPUP_FORM_QUIT,
            if (actionQuit) "quitter" else "continuer"
        )
    }

    fun tagInteractionProspectusCardClick() {
        tagEvent(INTERACTION_PROSPECTUS_CARD)
    }

    fun tagInteractionSellerOfferClick(sellerName: String, screenTechnicalName: String? = null) {
        val eventSourcePage = screenTechnicalName?.let {
            resolveScreenName(it)
        } ?: tagContext.screensVariables[PAGE_NAME_KEY].toString()
        tagEvent(
            INTERACTION_SELLER_OFFER,
            eventLabel = sellerName,
            eventPageName = eventSourcePage
        )
    }

    fun tagNavigationTab(type: NavigableActivity.Type) {
        tagEvent(appellant = INTERACTION_NAVIGATION_TAB_BAR, eventLabel = type.tagName)
    }

    fun tagInteractionSort(sort: Sort) =
        tagEvent(INTERACTION_SORT_BY, eventLabel = sort.name.toSlugify())

    fun tagAddCartCommentProduct(productId: String?) {
        tagEvent(INTERACTION_ADD_CART_COMMENT_PRODUCT, eventLabel = productId)
    }

    fun tagUseOwnBags(userOwnBags: Boolean) {
        tagEvent(
            if (userOwnBags) INTERACTION_USE_OWN_BAGS_OPTIN else INTERACTION_USE_OWN_BAGS_OPTOUT
        )
    }

    fun tagReadyForPayment(
        isPrepareConfirmationOn: Boolean,
        isDriveMode: Boolean,
        idDeliveryPartner: String?,
        mkpSellerNames: List<String>,
        mkpDeliveryOptions: List<String>
    ) {
        if (isDriveMode) {
            tagEvent(
                INTERACTION_CHECKOUT_PREPARE_SMS,
                eventLabel = isPrepareConfirmationOn.toString()
            )
        } else if (isPrepareConfirmationOn) {
            tagEvent(
                INTERACTION_CHECKOUT_INFORM_LAD,
                eventLabel = idDeliveryPartner
            )
        }

        mkpSellerNames.forEach { sellerName ->
            tagEvent(INTERACTION_MKP_CART_VALIDATE, eventLabel = sellerName)
        }

        mkpDeliveryOptions.forEach { deliveryOption ->
            tagEvent(INTERACTION_MKP_DELIVERY_OPTION, eventLabel = deliveryOption)
        }
    }

    fun tagCartUnavailableProducts() {
        tagEvent(INTERACTION_CART_UNAVAILABLE_PRODUCT)
    }

    fun tagImageProductClick() = tagEvent(INTERACTION_IMAGE_PRODUCT_CLICKED)

    fun tagProspectusScreenMode(screenName: String) {
        tagScreenView(screenName)
    }

    fun tagProspectusZoom() {
        tagScreenView(SCREEN_PROSPECTUS_PRODUCT_DETAIL)
    }

    fun tagMDDProduct(brand: String, shopId: String) {
        tagEvent(
            INTERACTION_OPEN_SHOP_MDD,
            eventLabel = "$shopId$GA_SEPARTOR${brand.toSlugify(true)}"
        )
    }

    fun tagSearchStoreScreen(pdvIsPresent: Boolean) {
        tagScreenView(
            if (pdvIsPresent) {
                SCREEN_SEARCH_STORE_SCREEN_WITH_LOCAL_PDV
            } else {
                SCREEN_SEARCH_STORE_SCREEN_WITHOUT_LOCAL_PDV
            }
        )
    }

    fun tagSearchStoreResultScreen() {
        tagScreenView(SCREEN_SEARCH_STORE_RESULT)
    }

    fun tagSearchStoreErrorScreen() {
        tagScreenView(SCREEN_SEARCH_STORE_ERROR)
    }

    fun tagPrivateStoreCodeScreen() {
        tagScreenView(SCREEN_PRIVATE_STORE_CODE_POPUP)
    }

    fun tagChangeLocalStoreScreen() {
        tagScreenView(SCREEN_CHANGE_LOCAL_STORE)
    }

    fun tagSearchStoreZeroResultScreen() {
        tagScreenView(SCREEN_SEARCH_STORE_ZERO_RESULT)
    }

    fun tagInteractionStoreLocatorSearchType(isGeoLoc: Boolean) {
        tagEvent(
            INTERACTION_STORE_LOCATOR_SEARCH_TYPE,
            if (isGeoLoc) {
                StoreLocSearchTypes.GEOLOC.value
            } else {
                StoreLocSearchTypes.MANUAL.value
            }
        )
    }

    fun tagInteractionStoreLocatorPdvFilter(filter: String) {
        tagEvent(
            INTERACTION_STORE_LOCATOR_PDV_FILTER,
            filter
        )
    }

    fun tagInteractionStoreLocatorPdvSelection() {
        tagEvent(
            INTERACTION_STORE_LOCATOR_PDV_SELECTION,
            tagContext.userProperties[USER_FID_STORE_ID_ITM_KEY].toString()
        )
    }

    fun tagInteractionRetrySearchCall() {
        tagEvent(
            INTERACTION_STORE_LOCATOR_ERROR_RETRY,
            ""
        )
    }

    fun tagInteractionStoreInfo(storeId: String, position: Int) {
        tagEvent(
            INTERACTION_STORE_LOCATOR_STORE_INFO,
            "$position::$storeId"
        )
    }

    fun tagInteractionStoreSearchDisplayMode(isList: Boolean) {
        tagEvent(
            INTERACTION_STORE_LOCATOR_DISPLAY_MODE,
            if (isList) {
                StoreLocDisplayModes.LIST.value
            } else {
                StoreLocDisplayModes.MAP.value
            }
        )
    }

    fun tagInteractionMapPin(storeId: String) {
        tagEvent(
            INTERACTION_STORE_LOCATOR_MAP_PIN,
            storeId
        )
    }

    fun tagScreenFilterSelected() {
        tagScreenView(SCREEN_STORE_LOCATOR_FILTERED)
    }

    fun tagInteractionLoginOrPdvSelection(isLogin: Boolean) {
        tagEvent(
            INTERACTION_WELCOME_PAGE_LOGIN_OR_PDV,
            if (isLogin) {
                WelcomePagePossibleInteractions.LOGIN.value
            } else {
                WelcomePagePossibleInteractions.CHOOSE_STORE.value
            }
        )
    }

    fun tagInteractionOnStoreCellPosition(position: Int) {
        tagEvent(
            INTERACTION_STORE_LOCATOR_ITEM_POSITION,
            position.toString()
        )
    }

    fun tagInteractionOnRelaunchOrderButton() {
        tagScreenView(SCREEN_RELAUNCH_ORDER)
        tagEvent(INTERACTION_RELAUNCH_ORDER)
    }

    fun tagInteractionOnHomeSliderProduct(productId: String) =
        tagEvent(appellant = INTERACTION_HOME_SLIDER_PRODUCT, eventLabel = productId)

    fun tagInteractionOnHomeSliderShop(shopId: String) =
        tagEvent(INTERACTION_HOME_SLIDER_SHOP, shopId)

    fun tagOpenProspectusFromShop(shopName: String) {
        tagEvent(INTERACTION_OPEN_PROSPECTUS_FROM_SHOP, shopName)
    }

    fun tagAccountMoreMenuInteraction(label: String) {
        tagEvent(
            INTERACTION_MORE_MENU_MON_COMPTE,
            label
        )
    }

    fun tagReceiptDownload(type: ReceiptType) {
        val trackingTranslation = when (type) {
            ReceiptType.RECEIPT_TRANSACTION -> "ticket_caisse"
            ReceiptType.CREDIT_PURCHASE -> "avoir"
            ReceiptType.CREDIT_CARD_RECEIPT -> "recu_cb"
            ReceiptType.AMERICAN_EXPRESS_RECEIPT -> "recu_amex"
            ReceiptType.VOUCHER -> "bon_achat"
            ReceiptType.UNKNOWN -> "inconnu"
        }
        tagEvent(INTERACTION_TICKET_DOWNLOAD, trackingTranslation)
    }

    fun tagWiningChallengesClicked() {
        tagEvent(INTERACTION_WINNING_CHALLENGES)
    }

    fun tagMergeCartsOption(userChoice: MergeCartsOnAuthUseCase.MergeOptions) {
        tagEvent(
            appellant = INTERACTION_MERGE_CARTS,
            eventLabel = when (userChoice) {
                MergeCartsOnAuthUseCase.MergeOptions.FUSION -> "fusion_paniers"
                MergeCartsOnAuthUseCase.MergeOptions.KEEP_LOCAL -> "panier_en_cours"
                MergeCartsOnAuthUseCase.MergeOptions.KEEP_REMOTE -> "panier_compte"
            }
        )
    }

    fun tagConfirmOrderPopup() {
        tagScreenView(SCREEN_MKP_CONFIRM_ORDER_SUCCESS_POPUP)
    }

    fun tagSellerRatingFormValidation(rating: String) {
        tagEvent(INTERACTION_SEND_MKP_SELLER_RATING_FORM, rating)
    }

    fun tagOpenSellerForm(sellerName: String) {
        tagEvent(INTERACTION_OPEN_SELLER_RATING_FORM, sellerName)
    }

    fun tagAddressNotFound() {
        tagEvent("interaction_address_not_found")
    }

    fun tagValidateAddressRectification() {
        tagEvent("interaction_validate_address_rectification")
    }

    fun tagInteractionSignInWithProvider(label: String) {
        tagEvent(INTERACTION_SIGN_IN_WITH_PROVIDER, label)
    }

    fun tagInteractionSignUpWithProvider(label: String) {
        tagEvent(INTERACTION_SIGN_UP_WITH_PROVIDER, label)
    }

    fun tagAccountCreationStatus(isSuccess: Boolean) {
        coroutineScope.launch(backgroundDispatcher) {
            val status = if (isSuccess) "success" else "error"
            val provider = onlinePreferences.getAuthProvider() ?: "itm"
            tagEvent(
                appellant = INTERACTION_CREATE_ACCOUNT,
                eventLabel = "$status::$provider"
            )
        }
    }

    fun tagLoyaltyChoiceInAccountCreation(status: String) {
        tagEvent(INTERACTION_CREATE_ACCOUNT_LOYALTY_STATUS, status)
    }

    fun tagInteractionConsumerPromotionBloc(type: ConsumerPromotionType) {
        tagEvent(
            INTERACTION_PROMOTION_PRODUCT_BLOC,
            type.value
        )
    }

    fun tagInteractionUsualProductBottomSheet() {
        tagEvent(INTERACTION_PROMOTION_PRODUCT_BOTTOM_SHEET)
    }

    fun tagInteractionLoyaltyBloc(type: ConsumerLoyaltyCardType) {
        tagEvent(
            INTERACTION_LOYALTY_BLOC,
            type.value
        )
    }

    fun tagInteractionHomeSliderBloc(source: HomeSliderBlocType) {
        tagEvent(appellant = INTERACTION_HOME_PROMOTION_SLIDER, eventLabel = source.value)
    }

    override fun startupWork() {
        tagContext.updateUserPropertiesListener = this

        compositeDisposable += onlinePreferences.observeAccount()
            .subscribe({
                Timber.e("send optin smart conso ${it.value?.optins?.smartConso}")
                val optin = it.value?.optins?.smartConso ?: false
                tagContext.userProperties[USER_SES_OPTIN] = optin.toFormattedIntGa()
                batchTagManager.sendSmartConsoOptin(optin)
            }, {
                Timber.e(it.toString())
            })
    }
}
