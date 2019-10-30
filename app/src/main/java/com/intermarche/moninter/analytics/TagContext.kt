package com.intermarche.moninter.analytics

import com.intermarche.moninter.analytics.trackers.google.CHEKOUT_STEP
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber
import java.util.Locale

class TagContext(private val storesManager: UserStoresManager,
                 private val onlinePreferences: OnlinePreferences,
                 private val productCategoryRepository: ProductCategoryRepository,
                 private val userSession: UserSession) {

    init {
        observePdv()
        observeCategories()
    }

    //================================================
    // Exposed data
    //================================================
    val screensVariables: MutableMap<String, Any?> = mutableMapOf()

    val isConnected: Int
        get() = if (userSession.isSignedIn()) 1 else 0
    val customerTypeCrm: Int
        get() = if (onlinePreferences.getAccount()?.isPro == true) 1 else 0
    var pdvId: String? = null
        private set
    var pdvZipCode: String? = null
        private set
    val hasLoyalty: Boolean
        get() = onlinePreferences.getAccount()?.loyaltyCard != null
    var pdvName: String? = null
        private set

    val clientID: String?
        get() = onlinePreferences.getAuthProfile()?.accountId

    var categoriesById: Map<Int, ProductCategory> = HashMap()

    fun updateProductQuantity(quantity: Int) {
        screensVariables[PRODUCT_QUANTITY_KEY] = quantity.toString()
    }


    fun updateProductProperties(product: Product, position: Int) {
        screensVariables[PRODUCT_AVAIBILITY_KEY] = if (product.isAvailable) 1 else 0
        screensVariables[PRODUCT_PRICE_KEY] = product.price
        screensVariables[PRODUCT_ID_KEY] = product.idProduit
        screensVariables[PRODUCT_NAME_KEY] = product.label.toSlugify()
        screensVariables[PRODUCT_BRAND_KEY] = product.brand?.toSlugify() ?: ""
        screensVariables[PRODUCT_TYPE_KEY] = if (product.marketPlace != null) "marketplace" else "classique"
        screensVariables[PRODUCT_CATEGORY_KEY] = product.universeId.toString().toSlugify()
        screensVariables[PRODUCT_sub_CATEGORY_KEY] = product.shelveId.toString().toSlugify()
        screensVariables[PRODUCT_sub_sub_CATEGORY_KEY] = product.familyId.toString().toSlugify()
        screensVariables[PRODUCT_SELLER_NAME_KEY] = product.marketPlace?.seller?.name?.toSlugify()
        screensVariables[PRODUCT_SELLER_RANKING_KEY] = product.marketPlace?.seller?.ratings
        screensVariables[PRODUCT_OFFER_NUMBER_KEY] = product.marketPlace?.offers?.size
        screensVariables[PRODUCT_LIST_POSITION_KEY] = position
    }

    fun updateShopProprieties(shop: HomeShop, postion: Int, fromHome: Boolean) {
        screensVariables[AUTOPROMO_NAME_KEY] = shop.title.toSlugify()
        screensVariables[AUTOPROMO_NAME_KEY] = if (fromHome) {
            "homepage::slider"
        } else {
            "rayon::tuile"
        }
        screensVariables[AUTOPROMO_POSITION_KEY] = postion
    }

    fun updateCheckoutStep(step: CHEKOUT_STEP) {
        screensVariables[CHECKOUT_STEP_KEY] = step.step
    }

    fun updateNextSlot(nextTimeSlot: NextTimeSlot?) {
        screensVariables[STORE_NEXT_SLOTS_KEY] = nextTimeSlot?.let { "${it.accessMode.value}:${it.timeSlot.formatSlotDateTAG()}" }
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
        screensVariables[PAGE_SUB_CATEGORY_KEY] = subSubCategory.toSlugify()
    }

    fun updatePageName(pageName: String) {
        screensVariables[PAGE_NAME_KEY] = pageName
    }

    fun updatePageType(pageType: PAGE_TYPE) {
        screensVariables[PAGE_TYPE_KEY] = pageType.name.replace("_", " ").toUpperCase(Locale.FRANCE)
    }

    fun updatePageBrand(brand: String?) {
        screensVariables[PRODUCT_BRAND_KEY] = brand?.toSlugify() ?: ""
    }

    fun updatePageProspectusName(prospectusName: String) {
        screensVariables[PAGE_PROSPECTUS_NAME_KEY] = prospectusName.toSlugify()
    }

    fun updatePageShopName(shopName: String?) {
        screensVariables[PAGE_SHOP_NAME_KEY] = shopName?.toSlugify() ?: ""
    }

    fun updateSearchKeyword(keyWord: String) {
        screensVariables[SEARCH_KEYWORDS_KEY] = keyWord
    }

    fun updateSearchResult(totalPageNumber: Int, totalResult: Int) {
        screensVariables[SEARCH_RESULTS_NUMBER_KEY] = totalResult
        screensVariables[SEARCH_PAGE_NUMBER_KEY] = totalPageNumber
    }

    //================================================
    // Private method
    //================================================

    private fun observePdv() {
        storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ status ->
                               when (status) {
                                   is StorePresent -> {
                                       pdvId = status.store.id
                                       pdvZipCode = status.store.address.postCode
                                       pdvName = status.store.tradeNameLabel
                                       screensVariables[STORE_ID_ITM_KEY] = status.store.id
                                       screensVariables[STORE_NAME_KEY] = status.store.tradeNameLabel
                                       screensVariables[STORE_VOCATION_KEY] = status.store.modelLabel
                                       screensVariables[STORE_CITY_KEY] = status.store.address.townLabel
                                       screensVariables[STORE_ECOMMERCE_STATUS_KEY] = if (status.store.eCommerceIsAvailable()) 1 else 0
                                       screensVariables[STORE_NEXT_SLOTS_KEY] = status
                                       screensVariables[STORE_ORDER_SERVICES_KEY] = status.store.services.map { it.serviceName }.joinToString("::")
                                   }
                               }
                           }, {
                               Timber.e(it)
                           })
    }

    private fun TimeSlot.formatSlotDateTAG() = start.format(DateTimeFormatter.ofPattern("yyyymmdd_hh:mm:ss", Locale.FRANCE))
    private fun observeCategories() {
        productCategoryRepository.observeCategories()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .subscribe({ categories ->
                               categoriesById = categories.associateBy { it.id }
                           }, {
                               Timber.e(it)
                           })
    }


    companion object {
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
        const val ORDER_PRODUCT_QUANTITY_KEY = "order_product_quantity"
        const val ORDER_ITEM_QUANTITY_KEY = "order_item_quantity"
        const val ORDER_RANK_KEY = "order_rank"
        const val PAGE_CATEGORY_ID_KEY = "page_category_id"
        const val PAGE_CATEGORY_KEY = "page_category"
        const val PAGE_SUB_CATEGORY_KEY = "page_sub_category"
        const val PAGE_SUB_SUB_CATEGORY_KEY = "page_sub_sub_category"
        const val PAGE_BRAND_KEY = "page_brand"
        const val PAGE_NAME_KEY = "page_name"
        const val PAGE_SHOP_NAME_KEY = "page_shop_name"
        const val PAGE_TYPE_KEY = "page_type"
        const val PAGE_PROSPECTUS_NAME_KEY = "page_prospectus_name"
        const val PAGE_BOUTIQUE_NAME_KEY = "page_boutique_name"
        const val PAGE_ARTICLE_NAME_KEY = "page_article_name"
        const val SEARCH_KEYWORDS_KEY = "search_keywords"
        const val SEARCH_PAGE_NUMBER_KEY = "search_page_number"
        const val SEARCH_RESULTS_NUMBER_KEY = "search_results_number"

        enum class PAGE_TYPE {
            ONBOARDING,
            IDENTIFICATION,
            STORE_SELECTOR,
            CREATION_COMPTE,
            HOMEPAGE,
            MAGASIN,
            BOUTIQUE,
            BONS_PLANS,
            PROSPECTUS,
            RECHERCHE,
            RAYONS,
            PRODUIT,
            VENDEUR,
            MES_PRODUITS,
            AVANTAGES_FID,
            RATTACHEMENT_CARTE_FID,
            CREATION_CARTE_FID,
            MON_COMPTE,
            INFOS,
            PANIER,
            CRENEAU,
            PAIEMENT,
            CONFIRMATION
        }
    }
}

