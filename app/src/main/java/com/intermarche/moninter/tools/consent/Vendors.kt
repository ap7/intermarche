package com.intermarche.moninter.tools.consent

import androidx.annotation.Keep

@Keep
enum class Vendors(val idVendor: String) {
    Lucky_cart("c:luckycart-LJbPFrSj"),
    Google("google"),
    GoogleAnalytics("c:googleana-rJxzcc63"),
    FaceBook("facebook"),
    Content_Square("c:contentsquare"),
    Capital_Data("c:capitalda-pHwaTZQJ"),
    AB_Tasty("c:abtasty-iGwQfEXM"),
    Adjust("c:adjustad4-B7mnaLDj"),
    DMP("iab:284")
}
