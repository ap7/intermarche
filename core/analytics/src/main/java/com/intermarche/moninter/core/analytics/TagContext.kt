@file:SuppressWarnings("TooManyFunctions")

package com.intermarche.moninter.core.analytics

import android.annotation.SuppressLint
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.intermarche.moninter.core.analytics.data.batch.BatchTagSender
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.FetchDataLayerUseCase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.product.search.Query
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
import com.intermarche.moninter.toSlugify
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.ZONE_ID_UTC
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.toDate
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
import java.security.MessageDigest
import java.util.Collections

class TagContext(
    private val productCategoryRepository: ProductCategoryRepository,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val onlinePreferences: OnlinePreferences,
    private val batchTagSender: BatchTagSender,
    private val userStoresManager: UserStoresManager,
    private val fetchDataLayerUseCase: FetchDataLayerUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val lifecycleOwner: LifecycleOwner = ProcessLifecycleOwner.get(),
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
                            .filterNotNull().distinctUntilChanged(),
                    ) { accountId, store ->
                        dataLayer = null
                        isDataLayerFetchingOngoing = true
                        val account = onlinePreferences.getAccount()
                        checkUserProvider(account)
                        fetchDataLayerUseCase.execute(
                            store,
                            accountId,
                            account,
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
            if (product.marketPlace != null) MARKETPLACE else AddToCartFrom.CLASSIC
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

    fun updateBasketType(basketType: BasketType) {
        screensVariables[BASKET_TYPE_KEY] = basketType.value
    }

    fun updateCheckoutStep(step: CheckoutStep) {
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
        deliveryPartnersInTimeslot: List<ServiceProvider>? = null,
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
        val filtersVar = selectedFilters?.groupBy {
            it.type
        }?.entries?.map { (filterType, filters) ->
            "${filterType.tagName}$GA_SEPARTOR${
                filters.joinToString(GA_SEPARTOR) {
                    it.name.toSlugify()
                }
            }"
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
                },
            )
        }
        if (universes.isNotEmpty()) {
            pageFilterValue.add(
                "rayons$GA_SEPARTOR" + universes.joinToString(GA_SEPARTOR) { universe ->
                    universe.name.toSlugify()
                },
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
        if (pageName != null) {
            screensVariables[PAGE_BOUTIQUE_NAME_KEY] = pageName
        } else {
            screensVariables.remove(PAGE_BOUTIQUE_NAME_KEY)
        }
    }

    fun updateBoutiquePageCategory(categoryName: String?) {
        if (categoryName != null) {
            screensVariables[PAGE_BOUTIQUE_CATEGORY_NAME_KEY] =
                categoryName
        } else {
            screensVariables.remove(PAGE_BOUTIQUE_CATEGORY_NAME_KEY)
        }
    }

    fun updateBoutiquePageId(id: String?) {
        if (id != null) {
            screensVariables[PAGE_BOUTIQUE_ID_KEY] =
                id
        } else {
            screensVariables.remove(
                PAGE_BOUTIQUE_ID_KEY,
            )
        }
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
}

fun interface UpdateUserPropertiesListener {
    fun onUpdateUserProperties()
}
