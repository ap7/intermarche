package com.intermarche.moninter.core.analytics

import androidx.annotation.Keep

enum class GalleriesFromCalled(val tagValue: String) {
    HOME(GALLERY_FROM_HOME), RAYON(GALLERY_FROM_RAYON)
}

internal enum class StoreLocDisplayModes(val value: String) {
    LIST("liste"), MAP("carte")
}

internal enum class WelcomePagePossibleInteractions(val value: String) {
    LOGIN("connexion"), CHOOSE_STORE("choisir magasin")
}

internal enum class StoreLocSearchTypes(val value: String) {
    GEOLOC("geolocalisation"), MANUAL("manuelle")
}

enum class RetailMediaFromCalled(val value: String) {
    HOME("homepage"), RAYON("rayon"), SEARCH("recherche"),
    SHOP("boutique"),
}

enum class ConsumerPromotionType(val value: String) {
    WITH_PROMOTION_PRODUCT("promo_en_cours"),
    WITHOUT_PROMOTION_PRODUCT("sans_promo"),
    NEUTRAL_PROMOTION_PRODUCT("promo_en_cours_neutre"),
}

enum class ConsumerLoyaltyCardType(val value: String) {
    WITH_LOYALTY_CARD("encarte"),
    WITHOUT_LOYALTY_CARD("non_encarte"),
}

enum class HomeSliderBlocType(val value: String) {
    PROMOTIONS("Promotions"),
    PROSPECTUS("Prospectus"),
    GAME("Jeux"),
}

@Suppress("ClassNaming")
@Keep
enum class AddToCartFrom(val tagEcomEvent: String) {
    CLASSIC("ecom_add_to_cart"),
    HISTORIC("ecom_add_to_cart_from_order"),
    POP_DISCOUNT("ecom_add_to_cart_from_promo_popin"),
    SHOPPING_LIST("ecom_add_to_cart_from_shopping_list"),
    SHOPPING_LIST_ALL("ecom_add_to_cart_from_shopping_list_total"),
    REGULAR_PRODUCTS("ecom_add_to_cart_regular_products"),
    AUTO_COMPLETE("ecom_add_to_cart_completion"),
    RECOMMENDATION_UNAVAILABLE("ecom_add_to_cart_recommandation_unavailable"),
    RECOMMENDATION_STEP_1("ecom_add_to_cart_recommandation_step_1"),
    HOME_SLIDER_ADD_TO_CART("home_slider_add_to_cart"),
    ADS_MARRONNIERS("ecom_add_to_cart_from_marronniers"),
    END_CAP("ecom_add_to_cart_from_endcap"),
    LUCKY_CART("ecom_add_to_cart_from_endcap"),
    CONSUMER_PROMOTION_PRODUCT("ecom_add_to_cart_from_bottomsheet"),
}

enum class BasketType(val value: String) {
    ITM("0"), MIXTE("1"), MKP("2")
}

@Keep
enum class Direction(val label: String) {
    LEFT("LEFT"),
    RIGHT("RIGHT"),
}
