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

    /* *********************************************
     * Store
     * *********************************************/
    STORE_DETAIL_VIEW,

    /* *********************************************
     * Shopping Cart
     * *********************************************/
    CART_EMPTY_VIEW
}