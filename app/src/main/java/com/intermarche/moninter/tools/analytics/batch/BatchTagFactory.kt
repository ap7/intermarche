package com.intermarche.moninter.tools.analytics.batch

import com.intermarche.moninter.tools.analytics.TagParam
import com.intermarche.moninter.tools.analytics.TagParam.FAMILY_NAME
import com.intermarche.moninter.tools.analytics.TagParam.FILTER_BRAND_NAME
import com.intermarche.moninter.tools.analytics.TagParam.FILTER_CATEGORY_NAME
import com.intermarche.moninter.tools.analytics.TagParam.FILTER_CRITERIA_NAME
import com.intermarche.moninter.tools.analytics.TagParam.FILTER_PROMO_NAME
import com.intermarche.moninter.tools.analytics.TagParam.NEXT_DELIVERY_DATE
import com.intermarche.moninter.tools.analytics.TagParam.NEXT_DELIVERY_SLOT_PERIOD
import com.intermarche.moninter.tools.analytics.TagParam.PDV_ID
import com.intermarche.moninter.tools.analytics.TagParam.PRODUCT_BRAND
import com.intermarche.moninter.tools.analytics.TagParam.PRODUCT_NAME
import com.intermarche.moninter.tools.analytics.TagParam.PROSPECTUS_NAME
import com.intermarche.moninter.tools.analytics.TagParam.SHELF_NAME
import com.intermarche.moninter.tools.analytics.TagParam.UNIVERSE_NAME
import com.intermarche.moninter.tools.analytics.TagReference
import com.intermarche.moninter.tools.analytics.TagReference.ADD_TO_CART_FROM_FAVOURITES
import com.intermarche.moninter.tools.analytics.TagReference.ADD_TO_CART_FROM_SEARCH
import com.intermarche.moninter.tools.analytics.TagReference.ADD_TO_CART_FROM_SHOP
import com.intermarche.moninter.tools.analytics.TagReference.ADD_TO_CART_FROM_UNIVERSE
import com.intermarche.moninter.tools.analytics.TagReference.APP_LAUNCH
import com.intermarche.moninter.tools.analytics.TagReference.CURRENT_ACTIVE_STORE
import com.intermarche.moninter.tools.analytics.TagReference.FAMILY_VISITED
import com.intermarche.moninter.tools.analytics.TagReference.FAVOURITE_QUICK_VIEW_VISITED
import com.intermarche.moninter.tools.analytics.TagReference.FILTER_BRAND
import com.intermarche.moninter.tools.analytics.TagReference.FILTER_CATEGORY
import com.intermarche.moninter.tools.analytics.TagReference.FILTER_CRITERIA
import com.intermarche.moninter.tools.analytics.TagReference.FILTER_PRODUCTS
import com.intermarche.moninter.tools.analytics.TagReference.FILTER_PROMO
import com.intermarche.moninter.tools.analytics.TagReference.LOYALTY_TERMS_CONFIRMED
import com.intermarche.moninter.tools.analytics.TagReference.ORDER_RECAP
import com.intermarche.moninter.tools.analytics.TagReference.QUICK_VIEW_VISITED
import com.intermarche.moninter.tools.analytics.TagReference.SAVE_BILLING_ADDRESS
import com.intermarche.moninter.tools.analytics.TagReference.SAVE_SHIPPING_ADDRESS
import com.intermarche.moninter.tools.analytics.TagReference.SAVE_USER_EMAIL
import com.intermarche.moninter.tools.analytics.TagReference.SAVE_USER_PASSWORD
import com.intermarche.moninter.tools.analytics.TagReference.SAVE_USER_PROFILE
import com.intermarche.moninter.tools.analytics.TagReference.SEARCH_PRODUCT
import com.intermarche.moninter.tools.analytics.TagReference.SHELF_VISITED
import com.intermarche.moninter.tools.analytics.TagReference.SHOP_VISITED
import com.intermarche.moninter.tools.analytics.TagReference.SHOW_PROSPECTUS
import com.intermarche.moninter.tools.analytics.TagReference.SIGNUP_SUCCESS_FROM_ACCOUNT_COMPLETION
import com.intermarche.moninter.tools.analytics.TagReference.SIGNUP_SUCCESS_FROM_CHECKOUT
import com.intermarche.moninter.tools.analytics.TagReference.STORE_DETAIL_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.UNIVERSE_VISITED
import com.intermarche.moninter.tools.analytics.TagReference.USED_QUANTITY_PICKER
import com.intermarche.moninter.tools.analytics.TagReference.USER_CHOSE_A_STORE
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchAggregate
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchAttribute
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchAttributeSet
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchEvent
import com.intermarche.moninter.tools.analytics.batch.BatchTag.BatchGeolocation
import java.util.Date

object BatchTagFactory {

    /* *********************************************
     * Common events (used on multiple tags)
     * *********************************************/
    private val accountChangedEvent = BatchEvent(id = "saved_account_change")

    private fun otherPageView(pageName: String) = BatchEvent(id = "visited_page", rawLabel = pageName)

    /* *********************************************
     * Map of events per tag ref
     * *********************************************/
    val tagsMap: Map<TagReference, BatchTag> = mapOf(

            /* *********************************************
             * Transverse
             * *********************************************/

            APP_LAUNCH to
                    BatchAggregate(
                            BatchGeolocation,
                            BatchEvent(id = "app_launched")
                    ),

            /* *********************************************
             * Shopping
             * *********************************************/
            ADD_TO_CART_FROM_UNIVERSE to
                    BatchAggregate(
                            BatchEvent(
                                    id = "add_to_cart_univers",
                                    labelParam = UNIVERSE_NAME
                            ),
                            BatchEvent(
                                    id = "add_to_cart_rayon",
                                    labelParam = SHELF_NAME
                            ),
                            BatchEvent(
                                    id = "add_to_cart_family",
                                    labelParam = FAMILY_NAME
                            ),
                            BatchEvent(
                                    id = "add_to_cart_product",
                                    labelParam = PRODUCT_NAME
                            ),
                            BatchEvent(
                                    id = "add_to_cart_brand",
                                    labelParam = PRODUCT_BRAND
                            ),
                            BatchEvent(
                                    id = "add_to_cart_source",
                                    rawLabel = "navigation"
                            )
                    ),

            ADD_TO_CART_FROM_SEARCH to
                    BatchAggregate(
                            BatchEvent(
                                    id = "add_to_cart_product",
                                    labelParam = PRODUCT_NAME
                            ),
                            BatchEvent(
                                    id = "add_to_cart_brand",
                                    labelParam = PRODUCT_BRAND
                            ),
                            BatchEvent(
                                    id = "add_to_cart_source",
                                    rawLabel = "recherche"
                            )
                    ),
            ADD_TO_CART_FROM_SHOP to
                    BatchAggregate(
                            BatchEvent(
                                    id = "add_to_cart_product",
                                    labelParam = PRODUCT_NAME
                            ),
                            BatchEvent(
                                    id = "add_to_cart_brand",
                                    labelParam = PRODUCT_BRAND
                            ),
                            BatchEvent(
                                    id = "add_to_cart_source",
                                    rawLabel = "boutique"
                            )
                    ),
            SHOP_VISITED to
                    BatchEvent(
                            id = "visited_store_name",
                            labelParam = TagParam.SHOP_NAME
                    ),
            SHOW_PROSPECTUS to
                    BatchEvent(id = "selected_flyer",
                               labelParam = PROSPECTUS_NAME
                    ),
            LOYALTY_TERMS_CONFIRMED to
                    BatchEvent(id = "loyalty_terms_confirmed"
                    ),
            UNIVERSE_VISITED to
                    BatchEvent(
                            id = "visited_univers",
                            labelParam = TagParam.UNIVERSE_NAME
                    ),


            SHELF_VISITED to
                    BatchEvent(
                            id = "visited_rayon",
                            labelParam = SHELF_NAME
                    ),

            FAMILY_VISITED to
                    BatchEvent(
                            id = "visited_family",
                            labelParam = FAMILY_NAME
                    ),
            QUICK_VIEW_VISITED to
                    BatchAggregate(
                            BatchEvent(
                                    id = "visited_product",
                                    labelParam = TagParam.PRODUCT_NAME
                            ),
                            BatchEvent(
                                    id = "visited_product_brand",
                                    labelParam = TagParam.PRODUCT_BRAND
                            )
                    ),
            USED_QUANTITY_PICKER to
                    BatchEvent(id = "used_quantity_picker"),

            ADD_TO_CART_FROM_FAVOURITES to
                    BatchEvent(
                            id = "added_favorite_product",
                            labelParam = PRODUCT_NAME
                    ),

            FILTER_BRAND to BatchEvent(id = "filtered_marque", labelParam = FILTER_BRAND_NAME),
            FILTER_CATEGORY to BatchEvent(id = "filtered_sous_famille", labelParam = FILTER_CATEGORY_NAME),
            FILTER_CRITERIA to BatchEvent(id = "filtered_critere", labelParam = FILTER_CRITERIA_NAME),
            FILTER_PROMO to BatchEvent(id = "filtered_promos", labelParam = FILTER_PROMO_NAME),
            SEARCH_PRODUCT to BatchEvent(id = "searched_product"),
            FILTER_PRODUCTS to BatchEvent(id = "filtered_products"),

            /* *********************************************
             * Checkout
             * *********************************************/

            ORDER_RECAP to
                    BatchAggregate(
                            BatchAttribute(
                                    attributeId = "delivery_slot_order",
                                    tagParam = NEXT_DELIVERY_SLOT_PERIOD,
                                    valueType = String::class
                            ),
                            BatchAttribute(
                                    attributeId = "next_delivery_date",
                                    tagParam = NEXT_DELIVERY_DATE,
                                    valueType = Date::class
                            ),
                            otherPageView("order_summary")
                    ),

            /* *********************************************
             * Account
             * *********************************************/

            SAVE_BILLING_ADDRESS to accountChangedEvent,


            SAVE_SHIPPING_ADDRESS to accountChangedEvent,
            SAVE_USER_EMAIL to accountChangedEvent,
            SAVE_USER_PROFILE to accountChangedEvent,
            SAVE_USER_PASSWORD to accountChangedEvent,
            SIGNUP_SUCCESS_FROM_ACCOUNT_COMPLETION to otherPageView("account_confirmation"),

            SIGNUP_SUCCESS_FROM_CHECKOUT to otherPageView("account_confirmation"),
            FAVOURITE_QUICK_VIEW_VISITED to
                    BatchEvent(
                            id = "visited_favorite_product",
                            labelParam = PRODUCT_NAME
                    ),

            /* *********************************************
             * Store
             * *********************************************/

            STORE_DETAIL_VIEW to otherPageView("store_detail"),


            CURRENT_ACTIVE_STORE to
                    BatchAggregate(
                            BatchAttribute(
                                    attributeId = "my_active_store",
                                    tagParam = PDV_ID,
                                    valueType = String::class
                            ),
                            BatchAttributeSet(
                                    attributeId = "my_stores",
                                    tagParam = PDV_ID
                            )
                    ),

            USER_CHOSE_A_STORE to BatchEvent("store_drive_changed")

    )

}