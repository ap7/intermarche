package com.intermarche.moninter.flutter

object FlutterConfig {
    /*
     MethodChannel Prospectus
     */
    // name
    const val CHANNEL_PROSPECTUS = "com.intermarche.fluttermodule/prospectus"

    // methods
    const val SET_DATA_METHOD = "setData"
    const val UP_DATE_LIST = "updateList"
    const val RESET_DATA_METHOD = "resetData"
    const val CLICK_PRODUCT_METHOD = "clickProduct"
    const val CLICK_ZOOM_METHOD = "clickZoom"
    const val CLICK_FILTER_METHOD = "clickFilter"
    const val ADD_TO_SHOPPING_LIST = "addToShoppingList"
    const val CLOSE_METHOD = "close"

    // args
    const val ARGUMENT_ID = "id"
    const val ARGUMENT_ZOOMID = "zoomId"
    const val ARGUMENT_EAN13 = "ean13"

    /*
     MethodChannel Config
     */
    // name
    const val CHANNEL_CONFIG = "com.intermarche.fluttermodule/config"

    // methods
    const val GET_WORDINGS_METHOD = "getWordings"

    /*
    MethodChannel ANALYTICS
     */
    // name
    const val CHANNEL_ANALYTICS = "com.intermarche.fluttermodule/analytics"

    // methods
    const val TAG_SCREEN_METHOD = "tagScreen"

    // args
    const val SCREEN_NAME_ARG = "screenName"

    /*
     MethodsChannel user session
     */
    // name
    const val CHANNEL_USER_SESSION = "com.intermarche.fluttermodule/userSession"

    // methods
    const val IS_USER_SIGN_IN_METHOD = "isUserSignIn"

    /*
     MethodChannel Cart
     */
    // name
    const val CHANNEL_CART = "com.intermarche.fluttermodule/cart"

    // methods
    const val ADD_TO_CART_METHOD = "addToCart"
    const val CART_CHANGED_METHOD = "onCartChanged"
}
