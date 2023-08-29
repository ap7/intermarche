package com.intermarche.moninter.tools.consent

import androidx.annotation.Keep

@Keep
enum class Vendors(val idVendor: String) {
    LUCKY_CART("c:luckycart-LJbPFrSj"),
    GOOGLE("google"),
    GOOGLE_ANALYTICS("c:googleana-rJxzcc63"),
    FACEBOOK("facebook"),
    CONTENT_SQUARE("c:contentsquare"),
    CAPITAL_DATA("c:capitalda-pHwaTZQJ"),
    AB_TASTY("c:abtasty-iGwQfEXM"),
    ADJUST("c:adjustad4-B7mnaLDj"),
    DMP("iab:284"),
}
