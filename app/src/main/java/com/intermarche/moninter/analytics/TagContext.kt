@file:SuppressWarnings("TooManyFunctions")

package com.intermarche.moninter.analytics

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.intermarche.moninter.analytics.TagContext.Companion.GALLERY_FROM_HOME
import com.intermarche.moninter.analytics.TagContext.Companion.GALLERY_FROM_RAYON
import com.intermarche.moninter.analytics.TagContext.Companion.GA_SEPARTOR
import com.intermarche.moninter.analytics.TagContext.Companion.HAS_EARNED_STICKERS_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_COUPON_VALUE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_DELIVERY_EXTRACOST_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_DELIVERY_PARTNER_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_DELIVERY_VALUE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_ID_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_ITEM_QUANTITY_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_PAYMENT_OPTION_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_PREPARATION_VALUE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_PRODUCT_QUANTITY_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_REFUND_VALUE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_SERVICE_TYPE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_SLOT_TIME_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_TOTAL_VALUE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.ORDER_VOUCHER_CODE_VALUE_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.PAGE_NAME_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_CATEGORY_ID
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_IS_RECOMMENDED
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_LABELS_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_QUALIFICATION_INNIT
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_RECOMMENDATION_PROVIDER
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_SCORE_INNIT_ADDITIVES_DIMENSION
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_SCORE_INNIT_BAD_LEVEL_NUTRITION_DIMENSION
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_SCORE_INNIT_TYPE_DIMENSION
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_SEARCH_KEYWORD
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_SEARCH_POSITION
import com.intermarche.moninter.analytics.TagContext.Companion.PRODUCT_SOCRE_INNIT_VALUE_DIMENSION
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED.HOME
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED.RAYON
import com.intermarche.moninter.analytics.TagManager.PDMData.EVENT_ACTION_KEY
import com.intermarche.moninter.analytics.TagManager.PDMData.EVENT_CATEGORY_KEY
import com.intermarche.moninter.analytics.TagManager.PDMData.EVENT_LABEL_KEY
import com.intermarche.moninter.analytics.TagManager.PDMData.PREFIX_GA
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.FetchDataLayerUseCase
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.INNIT_ADDITIVE_RATING.HIGH
import com.intermarche.moninter.domain.product.details.INNIT_NUTRITION_RATING.BAD
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE.STANDARD
import com.intermarche.moninter.domain.product.getProductLabelTracking
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.ZONE_ID_UTC
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.toDate
import java.security.MessageDigest
import java.util.Collections
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.asFlow
import kotlinx.coroutines.withContext
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

class TagContext(
    private val productCategoryRepository: ProductCategoryRepository,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val onlinePreferences: OnlinePreferences,
    private val batchTagSender: BatchTagSender,
    private val userStoresManager: UserStoresManager,
    private val fetchDataLayerUseCase: FetchDataLayerUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val lifecycleOwner: LifecycleOwner = ProcessLifecycleOwner.get()
) : DefaultLifecycleObserver {

    private var isDataLayerFetchingOngoing = false
    private val _fetchDataLayerFinished: MutableSharedFlow<Boolean> = MutableSharedFlow()
    val fetchDataLayerFinished: SharedFlow<Boolean> = _fetchDataLayerFinished
    val screensVariables: MutableMap<String, Any?> = Collections.synchronizedMap(mutableMapOf())
    val userProperties: MutableMap<String, Any?> = Collections.synchronizedMap(mutableMapOf())
    val nonNullKeys = listOf(SEARCH_RESULTS_NUMBER_KEY)
    var dataLayer: DataLayer? = null

    var pdvId: String? = null
        private set
    var pdvZipCode: String? = null
        private set
    val cartId: String?
        get() = shoppingCartRepository.cartId
    var categoriesById: Map<Int, ProductCategory> = HashMap()
    var updateUserPropertiesListener: UpdateUserPropertiesListener? = null

    init {
        observeCategories()
        observeLoyaltyStore()
        lifecycleOwner.lifecycle.addObserver(this)
        onlinePreferences.observeAccountId()
            .filterNotNull()
            .distinctUntilChanged()
            .map {
                FirebaseCrashlytics.getInstance().setUserId(it)
            }.flowOn(backgroundDispatcher)
            .launchIn(lifecycleOwner.lifecycleScope)
        observeDataLayer()
    }

    private fun observeDataLayer() {
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                onlinePreferences.observeAccountId()
                    .combine(
                        userStoresManager.observeStoreStatus().asFlow()
                            .map { if (it is StorePresent) it.store else null }
                            .filterNotNull().distinctUntilChanged()
                    ) { accountId, store ->
                        dataLayer = null
                        isDataLayerFetchingOngoing = true
                        val account = onlinePreferences.getAccount()
                        checkUserProvider(account)
                        fetchDataLayerUseCase.execute(
                            store,
                            accountId,
                            account
                        )
                    }.flowOn(backgroundDispatcher)
                    .collectLatest {
                        isDataLayerFetchingOngoing = false
                        dataLayer = it
                        updateProperties(it)
                        updateBatchUserProperties(it)
                        _fetchDataLayerFinished.emit(true)
                    }
            }
        }
    }

    @SuppressLint("CheckResult")
    fun observeLoyaltyStore() {
        onlinePreferences.observeLoyaltyStore().subscribe({
            if (it is StorePresent) {
                onLoyaltyStoreSaved(it.store)
            } else {
                onLoyaltyStoreRemoved()
            }
        }, {
            Timber.e(it.toString())
        })
    }
    // ================================================
// Exposed data
// ================================================

    fun isFetchingDataLayer(): Boolean = isDataLayerFetchingOngoing

    fun updateProductQuantity(quantity: Int) {
        screensVariables[PRODUCT_QUANTITY_KEY] = quantity.toString()
    }

    private fun updateBatchUserProperties(dataLayer: DataLayer) {
        dataLayer.rcuId?.let {
            batchTagSender.sendClientIdentifier(rcuId = it)
        }
        dataLayer.userId?.let {
            batchTagSender.sendRcId(it)
        }
        batchTagSender.sendUserIsLoggedIn(dataLayer.userId?.isBlank() == false)
        dataLayer.storeIdITM?.let {
            batchTagSender.sendUserChosenStoreId(it)
        }
        dataLayer.userFirstname?.let {
            batchTagSender.sendUserFirstname(it)
        }
        dataLayer.userBirthdate?.let {
            batchTagSender.sendUsersBirthdate(it.toDate(ZONE_ID_UTC))
        }
        dataLayer.userCardHolder?.let {
            batchTagSender.sendUsersCard(it == 1)
        }
        dataLayer.userLastOrderDate.takeUnless { it.isNullOrBlank() }
            ?.let { DateFormatter.formatStringToDateOrNull(it) }?.let {
                batchTagSender.sendUserLastOrderDate(it.toDate(ZONE_ID_UTC))
            }
        dataLayer.userOrdersCountInMonth?.let {
            batchTagSender.sendUserOrdersInMonth(it)
        }
    }

    fun resetBatchAttributesOnSignOut() {
        batchTagSender.resetAppData()
    }

    fun updateFaqEntry(faqTitle: String) {
        screensVariables[THEMATIQUE_NAME_KEY] = faqTitle.toSlugify()
    }

    fun updateTicketsStatus(status: String) {
        screensVariables[TICKETS_STATUS_KEY] = status.toSlugify()
    }

    fun updateGameResultStatus(status: String) {
        screensVariables[GAME_RESULT_STATUS_KEY] = status.toSlugify()
    }

    fun updateMobileLandingKey(mobileLandingKey: String) {
        screensVariables[MOBILE_LANDING_KEY] = mobileLandingKey.toSlugify()
    }

    fun updateConsumptionTypeKey(consumptionTypeKey: String) {
        screensVariables[CONSUMPTION_TYPE_KEY] = consumptionTypeKey.toSlugify()
    }

    fun updateProductProperties(product: Product, position: Int) {
        screensVariables[PRODUCT_AVAIBILITY_KEY] = if (product.isAvailable) 1 else 0
        screensVariables[PRODUCT_PRICE_KEY] = product.price.round()
        screensVariables[PRODUCT_ID_KEY] = product.idProduit
        screensVariables[PRODUCT_NAME_KEY] = product.label.toSlugify()
        screensVariables[PRODUCT_BRAND_KEY] = product.brand?.toSlugify() ?: ""
        screensVariables[PRODUCT_TYPE_KEY] =
            if (product.marketPlace != null) MARKETPLACE else TagManager.ADD_TO_CART_FROM.CLASSIC
        screensVariables[PRODUCT_CATEGORY_KEY] = product.universeId.toString().toSlugify()
        screensVariables[PRODUCT_sub_CATEGORY_KEY] = product.shelveId.toString().toSlugify()
        screensVariables[PRODUCT_sub_sub_CATEGORY_KEY] = product.familyId.toString().toSlugify()
        screensVariables[PRODUCT_SELLER_NAME_KEY] =
            product.marketPlace?.seller?.name?.toSlugify()
        screensVariables[PRODUCT_SELLER_RANKING_KEY] = product.marketPlace?.seller?.ratings
        screensVariables[PRODUCT_OFFER_NUMBER_KEY] = product.marketPlace?.offers?.size
        screensVariables[PRODUCT_LIST_POSITION_KEY] = position
    }

    fun updateUserDeliveryPartnerProperties(deliveryPartnerLabel: String?) {
        userProperties[USER_DELIVERY_PARTNER_KEY] = deliveryPartnerLabel
        updateUserPropertiesListener?.onUpdateUserProperties()
    }

    fun updateUserConsoMieuxProperties(flag: Boolean) {
        userProperties[USER_CONSOMIEUX_OPTIN] = flag.toFormattedIntGa()
        updateUserPropertiesListener?.onUpdateUserProperties()
    }

    private suspend fun checkUserProvider(account: Account?) {
        withContext(backgroundDispatcher) {
            account?.let {
                onlinePreferences.getAuthProvider()?.let {
                    updateUserProvider(it)
                }
            } ?: kotlin.run {
                updateUserProvider(null)
            }
        }
    }

    suspend fun updateUserProvider(provider: String?) {
        withContext(backgroundDispatcher) {
            provider?.let {
                userProperties[USER_LOGIN_PROVIDER_KEY] = provider
                onlinePreferences.saveAuthProvider(provider)
            } ?: kotlin.run {
                userProperties.remove(USER_LOGIN_PROVIDER_KEY)
                onlinePreferences.resetAuthProvider()
            }
            updateUserPropertiesListener?.onUpdateUserProperties()
        }
    }

    fun updateShopProprieties(shop: HomeShop, postion: Int, fromHome: Boolean) {
        screensVariables[AUTOPROMO_NAME_KEY] = shop.title
        screensVariables[AUTOPROMO_TYPE_KEY] = if (fromHome) {
            GALLERY_FROM_HOME
        } else {
            GALLERY_FROM_RAYON
        }
        screensVariables[AUTOPROMO_POSITION_KEY] = postion
    }

    fun updateBasketType(basketType: TagManager.BasketType) {
        screensVariables[BASKET_TYPE_KEY] = basketType.value
    }

    fun updateCheckoutStep(step: CHECKOUT_STEP) {
        screensVariables[CHECKOUT_STEP_KEY] = step.step
    }

    fun updateNextSlot(nextTimeSlot: NextTimeSlot?) {
        screensVariables[STORE_NEXT_SLOTS_KEY] =
            nextTimeSlot?.let { "${it.accessMode.value}:${it.timeSlot.formatSlotDateTAG()}" }
                ?: ""
    }

    fun updatePageCategory(category: ProductCategory) {
        screensVariables[PAGE_CATEGORY_ID_KEY] = category.id
        screensVariables[PAGE_CATEGORY_KEY] = category.name.toSlugify()
    }

    fun updatePageSubCategory(subCategory: String) {
        screensVariables[PAGE_SUB_CATEGORY_KEY] = subCategory.toSlugify()
    }

    fun updatePageSubSubCategory(subSubCategory: String) {
        screensVariables[PAGE_SUB_SUB_CATEGORY_KEY] = subSubCategory.toSlugify()
    }

    fun updatePageName(pageName: String) {
        if (pageName.contains(PREFIX_GA)) {
            val stringBuilder = StringBuilder()
            val indexFirst = pageName.indexOfFirst { it.toString() == PREFIX_GA }
            val indexLast = pageName.indexOfLast { it.toString() == PREFIX_GA }
            if (indexFirst != -1 && indexLast != -1) {
                stringBuilder.append(pageName.subSequence(0, indexFirst))
                val key = pageName.subSequence(indexFirst + 1, indexLast)
                stringBuilder.append(screensVariables[key] ?: "")
                // If our page name contains more data after the %___%,
                // we need to keep it and add it back at the end of the string (example%value%suffix for example)
                if (indexLast + 1 < pageName.length) {
                    stringBuilder.append(pageName.subSequence(indexLast + 1, pageName.length))
                }
                screensVariables[PAGE_NAME_KEY] = stringBuilder.toString()
            } else {
                screensVariables[PAGE_NAME_KEY] = pageName
            }
        } else {
            screensVariables[PAGE_NAME_KEY] = pageName
        }
    }

    fun updatePageType(pageType: String) {
        screensVariables[PAGE_TYPE_KEY] = pageType
    }

    fun updatePageBrand(brand: String?) {
        screensVariables[PRODUCT_BRAND_KEY] = brand?.toSlugify() ?: ""
        screensVariables[PAGE_BRAND_KEY] = brand?.toSlugify() ?: ""
    }

    fun updatePageProspectusName(prospectusName: String?) {
        screensVariables[PAGE_PROSPECTUS_NAME_KEY] = prospectusName?.toSlugify()
    }

    fun updatePageShopName(shopName: String?) {
        screensVariables[PAGE_SHOP_NAME_KEY] = shopName?.toSlugify() ?: ""
    }

    fun updateSearchResult(totalPageNumber: Int?, totalResult: Int?) {
        screensVariables[SEARCH_RESULTS_NUMBER_KEY] = totalResult
        screensVariables[SEARCH_PAGE_NUMBER_KEY] = totalPageNumber
    }

    fun updateEventScreen(screenName: String) {
        screensVariables[EVENT_SCREEN_KEY] = screenName
    }

    fun updateListName(listName: String) {
        screensVariables[LIST_NAME_KEY] = listName.toSlugify()
    }

    fun getScreenVariable(key: String): Any? {
        return if (key == BASKET_ID_KEY) {
            cartId.toString()
        } else {
            screensVariables[key]
        }
    }

    fun updateStoreDeliveryPartners(deliveryPartners: List<ServiceProviderMetaData>? = null) {
        screensVariables[STORE_DELIVERY_PARTNER_KEY] =
            deliveryPartners?.map { it.label }?.joinToString(separator = GA_SEPARTOR)
    }

    fun updateStoreSelectedSlotDeliveryPartners(
        deliveryPartners: List<ServiceProviderMetaData>? = null,
        deliveryPartnersInTimeslot: List<ServiceProvider>? = null
    ) {
        val partnersInSlot = deliveryPartnersInTimeslot?.map { it.id }
        screensVariables[STORE_TIMESLOT_DELIVERY_PARTNER_KEY] = deliveryPartners?.filter {
            partnersInSlot?.contains(it.idServiceProvider) ?: false
        }?.map { it.label }?.joinToString(separator = GA_SEPARTOR)
    }

    fun updateSearchKeyword(keyWord: String?) {
        screensVariables[SEARCH_KEYWORDS_KEY] = keyWord
    }

    fun getSearchQuery(): String? {
        return screensVariables[SEARCH_KEYWORDS_KEY] as? String
    }

    fun updatePageFilter(selectedFilters: Set<Query.Filter>?) {
        val filtersVar =
            selectedFilters?.groupBy { it.type }?.entries?.map { (filterType, filters) ->
                "${filterType.tagName}$GA_SEPARTOR${filters.joinToString(GA_SEPARTOR) { it.name.toSlugify() }}"
            }

        if (filtersVar.isNullOrEmpty()) {
            screensVariables.remove(PAGE_FILTER_KEY)
        } else {
            screensVariables[PAGE_FILTER_KEY] = filtersVar
        }
    }

    fun updatePageFilterProspectus(brands: Set<String>, universes: Set<ProspectusUniverse>) {
        val pageFilterValue = mutableListOf<String>()
        if (brands.isNotEmpty()) {
            pageFilterValue.add(
                "marques$GA_SEPARTOR" + brands.joinToString(GA_SEPARTOR) { brand ->
                    brand.toSlugify()
                }
            )
        }
        if (universes.isNotEmpty()) {
            pageFilterValue.add(
                "rayons$GA_SEPARTOR" + universes.joinToString(GA_SEPARTOR) { universe ->
                    universe.name.toSlugify()
                }
            )
        }

        if (pageFilterValue.isNotEmpty()) {
            screensVariables[PAGE_FILTER_KEY] = pageFilterValue.joinToString(GA_SEPARTOR)
        } else {
            screensVariables.remove(PAGE_FILTER_KEY)
        }
    }

    fun updatePageSort(sort: Sort?) {
        sort?.criteria?.value?.let {
            screensVariables[PAGE_SORT_KEY] = it
        } ?: kotlin.run {
            screensVariables.remove(PAGE_SORT_KEY)
        }
    }

    fun clearShopContext() {
        updateBoutiquePageName(null)
        updateBoutiquePageCategory(null)
        updateBoutiquePageId(null)
    }

    fun updateBoutiquePageName(pageName: String?) {
        if (pageName != null) screensVariables[PAGE_BOUTIQUE_NAME_KEY] = pageName else {
            screensVariables.remove(PAGE_BOUTIQUE_NAME_KEY)
        }
    }

    fun updateBoutiquePageCategory(categoryName: String?) {
        if (categoryName != null) screensVariables[PAGE_BOUTIQUE_CATEGORY_NAME_KEY] =
            categoryName else screensVariables.remove(PAGE_BOUTIQUE_CATEGORY_NAME_KEY)
    }

    fun updateBoutiquePageId(id: String?) {
        if (id != null) screensVariables[PAGE_BOUTIQUE_ID_KEY] =
            id else screensVariables.remove(
            PAGE_BOUTIQUE_ID_KEY
        )
    }

    fun getUniversName() = screensVariables[PAGE_CATEGORY_KEY]
    fun getShelfName() = screensVariables[PAGE_SUB_CATEGORY_KEY]
    fun getFamilyName() = screensVariables[PAGE_SUB_SUB_CATEGORY_KEY]

// ================================================
// Private method
// ================================================

    private fun updateProperties(dataLayer: DataLayer) {
        pdvId = dataLayer.storeIdITM
        pdvZipCode = dataLayer.storePostalcode
        screensVariables[STORE_ID_ITM_KEY] = pdvId
        screensVariables[STORE_NAME_KEY] = dataLayer.storeName
        screensVariables[STORE_VOCATION_KEY] = dataLayer.storeVocation
        screensVariables[STORE_ITM_REGION_KEY] = dataLayer.storeItmRegion
        screensVariables[STORE_CITY_KEY] = dataLayer.storeCity
        screensVariables[STORE_ECOMMERCE_STATUS_KEY] = dataLayer.storeEcommerceStatus
        screensVariables[STORE_NEXT_SLOTS_KEY] = dataLayer.storeNextSlots
        screensVariables[STORE_ORDER_SERVICES_KEY] = dataLayer.storeOrderServices
        screensVariables[STORE_MINIMUM_ORDER_VALUES_KEY] = dataLayer.storeMinimumOrderValues
        screensVariables[STORE_POSTALCODE_KEY] = pdvZipCode
        screensVariables[STORE_ID_NTF_KEY] = dataLayer.storeIdNTF
        screensVariables[STORE_ONLINE_PAYMENT_SERVICES_KEY] =
            dataLayer.storeOnlinePaymentServices
        userProperties[USER_LOGIN_KEY] = dataLayer.userLogin
        userProperties[USER_ID_KEY] = dataLayer.userId
        userProperties[USER_ID_WEB_KEY] = dataLayer.userIdWeb
        userProperties[USER_CARD_HOLDER_KEY] = dataLayer.userCardHolder
        userProperties[USER_ACCOUNT_TYPE_KEY] = dataLayer.userAccountType
        userProperties[USER_ECUSTOMER_STAT_KEY] = dataLayer.userEcustomerStat
        userProperties[USER_NEWSLETTER_SUB_key] = dataLayer.userNewsletterSubscription
        userProperties[USER_CONTACTCHAN_OPT_KEY] = dataLayer.userContactChannelOptin
        userProperties[USER_SEG_RFM_KEY] = dataLayer.userSegRfm
        userProperties[USER_EMAIL_KEY] = dataLayer.userEmail?.toMD5()
        userProperties[USER_LAST_ORDER_DATE] = dataLayer.userLastOrderDate
        userProperties[USER_LAST_ORDER_SERVICE] = dataLayer.userLastOrderService
        userProperties[USER_LAST_PAYMENT_SERVICE] = dataLayer.userLastPaymentService
        userProperties[USER_FID_PROMO_LEVEL] = dataLayer.userFidPromoLevel.nullIfEmpty()
        userProperties[USER_ORDER_CHANNELS_KEY] = dataLayer.userOrderChannels
        userProperties[USER_CMTY_MEM] = dataLayer.userCommunities
        userProperties[USER_STORE_ID_ITM_KEY] = pdvId
        userProperties[USER_STORE_ECOMMERCE_STATUS_KEY] = dataLayer.storeEcommerceStatus
        userProperties[USER_ID_SHA256_KEY] = dataLayer.userIdSha256
        userProperties[USER_ID_RCU_SHA256] = dataLayer.userIdRcuSha256
        updateUserPropertiesListener?.onUpdateUserProperties()
    }

    fun updateScreenVariables(key: String, value: Any?) {
        screensVariables[key] = value
    }

    private fun onLoyaltyStoreSaved(store: Store) {
        userProperties[USER_FID_STORE_ID_ITM_KEY] = store.id
        updateUserPropertiesListener?.onUpdateUserProperties()
    }

    fun onQuestionnaireSESUpdated(answered: Boolean, hasOptin: Boolean = true) {
        userProperties[USER_QUEST_OPTIN] = if (!hasOptin) null else answered.toFormattedIntGa()
        updateUserPropertiesListener?.onUpdateUserProperties()
    }

    private fun onLoyaltyStoreRemoved() {
        userProperties.remove(USER_FID_STORE_ID_ITM_KEY)
        updateUserPropertiesListener?.onUpdateUserProperties()
    }

    private fun String.toMD5(): String {
        val bytes = MessageDigest.getInstance(HASH_ALGORITHM).digest(this.toByteArray())
        return bytes.toHex()
    }

    private fun ByteArray.toHex(): String {
        return joinToString("") { "%02x".format(it) }
    }

    private fun TimeSlot.formatSlotDateTAG() =
        start.format(DateTimeFormatter.ofPattern("yyyymmdd_hh:mm:ss", countryLocale))

    private fun observeCategories() {
        productCategoryRepository.observeCategories().subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.io()).subscribe({ categories ->
                categoriesById = categories.associateBy { it.id }
            }, {
                Timber.e(it)
            })
    }

    companion object {
        const val GA_SEPARTOR = "::"
        private const val HASH_ALGORITHM = "MD5"

        const val STORE_ID_ITM_KEY = "store_id_itm"
        const val STORE_ID_NTF_KEY = "store_id_ntf"
        const val STORE_ID_NTF_TECH_KEY = "store_id_ntf_tech"
        const val STORE_NAME_KEY = "store_name"
        const val STORE_VOCATION_KEY = "store_vocation"
        const val STORE_ITM_REGION_KEY = "store_itm_region"
        const val STORE_POSTALCODE_KEY = "store_postalcode"
        const val STORE_CITY_KEY = "store_city"
        const val STORE_AREA_KEY = "store_area"
        const val STORE_AREA_SEGMENTATION_KEY = "store_area_segmentation"
        const val STORE_ECOMMERCE_STATUS_KEY = "store_ecommerce_status"
        const val STORE_ORDER_SERVICES_KEY = "store_order_services"
        const val STORE_NEXT_SLOTS_KEY = "store_next_slots"
        const val STORE_MINIMUM_ORDER_VALUES_KEY = "store_minimum_order_values"
        const val STORE_ONLINE_PAYMENT_SERVICES_KEY = "store_online_payment_services"
        const val STORE_PERFORMANCE_SCORE_KEY = "store_performance_score"
        const val STORE_CRITIZR_GLOBAL_SCORE_KEY = "store_critizr_global_score"
        const val STORE_CRITIZR_ECOMMERCE_SCORE_KEY = "store_critizr_ecommerce_score"
        const val AUTOPROMO_NAME_KEY = "autopromo_name"
        const val AUTOPROMO_TYPE_KEY = "autopromo_type"
        const val AUTOPROMO_CREATIVE_KEY = "autopromo_creative"
        const val AUTOPROMO_POSITION_KEY = "autopromo_position"
        const val REGIE_NAME_KEY = "regie_name"
        const val REGIE_TYPE_KEY = "regie_type"
        const val REGIE_CREATIVE_KEY = "regie_creative"
        const val REGIE_POSITION_KEY = "regie_position"
        const val EDITO_NAME_KEY = "edito_name"
        const val EDITO_TYPE_KEY = "edito_type"
        const val EDITO_CREATIVE_KEY = "edito_creative"
        const val EDITO_POSITION_KEY = "edito_position"
        const val PRODUCT_ID_KEY = "product_id"
        const val PRODUCT_NAME_KEY = "product_name"
        const val PRODUCT_BRAND_KEY = "product_brand"
        const val PRODUCT_TYPE_KEY = "product_type"
        const val PRODUCT_CATEGORY_KEY = "product_category"
        const val PRODUCT_sub_CATEGORY_KEY = "product_sub_category"
        const val PRODUCT_sub_sub_CATEGORY_KEY = "product_sub_sub_category"
        const val PRODUCT_sub_sub_sub_CATEGORY_KEY = "product_sub_sub_category"
        const val PRODUCT_LIST_POSITION_KEY = "product_list_position"
        const val PRODUCT_PRICE_KEY = "product_price_position"
        const val PRODUCT_PROMO_TYPE_KEY = "product_promo_type"
        const val PRODUCT_ADD_TO_BASKET_PAGE_CONTEXT_KEY = "product_add_to_basket_page_context"
        const val PRODUCT_PROMO_MECHANICS_KEY = "product_promo_mechanics"
        const val PRODUCT_QUANTITY_KEY = "product_quantity"
        const val PRODUCT_AVAIBILITY_KEY = "product_avaibility"
        const val PRODUCT_SUBSTITUABLE_KEY = "product_substituable"
        const val PRODUCT_SELLER_NAME_KEY = "product_seller_name"
        const val PRODUCT_SELLER_RANKING_KEY = "product_seller_ranking"
        const val PRODUCT_OFFER_NUMBER_KEY = "product_offer_number"
        const val CHECKOUT_STEP_KEY = "checkout_step"
        const val CHECKOUT_DELIVERY_OPTION_KEY = "checkout_delivery_option"
        const val CHECKOUT_DELIVERY_PARTNER_KEY = "checkout_delivery_partner"
        const val ORDER_ID_KEY = "order_id"
        const val ORDER_TOTAL_VALUE_KEY = "order_total_value"
        const val ORDER_TAX_KEY = "order_tax_value"
        const val ORDER_PREPARATION_VALUE_KEY = "order_preparation_value"
        const val ORDER_DELIVERY_VALUE_KEY = "order_delivery_value"
        const val ORDER_DELIVERY_EXTRACOST_KEY = "order_delivery_extracost"
        const val ORDER_VOUCHER_CODE_VALUE_KEY = "order_voucher_code_value"
        const val ORDER_COUPON_VALUE_KEY = "order_coupon_value"
        const val ORDER_REFUND_VALUE_KEY = "order_refund_value"
        const val ORDER_PAYMENT_OPTION_KEY = "order_payment_option"
        const val ORDER_SLOT_TIME_KEY = "order_slot_time"
        const val ORDER_SERVICE_TYPE_KEY = "order_service_type"
        const val ORDER_DELIVERY_PARTNER_KEY = "order_delivery_partner"
        const val STORE_DELIVERY_PARTNER_KEY = "store_delivery_partner"
        const val STORE_TIMESLOT_DELIVERY_PARTNER_KEY = "store_timeslot_delivery_partner"
        const val ORDER_PRODUCT_QUANTITY_KEY = "order_product_quantity"
        const val ORDER_ITEM_QUANTITY_KEY = "order_item_quantity"
        const val ORDER_RANK_KEY = "order_rank"
        const val HAS_EARNED_STICKERS_KEY = "stickers_optin"
        const val PAGE_CATEGORY_ID_KEY = "page_category_id"
        const val PAGE_CATEGORY_KEY = "page_category"
        const val PAGE_SUB_CATEGORY_KEY = "page_sub_category"
        const val PAGE_SUB_SUB_CATEGORY_KEY = "page_sub_sub_category"
        const val PAGE_BRAND_KEY = "page_brand"
        const val PAGE_NAME_KEY = "page_name"
        const val EVENT_SCREEN_KEY = "event_screen"
        const val PAGE_SHOP_NAME_KEY = "page_shop_name"
        const val PAGE_TYPE_KEY = "page_type"
        const val PAGE_PROSPECTUS_NAME_KEY = "page_prospectus_name"
        const val PAGE_BOUTIQUE_NAME_KEY = "page_boutique_name"
        const val PAGE_BOUTIQUE_ID_KEY = "page_boutique_id"
        const val PAGE_BOUTIQUE_CATEGORY_NAME_KEY = "page_boutique_category"
        const val PAGE_ARTICLE_NAME_KEY = "page_article_name"
        const val SEARCH_KEYWORDS_KEY = "search_keywords"
        const val SEARCH_PAGE_NUMBER_KEY = "search_page_number"
        const val SEARCH_RESULTS_NUMBER_KEY = "search_results_number"
        const val USER_LOGIN_KEY = "user_login"
        const val USER_ID_KEY = "user_id"
        const val USER_ID_WEB_KEY = "user_id_web"
        const val USER_FID_STORE_ID_ITM_KEY = "user_fid_store_id_itm"
        const val USER_ACCOUNT_TYPE_KEY = "user_account_type"
        const val USER_ECUSTOMER_STAT_KEY = "user_ecustomer_status"
        const val USER_STORE_ID_ITM_KEY = "store_id_itm"
        const val USER_STORE_ECOMMERCE_STATUS_KEY = "store_ecommerce_status"
        const val USER_ID_RCU_SHA256 = "user_id_RCU"
        const val USER_ID_SHA256_KEY = "user_id_sha256"
        const val USER_ORDER_CHANNELS_KEY = "user_order_channels"
        const val USER_SEG_RFM_KEY = "user_seg_rfm"
        const val USER_EMAIL_KEY = "user_email_md5"
        const val USER_NEWSLETTER_SUB_key = "user_newsletter_sub"
        const val USER_CONTACTCHAN_OPT_KEY = "user_contactchan_opt"
        const val USER_CARD_HOLDER_KEY = "user_card_holder"
        const val USER_DELIVERY_PARTNER_KEY = "user_delivery_partner"
        const val USER_LOGIN_PROVIDER_KEY = "user_provider"
        const val GALLERY_FROM_HOME = "homepage::slider"
        const val GALLERY_FROM_RAYON = "rayon::tuile"
        const val MARKETPLACE = "marketplace"
        const val CLASSIC = "classique"
        const val LIST_NAME_KEY = "list_name"
        const val BASKET_ID_KEY = "basket_id"
        const val PAGE_FILTER_KEY = "page_filter"
        const val PAGE_SORT_KEY = "page_sort"
        const val USER_SES_OPTIN = "user_ses_optin"
        const val USER_LAST_ORDER_DATE = "user_last_order_date"
        const val USER_LAST_ORDER_SERVICE = "user_last_order_serv"
        const val USER_LAST_PAYMENT_SERVICE = "user_last_pymt_serv"
        const val USER_FID_PROMO_LEVEL = "user_fid_promo_level"
        const val USER_CMTY_MEM = "user_cmty_mem"
        const val USER_CONSOMIEUX_OPTIN = "user_consomieux_optin"
        const val USER_QUEST_OPTIN = "user_questionnaire_optin"
        const val THEMATIQUE_NAME_KEY = "thematique_name"
        const val MOBILE_LANDING_KEY = "mobile_landing_key"
        const val CONSUMPTION_TYPE_KEY = "consumption_type"
        const val BASKET_TYPE_KEY = "basket_type"
        const val TICKETS_STATUS_KEY = "status"
        const val GAME_RESULT_STATUS_KEY = "result_status"

        // Dimension Variables
        const val PRODUCT_DIMENSION_57 = "dimension57"
        const val PRODUCT_DIMENSION_58 = "dimension58"
        const val PRODUCT_DIMENSION_104 = "dimension104"
        const val PRODUCT_DIMENSION_59 = "dimension59"
        const val PRODUCT_DIMENSION_60 = "dimension60"
        const val PRODUCT_DIMENSION_62 = "dimension62"
        const val PRODUCT_DIMENSION_63 = "dimension63"
        const val PRODUCT_DIMENSION_64 = "dimension64"
        const val PRODUCT_DIMENSION_65 = "dimension65"
        const val PRODUCT_DIMENSION_66 = "dimension66"
        const val PRODUCT_SCORE_INNIT_TYPE_DIMENSION = "dimension108"
        const val PRODUCT_SOCRE_INNIT_VALUE_DIMENSION = "dimension109"
        const val PRODUCT_QUALIFICATION_INNIT = "dimension110"
        const val PRODUCT_IS_RECOMMENDED = "dimension118"
        const val PRODUCT_RECOMMENDATION_PROVIDER = "dimension119"
        const val PRODUCT_SCORE_INNIT_ADDITIVES_DIMENSION = "dimension120"
        const val PRODUCT_SCORE_INNIT_BAD_LEVEL_NUTRITION_DIMENSION = "dimension121"
        const val PRODUCT_SEARCH_KEYWORD = "dimension122"
        const val PRODUCT_SEARCH_POSITION = "dimension123"
        const val INTERACTION_BUTTON_SEE_ALL_RESULT_SEARCH =
            "interaction_button_see_all_result_search"
        const val PRODUCT_CATEGORY_ID = "dimension137"
        const val PRODUCT_LABELS_KEY = "dimension110"
        const val PRODUCT_CATEGORY_ID_KEY = "product_category_id"
    }
}

interface UpdateUserPropertiesListener {
    fun onUpdateUserProperties()
}

@Suppress("CyclomaticComplexMethod", "UnusedPrivateMember", "LongMethod")
fun Product.toBundle(
    quantity: Int,
    index: Int? = null,
    context: Context? = null,
    acceptSubstitution: Boolean? = null,
    productNutrition: ProductNutrition?,
    isInDetails: Boolean,
    keyword: String? = null
): Bundle {
    val bundle = Bundle()
    bundle.putString(FirebaseAnalytics.Param.ITEM_ID, idProduit)
    // bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, label.toSlugify())
    // bundle.putString(FirebaseAnalytics.Param.ITEM_CATEGORY,
    // "${universeId.toString()}/${shelveId.toString()}/${familyId.toString()}")
    // bundle.putString(FirebaseAnalytics.Param.ITEM_VARIANT, if (isMarketPlace) "marketplace" else "classique")
    // bundle.putString(FirebaseAnalytics.Param.ITEM_BRAND, brand?.toSlugify()
    //        ?: TagManager.UNDEFINED)
    bundle.putDouble(FirebaseAnalytics.Param.PRICE, price.round())
    bundle.putInt(FirebaseAnalytics.Param.QUANTITY, quantity)
    this.getProductLabelTracking()?.joinToString(GA_SEPARTOR) { it.trackName }?.let {
        bundle.putString(PRODUCT_LABELS_KEY, it)
    }
    this.familyId?.toString()?.let {
        bundle.putString(PRODUCT_CATEGORY_ID, it)
    }
    this.getScoreInnit()?.let { scoreInnit ->
        bundle.putString(PRODUCT_SCORE_INNIT_TYPE_DIMENSION, getScoreInnitType().typeTag)
        bundle.putInt(PRODUCT_SOCRE_INNIT_VALUE_DIMENSION, scoreInnit.score.roundToInt())
        if (getScoreInnitType() == STANDARD) {
            if (scoreInnit.isBio) {
                bundle.putString(PRODUCT_QUALIFICATION_INNIT, "1${GA_SEPARTOR}0")
            }
        } else {
            val qualificationsCount =
                (scoreInnit.productInnitQualifications ?: emptyList()).distinct().map { it.key }
                    .count()
            val avoidablesCount = (scoreInnit.avoidables ?: emptyList()).distinct().count()
            if (qualificationsCount > 0) {
                bundle.putString(
                    PRODUCT_QUALIFICATION_INNIT,
                    "$qualificationsCount$GA_SEPARTOR$avoidablesCount"
                )
            }
        }
        val countAvoidAdditives = scoreInnit.additives.count { it.rating == HIGH }
        val badLevelNutritionSectionCount =
            productNutrition?.sections?.flatMap { productNutritionSection ->
                productNutritionSection.groups?.map { it } ?: emptyList()
            }?.flatten()?.filter { it.InnitRating == BAD }?.count()
        if (isInDetails) {
            bundle.putString(
                PRODUCT_SCORE_INNIT_ADDITIVES_DIMENSION,
                "${scoreInnit.additives.size}$GA_SEPARTOR$countAvoidAdditives"
            )
            if (badLevelNutritionSectionCount != null) {
                bundle.putString(
                    PRODUCT_SCORE_INNIT_BAD_LEVEL_NUTRITION_DIMENSION,
                    "mauvais=$badLevelNutritionSectionCount"
                )
            }
        }
    }

    bundle.putInt(PRODUCT_IS_RECOMMENDED, if (this.isRecommended) 1 else 0)
    this.provider?.let {
        bundle.putString(PRODUCT_RECOMMENDATION_PROVIDER, it.toSlugify())
    }

    if (keyword != null) {
        bundle.putString(PRODUCT_SEARCH_KEYWORD, keyword)
    }
    if (index != null) {
        bundle.putInt(PRODUCT_SEARCH_POSITION, index)
        bundle.putInt(FirebaseAnalytics.Param.INDEX, index)
    }

//    bundle.putString(PRODUCT_DIMENSION_57, getBenefitTag(this))
//    bundle.putString(PRODUCT_DIMENSION_58, getBenefitTag(this))
//    bundle.putString(PRODUCT_DIMENSION_59, if (context?.isTablet() == true) "Tablet" else "Mobile")
//    bundle.putLong(PRODUCT_DIMENSION_104, if (isAvailable) 1 else 0)
//    context?.javaClass?.simpleName?.let {
//        bundle.putString(PRODUCT_DIMENSION_60, it)
//    }
//    if (isMarketPlace) {
//        bundle.putString(PRODUCT_DIMENSION_62, marketPlace?.seller?.name ?: "")
//        bundle.putString(PRODUCT_DIMENSION_63, marketPlace?.seller?.ratings?.rate?.toString() ?: "")
//        bundle.putString(PRODUCT_DIMENSION_64, marketPlace?.seller?.ratings?.reviewsCount?.toString()
//                ?: "")
//        bundle.putString(PRODUCT_DIMENSION_65, marketPlace?.offers?.size.toString())
//    }
//    acceptSubstitution?.let {
//        bundle.putString(PRODUCT_DIMENSION_66, it.toString())
//    }
    return bundle
}

fun getBenefitTag(product: Product): String {
    return when {
        product.isMarketPlace -> "marketplace"
        product.benefit is BundleDiscount -> "lot virtuel"
        product.benefit is LoyaltyCardBenefit -> "avantage carte"
        product.benefit is CurrentlyBenefit -> "prospectus"
        product.benefit is ImmediateReduction -> "remise immediate"
        else -> "no benefit"
    }
}

fun OrderTag.toBundle(pageName: String): Bundle {
    val bundle = Bundle()
    bundle.putString(EVENT_LABEL_KEY, orderId)
    bundle.putString(EVENT_ACTION_KEY, "purchase")
    bundle.putString(EVENT_CATEGORY_KEY, "ecommerce")
    bundle.putString(PAGE_NAME_KEY, pageName)
    bundle.putString(
        FirebaseAnalytics.Param.TRANSACTION_ID, orderId ?: TagManager.UNDEFINED
    )
    bundle.putString(FirebaseAnalytics.Param.CURRENCY, "EUR")
    bundle.putDouble(
        FirebaseAnalytics.Param.VALUE, orderTotal?.round() ?: 0.0
    )
    bundle.putDouble(FirebaseAnalytics.Param.SHIPPING, orderShipping.round())
    if (orderCoupon != null) {
        bundle.putString(FirebaseAnalytics.Param.COUPON, orderCoupon)
    }
    val productsBundle = java.util.ArrayList<Bundle>()
    shoppingCartItems.forEach {
        productsBundle.add(
            it.product.toBundle(
                it.quantityIncrementCount,
                acceptSubstitution = it.acceptsSubstitution,
                isInDetails = false,
                productNutrition = null
            )
        )
    }
    bundle.putParcelableArrayList("items", productsBundle)
    return bundle
}

fun OrderPurchaseTag.toBundlePurchase(): Bundle = Bundle().apply {
    putString(ORDER_ID_KEY, orderId ?: TagManager.UNDEFINED)
    putString(ORDER_TOTAL_VALUE_KEY, orderTotalValue?.round().toString())
    putString(ORDER_PREPARATION_VALUE_KEY, orderPreparationFee?.round().toString())
    putString(ORDER_DELIVERY_VALUE_KEY, orderDeliveryValue?.round().toString())
    putString(ORDER_DELIVERY_EXTRACOST_KEY, orderDeliveryExtraCost.round().toString())
    putString(ORDER_VOUCHER_CODE_VALUE_KEY, orderDiscountCodeValue.round().toString())
    putString(ORDER_COUPON_VALUE_KEY, orderCouponValue?.round().toString())
    putString(ORDER_REFUND_VALUE_KEY, orderRefundValue?.round().toString())
    putString(ORDER_PAYMENT_OPTION_KEY, orderPaymentOption)
    putString(ORDER_SLOT_TIME_KEY, orderSlotTime.toString())
    putString(ORDER_SERVICE_TYPE_KEY, orderServiceType.toString())
    putString(ORDER_PRODUCT_QUANTITY_KEY, orderProductQuantity.toString())
    putString(ORDER_ITEM_QUANTITY_KEY, orderItemQuantity.toString())
    putString(HAS_EARNED_STICKERS_KEY, if (hasEarnedStickers) "1" else "0")
    pickedDeliveryPartner?.let {
        putString(ORDER_DELIVERY_PARTNER_KEY, it)
    }
}

data class OrderTag(
    var orderId: String? = null,
    val orderTotal: Double?,
    val orderShipping: Double = 0.0,
    val orderCoupon: String?,
    val shoppingCartItems: List<ShoppingCart.Item> = emptyList()
)

data class OrderPurchaseTag(
    var orderId: String? = null,
    val orderTotalValue: Double?,
    val orderPreparationFee: Double?,
    val orderDeliveryValue: Double?,
    val orderDeliveryExtraCost: Double,
    val orderDiscountCodeValue: Double,
    val orderCouponValue: Double?,
    val orderRefundValue: Double?,
    val orderPaymentOption: String,
    val orderSlotTime: String?,
    val orderServiceType: String?,
    val orderProductQuantity: Int,
    val orderItemQuantity: Int,
    val pickedDeliveryPartner: String? = null,
    val shoppingCartItems: List<ShoppingCart.Item> = emptyList(),
    val hasEarnedStickers: Boolean = false
)

fun HomeShop.toBundle(from: GALLERIES_FROM_CALLED): Bundle {
    val bundle = Bundle()
    bundle.putString(FirebaseAnalytics.Param.ITEM_ID, this.title.toSlugify())
    bundle.putString(
        FirebaseAnalytics.Param.ITEM_NAME,
        when (from) {
            HOME -> GALLERY_FROM_HOME
            RAYON -> GALLERY_FROM_RAYON
        }
    )
    bundle.putString(FirebaseAnalytics.Param.CREATIVE_NAME, this.description?.toSlugify())
    return bundle
}

fun RetailMediaAd.toItemName(fromCalled: TagManager.RetailMediaFromCalled): String =
    "${fromCalled.value}$GA_SEPARTOR${this.template.trackingValue}"

fun RetailMediaAd.toBundle(fromCalled: TagManager.RetailMediaFromCalled): Bundle? {
    val autoPromoName = this.toItemName(fromCalled)
    val shopId = this.callToAction?.shopId ?: return null
    return bundleOf(
        FirebaseAnalytics.Param.ITEM_ID to "boutique$GA_SEPARTOR$shopId",
        FirebaseAnalytics.Param.ITEM_NAME to autoPromoName,
        FirebaseAnalytics.Param.CREATIVE_NAME to autoPromoName
    )
}

object EcommerceEventAction {
    const val ECOMMERCE_PRODUCT_IMPRESSION = "product impression"
    const val ECOMMERCE_PRODUCT_IMPRESSION_AUTOCOMPLETE = "product impression::autocompletion"
    const val ECOMMERCE_PRODUCT_IMPRESSION_MARRONNIERS = "product impression::marronniers"
    const val ECOMMERCE_PRODUCT_IMPRESSION_END_CAP = "product impression::gondole"
    const val ECOMMERCE_PRODUCT_IMPRESSION_CONSUMER_PRODUCT = "product impression::produits_habituels"
    const val ECOMMERCE_PRODUCT_IMPRESSION_LUCKYCART = "product impression::luckycart"
}
