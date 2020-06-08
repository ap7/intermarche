package com.intermarche.moninter.analytics.trackers.google

enum class CHECKOUT_STEP(val step: Int) {
    CART(1), TUNNEL_STEP_1(step = 2), PARTNER_CHOICE(step = 3), RECAP(step = 4), PAIMENT(step = 5)
}
