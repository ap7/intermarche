package com.intermarche.moninter.tools.analytics

enum class TagReference {
    /* *********************************************
     * Lifecycle
     * *********************************************/
    APP_LAUNCH,
    CLOSE_APP,
    APP_GOES_BACKGROUND,
    APP_GOES_FOREGROUND,

    /* *********************************************
     * Navigation
     * *********************************************/
    BOTTOM_BAR_STORE_NAVIGATION,
    BOTTOM_BAR_SHELVES_NAVIGATION,
    BOTTOM_BAR_FAVOURITES_NAVIGATION,
    BOTTOM_BAR_LOYALTY_NAVIGATION,
    BOTTOM_BAR_ACCOUNT_NAVIGATION,

    /* *********************************************
     * Account
     * *********************************************/
    AUTHENTICATION_VIEW,
    ACCOUNT_AUTHENTICATION_VIEW,
    ACCOUNT_AUTHENTICATION_CONNECT_TOUCH,
    ACCOUNT_HOME_VIEW,
    ACCOUNT_LOG_OUT_TOUCH,
    ACCOUNT_INFO_VIEW,
    ACCOUNT_PROFILE_VIEW,
    ACCOUNT_ADDRESSES_VIEW,
    ACCOUNT_CREDENTIALS_VIEW,
    ACCOUNT_ORDERS_VIEW,
    ACCOUNT_ORDERS_EMPTY_VIEW,
    ACCOUNT_ORDER_DETAIL_VIEW,
    ACCOUNT_HELP_CONTACT_VIEW,
    ACCOUNT_SIGN_UP_CREDENTIALS_FIRST_VIEW,
    ACCOUNT_SIGN_UP_CREDENTIALS_EXISTING_VIEW,
    ACCOUNT_SIGN_UP_CREDENTIALS_VALID_FIRST_VIEW,
    ACCOUNT_SIGN_UP_CREDENTIALS_VIEW,
    ACCOUNT_SIGN_UP_CREDENTIALS_VALID_VIEW,
    ACCOUNT_SIGN_UP_PRO_STEP1_VIEW,
    ACCOUNT_SIGN_UP_PRO_STEP2_VIEW,
    PART_ACCOUNT_CREATION_VIEW,
    SAVE_BILLING_ADDRESS,
    SAVE_SHIPPING_ADDRESS,
    SAVE_USER_EMAIL,
    SAVE_USER_PASSWORD,
    SAVE_USER_PROFILE,
    SIGNUP_SUCCESS_FROM_ACCOUNT_COMPLETION,
    SIGNUP_SUCCESS_FROM_CHECKOUT,
    EDIT_BILLING_ADDRESS_VIEW,

    /* *********************************************
     * Store
     * *********************************************/
    CURRENT_ACTIVE_STORE,
    USER_CHOSE_A_STORE,
    STORE_DETAIL_VIEW,

    /* *********************************************
     * Shopping
     * *********************************************/
    ADD_TO_CART_FROM_UNIVERSE,
    ADD_TO_CART_FROM_SEARCH,
    ADD_TO_CART_FROM_SHOP,
    ADD_TO_CART_FROM_FAVOURITES,
    CART_EMPTY_VIEW,
    FAMILY_VISITED,
    FILTER_BRAND,
    FILTER_CATEGORY,
    FILTER_CRITERIA,
    FILTER_PROMO,
    QUICK_VIEW_VISITED,
    FAVOURITE_QUICK_VIEW_VISITED,
    SHELF_VISITED,
    SHOP_VISITED,
    UNIVERSE_VISITED,
    USED_QUANTITY_PICKER,
    SEARCH_PRODUCT,
    FILTER_PRODUCTS,

    /* *********************************************
     * Checkout
     * *********************************************/
    ORDER_RECAP,
    PLACE_ORDER,
    ENTER_CHECKOUT,

    DRIVE_MINIMUM_ORDER_MESSAGE_VIEW,
    DRIVE_24_MINIMUM_ORDER_MESSAGE_VIEW,
    PICKUP_MINIMUM_ORDER_MESSAGE_VIEW,
    SHIPPING_MINIMUM_ORDER_MESSAGE_VIEW,

    SHIPPING_ADDRESS_SELECTION_VIEW,

    PAYMENT_VIEW,

    ORDER_RECAP_V2,


    /* *********************************************
     * Other
     * *********************************************/
    SHOW_PROSPECTUS,
    LOYALTY_TERMS_CONFIRMED
}