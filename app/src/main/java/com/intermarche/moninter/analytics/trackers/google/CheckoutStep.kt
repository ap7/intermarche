package com.intermarche.moninter.analytics.trackers.google

enum class CheckoutStep(val step: String) {
    CART("1"),
    TUNNEL_STEP_1(step = "2"),
    PARTNER_CHOICE(step = "3"),
    MKP_PACKAGE_CHOICE("3bis"),
    RECAP(
        step = "4",
    ),
    PAIMENT(step = "5"),
}
